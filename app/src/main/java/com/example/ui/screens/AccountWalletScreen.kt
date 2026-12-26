package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PricingEngine
import com.example.ui.components.AddPromoCodeDialog
import com.example.ui.components.PromoCodeRowCard
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.viewmodel.SikkaUiState

@Composable
fun AccountWalletScreen(
    state: SikkaUiState,
    onTopUpWallet: (Int) -> Unit,
    onApplyPromoCode: (String) -> Unit,
    onAddCustomPromo: (String, Boolean, Int, String, Boolean) -> String?,
    onDeleteCustomPromo: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSavings = state.customerOrders.sumOf { (it.marketPrice - it.finalPrice).coerceAtLeast(0) }
    var showAddPromoDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgLight)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, BorderSoft),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(AmberSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "حساب المستخدم",
                        tint = AmberDark,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.userName.ifBlank { "مستخدم سِكّة" },
                        style = MaterialTheme.typography.titleLarge,
                        color = SlateInk
                    )
                    Text(
                        text = "العراق • ${state.userPhone.ifBlank { "غير مسجل" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                }
                Surface(
                    color = SuccessGreenBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "عضو ذهبي",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = SuccessGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Sikka Wallet Card (Dark Slate + Golden Amber accents)
        Surface(
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SlateInk, Color(0xFF1E293B))
                        )
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "محفظة سِكّة",
                            tint = AmberBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "محفظة سِكّة",
                            style = MaterialTheme.typography.titleMedium,
                            color = CardWhite
                        )
                    }
                    Surface(
                        color = AmberBright.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "بدون كسور",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = "الرصيد المتاح",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFCBD5E1)
                    )
                    Text(
                        text = PricingEngine.formatIqd(state.walletBalance),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = AmberBright
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = AmberBright, modifier = Modifier.size(15.dp))
                                Text("الكاش باك", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                            }
                            Text(
                                text = PricingEngine.formatIqd(state.cashbackTotal),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CardWhite
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Savings, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                                Text("توفيرك بالسوق", style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1))
                            }
                            Text(
                                text = PricingEngine.formatIqd(totalSavings),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SuccessGreen
                            )
                        }
                    }
                }

                Button(
                    onClick = { onTopUpWallet(10000) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("wallet_topup_button")
                ) {
                    Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شحن تجريبي (+10,000 د.ع)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Available & Custom Promo Codes Hub
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "مكان البروموكودات (${state.allPromos.size})",
                style = MaterialTheme.typography.titleMedium,
                color = SlateInk
            )
            Button(
                onClick = { showAddPromoDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateInk,
                    contentColor = AmberBright
                ),
                modifier = Modifier.testTag("wallet_add_promo_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "إضافة بروموكود", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إضافة كود", style = MaterialTheme.typography.labelMedium)
            }
        }

        state.allPromos.forEach { promo ->
            PromoCodeRowCard(
                promo = promo,
                isActive = state.appliedPromo?.code == promo.code,
                onApply = { onApplyPromoCode(promo.code) },
                onDelete = if (promo.isCustom) {
                    { onDeleteCustomPromo(promo.code) }
                } else null
            )
        }

        // Safety & Trust note
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SuccessGreenBg.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(22.dp))
                Text(
                    text = "جميع رحلات سِكّة تدعم مشاركة الموقع المباشر عبر واتساب للأمان وتعرض السعر الصافي قبل الطلب.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateInk
                )
            }
        }

        OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, com.example.ui.theme.EmergencyRed.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("logout_button")
        ) {
            Text(
                text = "تسجيل الخروج / تغيير الحساب",
                style = MaterialTheme.typography.labelLarge,
                color = com.example.ui.theme.EmergencyRed
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showAddPromoDialog) {
        AddPromoCodeDialog(
            onDismiss = { showAddPromoDialog = false },
            onSave = { code, isPercent, value, desc, onlyCrane ->
                val error = onAddCustomPromo(code, isPercent, value, desc, onlyCrane)
                if (error == null) showAddPromoDialog = false
                error
            }
        )
    }
}
