import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "jsr:@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

function toBase64Utf8(str: string): string {
  const bytes = new TextEncoder().encode(str);
  let binary = "";
  for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
  return btoa(binary);
}

async function computeEpointSignature(privateKey: string, data: string): Promise<string> {
  const raw = new TextEncoder().encode(`${privateKey}${data}${privateKey}`);
  const hashBuffer = await crypto.subtle.digest("SHA-1", raw);
  const hashBytes = new Uint8Array(hashBuffer);
  let binary = "";
  for (let i = 0; i < hashBytes.length; i++) binary += String.fromCharCode(hashBytes[i]);
  return btoa(binary);
}

function durationDaysForTier(tier: string): number {
  if (tier === "weekly") return 7;
  if (tier === "monthly") return 30;
  if (tier === "yearly") return 365;
  return 7;
}

async function getEpointKeys(adminClient: ReturnType<typeof createClient>) {
  let publicKey = Deno.env.get("EPOINT_PUBLIC_KEY") ?? "";
  let privateKey = Deno.env.get("EPOINT_PRIVATE_KEY") ?? "";
  if (!publicKey || !privateKey) {
    const { data } = await adminClient
      .from("alltryon_internal_secrets")
      .select("key, value")
      .in("key", ["EPOINT_PUBLIC_KEY", "EPOINT_PRIVATE_KEY"]);
    for (const row of data ?? []) {
      if (row.key === "EPOINT_PUBLIC_KEY" && !publicKey) publicKey = row.value;
      if (row.key === "EPOINT_PRIVATE_KEY" && !privateKey) privateKey = row.value;
    }
  }
  return { publicKey, privateKey };
}

async function callEpoint(endpoint: string, payload: Record<string, unknown>, privateKey: string) {
  const encodedData = toBase64Utf8(JSON.stringify(payload));
  const signature = await computeEpointSignature(privateKey, encodedData);
  const resp = await fetch(`https://epoint.az${endpoint}`, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({ data: encodedData, signature }).toString(),
  });
  const text = await resp.text();
  try {
    return JSON.parse(text);
  } catch {
    return { status: "error", message: text.slice(0, 200) };
  }
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });
  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
    const adminClient = createClient(supabaseUrl, serviceKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });

    const token = (req.headers.get("Authorization") ?? "").replace(/^Bearer\s+/i, "").trim();
    if (!token) {
      return new Response(JSON.stringify({ ok: false, error: "Unauthorized" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const { data: userData, error: userError } = await adminClient.auth.getUser(token);
    if (userError || !userData?.user) {
      return new Response(JSON.stringify({ ok: false, error: "Invalid session" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }
    const user = userData.user;

    const body = await req.json();
    const action = String(body.action ?? "create");
    const { publicKey, privateKey } = await getEpointKeys(adminClient);
    if (!publicKey || !privateKey) {
      return new Response(JSON.stringify({ ok: false, error: "Payment gateway not configured" }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    if (action === "create") {
      const planTier = String(body.plan_tier ?? "monthly").toLowerCase();
      if (!["weekly", "monthly", "yearly"].includes(planTier)) {
        return new Response(JSON.stringify({ ok: false, error: "Invalid plan tier" }), {
          status: 400,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      const { data: cfg } = await adminClient
        .from("alltryon_app_config")
        .select("weekly_price_azn, monthly_price_azn, yearly_price_azn")
        .eq("id", 1)
        .maybeSingle();

      const amount =
        planTier === "weekly"
          ? Number(cfg?.weekly_price_azn ?? 1.0)
          : planTier === "yearly"
          ? Number(cfg?.yearly_price_azn ?? 1.0)
          : Number(cfg?.monthly_price_azn ?? 1.0);

      const orderId = `AT-${Date.now()}-${crypto.randomUUID().slice(0, 8)}`;
      const langRaw = String(body.language ?? "az").toLowerCase();
      const language = ["az", "en", "ru"].includes(langRaw) ? langRaw : "az";
      const description = `Alltryon ${planTier.toUpperCase()} Plan`;

      const { error: insertErr } = await adminClient.from("alltryon_payments").insert({
        user_id: user.id,
        order_id: orderId,
        plan_tier: planTier,
        amount_azn: amount,
        currency: "AZN",
        status: "pending",
      });
      if (insertErr) {
        return new Response(JSON.stringify({ ok: false, error: insertErr.message }), {
          status: 500,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      const widgetJson = await callEpoint(
        "/api/1/token/widget",
        {
          public_key: publicKey,
          amount: Number(amount.toFixed(2)),
          order_id: orderId,
          description,
        },
        privateKey
      );

      if (widgetJson.status === "success" && widgetJson.widget_url) {
        await adminClient.from("alltryon_payments").update({
          transaction_id: widgetJson.transaction ?? widgetJson.id ?? null,
          raw_response: widgetJson,
        }).eq("order_id", orderId);

        return new Response(JSON.stringify({
          ok: true,
          mode: "wallet_widget",
          order_id: orderId,
          transaction: String(widgetJson.transaction ?? widgetJson.id ?? ""),
          redirect_url: widgetJson.widget_url,
          widget_url: widgetJson.widget_url,
          amount_azn: amount,
          currency: "AZN",
        }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
      }

      const epJson = await callEpoint(
        "/api/1/request",
        {
          public_key: publicKey,
          amount: Number(amount.toFixed(2)),
          currency: "AZN",
          language,
          order_id: orderId,
          description,
          success_redirect_url: `alltryon://payment-result?status=success&order_id=${encodeURIComponent(orderId)}`,
          error_redirect_url: `alltryon://payment-result?status=error&order_id=${encodeURIComponent(orderId)}`,
        },
        privateKey
      );

      if (epJson.status !== "success" || !epJson.redirect_url) {
        await adminClient.from("alltryon_payments").update({ status: "failed", raw_response: { widgetJson, epJson } }).eq("order_id", orderId);
        return new Response(JSON.stringify({ ok: false, error: epJson.message ?? widgetJson.message ?? "Epoint request failed", epoint: epJson }), {
          status: 400,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      await adminClient.from("alltryon_payments").update({
        transaction_id: epJson.transaction ?? null,
        raw_response: epJson,
      }).eq("order_id", orderId);

      return new Response(JSON.stringify({
        ok: true,
        mode: "checkout",
        order_id: orderId,
        transaction: epJson.transaction ?? "",
        redirect_url: epJson.redirect_url,
        amount_azn: amount,
        currency: "AZN",
      }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
    }

    if (action === "verify") {
      const orderId = String(body.order_id ?? "").trim();
      const transaction = String(body.transaction ?? "").trim();
      if (!orderId && !transaction) {
        return new Response(JSON.stringify({ ok: false, error: "order_id or transaction required" }), {
          status: 400,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      let query = adminClient.from("alltryon_payments").select("*").eq("user_id", user.id);
      query = orderId ? query.eq("order_id", orderId) : query.eq("transaction_id", transaction);
      const { data: payment } = await query.maybeSingle();
      if (!payment) {
        return new Response(JSON.stringify({ ok: false, error: "Payment record not found" }), {
          status: 404,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        });
      }

      if (payment.status === "paid") {
        const { data: prof } = await adminClient
          .from("alltryon_profiles")
          .select("subscription_plan, subscription_expires_at")
          .eq("id", user.id)
          .maybeSingle();
        return new Response(JSON.stringify({
          ok: true,
          paid: true,
          plan_tier: prof?.subscription_plan ?? payment.plan_tier,
          expires_at: prof?.subscription_expires_at ?? null,
        }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
      }

      const statusPayload: Record<string, string> = { public_key: publicKey };
      if (payment.transaction_id) statusPayload.transaction = payment.transaction_id;
      else statusPayload.order_id = payment.order_id;

      const epJson = await callEpoint("/api/1/get-status", statusPayload, privateKey);

      const isSuccess = String(epJson.status ?? "").toLowerCase() === "success" || String(epJson.code ?? "") === "000";
      if (isSuccess) {
        const expiresAt = new Date(Date.now() + durationDaysForTier(payment.plan_tier) * 86400000).toISOString();
        await adminClient.from("alltryon_payments").update({
          status: "paid",
          transaction_id: epJson.transaction ?? payment.transaction_id,
          raw_response: epJson,
          verified_at: new Date().toISOString(),
        }).eq("id", payment.id);

        await adminClient.from("alltryon_profiles").update({
          subscription_plan: payment.plan_tier,
          subscription_expires_at: expiresAt,
          updated_at: new Date().toISOString(),
        }).eq("id", user.id);

        return new Response(JSON.stringify({
          ok: true,
          paid: true,
          plan_tier: payment.plan_tier,
          expires_at: expiresAt,
        }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
      }

      await adminClient.from("alltryon_payments").update({ raw_response: epJson }).eq("id", payment.id);
      return new Response(JSON.stringify({
        ok: true,
        paid: false,
        status: epJson.status ?? "pending",
        message: epJson.message ?? "",
      }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
    }

    return new Response(JSON.stringify({ ok: false, error: "Unsupported action" }), {
      status: 400,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(JSON.stringify({ ok: false, error: err instanceof Error ? err.message : String(err) }), {
      status: 500,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  }
});
