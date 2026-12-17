package com.tryon.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tryon.app.ui.components.AtelierPrimaryButton
import com.tryon.app.ui.components.LiquidGlassAmbientBackdrop
import com.tryon.app.ui.components.LiquidGlassPalette
import com.tryon.app.ui.components.LiquidGlassSurface

enum class SubscriptionPlanTier(
    val dbKey: String,
    val title: String,
    val price: String,
    val period: String,
    val badge: String?,
    val subtitle: String
) {
    FREE(
        dbKey = "free",
        title = "Pulsuz Plan",
        price = "\$0",
        period = "5 Try-On",
        badge = null,
        subtitle = "İlk qeydiyyatda 5 pulsuz AI Virtual Sınaq"
    ),
    WEEKLY(
        dbKey = "weekly",
        title = "Həftəlik Pro",
        price = "\$4.99",
        period = "/ həftə",
        badge = null,
        subtitle = "Limitsiz AI Try-On • Ultra-HD Render"
    ),
    MONTHLY(
        dbKey = "monthly",
        title = "Aylıq Pro",
        price = "\$12.99",
        period = "/ ay",
        badge = "ƏN POPULYAR",
        subtitle = "Limitsiz AI Try-On • Prioritet Sürət • 3 Geyim"
    ),
    YEARLY(
        dbKey = "yearly",
        title = "İllik Atelier",
        price = "\$79.99",
        period = "/ il",
        badge = "48% QƏNAƏT",
        subtitle = "Bütün Premium Özəlliklər • VIP AI Stilist"
    );

    companion object {
        fun fromDbKey(key: String?): SubscriptionPlanTier =
            entries.firstOrNull { it.dbKey.equals(key, ignoreCase = true) } ?: FREE
    }
}

@Composable
fun SubscriptionPlansScreen(
    currentPlan: SubscriptionPlanTier,
    freeRemaining: Int,
    onSelectPlan: (SubscriptionPlanTier) -> Unit,
    onClose: () -> Unit
) {
    var selectedPlan by remember {
        mutableStateOf(if (currentPlan == SubscriptionPlanTier.FREE) SubscriptionPlanTier.MONTHLY else currentPlan)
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
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusForMeniscus = 16.dp,
                    elevation = 4.dp,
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
                            text = "ALLTRYON PRO",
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
                    elevation = 6.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Bağla",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Editorial Headline (Home typography)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (currentPlan == SubscriptionPlanTier.FREE && freeRemaining <= 0)
                        "5 PULSUZ SINAQ HAQQINIZ BİTDİ"
                    else
                        "LİMİTSİZ VİRTUAL ATELYE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = Color(0xFFFFD5E2)
                )
                Text(
                    text = "Unlock unlimited",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.8).sp,
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "atelier style.",
                    fontSize = 36.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    fontFamily = FontFamily.Serif
                )
            }

            // Free Credits Status Pill
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                cornerRadiusForMeniscus = 18.dp,
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (currentPlan == SubscriptionPlanTier.FREE)
                            "Cari: Pulsuz Plan"
                        else
                            "Cari: ${currentPlan.title}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = if (currentPlan == SubscriptionPlanTier.FREE)
                            "$freeRemaining / 5 Try-On qalıb"
                        else
                            "Limitsiz ✦",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD5E2)
                    )
                }
            }

            // 3 Paid Plans: Weekly, Monthly, Yearly
            val paidPlans = listOf(
                SubscriptionPlanTier.WEEKLY,
                SubscriptionPlanTier.MONTHLY,
                SubscriptionPlanTier.YEARLY
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                paidPlans.forEach { plan ->
                    val isSelected = selectedPlan == plan
                    LiquidGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isSelected) Modifier.border(
                                    width = 1.8.dp,
                                    color = Color(0xFFFFD5E2),
                                    shape = RoundedCornerShape(22.dp)
                                ) else Modifier
                            )
                            .clickable { selectedPlan = plan },
                        shape = RoundedCornerShape(22.dp),
                        cornerRadiusForMeniscus = 22.dp,
                        elevation = if (isSelected) 10.dp else 6.dp,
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
                                        text = plan.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    if (plan.badge != null) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFFD5E2).copy(alpha = 0.22f), CircleShape)
                                                .border(0.8.dp, Color(0xFFFFD5E2).copy(alpha = 0.75f), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = plan.badge,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFD5E2)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = plan.subtitle,
                                    fontSize = 12.sp,
                                    color = LiquidGlassPalette.RoseMutedText
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = plan.price,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = plan.period,
                                    fontSize = 11.sp,
                                    color = LiquidGlassPalette.RoseMutedText
                                )
                            }
                        }
                    }
                }
            }

            // Benefits List
            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                cornerRadiusForMeniscus = 22.dp,
                elevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Limitsiz AI Virtual Try-On (GPT-image-2.5)",
                        "Eyni anda 3 geyim kombinasiyası",
                        "Ultra-HD keyfiyyət & bulud qarderob (R2)",
                        "İstənilən vaxt ləğv etmə imkanı"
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

            Spacer(modifier = Modifier.height(4.dp))

            AtelierPrimaryButton(
                text = "${selectedPlan.title} Aktivləşdir (${selectedPlan.price}) ✦",
                leadingIcon = Icons.Outlined.AutoAwesome,
                onClick = {
                    onSelectPlan(selectedPlan)
                    onClose()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
