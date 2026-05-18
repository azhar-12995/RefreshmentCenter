package com.azhar.refreshmentcenter.utils

object Constants {
    // Firestore collection names
    const val USERS = "users"
    const val MENU_ITEMS = "menuItems"
    const val ORDERS = "orders"
    const val FEEDBACK = "feedback"
    const val NOTIFICATIONS = "notifications"

    // Roles
    const val ROLE_CUSTOMER = "customer"
    const val ROLE_ADMIN = "admin"

    // Admin email — any account using this email is treated as admin automatically.
    const val ADMIN_EMAIL = "refreshment3268@gmail.com"

    fun roleFor(email: String?): String =
        if (email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true) ROLE_ADMIN
        else ROLE_CUSTOMER

    // Payment methods
    const val PAY_COD = "Cash on Delivery"
    const val PAY_EASYPAISA = "Easypaisa"
    const val PAY_JAZZCASH = "JazzCash"

    // Simplified order status (only 3)
    const val STATUS_PENDING = "Pending"
    const val STATUS_APPROVED = "Approved"
    const val STATUS_CANCELLED = "Cancelled"

    val ORDER_STATUSES = listOf("All", STATUS_PENDING, STATUS_APPROVED, STATUS_CANCELLED)

    // Payment status
    const val PAY_STATUS_PENDING = "Pending"
    const val PAY_STATUS_PAID = "Paid"
    const val PAY_STATUS_VERIFICATION = "Verification Required"

    // Categories
    val CATEGORIES = listOf("All", "Shakes", "Chaat", "Drinks", "Winter Specials")

    // Demo numbers for digital wallets
    const val EASYPAISA_NUMBER = "0300-1234567"
    const val JAZZCASH_NUMBER = "0301-7654321"

    const val DELIVERY_CHARGES = 80.0
    const val MAX_IMAGE_BYTES = 400_000 // ~400 KB warning threshold
}
