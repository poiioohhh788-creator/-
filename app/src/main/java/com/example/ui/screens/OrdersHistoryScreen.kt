package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OrderStatus
import com.example.data.PricingEngine
import com.example.data.SikkaOrderEntity
import com.example.ui.components.VehicleDrawableImage
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BgSubtle
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@Composable
fun OrdersHistoryScreen(
    orders: List<SikkaOrderEntity>,
    onTrackOrder: (String) -> Unit,
    onRateOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgLight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "طلباتي وسجل الرحلات",
                    style = MaterialTheme.typography.headlineSmall,
                    color = SlateInk
                )
                Text(
                    text = "محفوظة تلقائياً على جهازك مع التقييمات وتفاصيل السعر الصافي",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }
        }

        if (orders.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = SlateMuted, modifier = Modifier.size(40.dp))
                        Text("لا توجد طلبات بعد", style = MaterialTheme.typography.titleMedium, color = SlateInk)
                        Text("ابدأ بحجز تكتك أو ستوتة أو كيا من الرئيسية", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                    }
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                OrderHistoryCard(
                    order = order,
                    onTrack = { onTrackOrder(order.id) },
                    onRate = { onRateOrder(order.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun OrderHistoryCard(
    order: SikkaOrderEntity,
    onTrack: () -> Unit,
    onRate: () -> Unit
) {
    val vehicle = order.vehicle()
    val status = order.orderStatus()
    val isActive = status != OrderStatus.COMPLETED

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, if (isActive) AmberBright else BorderSoft),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_history_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VehicleDrawableImage(
                    resId = vehicle.imageRes,
                    contentDescription = vehicle.arabicName,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgSubtle)
                        .padding(3.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = vehicle.arabicName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SlateInk
                        )
                        Surface(
                            color = if (isActive) AmberSoft else SuccessGreenBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = status.arabicName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isActive) AmberDark else SuccessGreen,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "الكابتن: ${order.captainName} • #${order.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
                Text(
                    text = PricingEngine.formatIqd(order.finalPrice),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = SlateInk
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.TripOrigin, contentDescription = null, tint = AmberBright, modifier = Modifier.size(14.dp))
                    Text(order.pickupName, style = MaterialTheme.typography.bodySmall, color = SlateInk)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = SlateInk, modifier = Modifier.size(14.dp))
                    Text(order.dropoffName, style = MaterialTheme.typography.bodySmall, color = SlateInk)
                }
            }

            if (order.userRating > 0) {
                Surface(color = AmberSoft.copy(alpha = 0.6f), shape = RoundedCornerShape(10.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(order.userRating) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = AmberBright, modifier = Modifier.size(14.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${order.userRating}/5", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AmberDark)
                        }
                        if (order.userRatingNote.isNotBlank()) {
                            Text(order.userRatingNote, style = MaterialTheme.typography.bodySmall, color = SlateInk)
                        }
                    }
                }
            }

            HorizontalDivider(color = BorderSoft)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isActive) {
                    Button(
                        onClick = onTrack,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("تتبع الطلب الآن", style = MaterialTheme.typography.labelLarge)
                    }
                } else if (order.userRating == 0) {
                    OutlinedButton(
                        onClick = onRate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberBright),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AmberBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("قيّم الكابتن (+500 د.ع كاش باك)", style = MaterialTheme.typography.labelLarge, color = SlateInk)
                    }
                } else {
                    Text(
                        text = "مدفوع نقداً • ${order.paymentMethod}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}
