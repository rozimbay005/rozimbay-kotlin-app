package com.rozimbay.uiapp.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozimbay.uiapp.ui.theme.BorderLight
import com.rozimbay.uiapp.ui.theme.DangerRed
import com.rozimbay.uiapp.ui.theme.MintTint
import com.rozimbay.uiapp.ui.theme.PeachTint
import com.rozimbay.uiapp.ui.theme.SurfaceCard
import com.rozimbay.uiapp.ui.theme.TextPrimary
import com.rozimbay.uiapp.ui.theme.TextSecondary
import com.rozimbay.uiapp.ui.theme.VioletPrimary
import com.rozimbay.uiapp.ui.theme.VioletSoft

fun languageLabel(code: String): String = when (code) {
    "kaa" -> "Qoraqalpoqcha"
    "ru" -> "Ruscha"
    else -> "O'zbekcha"
}

@Composable
fun SettingsSection(
    notificationsEnabled: Boolean,
    languageCode: String,
    onEditNameClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onLanguageClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SettingRowItem(
                icon = Icons.Rounded.Edit,
                iconTint = VioletPrimary,
                iconBg = VioletSoft,
                title = "Profil ma'lumotlarini tahrirlash",
                subtitle = "Ism va familiyani yangilash",
                onClick = onEditNameClick
            )

            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

            SettingRowItem(
                icon = Icons.Rounded.LockReset,
                iconTint = VioletPrimary,
                iconBg = PeachTint,
                title = "Parolni o'zgartirish",
                subtitle = "Joriy parol va yangi parolni kiritish",
                onClick = onChangePasswordClick
            )

            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MintTint, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = VioletPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bildirishnomalar",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = if (notificationsEnabled) "Yoqilgan" else "O'chirilgan",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SurfaceCard,
                        checkedTrackColor = VioletPrimary
                    )
                )
            }

            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

            SettingRowItem(
                icon = Icons.Rounded.Language,
                iconTint = VioletPrimary,
                iconBg = VioletSoft,
                title = "Ilova tili",
                subtitle = languageLabel(languageCode),
                onClick = onLanguageClick
            )

            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(horizontal = 16.dp))

            SettingRowItem(
                icon = Icons.Rounded.Logout,
                iconTint = DangerRed,
                iconBg = PeachTint,
                title = "Hisobdan chiqish",
                subtitle = "Joriy sessiyani yakunlash",
                titleColor = DangerRed,
                showChevron = false,
                onClick = onLogoutClick
            )
        }
    }
}

@Composable
private fun SettingRowItem(
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    iconBg: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    titleColor: androidx.compose.ui.graphics.Color = TextPrimary,
    showChevron: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        if (showChevron) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}