package com.rozimbay.uiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rozimbay.uiapp.session.SavedSession
import com.rozimbay.uiapp.session.SessionManager
import com.rozimbay.uiapp.ui.admin.AdminScreen
import com.rozimbay.uiapp.ui.auth.LoginScreen
import com.rozimbay.uiapp.ui.auth.RegisterScreen
import com.rozimbay.uiapp.ui.home.HomeScreen
import com.rozimbay.uiapp.ui.profile.ProfileScreen
import com.rozimbay.uiapp.ui.theme.LavenderBgBottom
import com.rozimbay.uiapp.ui.theme.LavenderBgMid
import com.rozimbay.uiapp.ui.theme.LavenderBgTop
import com.rozimbay.uiapp.ui.theme.RozimbayUiTheme
import com.rozimbay.uiapp.ui.theme.SurfaceCard
import com.rozimbay.uiapp.ui.theme.TextSecondary
import com.rozimbay.uiapp.ui.theme.VioletPrimary
import com.rozimbay.uiapp.ui.theme.VioletSoft

private enum class AuthRoute {
    LOGIN,
    REGISTER
}

private enum class MainTab {
    HOME,
    ADMIN,
    PROFILE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager(applicationContext)

        setContent {
            RozimbayUiTheme {
                AppRoot(sessionManager = sessionManager)
            }
        }
    }
}

@Composable
private fun AppRoot(sessionManager: SessionManager) {
    var activeSession by remember { mutableStateOf<SavedSession?>(sessionManager.getSession()) }
    var authRoute by remember { mutableStateOf(AuthRoute.LOGIN) }
    var selectedTab by remember { mutableStateOf(MainTab.HOME) }

    val currentSession = activeSession
    if (currentSession == null) {
        when (authRoute) {
            AuthRoute.LOGIN -> LoginScreen(
                sessionManager = sessionManager,
                onLoginSuccess = {
                    val loaded = sessionManager.getSession()
                    activeSession = loaded
                    selectedTab = if (loaded?.isAdmin == true) MainTab.ADMIN else MainTab.HOME
                },
                onNavigateToRegister = { authRoute = AuthRoute.REGISTER }
            )

            AuthRoute.REGISTER -> RegisterScreen(
                sessionManager = sessionManager,
                onRegisterSuccess = {
                    activeSession = sessionManager.getSession()
                    selectedTab = MainTab.HOME
                },
                onNavigateToLogin = { authRoute = AuthRoute.LOGIN }
            )
        }
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                tonalElevation = 4.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            ) {
                NavigationBarItem(
                    selected = selectedTab == MainTab.HOME,
                    onClick = { selectedTab = MainTab.HOME },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == MainTab.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                            contentDescription = "Asosiy"
                        )
                    },
                    label = {
                        Text(
                            text = "Asosiy",
                            fontWeight = if (selectedTab == MainTab.HOME) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VioletPrimary,
                        selectedTextColor = VioletPrimary,
                        indicatorColor = VioletSoft,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )

                if (currentSession.isAdmin) {
                    NavigationBarItem(
                        selected = selectedTab == MainTab.ADMIN,
                        onClick = { selectedTab = MainTab.ADMIN },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == MainTab.ADMIN) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings,
                                contentDescription = "Admin"
                            )
                        },
                        label = {
                            Text(
                                text = "Admin",
                                fontWeight = if (selectedTab == MainTab.ADMIN) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VioletPrimary,
                            selectedTextColor = VioletPrimary,
                            indicatorColor = VioletSoft,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }

                NavigationBarItem(
                    selected = selectedTab == MainTab.PROFILE,
                    onClick = { selectedTab = MainTab.PROFILE },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == MainTab.PROFILE) Icons.Rounded.Person else Icons.Outlined.Person,
                            contentDescription = "Profil"
                        )
                    },
                    label = {
                        Text(
                            text = "Profil",
                            fontWeight = if (selectedTab == MainTab.PROFILE) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VioletPrimary,
                        selectedTextColor = VioletPrimary,
                        indicatorColor = VioletSoft,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(LavenderBgTop, LavenderBgMid, LavenderBgBottom)
                    )
                )
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(
                    token = currentSession.token,
                    userName = currentSession.fullName
                )

                MainTab.ADMIN -> {
                    if (currentSession.isAdmin) {
                        AdminScreen(token = currentSession.token)
                    } else {
                        HomeScreen(token = currentSession.token, userName = currentSession.fullName)
                    }
                }

                MainTab.PROFILE -> ProfileScreen(
                    session = currentSession,
                    sessionManager = sessionManager,
                    onSessionUpdated = { updated -> activeSession = updated },
                    onLogout = {
                        sessionManager.clearSession()
                        activeSession = null
                        authRoute = AuthRoute.LOGIN
                    }
                )
            }
        }
    }
}
