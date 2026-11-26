package com.bhada.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.bhada.app.ui.components.BoltIcon
import com.bhada.app.ui.components.LocalToast
import com.bhada.app.ui.main.AddTenantScreen
import com.bhada.app.ui.main.HomeScreen
import com.bhada.app.ui.main.PlanScreen
import com.bhada.app.ui.main.PowerScreen
import com.bhada.app.ui.main.RoomsScreen
import com.bhada.app.ui.main.TenantDetailScreen
import com.bhada.app.ui.main.TenantsScreen
import com.bhada.app.ui.onboarding.ChargesSetupScreen
import com.bhada.app.ui.onboarding.CountsScreen
import com.bhada.app.ui.onboarding.DoneScreen
import com.bhada.app.ui.onboarding.OtpScreen
import com.bhada.app.ui.onboarding.PhoneScreen
import com.bhada.app.ui.onboarding.RoomSetupScreen
import com.bhada.app.ui.onboarding.TypeScreen
import kotlinx.coroutines.launch

private data class Tab(val screen: Screen, val label: String)

@Composable
fun BhadaApp(vm: AppViewModel) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = { msg ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg)
        }
    }
    val screen = vm.screen
    val inApp = vm.state.onboarded && screen !in listOf(
        Screen.Phone, Screen.Otp, Screen.Type, Screen.Counts, Screen.RoomSetup, Screen.ChargesSetup, Screen.Done
    )
    BackHandler(enabled = screen != Screen.Phone && screen != Screen.Home) { vm.back() }

    val tabs = listOf(
        Tab(Screen.Home, "Home"), Tab(Screen.Tenants, "Tenants"), Tab(Screen.Rooms, "Rooms"),
        Tab(Screen.Power, "Electricity"), Tab(Screen.Plan, "Plan")
    )
    val selectedTab: Screen = when (screen) {
        is Screen.TenantDetail, Screen.AddTenant -> Screen.Tenants
        else -> screen
    }

    CompositionLocalProvider(LocalToast provides toast) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (inApp) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = selectedTab == tab.screen,
                                onClick = { vm.go(tab.screen) },
                                icon = {
                                    Icon(
                                        when (tab.screen) {
                                            Screen.Home -> Icons.Filled.Home
                                            Screen.Tenants -> Icons.Filled.Person
                                            Screen.Rooms -> Icons.AutoMirrored.Filled.List
                                            Screen.Power -> BoltIcon
                                            else -> Icons.Filled.Star
                                        },
                                        contentDescription = null
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) {
                when (screen) {
                    Screen.Phone -> PhoneScreen(vm)
                    Screen.Otp -> OtpScreen(vm)
                    Screen.Type -> TypeScreen(vm)
                    Screen.Counts -> CountsScreen(vm)
                    Screen.RoomSetup -> RoomSetupScreen(vm)
                    Screen.ChargesSetup -> ChargesSetupScreen(vm)
                    Screen.Done -> DoneScreen(vm)
                    Screen.Home -> HomeScreen(vm)
                    Screen.Tenants -> TenantsScreen(vm)
                    is Screen.TenantDetail -> TenantDetailScreen(vm, screen.id)
                    Screen.AddTenant -> AddTenantScreen(vm)
                    Screen.Rooms -> RoomsScreen(vm)
                    Screen.Power -> PowerScreen(vm)
                    Screen.Plan -> PlanScreen(vm)
                }
            }
        }
    }
}
