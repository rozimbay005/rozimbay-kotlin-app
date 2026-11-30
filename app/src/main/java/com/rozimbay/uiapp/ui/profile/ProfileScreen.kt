package com.rozimbay.uiapp.ui.profile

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozimbay.uiapp.network.ApiClient
import com.rozimbay.uiapp.network.DemoTopupRequest
import com.rozimbay.uiapp.network.UpdateSettingsRequest
import com.rozimbay.uiapp.session.SavedSession
import com.rozimbay.uiapp.session.SessionManager
import com.rozimbay.uiapp.ui.theme.DangerRed
import com.rozimbay.uiapp.ui.theme.SuccessGreen
import com.rozimbay.uiapp.ui.theme.SurfaceCard
import com.rozimbay.uiapp.ui.theme.TextPrimary
import com.rozimbay.uiapp.ui.theme.TextSecondary
import com.rozimbay.uiapp.ui.theme.VioletPrimary
import com.rozimbay.uiapp.ui.theme.VioletSoft
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    session: SavedSession,
    sessionManager: SessionManager,
    onSessionUpdated: (SavedSession) -> Unit,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var fullName by remember(session.fullName) { mutableStateOf(session.fullName) }
    var phone by remember(session.phone) { mutableStateOf(session.phone) }
    var role by remember(session.role) { mutableStateOf(session.role) }
    var status by remember(session.status) { mutableStateOf(session.status) }
    var balance by remember(session.balance) { mutableStateOf(session.balance) }
    var notificationsEnabled by remember(session.notificationsEnabled) { mutableStateOf(session.notificationsEnabled) }
    var languageCode by remember(session.language) { mutableStateOf(session.language) }

    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isSyncing by remember { mutableStateOf(false) }

    var showTopupDialog by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    fun syncFromServer(showMessage: Boolean = false) {
        scope.launch {
            isSyncing = true
            try {
                val res = ApiClient.service.getProfile("Bearer ${session.token}")
                if (res.success && res.data != null) {
                    val u = res.data
                    val updatedName = u.fullName.ifBlank { fullName }
                    val updatedPhone = u.phone.ifBlank { phone }
                    val updatedRole = u.role.ifBlank { role }
                    val updatedStatus = u.status.ifBlank { status }

                    fullName = updatedName
                    phone = updatedPhone
                    role = updatedRole
                    status = updatedStatus
                    balance = u.balance
                    notificationsEnabled = u.notificationsEnabled
                    languageCode = u.language.ifBlank { "uz" }

                    val nextSession = SavedSession(
                        token = session.token,
                        fullName = updatedName,
                        phone = updatedPhone,
                        role = updatedRole,
                        status = updatedStatus,
                        balance = balance,
                        notificationsEnabled = notificationsEnabled,
                        language = languageCode
                    )
                    sessionManager.saveSession(
                        token = session.token,
                        fullName = updatedName,
                        phone = updatedPhone,
                        role = updatedRole,
                        status = updatedStatus,
                        balance = balance,
                        notificationsEnabled = notificationsEnabled,
                        language = languageCode
                    )
                    onSessionUpdated(nextSession)
                    if (showMessage) {
                        statusBanner = true to "Profil ma'lumotlari yangilandi."
                    }
                } else if (showMessage) {
                    statusBanner = false to (res.message ?: "Yangilashda xatolik.")
                }
            } catch (e: Exception) {
                if (showMessage) {
                    statusBanner = false to "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                }
            } finally {
                isSyncing = false
            }
        }
    }

    LaunchedEffect(session.token) {
        syncFromServer(showMessage = false)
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
            Text(
                text = "Profil",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            IconButton(onClick = { syncFromServer(showMessage = true) }) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = if (isSyncing) TextSecondary else VioletPrimary
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(VioletSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = phone,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        BalanceCardSection(
            balance = balance,
            phone = phone,
            onTopUpClick = { showTopupDialog = true }
        )

        if (statusBanner != null) {
            val (isOk, msg) = statusBanner!!
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOk) SuccessGreen.copy(alpha = 0.12f) else DangerRed.copy(alpha = 0.12f)
                )
            ) {
                Text(
                    text = msg,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    color = if (isOk) SuccessGreen else DangerRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Sozlamalar",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(top = 2.dp)
        )

        SettingsSection(
            notificationsEnabled = notificationsEnabled,
            languageCode = languageCode,
            onEditNameClick = { showEditNameDialog = true },
            onChangePasswordClick = { showPasswordDialog = true },
            onToggleNotifications = { enabled ->
                val prev = notificationsEnabled
                notificationsEnabled = enabled
                scope.launch {
                    try {
                        val res = ApiClient.service.updateSettings(
                            bearerToken = "Bearer ${session.token}",
                            body = UpdateSettingsRequest(notificationsEnabled = enabled)
                        )
                        if (res.success) {
                            val newBal = res.data?.balance ?: balance
                            balance = newBal
                            sessionManager.updateProfileData(fullName, balance, notificationsEnabled, languageCode)
                            onSessionUpdated(
                                session.copy(
                                    fullName = fullName,
                                    balance = balance,
                                    notificationsEnabled = notificationsEnabled,
                                    language = languageCode
                                )
                            )
                            statusBanner = true to (res.message ?: "Bildirishnoma sozlamasi saqlandi.")
                        } else {
                            notificationsEnabled = prev
                            statusBanner = false to (res.message ?: "Saqlashda xatolik.")
                        }
                    } catch (e: Exception) {
                        notificationsEnabled = prev
                        statusBanner = false to "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                    }
                }
            },
            onLanguageClick = { showLanguageDialog = true },
            onLogoutClick = onLogout
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showTopupDialog) {
        val presets = listOf(50000.0, 100000.0, 250000.0)
        var selectedAmount by remember { mutableStateOf(100000.0) }
        var customAmountText by remember { mutableStateOf("100000") }
        var submitting by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!submitting) showTopupDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Demo hisobni to'ldirish",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Tezkor summa tanlang yoki kiriting:",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            val isSelected = selectedAmount == preset
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedAmount = preset
                                    customAmountText = preset.toLong().toString()
                                    dialogError = null
                                },
                                label = {
                                    Text(
                                        text = "+${(preset / 1000).toInt()}k",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletSoft,
                                    selectedLabelColor = VioletPrimary
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = {
                            customAmountText = it.filter { ch -> ch.isDigit() }
                            selectedAmount = customAmountText.toDoubleOrNull() ?: 0.0
                            dialogError = null
                        },
                        singleLine = true,
                        label = { Text("Summa (so'm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(dialogError!!, color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = customAmountText.toDoubleOrNull() ?: 0.0
                        if (amount < 1000.0) {
                            dialogError = "Kamida 1 000 so'm kiriting."
                            return@Button
                        }
                        scope.launch {
                            submitting = true
                            try {
                                val res = ApiClient.service.demoTopup(
                                    bearerToken = "Bearer ${session.token}",
                                    body = DemoTopupRequest(amount = amount)
                                )
                                if (res.success) {
                                    val newBal = res.data?.balance ?: (balance + amount)
                                    balance = newBal
                                    sessionManager.updateProfileData(fullName, balance, notificationsEnabled, languageCode)
                                    onSessionUpdated(session.copy(balance = balance))
                                    statusBanner = true to "Balans ${formatSom(amount)} ga to'ldirildi."
                                    showTopupDialog = false
                                } else {
                                    dialogError = res.message ?: "To'ldirishda xatolik."
                                }
                            } catch (e: Exception) {
                                dialogError = "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                            } finally {
                                submitting = false
                            }
                        }
                    },
                    enabled = !submitting,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("To'ldirish", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTopupDialog = false },
                    enabled = !submitting
                ) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(fullName) }
        var saving by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!saving) showEditNameDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Ismni tahrirlash", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it
                            dialogError = null
                        },
                        singleLine = true,
                        label = { Text("Ism va familiya") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(dialogError!!, color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = nameInput.trim()
                        if (trimmed.length < 2) {
                            dialogError = "Ism kamida 2 belgidan iborat bo'lsin."
                            return@Button
                        }
                        scope.launch {
                            saving = true
                            try {
                                val res = ApiClient.service.updateSettings(
                                    bearerToken = "Bearer ${session.token}",
                                    body = UpdateSettingsRequest(fullName = trimmed)
                                )
                                if (res.success) {
                                    val updatedName = res.data?.fullName?.ifBlank { trimmed } ?: trimmed
                                    fullName = updatedName
                                    sessionManager.updateProfileData(fullName, balance, notificationsEnabled, languageCode)
                                    onSessionUpdated(session.copy(fullName = fullName))
                                    statusBanner = true to "Ism muvaffaqiyatli yangilandi."
                                    showEditNameDialog = false
                                } else {
                                    dialogError = res.message ?: "Yangilashda xatolik."
                                }
                            } catch (e: Exception) {
                                dialogError = "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Saqlash", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }, enabled = !saving) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }

    if (showPasswordDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var saving by remember { mutableStateOf(false) }
        var dialogError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!saving) showPasswordDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Parolni o'zgartirish", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = oldPass,
                        onValueChange = {
                            oldPass = it
                            dialogError = null
                        },
                        singleLine = true,
                        label = { Text("Joriy parol") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = {
                            newPass = it
                            dialogError = null
                        },
                        singleLine = true,
                        label = { Text("Yangi parol (kamida 4 belgi)") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Text(dialogError!!, color = DangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (oldPass.isBlank() || newPass.length < 4) {
                            dialogError = "Joriy parol va kamida 4 belgili yangi parol kiriting."
                            return@Button
                        }
                        scope.launch {
                            saving = true
                            try {
                                val res = ApiClient.service.updateSettings(
                                    bearerToken = "Bearer ${session.token}",
                                    body = UpdateSettingsRequest(
                                        oldPassword = oldPass.trim(),
                                        newPassword = newPass.trim()
                                    )
                                )
                                if (res.success) {
                                    statusBanner = true to (res.message ?: "Parol o'zgartirildi.")
                                    showPasswordDialog = false
                                } else {
                                    dialogError = res.message ?: "Parolni o'zgartirib bo'lmadi."
                                }
                            } catch (e: Exception) {
                                dialogError = "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Tasdiqlash", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasswordDialog = false }, enabled = !saving) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }

    if (showLanguageDialog) {
        val options = listOf(
            "uz" to "O'zbekcha",
            "kaa" to "Qoraqalpoqcha",
            "ru" to "Ruscha"
        )
        var tempLang by remember { mutableStateOf(languageCode) }
        var saving by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!saving) showLanguageDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Tilni tanlang", fontWeight = FontWeight.Bold, color = TextPrimary) },
            text = {
                Column {
                    options.forEach { (code, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempLang == code,
                                onClick = { tempLang = code }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = label, color = TextPrimary, fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            try {
                                val res = ApiClient.service.updateSettings(
                                    bearerToken = "Bearer ${session.token}",
                                    body = UpdateSettingsRequest(language = tempLang)
                                )
                                if (res.success) {
                                    languageCode = res.data?.language?.ifBlank { tempLang } ?: tempLang
                                    sessionManager.updateProfileData(fullName, balance, notificationsEnabled, languageCode)
                                    onSessionUpdated(session.copy(language = languageCode))
                                    statusBanner = true to "Til sozlamasi saqlandi: ${languageLabel(languageCode)}"
                                    showLanguageDialog = false
                                }
                            } catch (e: Exception) {
                                statusBanner = false to "Tarmoq xatosi: ${e.localizedMessage ?: "Xatolik"}"
                                showLanguageDialog = false
                            } finally {
                                saving = false
                            }
                        }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    Text("Saqlash", color = SurfaceCard)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }, enabled = !saving) {
                    Text("Bekor qilish", color = TextSecondary)
                }
            }
        )
    }
}
