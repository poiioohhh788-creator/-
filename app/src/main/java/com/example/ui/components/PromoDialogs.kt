package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PromoCode
import com.example.ui.theme.AmberBright
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.BgLight
import com.example.ui.theme.BorderSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedBg
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg

@Composable
fun PromoCodesHubDialog(
    promos: List<PromoCode>,
    activePromoCode: String?,
    onDismiss: () -> Unit,
    onApplyPromo: (String) -> Unit,
    onDeleteCustomPromo: (String) -> Unit,
    onCreateCustomPromo: (
        code: String,
        isPercent: Boolean,
        value: Int,
        description: String,
        onlyCrane: Boolean
    ) -> String?
) {
    var showCreateForm by remember { mutableStateOf(false) }

    if (showCreateForm) {
        AddPromoCodeDialog(
            onDismiss = { showCreateForm = false },
            onSave = { code, isPercent, value, desc, onlyCrane ->
                val error = onCreateCustomPromo(code, isPercent, value, desc, onlyCrane)
                if (error == null) {
                    showCreateForm = false
                }
                error
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = CardWhite,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = "البروموكودات",
                            tint = AmberDark
                        )
                        Text(
                            text = "البروموكودات والعروض",
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateInk
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showCreateForm = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SlateInk,
                            contentColor = AmberBright
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_add_promo_form_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إضافة بروموكود جديد", style = MaterialTheme.typography.labelLarge)
                    }

                    Column(
                        modifier = Modifier
                            .height(310.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        promos.forEach { promo ->
                            val isActive = activePromoCode == promo.code
                            PromoCodeRowCard(
                                promo = promo,
                                isActive = isActive,
                                onApply = {
                                    onApplyPromo(promo.code)
                                    onDismiss()
                                },
                                onDelete = if (promo.isCustom) {
                                    { onDeleteCustomPromo(promo.code) }
                                } else null
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("إغلاق", color = SlateInk)
                }
            }
        )
    }
}

@Composable
fun AddPromoCodeDialog(
    onDismiss: () -> Unit,
    onSave: (
        code: String,
        isPercent: Boolean,
        value: Int,
        description: String,
        onlyCrane: Boolean
    ) -> String?
) {
    var code by remember { mutableStateOf("") }
    var isPercent by remember { mutableStateOf(true) }
    var valueText by remember { mutableStateOf("15") }
    var description by remember { mutableStateOf("") }
    var onlyCrane by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = "إضافة بروموكود جديد",
                style = MaterialTheme.typography.titleLarge,
                color = SlateInk
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = code,
                    onValueChange = {
                        code = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' }.take(16)
                        errorMsg = null
                    },
                    label = { Text("كود الخصم") },
                    placeholder = { Text("مثال: EID25 أو BASRA10") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AmberBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_promo_code_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = isPercent,
                        onClick = {
                            isPercent = true
                            valueText = "15"
                        },
                        label = { Text("نسبة %") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberBright,
                            selectedLabelColor = SlateInk
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isPercent,
                        onClick = {
                            isPercent = false
                            valueText = "2000"
                        },
                        label = { Text("مبلغ د.ع") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberBright,
                            selectedLabelColor = SlateInk
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        valueText = it.filter { ch -> ch.isDigit() }.take(6)
                        errorMsg = null
                    },
                    label = { Text(if (isPercent) "نسبة الخصم (%)" else "مبلغ الخصم (د.ع)") },
                    placeholder = { Text(if (isPercent) "10 إلى 50" else "مثال: 2500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AmberBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_promo_value_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف العرض (اختياري)") },
                    placeholder = { Text("مثال: عرض خاص لنهاية الأسبوع") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AmberBright),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BgLight,
                    border = BorderStroke(1.dp, BorderSoft),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مخصص لكرين الطوارئ فقط",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateInk
                        )
                        Switch(
                            checked = onlyCrane,
                            onCheckedChange = { onlyCrane = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = EmergencyRed)
                        )
                    }
                }

                errorMsg?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.labelSmall,
                        color = EmergencyRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = valueText.toIntOrNull() ?: 0
                    val err = onSave(code, isPercent, value, description, onlyCrane)
                    errorMsg = err
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = SlateInk),
                modifier = Modifier.testTag("save_custom_promo_button")
            ) {
                Text("حفظ الكود")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = SlateMuted)
            }
        }
    )
}

@Composable
fun PromoCodeRowCard(
    promo: PromoCode,
    isActive: Boolean = false,
    onApply: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) SuccessGreenBg.copy(alpha = 0.55f) else CardWhite,
        border = BorderStroke(1.dp, if (isActive) SuccessGreen else BorderSoft),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (promo.onlyCrane) EmergencyRedBg else AmberContainer,
                border = BorderStroke(1.dp, if (promo.onlyCrane) EmergencyRed.copy(alpha = 0.35f) else AmberGold.copy(alpha = 0.4f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = promo.code,
                        tint = if (promo.onlyCrane) EmergencyRed else AmberDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = promo.code,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SlateInk
                    )
                    Surface(
                        color = if (promo.onlyCrane) EmergencyRedBg else AmberSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = promo.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (promo.onlyCrane) EmergencyRed else AmberDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (promo.isCustom) {
                        Surface(
                            color = SuccessGreenBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "مخصص",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = promo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_promo_${promo.code.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "حذف الكود",
                        tint = EmergencyRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = onApply,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isActive) SuccessGreen else AmberBright),
                modifier = Modifier.testTag("use_promo_${promo.code.lowercase()}")
            ) {
                Text(
                    text = if (isActive) "مُطبّق" else "استخدم",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isActive) SuccessGreen else AmberDark
                )
            }
        }
    }
}
