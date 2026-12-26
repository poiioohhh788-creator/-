package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MapPickTarget
import com.example.data.MapPoint
import com.example.data.OrderStatus
import com.example.data.PricingEngine
import com.example.data.SikkaOrderEntity
import com.example.ui.components.IraqInteractiveMap
import com.example.ui.components.VehicleDrawableImage
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.WazeBlue
import com.example.ui.theme.WazeBlueBg
import com.example.ui.theme.WhatsAppGreen
import com.example.util.PlatformIntents

@Composable
fun OrderTrackingScreen(
    order: SikkaOrderEntity,
    onBack: () -> Unit,
    onAdvanceStage: () -> Unit,
    onCancelOrder: () -> Unit,
    onOpenRating: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val status = order.orderStatus()
    val vehicle = order.vehicle()

    val targetProgress = when (status) {
        OrderStatus.SEARCHING -> 0.15f
        OrderStatus.ON_THE_WAY -> 0.62f
        OrderStatus.ARRIVED, OrderStatus.COMPLETED -> 1.0f
    }
    val animProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1200),
        label = "captain_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgLight)
            .verticalScroll(rememberScrollState())
    ) {
        // Top live map header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
        ) {
            IraqInteractiveMap(
                pickup = MapPoint(order.pickupName, "", order.pickupLat, order.pickupLng),
                dropoff = MapPoint(order.dropoffName, "", order.dropoffLat, order.dropoffLng),
                extraStop = null,
                pickTarget = MapPickTarget.NONE,
                onMapTap = { _, _ -> },
                onCancelPick = {},
                onGpsClick = {},
                showCaptainMarkerProgress = animProgress,
                interactive = false,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = CircleShape,
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tracking_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = SlateInk
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3-Stage Status Tracker Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderSoft),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "طلب #${order.id}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                            Text(
                                text = status.arabicName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = SlateInk
                            )
                        }
                        Surface(
                            color = if (status == OrderStatus.ARRIVED || status == OrderStatus.COMPLETED) SuccessGreenBg else AmberSoft,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (status == OrderStatus.SEARCHING) "دقائق..." else "${vehicle.etaMinutes} د",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (status == OrderStatus.ARRIVED || status == OrderStatus.COMPLETED) SuccessGreen else AmberDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // 3 Step progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepIndicator(
                            label = "البحث عن كابتن",
                            active = status.stepIndex >= 0,
                            done = status.stepIndex > 0,
                            modifier = Modifier.weight(1f)
                        )
                        StepConnector(active = status.stepIndex >= 1)
                        StepIndicator(
                            label = "في الطريق",
                            active = status.stepIndex >= 1,
                            done = status.stepIndex > 1,
                            modifier = Modifier.weight(1f)
                        )
                        StepConnector(active = status.stepIndex >= 2)
                        StepIndicator(
                            label = "تم الوصول",
                            active = status.stepIndex >= 2,
                            done = status.stepIndex >= 2,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Captain Info Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VehicleDrawableImage(
                            resId = vehicle.imageRes,
                            contentDescription = vehicle.arabicName,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AmberContainer)
                                .padding(4.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.captainName,
                                style = MaterialTheme.typography.titleLarge,
                                color = SlateInk
                            )
                            Text(
                                text = "${vehicle.arabicName} • ${order.captainPlate}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "تقييم",
                                    tint = AmberBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${order.captainRating}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateInk
                                )
                            }
                        }
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "نقدي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberDark
                                )
                                Text(
                                    text = PricingEngine.formatIqd(order.finalPrice),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = SlateInk
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = BorderSoft)

                    // Action Buttons Row 1: Direct Call & WhatsApp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { PlatformIntents.openDialer(context, order.captainPhone) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SlateInk, contentColor = CardWhite),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tracking_call_button")
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "اتصال مباشر", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اتصال مباشر", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                PlatformIntents.openWhatsApp(
                                    context,
                                    order.captainPhone,
                                    "مرحباً كابتن ${order.captainName}، أنا الزبون للطلب #${order.id} من ${order.pickupName}."
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = CardWhite),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tracking_whatsapp_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "واتساب", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("واتساب", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Action Buttons Row 2: Open in Waze & Safety Share on WhatsApp
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { PlatformIntents.openWaze(context, order.pickupLat, order.pickupLng) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WazeBlue),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = WazeBlueBg,
                                contentColor = WazeBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tracking_waze_button")
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = "فتح في Waze", modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("فتح في Waze", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedButton(
                            onClick = { PlatformIntents.shareTripSafety(context, order) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, SuccessGreen),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SuccessGreenBg,
                                contentColor = SuccessGreen
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tracking_safety_share_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "مشاركة الأمان", modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("مشاركة الأمان", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            // Route Details Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, BorderSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.TripOrigin, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                        Text("من: ${order.pickupName}", style = MaterialTheme.typography.bodyMedium, color = SlateInk)
                    }
                    order.stopName?.let { stop ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            Text("توقف: $stop", style = MaterialTheme.typography.bodyMedium, color = SlateInk)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = SlateInk, modifier = Modifier.size(18.dp))
                        Text("إلى: ${order.dropoffName}", style = MaterialTheme.typography.bodyMedium, color = SlateInk)
                    }
                    if (order.landmark.isNotBlank()) {
                        Text(
                            text = "نقطة دالة: ${order.landmark}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberDark
                        )
                    }
                }
            }

            // Interactive Demo Stage Advance Button
            if (status != OrderStatus.COMPLETED) {
                Button(
                    onClick = onAdvanceStage,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("tracking_advance_stage_button")
                ) {
                    Text(
                        text = when (status) {
                            OrderStatus.SEARCHING -> "تحديث تجريبي: الكابتن في الطريق"
                            OrderStatus.ON_THE_WAY -> "تحديث تجريبي: تم الوصول والتقييم"
                            OrderStatus.ARRIVED -> "قيّم الكابتن الآن"
                            OrderStatus.COMPLETED -> "مكتمل"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }

                if (status == OrderStatus.SEARCHING) {
                    OutlinedButton(
                        onClick = onCancelOrder,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tracking_cancel_button")
                    ) {
                        Text("إلغاء الطلب", style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Button(
                    onClick = onOpenRating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberSoft, contentColor = AmberDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (order.userRating > 0) "تقييمك: ${order.userRating} نجوم" else "قيّم الكابتن",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StepIndicator(
    label: String,
    active: Boolean,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (done) SuccessGreen else if (active) AmberBright else BorderSoft),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = CardWhite,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (active) SlateInk else Color.White)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (active) SlateInk else SlateMuted,
            maxLines = 1
        )
    }
}

@Composable
private fun StepConnector(active: Boolean) {
    Box(
        modifier = Modifier
            .width(24.dp)
            .height(3.dp)
            .clip(RoundedCornerShape(50))
            .background(if (active) SuccessGreen else BorderSoft)
    )
}

@Composable
fun RatingCaptainDialog(
    captainName: String,
    onDismiss: () -> Unit,
    onSubmit: (stars: Int, note: String) -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "تم الوصول بسلامة!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SuccessGreen
                )
                Text(
                    text = "قيّم تجربتك مع الكابتن $captainName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(horizontalArrangement = Arrangement.Center) {
                    for (star in 1..5) {
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.testTag("rating_star_$star")
                        ) {
                            Icon(
                                imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star نجوم",
                                tint = if (star <= selectedStars) AmberBright else BorderSoft,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة اختيارية") },
                    placeholder = { Text("مثال: كابتن سريع ومحترم") },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rating_note_input")
                )
                Surface(
                    color = AmberSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "احصل على +500 د.ع كاش باك في محفظتك بعد التقييم!",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AmberDark,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedStars, note) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk),
                modifier = Modifier.testTag("submit_rating_button")
            ) {
                Text("إرسال التقييم")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("لاحقاً")
            }
        }
    )
}
