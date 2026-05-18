package com.azhar.refreshmentcenter.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val CUSTOMER_SHELL = "customer_shell"
    const val ADMIN_SHELL = "admin_shell"

    // Customer
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val PROFILE_EDIT = "profile_edit"
    const val MAP_PICKER = "map_picker"
    const val MY_FEEDBACK = "my_feedback"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    fun orderDetail(id: String) = "order_detail/$id"
    const val FEEDBACK = "feedback/{orderId}"
    fun feedback(orderId: String) = "feedback/$orderId"

    // Admin
    const val ADMIN_ORDER_DETAIL = "admin_order_detail/{orderId}"
    fun adminOrderDetail(id: String) = "admin_order_detail/$id"
    const val ADMIN_ADD_EDIT_ITEM = "admin_add_edit_item?itemId={itemId}"
    fun adminAddEditItem(itemId: String? = null) =
        "admin_add_edit_item?itemId=${itemId.orEmpty()}"
}
