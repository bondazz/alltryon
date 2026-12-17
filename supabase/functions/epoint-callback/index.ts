import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "jsr:@supabase/supabase-js@2";

async function computeEpointSignature(privateKey: string, data: string): Promise<string> {
  const raw = new TextEncoder().encode(`${privateKey}${data}${privateKey}`);
  const hashBuffer = await crypto.subtle.digest("SHA-1", raw);
  const hashBytes = new Uint8Array(hashBuffer);
  let binary = "";
  for (let i = 0; i < hashBytes.length; i++) {
    binary += String.fromCharCode(hashBytes[i]);
  }
  return btoa(binary);
}

function durationDaysForTier(tier: string): number {
  switch (tier) {
    case "weekly":
      return 7;
    case "monthly":
      return 30;
    case "yearly":
      return 365;
    default:
      return 7;
  }
}

Deno.serve(async (req: Request) => {
  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
    const adminClient = createClient(supabaseUrl, serviceKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });

    let privateKey = Deno.env.get("EPOINT_PRIVATE_KEY") ?? "";
    if (!privateKey) {
      const { data } = await adminClient
        .from("alltryon_internal_secrets")
        .select("value")
        .eq("key", "EPOINT_PRIVATE_KEY")
        .maybeSingle();
      privateKey = data?.value ?? "";
    }
    if (!privateKey) {
      return new Response("Not configured", { status: 500 });
    }

    const contentType = req.headers.get("content-type") ?? "";
    let dataParam = "";
    let signatureParam = "";

    if (contentType.includes("application/json")) {
      const json = await req.json();
      dataParam = String(json.data ?? "");
      signatureParam = String(json.signature ?? "");
    } else {
      const text = await req.text();
      const params = new URLSearchParams(text);
      dataParam = params.get("data") ?? "";
      signatureParam = params.get("signature") ?? "";
    }

    if (!dataParam || !signatureParam) {
      return new Response("Missing data or signature", { status: 400 });
    }

    const expectedSig = await computeEpointSignature(privateKey, dataParam);
    if (expectedSig !== signatureParam) {
      return new Response("Invalid signature", { status: 403 });
    }

    const decodedStr = new TextDecoder().decode(
      Uint8Array.from(atob(dataParam), (c) => c.charCodeAt(0))
    );
    const payload = JSON.parse(decodedStr);
    const orderId = String(payload.order_id ?? "");
    const status = String(payload.status ?? "").toLowerCase();

    if (!orderId) {
      return new Response("Missing order_id", { status: 400 });
    }

    const { data: payment } = await adminClient
      .from("alltryon_payments")
      .select("*")
      .eq("order_id", orderId)
      .maybeSingle();

    if (!payment) {
      return new Response("Order not found", { status: 404 });
    }

    if (status === "success") {
      const expiresAt = new Date(
        Date.now() + durationDaysForTier(payment.plan_tier) * 24 * 60 * 60 * 1000
      ).toISOString();

      await adminClient
        .from("alltryon_payments")
        .update({
          status: "paid",
          transaction_id: payload.transaction ?? payment.transaction_id,
          raw_response: payload,
          verified_at: new Date().toISOString(),
        })
        .eq("id", payment.id);

      await adminClient
        .from("alltryon_profiles")
        .update({
          subscription_plan: payment.plan_tier,
          subscription_expires_at: expiresAt,
          updated_at: new Date().toISOString(),
        })
        .eq("id", payment.user_id);
    } else {
      await adminClient
        .from("alltryon_payments")
        .update({
          status: "failed",
          raw_response: payload,
        })
        .eq("id", payment.id);
    }

    return new Response(JSON.stringify({ ok: true }), {
      headers: { "Content-Type": "application/json" },
    });
  } catch (err) {
    return new Response(err instanceof Error ? err.message : String(err), { status: 500 });
  }
});
