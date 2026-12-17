package com.tryon.app.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tryon.app.domain.model.AppConfig
import com.tryon.app.localization.LocalTryOnStrings
import com.tryon.app.localization.TryOnStrings
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.AtelierSecondaryButton
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface
import java.util.Locale

enum class SubscriptionPlanTier(val dbKey: String) {
    FREE("free"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly");

    fun localizedTitle(strings: TryOnStrings): String = when (this) {
        FREE -> strings.planFreeTitle
        WEEKLY -> strings.planWeeklyTitle
        MONTHLY -> strings.planMonthlyTitle
        YEARLY -> strings.planYearlyTitle
    }

    fun localizedPeriod(strings: TryOnStrings): String = when (this) {
        FREE -> ""
        WEEKLY -> strings.planWeeklyPeriod
        MONTHLY -> strings.planMonthlyPeriod
        YEARLY -> strings.planYearlyPeriod
    }

    fun localizedSubtitle(strings: TryOnStrings): String = when (this) {
        FREE -> ""
        WEEKLY -> strings.planWeeklySub
        MONTHLY -> strings.planMonthlySub
        YEARLY -> strings.planYearlySub
    }

    fun localizedBadge(strings: TryOnStrings): String? = when (this) {
        MONTHLY -> strings.planMonthlyBadge
        YEARLY -> strings.planYearlyBadge
        else -> null
    }

    fun formattedPrice(config: AppConfig): String {
        val amount = when (this) {
            FREE -> 0.0
            WEEKLY -> config.weeklyPriceAzn
            MONTHLY -> config.monthlyPriceAzn
            YEARLY -> config.yearlyPriceAzn
        }
        return String.format(Locale.US, "%.2f AZN", amount)
    }

    companion object {
        fun fromDbKey(key: String?): SubscriptionPlanTier =
            entries.firstOrNull { it.dbKey.equals(key, ignoreCase = true) } ?: FREE
    }
}

@Composable
fun SubscriptionPlansScreen(
    currentPlan: SubscriptionPlanTier,
    freeRemaining: Int,
    appConfig: AppConfig,
    pendingPaymentOrderId: String?,
    paymentLoading: Boolean,
    paymentStatusMessage: String?,
    pendingRedirectUrl: String?,
    onStartEpointPayment: (SubscriptionPlanTier) -> Unit,
    onConsumeRedirectUrl: () -> Unit,
    onVerifyPayment: () -> Unit,
    onClose: () -> Unit
) {
    val strings = LocalTryOnStrings.current
    val context = LocalContext.current

    var selectedPlan by remember {
        mutableStateOf(if (currentPlan == SubscriptionPlanTier.FREE) SubscriptionPlanTier.MONTHLY else currentPlan)
    }
    var activePaymentSheetUrl by remember { mutableStateOf<String?>(null) }

    // Open Epoint.az Apple Pay / Google Pay Token Widget directly inside an in-app sheet
    LaunchedEffect(pendingRedirectUrl) {
        if (!pendingRedirectUrl.isNullOrBlank()) {
            activePaymentSheetUrl = pendingRedirectUrl
            onConsumeRedirectUrl()
        }
    }

    if (activePaymentSheetUrl != null) {
        InAppEpointPaymentDialog(
            url = activePaymentSheetUrl!!,
            onDismiss = {
                activePaymentSheetUrl = null
                onVerifyPayment()
            },
            onOpenExternal = { externalUrl ->
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl)))
                } catch (_: Exception) {}
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassAmbientBackdrop(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar (shadow-free refined Liquid Glass)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 0.dp,
                    darkTinted = true
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFFFFD5E2),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.plansBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = Color.White
                        )
                    }
                }

                LiquidGlassSurface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onClose() },
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 20.dp,
                    elevation = 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Editorial Headline
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (currentPlan == SubscriptionPlanTier.FREE && freeRemaining <= 0)
                        strings.plansOutOfCreditsTag
                    else
                        strings.plansUnlimitedTag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = Color(0xFFFFD5E2)
                )
                Text(
                    text = strings.plansHeadlineTop,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp,
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = strings.plansHeadlineItalic,
                    fontSize = 36.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    fontFamily = FontFamily.Serif
                )
            }

            // Current Status Pill (shadow-free)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                cornerRadiusForMeniscus = 18.dp,
                elevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${strings.plansCurrentPrefix} ${currentPlan.localizedTitle(strings)}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = if (currentPlan == SubscriptionPlanTier.FREE)
                            strings.freeCreditsRemainingFormat.format(freeRemaining, appConfig.freeCreditsDefault)
                        else
                            strings.plansUnlimitedShort,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD5E2)
                    )
                }
            }

            // 3 Paid Plans: Weekly, Monthly, Yearly (shadow-free crisp Liquid Glass cards)
            val paidPlans = listOf(
                SubscriptionPlanTier.WEEKLY,
                SubscriptionPlanTier.MONTHLY,
                SubscriptionPlanTier.YEARLY
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                paidPlans.forEach { plan ->
                    val isSelected = selectedPlan == plan
                    val badgeText = plan.localizedBadge(strings)
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isSelected) Modifier.border(
                                    width = 1.5.dp,
                                    color = Color(0xFFFFD5E2),
                                    shape = RoundedCornerShape(22.dp)
                                ) else Modifier
                            )
                            .clickable { selectedPlan = plan },
                        shape = RoundedCornerShape(22.dp),
                        cornerRadiusForMeniscus = 22.dp,
                        elevation = 0.dp,
                        darkTinted = isSelected
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = plan.localizedTitle(strings),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (badgeText != null) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFFD5E2).copy(alpha = 0.22f), CircleShape)
                                                .border(0.8.dp, Color(0xFFFFD5E2).copy(alpha = 0.75f), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = badgeText,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFD5E2)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = plan.localizedSubtitle(strings),
                                    fontSize = 12.sp,
                                    color = LiquidGlassPalette.RoseMutedText
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = plan.formattedPrice(appConfig),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = plan.localizedPeriod(strings),
                                    fontSize = 11.sp,
                                    color = LiquidGlassPalette.RoseMutedText
                                )
                            }
                        }
                    }
                }
            }

            // Clean Benefits List (zero technical terms)
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                cornerRadiusForMeniscus = 22.dp,
                elevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        strings.planBenefit1,
                        strings.planBenefit2,
                        strings.planBenefit3,
                        strings.planBenefit4
                    ).forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = Color(0xFFFFD5E2),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = feature,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            // Payment Status Message
            if (!paymentStatusMessage.isNullOrBlank()) {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 0.dp,
                    darkTinted = true
                ) {
                    Text(
                        text = paymentStatusMessage,
                        fontSize = 12.5.sp,
                        color = Color(0xFFFFD5E2),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            if (paymentLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFFFD5E2),
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else {
                // Primary Epoint.az Checkout CTA
                AtelierPrimaryButton(
                    text = strings.planSubscribeCtaFormat.format(
                        selectedPlan.localizedTitle(strings),
                        selectedPlan.formattedPrice(appConfig)
                    ),
                    leadingIcon = Icons.Outlined.AutoAwesome,
                    onClick = { onStartEpointPayment(selectedPlan) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Verify Payment Button when pending order exists
                if (!pendingPaymentOrderId.isNullOrBlank()) {
                    AtelierSecondaryButton(
                        text = strings.planVerifyPaymentCta,
                        leadingIcon = Icons.Outlined.Verified,
                        onClick = onVerifyPayment,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun InAppEpointPaymentDialog(
    url: String,
    onDismiss: () -> Unit,
    onOpenExternal: (String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB3000000))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 18.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1F060D))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(28.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Google Pay • Epoint",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    LiquidGlassSurface(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable { onDismiss() },
                        shape = CircleShape,
                        cornerRadiusForMeniscus = 17.dp,
                        elevation = 0.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.javaScriptCanOpenWindowsAutomatically = true
                            settings.setSupportMultipleWindows(false)
                            webChromeClient = WebChromeClient()
                            addJavascriptInterface(
                                object {
                                    @JavascriptInterface
                                    fun onPaymentResult(payload: String) {
                                        post { onDismiss() }
                                    }
                                },
                                "AlltryonBridge"
                            )
                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url?.toString() ?: return false
                                    if (target.startsWith("alltryon://")) {
                                        onDismiss()
                                        return true
                                    }
                                    if (!target.startsWith("http://") && !target.startsWith("https://")) {
                                        onOpenExternal(target)
                                        return true
                                    }
                                    return false
                                }

                                override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                                    super.onPageFinished(view, loadedUrl)
                                    view?.evaluateJavascript(
                                        """
                                        (function(){
                                          if (window.__alltryonHooked) return;
                                          window.__alltryonHooked = true;
                                          window.addEventListener('message', function(ev) {
                                            try {
                                              var d = typeof ev.data === 'string' ? ev.data : JSON.stringify(ev.data || {});
                                              if (d.indexOf('success') !== -1 || d.indexOf('error') !== -1) {
                                                if (window.AlltryonBridge) window.AlltryonBridge.onPaymentResult(d);
                                              }
                                            } catch(e) {}
                                          });
                                        })();
                                        """.trimIndent(),
                                        null
                                    )
                                }
                            }
                            loadUrl(url)
                        }
                    }
                )
            }
        }
    }
}
