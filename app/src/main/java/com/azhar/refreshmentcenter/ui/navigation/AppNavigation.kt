package com.azhar.refreshmentcenter.ui.navigation

import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.azhar.refreshmentcenter.data.repository.AuthRepository
import com.azhar.refreshmentcenter.data.repository.UserRepository
import com.azhar.refreshmentcenter.ui.admin.AdminShell
import com.azhar.refreshmentcenter.ui.admin.menu.AddEditMenuItemScreen
import com.azhar.refreshmentcenter.ui.admin.orderdetail.AdminOrderDetailScreen
import com.azhar.refreshmentcenter.ui.auth.LoginScreen
import com.azhar.refreshmentcenter.ui.auth.SignUpScreen
import com.azhar.refreshmentcenter.ui.cart.CartHolder
import com.azhar.refreshmentcenter.ui.customer.CustomerShell
import com.azhar.refreshmentcenter.ui.customer.checkout.CheckoutScreen
import com.azhar.refreshmentcenter.ui.customer.feedback.FeedbackScreen
import com.azhar.refreshmentcenter.ui.customer.feedback.MyFeedbackScreen
import com.azhar.refreshmentcenter.ui.customer.orders.CustomerOrderDetailScreen
import com.azhar.refreshmentcenter.ui.customer.profile.MapPickerScreen
import com.azhar.refreshmentcenter.ui.customer.profile.ProfileScreen
import com.azhar.refreshmentcenter.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*

@HiltViewModel
class RootViewModel @Inject constructor(
    private val authRepo: AuthRepository,
    private val userRepo: UserRepository,
    val cartHolder: CartHolder
) : ViewModel() {
    private val _role = MutableStateFlow<String?>(null)
    val role = _role.asStateFlow()
    private val _ready = MutableStateFlow(false)
    val ready = _ready.asStateFlow()

    init {
        val uid = authRepo.currentUid
        if (uid == null) { _ready.value = true }
        else {
            userRepo.observeUser(uid).onEach { user ->
                _role.value = user?.role ?: Constants.roleFor(authRepo.currentEmail)
                _ready.value = true
            }.launchIn(viewModelScope)
        }
    }

    fun afterLogin(role: String) { _role.value = role }
    fun afterLogout() { _role.value = null }
}

@Composable
fun AppNavigation(root: RootViewModel = hiltViewModel()) {
    val nav = rememberNavController()
    val role by root.role.collectAsState()
    val ready by root.ready.collectAsState()
    val cart = root.cartHolder

    val start = when {
        !ready -> Routes.LOGIN
        role == Constants.ROLE_ADMIN -> Routes.ADMIN_SHELL
        role == Constants.ROLE_CUSTOMER -> Routes.CUSTOMER_SHELL
        else -> Routes.LOGIN
    }

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { user ->
                    root.afterLogin(user.role)
                    val dest = if (user.role == Constants.ROLE_ADMIN) Routes.ADMIN_SHELL else Routes.CUSTOMER_SHELL
                    nav.navigate(dest) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onGoToSignUp = { nav.navigate(Routes.SIGNUP) }
            )
        }
        composable(Routes.SIGNUP) {
            SignUpScreen(
                onSignUpSuccess = { user ->
                    root.afterLogin(user.role)
                    val dest = if (user.role == Constants.ROLE_ADMIN) Routes.ADMIN_SHELL else Routes.CUSTOMER_SHELL
                    nav.navigate(dest) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.CUSTOMER_SHELL) { entry ->
            CustomerShell(
                cartHolder = cart,
                onCheckout = { nav.navigate(Routes.CHECKOUT) },
                onOpenOrder = { id -> nav.navigate(Routes.orderDetail(id)) },
                onMyFeedback = { nav.navigate(Routes.MY_FEEDBACK) },
                onPickOnMap = { nav.navigate(Routes.MAP_PICKER) },
                pickedAddress = entry.savedStateHandle
                    .getStateFlow<String?>("picked_address", null),
                onSignOut = {
                    root.afterLogout()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.CUSTOMER_SHELL) { inclusive = true }
                    }
                }
            )
        }
        composable(
            Routes.ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) {
            CustomerOrderDetailScreen(
                onBack = { nav.popBackStack() },
                onLeaveFeedback = { id -> nav.navigate(Routes.feedback(id)) }
            )
        }
        composable(Routes.MY_FEEDBACK) {
            MyFeedbackScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                cartHolder = cart,
                onOrderPlaced = {
                    // After placing an order, return to the customer home.
                    nav.popBackStack(Routes.CUSTOMER_SHELL, false)
                },
                onBack = { nav.popBackStack() },
                onEditProfile = { nav.navigate(Routes.PROFILE_EDIT) }
            )
        }
        composable(Routes.PROFILE_EDIT) { entry ->
            ProfileScreen(
                onSignOut = {
                    root.afterLogout()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.CUSTOMER_SHELL) { inclusive = true }
                    }
                },
                startInEditMode = true,
                onPickOnMap = { nav.navigate(Routes.MAP_PICKER) },
                pickedAddress = entry.savedStateHandle
                    .getStateFlow<String?>("picked_address", null)
            )
        }
        composable(Routes.MAP_PICKER) {
            MapPickerScreen(
                onBack = { nav.popBackStack() },
                onPicked = { addr ->
                    nav.previousBackStackEntry
                        ?.savedStateHandle?.set("picked_address", addr)
                    nav.popBackStack()
                }
            )
        }
        composable(
            Routes.FEEDBACK,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("orderId").orEmpty()
            FeedbackScreen(orderId = id, onDone = { nav.popBackStack() })
        }

        // ADMIN
        composable(Routes.ADMIN_SHELL) {
            AdminShell(
                onOpenOrder = { id -> nav.navigate(Routes.adminOrderDetail(id)) },
                onAddItem = { nav.navigate(Routes.adminAddEditItem()) },
                onEditItem = { id -> nav.navigate(Routes.adminAddEditItem(id)) },
                onSignOut = {
                    root.afterLogout()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN_SHELL) { inclusive = true }
                    }
                }
            )
        }
        composable(
            Routes.ADMIN_ORDER_DETAIL,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) {
            AdminOrderDetailScreen(onBack = { nav.popBackStack() })
        }
        composable(
            Routes.ADMIN_ADD_EDIT_ITEM,
            arguments = listOf(navArgument("itemId") {
                type = NavType.StringType; defaultValue = ""; nullable = true
            })
        ) {
            AddEditMenuItemScreen(onSaved = { nav.popBackStack() })
        }
    }
}
