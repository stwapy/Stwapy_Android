package com.stwapy.app.ui.navigation

sealed class Screen(val route: String) {
    // Core Bottom Nav Destinations
    object Home : Screen("home")
    object Categories : Screen("categories")
    object Wishlist : Screen("wishlist")
    object Cart : Screen("cart")
    object Profile : Screen("profile")

    // Product & Discovery
    object ListingDetail : Screen("listing_detail/{listingId}") {
        fun createRoute(listingId: String) = "listing_detail/$listingId"
    }
    object CreateListing : Screen("create_listing")
    object Search : Screen("search?q={query}") {
        fun createRoute(query: String = "") = if (query.isBlank()) "search?q=" else "search?q=${java.net.URLEncoder.encode(query, "UTF-8")}"
    }

    // Checkout & Order Journey
    object Checkout : Screen("checkout")
    object OrderConfirmation : Screen("order_confirmation/{orderId}") {
        fun createRoute(orderId: String) = "order_confirmation/$orderId"
    }
    object OrdersList : Screen("orders_list")
    object OrderTracking : Screen("order_tracking/{orderId}") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }
    object ReturnRequest : Screen("return_request/{orderId}/{itemId}") {
        fun createRoute(orderId: String, itemId: String) = "return_request/$orderId/$itemId"
    }

    // Communication & Auth
    object Chat : Screen("chat")
    object Login : Screen("login")
    object Verification : Screen("verification")
    object ProfileSetup : Screen("profile_setup")
    object SellerHub : Screen("seller_hub")
}

