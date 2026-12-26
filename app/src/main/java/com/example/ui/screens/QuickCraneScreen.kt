package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CarCrash
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TireRepair
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.IraqLocations
import com.example.data.CraneIssue
import com.example.data.MapPickTarget
import com.example.data.PricingEngine
import com.example.data.VehicleType
import com.example.ui.components.VehicleDrawableImage
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.viewmodel.SikkaUiState

@Composable
fun QuickCraneScreen(
    state: SikkaUiState,
    onSelectIssue: (CraneIssue) -> Unit,
    onGpsLocate: (MapPickTarget) -> Unit,
    onLandmarkChange: (String) -> Unit,
    onDispatchCrane: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onGpsLocate(MapPickTarget.PICKUP)
    }

    val pulseTransition = rememberInfiniteTransition(label = "crane_beacon")
    val beaconAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "beacon_alpha"
    )

    val dist = IraqLocations.totalRouteDistanceKm(state.pickup, null, state.dropoff)
    val craneFare = PricingEngine.calculateFare(
        vehicle = VehicleType.CRANE,
        distanceKm = dist,
        needsHelper = false,
        appliedPromo = state.appliedPromo?.takeIf { it.onlyCrane || it.percentDiscount > 0 }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgLight)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Emergency 24/7 Banner
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SlateInk,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF7F1D1D), SlateInk)
                        )
                    )
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmergencyRed.copy(alpha = beaconAlpha)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = CardWhite, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "خدمة طوارئ 24 ساعة",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CardWhite
                                )
                            }
                        }
                        Text(
                            text = "كرين سِكّة السريع",
                            style = MaterialTheme.typography.headlineMedium,
                            color = CardWhite
                        )
                        Text(
                            text = "وصول سريع خلال 12 دقيقة لأي منطقة في بغداد مع تسعيرة صافية وبدون كسور.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }

                    VehicleDrawableImage(
                        resId = VehicleType.CRANE.imageRes,
                        contentDescription = "كرين طوارئ",
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CardWhite)
                            .padding(4.dp)
                    )
                }
            }
        }

        // Issue Selector
        Text(
            text = "اختر حالة السيارة:",
            style = MaterialTheme.typography.titleMedium,
            color = SlateInk
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CraneIssue.entries.forEach { issue ->
                val selected = state.craneIssue == issue
                val icon = when (issue) {
                    CraneIssue.MECHANICAL -> Icons.Default.Build
                    CraneIssue.LOCKED_TIRES -> Icons.Default.TireRepair
                    CraneIssue.ACCIDENT -> Icons.Default.CarCrash
                }
                Surface(
                    onClick = { onSelectIssue(issue) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) EmergencyRedBg else CardWhite,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) EmergencyRed else BorderSoft
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_crane_issue_${issue.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (selected) EmergencyRed else EmergencyRedBg,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = issue.arabicName,
                                    tint = if (selected) CardWhite else EmergencyRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = issue.arabicName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateInk
                            )
                            Text(
                                text = issue.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }
        }

        // Current Location GPS Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("موقع السيارة العاطلة", style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Text(state.pickup.name, style = MaterialTheme.typography.titleSmall, color = SlateInk)
                    }
                    OutlinedButton(
                        onClick = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberBright)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = "GPS", tint = AmberBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تحديث GPS", style = MaterialTheme.typography.labelSmall, color = SlateInk)
                    }
                }

                OutlinedTextField(
                    value = state.landmark,
                    onValueChange = onLandmarkChange,
                    label = { Text("نقطة دالة قريبة") },
                    placeholder = { Text("مثال: قرب الجسر أو محطة وقود") },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = EmergencyRed) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmergencyRed),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Price Summary
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AmberSoft,
            border = BorderStroke(1.dp, AmberBright.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = SlateInk, modifier = Modifier.size(16.dp))
                        Text("التكلفة التقديرية (نقدي)", style = MaterialTheme.typography.labelMedium, color = SlateInk)
                    }
                    Text(
                        text = "22,000 د.ع أساسي + 2,000 د.ع/كم",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = PricingEngine.formatIqd(craneFare.marketPrice),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = SlateMuted
                    )
                    Text(
                        text = PricingEngine.formatIqd(craneFare.finalPrice),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = SlateInk
                    )
                    Text(
                        text = "توفير ${PricingEngine.formatIqd(craneFare.savingsVsMarket)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SuccessGreen
                    )
                }
            }
        }

        // Giant Emergency Dispatch CTA
        Button(
            onClick = onDispatchCrane,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed, contentColor = CardWhite),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("dispatch_crane_now_button")
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "إرسال كرين فوري (${PricingEngine.formatIqd(craneFare.finalPrice)})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
