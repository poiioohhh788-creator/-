package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MainTab
import com.example.data.PricingEngine
import com.example.data.VehicleType
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgSubtle
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted

@Composable
fun VehicleDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun SikkaTopHeader(
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardWhite,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand logo on Start (Right in RTL)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SlateInk, Color(0xFF1E293B))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = "شعار سِكّة",
                            tint = AmberBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "سِكّة",
                                style = MaterialTheme.typography.headlineSmall,
                                color = SlateInk
                            )
                            Surface(
                                color = AmberSoft,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "العراق",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "نقل ذكي بأسعار صافية",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                }

                // Account avatar on End (Left in RTL)
                IconButton(
                    onClick = onAccountClick,
                    modifier = Modifier.testTag("header_account_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AmberContainer,
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.5f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "حسابي",
                                tint = SlateInk,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VehicleSelectorCard(
    vehicle: VehicleType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) AmberContainer else CardWhite,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) AmberBright else BorderSoft
        ),
        shadowElevation = if (selected) 3.dp else 0.dp,
        modifier = modifier.testTag("vehicle_card_${vehicle.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                VehicleDrawableImage(
                    resId = vehicle.imageRes,
                    contentDescription = vehicle.arabicName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardWhite)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = vehicle.arabicName,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = SlateInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = PricingEngine.formatIqd(vehicle.baseSikkaPrice),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) AmberDark else SlateMuted,
                    maxLines = 1
                )
                Text(
                    text = PricingEngine.formatIqd(vehicle.baseMarketPrice),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        textDecoration = TextDecoration.LineThrough
                    ),
                    color = SlateMuted.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }

            // Badge (سريع / 24 ساعة)
            vehicle.badgeText?.let { badge ->
                Surface(
                    shape = RoundedCornerShape(bottomStart = 8.dp, topEnd = 14.dp),
                    color = if (vehicle.isEmergencyBadge) EmergencyRed else AmberBright,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (vehicle.isEmergencyBadge) CardWhite else SlateInk,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SikkaBottomNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardWhite,
        shadowElevation = 10.dp,
        border = BorderStroke(0.8.dp, BorderSoft),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "الرئيسية",
                selected = activeTab == MainTab.HOME,
                icon = if (activeTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                onClick = { onSelectTab(MainTab.HOME) },
                tag = "nav_home"
            )
            BottomNavItem(
                label = "كرين سريع",
                selected = activeTab == MainTab.CRANE,
                icon = if (activeTab == MainTab.CRANE) Icons.Filled.Warning else Icons.Outlined.WarningAmber,
                isEmergency = true,
                onClick = { onSelectTab(MainTab.CRANE) },
                tag = "nav_crane"
            )
            BottomNavItem(
                label = "طلباتي",
                selected = activeTab == MainTab.ORDERS,
                icon = if (activeTab == MainTab.ORDERS) Icons.Filled.ReceiptLong else Icons.Outlined.ReceiptLong,
                onClick = { onSelectTab(MainTab.ORDERS) },
                tag = "nav_orders"
            )
            BottomNavItem(
                label = "حسابي",
                selected = activeTab == MainTab.ACCOUNT,
                icon = if (activeTab == MainTab.ACCOUNT) Icons.Filled.Person else Icons.Outlined.Person,
                onClick = { onSelectTab(MainTab.ACCOUNT) },
                tag = "nav_account"
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tag: String,
    isEmergency: Boolean = false
) {
    val activeBg = if (isEmergency) EmergencyRedBg else AmberSoft
    val activeColor = if (isEmergency) EmergencyRed else AmberDark

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) activeBg else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeColor else if (isEmergency) EmergencyRed.copy(alpha = 0.7f) else SlateMuted,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) activeColor else SlateMuted,
            maxLines = 1
        )
    }
}

@Composable
fun PromoSavingsBanner(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = AmberSoft,
        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "أسعارنا الرمزية — أقل من السوق 10% وبدون كسور",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = AmberDark
            )
        }
    }
}
