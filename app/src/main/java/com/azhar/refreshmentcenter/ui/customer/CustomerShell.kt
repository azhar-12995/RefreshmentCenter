package com.azhar.refreshmentcenter.ui.customer

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.azhar.refreshmentcenter.data.model.UserModel
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import com.azhar.refreshmentcenter.ui.cart.CartHolder
import com.azhar.refreshmentcenter.ui.customer.cart.CartScreen
import com.azhar.refreshmentcenter.ui.customer.home.HomeScreen
import com.azhar.refreshmentcenter.ui.customer.orders.MyOrdersScreen
import com.azhar.refreshmentcenter.ui.customer.profile.ProfileScreen
import com.azhar.refreshmentcenter.ui.theme.NavyPrimary
import com.azhar.refreshmentcenter.ui.theme.OrangePrimary
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*

@HiltViewModel
class CustomerShellViewModel @Inject constructor(
    authRepo: AuthRepository,
    userRepo: UserRepository
) : ViewModel() {
    val user: StateFlow<UserModel?> =
        (authRepo.currentUid?.let { userRepo.observeUser(it) } ?: flowOf(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerShell(
    cartHolder: CartHolder,
    onCheckout: () -> Unit,
    onOpenOrder: (String) -> Unit,
    onMyFeedback: () -> Unit,
    onPickOnMap: () -> Unit,
    pickedAddress: kotlinx.coroutines.flow.StateFlow<String?>? = null,
    onSignOut: () -> Unit,
    vm: CustomerShellViewModel = hiltViewModel()
) {
    val nav = rememberNavController()
    val user by vm.user.collectAsState()
    val cartItems by cartHolder.items.collectAsState()
    val cartCount = cartItems.sumOf { it.quantity }
    val tabs = listOf(
        TabItem("home", "Home", Icons.Default.Home),
        TabItem("cart", "Cart", Icons.Default.ShoppingCart),
        TabItem("orders", "Orders", Icons.Default.Receipt),
        TabItem("profile", "Profile", Icons.Default.Person)
    )
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = NavyPrimary) {
                val current = nav.currentBackStackEntryAsState().value?.destination?.route
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = current == t.route,
                        onClick = {
                            nav.navigate(t.route) {
                                popUpTo(nav.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        },
                        icon = {
                            if (t.route == "cart" && cartCount > 0) {
                                BadgedBox(badge = { Badge { Text(cartCount.toString()) } }) {
                                    Icon(t.icon, null)
                                }
                            } else {
                                Icon(t.icon, null)
                            }
                        },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangePrimary,
                            selectedTextColor = OrangePrimary,
                            indicatorColor = NavyPrimary,
                            unselectedIconColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f),
                            unselectedTextColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { inner ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(inner)) {
            composable("home") {
                HomeScreen(userName = user?.name.orEmpty(), cartHolder = cartHolder)
            }
            composable("cart") { CartScreen(cartHolder = cartHolder, onCheckout = onCheckout) }
            composable("orders") { MyOrdersScreen(onOpenOrder = onOpenOrder) }
            composable("profile") {
                ProfileScreen(
                    onSignOut = onSignOut,
                    onOpenFeedback = onMyFeedback,
                    startInEditMode = false,
                    onPickOnMap = onPickOnMap,
                    pickedAddress = pickedAddress
                )
            }
        }
    }
}
