package com.rozimbay.uiapp.ui.admin

import android.graphics.Color as AndroidColor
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozimbay.uiapp.network.AdminDashboardData
import com.rozimbay.uiapp.network.AdminUserManageRequest
import com.rozimbay.uiapp.network.ApiClient
import com.rozimbay.uiapp.network.CreateStoryRequest
import com.rozimbay.uiapp.network.DeleteStoryRequest
import com.rozimbay.uiapp.network.UserProfileDto
import com.rozimbay.uiapp.ui.theme.DangerRed
import com.rozimbay.uiapp.ui.theme.MintTint
import com.rozimbay.uiapp.ui.theme.PeachTint
import com.rozimbay.uiapp.ui.theme.SuccessGreen
import com.rozimbay.uiapp.ui.theme.SurfaceCard
import com.rozimbay.uiapp.ui.theme.TextPrimary
import com.rozimbay.uiapp.ui.theme.TextSecondary
import com.rozimbay.uiapp.ui.theme.VioletPrimary
import com.rozimbay.uiapp.ui.theme.VioletSoft
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

private fun formatAdminSom(amount: Double): String {
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ' '
    }
    val formatter = DecimalFormat("#,##0", symbols)
    return "${formatter.format(amount)} so'm"
}

@Composable
fun AdminScreen(token: String) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var dashboard by remember { mutableStateOf(AdminDashboardData()) }
    var searchQuery by remember { mutableStateOf("") }
    var banner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var showCreateStoryDialog by remember { mutableStateOf(false) }
    var selectedUserForBalance by remember { mutableStateOf<UserProfileDto?>(null) }
    var selectedUserForName by remember { mutableStateOf<UserProfileDto?>(null) }

    fun loadDashboard(q: String = searchQuery) {
        scope.launch {
            try {
                val res = ApiClient.service.getAdminDashboard("Bearer $token", q.trim())
                if (res.success && res.data != null) {
                    dashboard = res.data
                } else if (res.message != null) {
                    banner = false to res.message
                }
            } catch (e: Exception) {
                banner = false to "Yuklash xatosi: ${e.localizedMessage ?: "Xatolik"}"
            }
        }
    }

    LaunchedEffect(token) {
        loadDashboard("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Admin Panel",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Statistika, foydalanuvchilar va soatli storilar",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            IconButton(onClick = { loadDashboard(searchQuery) }) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = VioletPrimary)
            }
        }

        if (banner != null) {
            val (ok, msg) = banner!!
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (ok) SuccessGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)
                )
            ) {
                Text(
                    text = msg,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (ok) SuccessGreen else DangerRed
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Group,
                iconBg = VioletSoft,
                label = "Foydalanuvchi",
                value = dashboard.stats.totalUsers.toString()
            )
            StatMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PersonAddAlt1,
                iconBg = MintTint,
                label = "Bugun yangi",
                value = dashboard.stats.todayUsers.toString()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.AccountBalanceWallet,
                iconBg = PeachTint,
                label = "Jami balans",
                value = formatAdminSom(dashboard.stats.totalBalance)
            )
            StatMiniCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.AutoAwesome,
                iconBg = VioletSoft,
                label = "Faol stori",
                value = dashboard.stats.activeStories.toString()
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Storilar (Soat bilan)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Button(
                        onClick = { showCreateStoryDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                    ) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Stori qo'shish", fontSize = 13.sp, color = SurfaceCard)
                    }
                }

                if (dashboard.stories.isEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Hozircha faol stori yo'q.", fontSize = 13.sp, color = TextSecondary)
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    dashboard.stories.forEach { st ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                                Text(
                                    text = "Muddati: ${st.durationHours} soat • Tugaydi: ${st.expiresAt}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        val res = ApiClient.service.deleteStory(
                                            "Bearer $token",
                                            DeleteStoryRequest(st.id)
                                        )
                                        banner = res.success to (res.message ?: "Yangilandi")
                                        loadDashboard(searchQuery)
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Foydalanuvchilar boshqaruvi",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                loadDashboard(it)
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Ism yoki telefon bo'yicha qidirish") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = VioletPrimary) },
            shape = RoundedCornerShape(16.dp)
        )

        if (dashboard.users.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard)
            ) {
                Text(
                    text = "Foydalanuvchilar topilmadi.",
                    modifier = Modifier.padding(18.dp),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        } else {
            dashboard.users.forEach { u ->
                val isBlocked = u.status.equals("blocked", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                                Text(u.phone, fontSize = 12.sp, color = TextSecondary)
                                Text(
                                    text = "Balans: ${formatAdminSom(u.balance)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VioletPrimary
                                )
                            }
                            Text(
                                text = if (isBlocked) "Bloklangan" else "Faol",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isBlocked) DangerRed else SuccessGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedUserForBalance = u },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Balans", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = { selectedUserForName = u },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ism", fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextStatus = if (isBlocked) "active" else "blocked"
                                    scope.launch {
                                        val res = ApiClient.service.manageAdminUser(
                                            "Bearer $token",
                                            AdminUserManageRequest(
                                                userId = u.id,
                                                action = "set_status",
                                                status = nextStatus
                                            )
                                        )
                                        banner = res.success to (res.message ?: "Yangilandi")
                                        loadDashboard(searchQuery)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isBlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = if (isBlocked) SuccessGreen else DangerRed,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBlocked) "Ochish" else "Blok",
                                    fontSize = 12.sp,
                                    color = if (isBlocked) SuccessGreen else DangerRed
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
    }

    if (showCreateStoryDialog) {
        val hourPresets = listOf(1, 6, 12, 24, 48)
        var title by remember { mutableStateOf("") }
        var caption by remember { mutableStateOf("") }
        var hoursText by remember { mutableStateOf("24") }
        var selectedHours by remember { mutableStateOf(24) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateStoryDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Yangi stori qo'shish", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            error = null
                        },
                        singleLine = true,
                        label = { Text("Stori sarlavhasi") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Stori matni") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Muddatni soatlarda tanlang:", fontSize = 12.sp, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        hourPresets.forEach { h ->
                            FilterChip(
                                selected = selectedHours == h,
                                onClick = {
                                    selectedHours = h
                                    hoursText = h.toString()
                                    error = null
                                },
                                label = { Text("${h}s", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletSoft,
                                    selectedLabelColor = VioletPrimary
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = {
                            hoursText = it.filter { ch -> ch.isDigit() }
                            selectedHours = hoursText.toIntOrNull() ?: 24
                            error = null
                        },
                        singleLine = true,
                        label = { Text("Muddat (soatlarda, 1..168)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (error != null) {
                        Text(error!!, color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val h = hoursText.toIntOrNull() ?: 0
                        if (title.trim().length < 2) {
                            error = "Sarlavha kamida 2 belgi bo'lsin."
                            return@Button
                        }
                        if (h < 1 || h > 168) {
                            error = "Soat 1 dan 168 gacha bo'lishi kerak."
                            return@Button
                        }
                        scope.launch {
                            val res = ApiClient.service.createStory(
                                "Bearer $token",
                                CreateStoryRequest(
                                    title = title.trim(),
                                    caption = caption.trim(),
                                    accentHex = "#5B3DF5",
                                    durationHours = h
                                )
                            )
                            if (res.success) {
                                banner = true to (res.message ?: "Stori qo'shildi.")
                                showCreateStoryDialog = false
                                loadDashboard(searchQuery)
                            } else {
                                error = res.message ?: "Xatolik."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Joylashtirish", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateStoryDialog = false }) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }

    val targetBalUser = selectedUserForBalance
    if (targetBalUser != null) {
        var balText by remember { mutableStateOf(targetBalUser.balance.toLong().toString()) }
        var err by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { selectedUserForBalance = null },
            containerColor = SurfaceCard,
            title = { Text("Balans: ${targetBalUser.fullName}", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = balText,
                        onValueChange = {
                            balText = it.filter { ch -> ch.isDigit() }
                            err = null
                        },
                        singleLine = true,
                        label = { Text("Yangi balans (so'm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (err != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(err!!, color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newBal = balText.toDoubleOrNull()
                        if (newBal == null || newBal < 0) {
                            err = "To'g'ri summa kiriting."
                            return@Button
                        }
                        scope.launch {
                            val res = ApiClient.service.manageAdminUser(
                                "Bearer $token",
                                AdminUserManageRequest(
                                    userId = targetBalUser.id,
                                    action = "set_balance",
                                    balance = newBal
                                )
                            )
                            banner = res.success to (res.message ?: "Yangilandi")
                            selectedUserForBalance = null
                            loadDashboard(searchQuery)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Saqlash", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUserForBalance = null }) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }

    val targetNameUser = selectedUserForName
    if (targetNameUser != null) {
        var nameText by remember { mutableStateOf(targetNameUser.fullName) }
        AlertDialog(
            onDismissRequest = { selectedUserForName = null },
            containerColor = SurfaceCard,
            title = { Text("Ismni o'zgartirish", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    singleLine = true,
                    label = { Text("Foydalanuvchi ismi") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameText.trim().length < 2) return@Button
                        scope.launch {
                            val res = ApiClient.service.manageAdminUser(
                                "Bearer $token",
                                AdminUserManageRequest(
                                    userId = targetNameUser.id,
                                    action = "update_name",
                                    fullName = nameText.trim()
                                )
                            )
                            banner = res.success to (res.message ?: "Yangilandi")
                            selectedUserForName = null
                            loadDashboard(searchQuery)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Saqlash", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedUserForName = null }) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatMiniCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconBg: Color,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = VioletPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(label, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}
