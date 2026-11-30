package com.rozimbay.uiapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rozimbay.uiapp.network.ApiClient
import com.rozimbay.uiapp.network.LoginRequest
import com.rozimbay.uiapp.session.SessionManager
import com.rozimbay.uiapp.ui.theme.BorderLight
import com.rozimbay.uiapp.ui.theme.DangerRed
import com.rozimbay.uiapp.ui.theme.LavenderBgBottom
import com.rozimbay.uiapp.ui.theme.LavenderBgMid
import com.rozimbay.uiapp.ui.theme.LavenderBgTop
import com.rozimbay.uiapp.ui.theme.SurfaceCard
import com.rozimbay.uiapp.ui.theme.TextPrimary
import com.rozimbay.uiapp.ui.theme.TextSecondary
import com.rozimbay.uiapp.ui.theme.VioletPrimary
import com.rozimbay.uiapp.ui.theme.VioletSoft
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    sessionManager: SessionManager,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var phone by remember { mutableStateOf("+998") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LavenderBgTop, LavenderBgMid, LavenderBgBottom)
                )
            )
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .background(VioletSoft, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallet,
                        contentDescription = null,
                        tint = VioletPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Xush kelibsiz",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Hisobingizga kirish uchun ma'lumotlarni kiriting",
                    fontSize = 13.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(22.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Telefon raqam") },
                    leadingIcon = {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = VioletPrimary)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Parol") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = VioletPrimary)
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VioletPrimary,
                        unfocusedBorderColor = BorderLight,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = DangerRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val cleanPhone = phone.trim()
                        val cleanPassword = password.trim()
                        if (cleanPhone.length < 7 || cleanPassword.length < 4) {
                            errorMessage = "Telefon raqam va parolni to'g'ri kiriting."
                            return@Button
                        }

                        scope.launch {
                            isLoading = true
                            errorMessage = null
                            try {
                                val res = ApiClient.service.login(LoginRequest(cleanPhone, cleanPassword))
                                if (res.success && res.data != null && res.data.token.isNotBlank()) {
                                    val user = res.data.user
                                    sessionManager.saveSession(
                                        token = res.data.token,
                                        fullName = user?.fullName?.ifBlank { "Foydalanuvchi" } ?: "Foydalanuvchi",
                                        phone = user?.phone?.ifBlank { cleanPhone } ?: cleanPhone,
                                        role = user?.role?.ifBlank { "user" } ?: "user",
                                        status = user?.status?.ifBlank { "active" } ?: "active",
                                        balance = user?.balance ?: 0.0,
                                        notificationsEnabled = user?.notificationsEnabled ?: true,
                                        language = user?.language?.ifBlank { "uz" } ?: "uz"
                                    )
                                    onLoginSuccess()
                                } else {
                                    errorMessage = res.message ?: "Telefon yoki parol noto'g'ri."
                                }
                            } catch (e: Exception) {
                                errorMessage = "Serverga ulanib bo'lmadi: ${e.localizedMessage ?: "Xatolik"}"
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SurfaceCard,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Kirish",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SurfaceCard
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextButton(
                    onClick = onNavigateToRegister,
                    enabled = !isLoading
                ) {
                    Text(
                        text = "Hisobingiz yo'qmi? Ro'yxatdan o'tish",
                        color = VioletPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
