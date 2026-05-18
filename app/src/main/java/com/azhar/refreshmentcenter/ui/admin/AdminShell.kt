package com.azhar.refreshmentcenter.ui.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.ui.admin.customers.AdminCustomersScreen
import com.azhar.refreshmentcenter.ui.admin.dashboard.AdminDashboardScreen
import com.azhar.refreshmentcenter.ui.admin.feedback.AdminFeedbackScreen
import com.azhar.refreshmentcenter.ui.admin.menu.AdminMenuScreen
import com.azhar.refreshmentcenter.ui.admin.orders.AdminOrdersScreen
import com.azhar.refreshmentcenter.ui.theme.NavyPrimary
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AdminShellViewModel @Inject constructor(
    private val authRepo: AuthRepository
) : ViewModel() {
    fun signOut() = authRepo.signOut()
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShell(
    onOpenOrder: (String) -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (String) -> Unit,
    onSignOut: () -> Unit,
    vm: AdminShellViewModel = hiltViewModel()
) {
    val nav = rememberNavController()
    val tabs = listOf(
        TabItem("dashboard", "Home", Icons.Default.Dashboard),
        TabItem("orders", "Orders", Icons.Default.Receipt),
        TabItem("menu", "Menu", Icons.Default.RestaurantMenu),
        TabItem("customers", "Users", Icons.Default.People),
        TabItem("feedback", "Reviews", Icons.Default.Star)
    )
    val current = nav.currentBackStackEntryAsState().value?.destination?.route
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (current) {
                            "orders" -> "Orders"
                            "menu" -> "Menu"
                            "customers" -> "Customers"
                            "feedback" -> "Feedback"
                            else -> "Admin Panel"
                        },
                        color = Color.White
                    )
                },
                actions = {
                    IconButton(onClick = { vm.signOut(); onSignOut() }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = NavyPrimary) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = current == t.route,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        },
                        icon = { Icon(t.icon, null) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangePrimary, selectedTextColor = OrangePrimary,
                            indicatorColor = NavyPrimary,
                            unselectedIconColor = Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { inner ->
        NavHost(nav, startDestination = "dashboard", modifier = Modifier.padding(inner)) {
            composable("dashboard") {
                AdminDashboardScreen(
                    onOpenOrders = { nav.navigate("orders") },
                    onAddItem = onAddItem,
                    onManageMenu = { nav.navigate("menu") },
                    onViewCustomers = { nav.navigate("customers") },
                    onOpenOrder = onOpenOrder
                )
            }
            composable("orders") { AdminOrdersScreen(onOpen = onOpenOrder) }
            composable("menu") { AdminMenuScreen(onAdd = onAddItem, onEdit = onEditItem) }
            composable("customers") { AdminCustomersScreen() }
            composable("feedback") { AdminFeedbackScreen() }
        }
    }
}
