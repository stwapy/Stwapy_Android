package com.stwapy.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: T?,
    @SerializedName("timestamp") val timestamp: String?
)

data class GlobalUser(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String?,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("role") val role: String,
    @SerializedName("status") val status: String,
    @SerializedName("primaryState") val primaryState: String
)

data class AuthTokens(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)

data class AuthResponseData(
    @SerializedName("user") val user: GlobalUser,
    @SerializedName("tokens") val tokens: AuthTokens,
    @SerializedName("authorizedStates") val authorizedStates: List<String>
)

data class ListingImage(
    @SerializedName("id") val id: String,
    @SerializedName("url") val url: String,
    @SerializedName("isPrimary") val isPrimary: Boolean,
    @SerializedName("order") val order: Int
)

data class Listing(
    @SerializedName("id") val id: String,
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("sellerName") val sellerName: String,
    @SerializedName("sellerVerificationStatus") val sellerVerificationStatus: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("price") val price: Double,
    @SerializedName("originalPrice") val originalPrice: Double? = null,
    @SerializedName("isNegotiable") val isNegotiable: Boolean,
    @SerializedName("condition") val condition: String,
    @SerializedName("categoryId") val categoryId: String,
    @SerializedName("categoryName") val categoryName: String,
    @SerializedName("stateCode") val stateCode: String,
    @SerializedName("district") val district: String,
    @SerializedName("city") val city: String,
    @SerializedName("institutionId") val institutionId: String?,
    @SerializedName("institutionName") val institutionName: String?,
    @SerializedName("meetingArea") val meetingArea: String,
    @SerializedName("status") val status: String,
    @SerializedName("images") val images: List<ListingImage>,
    @SerializedName("viewCount") val viewCount: Int,
    @SerializedName("isFavoritedByMe") val isFavoritedByMe: Boolean? = false,
    @SerializedName("createdAt") val createdAt: String
)

data class Category(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("slug") val slug: String,
    @SerializedName("description") val description: String?,
    @SerializedName("icon") val icon: String
)

data class District(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("headquarter") val headquarter: String
)

data class Institution(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("shortName") val shortName: String,
    @SerializedName("district") val district: String,
    @SerializedName("city") val city: String
)

data class Conversation(
    @SerializedName("id") val id: String,
    @SerializedName("listingId") val listingId: String,
    @SerializedName("listingTitle") val listingTitle: String,
    @SerializedName("listingPrice") val listingPrice: Double,
    @SerializedName("listingImage") val listingImage: String?,
    @SerializedName("buyerId") val buyerId: String,
    @SerializedName("buyerName") val buyerName: String,
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("sellerName") val sellerName: String,
    @SerializedName("lastMessageSnippet") val lastMessageSnippet: String?,
    @SerializedName("unreadCount") val unreadCount: Int = 0
)

data class ChatMessage(
    @SerializedName("id") val id: String,
    @SerializedName("conversationId") val conversationId: String,
    @SerializedName("senderId") val senderId: String,
    @SerializedName("senderName") val senderName: String,
    @SerializedName("content") val content: String,
    @SerializedName("isRead") val isRead: Boolean = false,
    @SerializedName("createdAt") val createdAt: String
)

// --- E-Commerce & Checkout Data Models ---

data class CartItem(
    @SerializedName("id") val id: String,
    @SerializedName("productId") val productId: String,
    @SerializedName("title") val title: String,
    @SerializedName("price") val price: Double,
    @SerializedName("originalPrice") val originalPrice: Double? = null,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("condition") val condition: String,
    @SerializedName("institutionName") val institutionName: String?,
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("sellerName") val sellerName: String,
    @SerializedName("inStock") val inStock: Boolean = true
)

data class CartSummary(
    @SerializedName("items") val items: List<CartItem>,
    @SerializedName("itemCount") val itemCount: Int,
    @SerializedName("subtotal") val subtotal: Double,
    @SerializedName("discount") val discount: Double,
    @SerializedName("deliveryFee") val deliveryFee: Double,
    @SerializedName("total") val total: Double,
    @SerializedName("couponCode") val couponCode: String? = null
)

data class DeliveryAddress(
    @SerializedName("id") val id: String,
    @SerializedName("recipientName") val recipientName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("hostelOrRoom") val hostelOrRoom: String?,
    @SerializedName("institutionName") val institutionName: String?,
    @SerializedName("streetAddress") val streetAddress: String,
    @SerializedName("city") val city: String,
    @SerializedName("district") val district: String,
    @SerializedName("stateCode") val stateCode: String,
    @SerializedName("pincode") val pincode: String,
    @SerializedName("isDefault") val isDefault: Boolean = false
)

data class OrderItem(
    @SerializedName("id") val id: String,
    @SerializedName("productId") val productId: String,
    @SerializedName("productTitle") val productTitle: String,
    @SerializedName("productImage") val productImage: String?,
    @SerializedName("unitPrice") val unitPrice: Double,
    @SerializedName("quantity") val quantity: Int,
    @SerializedName("totalPrice") val totalPrice: Double,
    @SerializedName("status") val status: String,
    @SerializedName("returnEligibleUntil") val returnEligibleUntil: String? = null
)

data class OrderTrackingMilestone(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("timestamp") val timestamp: String?,
    @SerializedName("isCompleted") val isCompleted: Boolean,
    @SerializedName("isCurrent") val isCurrent: Boolean
)

data class Order(
    @SerializedName("id") val id: String,
    @SerializedName("orderNumber") val orderNumber: String,
    @SerializedName("sellerId") val sellerId: String,
    @SerializedName("sellerName") val sellerName: String?,
    @SerializedName("totalAmount") val totalAmount: Double,
    @SerializedName("subtotal") val subtotal: Double,
    @SerializedName("deliveryFee") val deliveryFee: Double,
    @SerializedName("discount") val discount: Double,
    @SerializedName("paymentMethod") val paymentMethod: String,
    @SerializedName("paymentStatus") val paymentStatus: String,
    @SerializedName("orderStatus") val orderStatus: String,
    @SerializedName("deliveryAddress") val deliveryAddress: DeliveryAddress?,
    @SerializedName("deliveryOtp") val deliveryOtp: String?,
    @SerializedName("items") val items: List<OrderItem>,
    @SerializedName("trackingMilestones") val trackingMilestones: List<OrderTrackingMilestone>?,
    @SerializedName("createdAt") val createdAt: String
)

data class ReturnRequestDto(
    @SerializedName("id") val id: String,
    @SerializedName("orderId") val orderId: String,
    @SerializedName("orderItemId") val orderItemId: String,
    @SerializedName("type") val type: String, // RETURN or EXCHANGE
    @SerializedName("reason") val reason: String,
    @SerializedName("comments") val comments: String?,
    @SerializedName("proofImages") val proofImages: List<String>?,
    @SerializedName("status") val status: String,
    @SerializedName("refundAmount") val refundAmount: Double,
    @SerializedName("createdAt") val createdAt: String
)

data class Coupon(
    @SerializedName("code") val code: String,
    @SerializedName("description") val description: String,
    @SerializedName("discountPercentage") val discountPercentage: Double?,
    @SerializedName("discountAmount") val discountAmount: Double?,
    @SerializedName("minCartAmount") val minCartAmount: Double
)

// --- Seller Hub Data Models ---

data class SellerDispatchOrder(
    @SerializedName("id") val id: String,
    @SerializedName("buyerName") val buyerName: String,
    @SerializedName("buyerCampus") val buyerCampus: String,
    @SerializedName("productTitle") val productTitle: String,
    @SerializedName("productImage") val productImage: String? = null,
    @SerializedName("price") val price: Double,
    @SerializedName("status") val status: String, // PACKING_REQUIRED, READY_FOR_PICKUP, SHIPPED, DELIVERED
    @SerializedName("date") val date: String,
    @SerializedName("deliveryOtp") val deliveryOtp: String? = null
)

data class SellerReturnItem(
    @SerializedName("id") val id: String,
    @SerializedName("orderId") val orderId: String,
    @SerializedName("buyerName") val buyerName: String,
    @SerializedName("productTitle") val productTitle: String,
    @SerializedName("reason") val reason: String,
    @SerializedName("pickupLocation") val pickupLocation: String,
    @SerializedName("refundAmount") val refundAmount: Double,
    @SerializedName("status") val status: String // REVERSE_PICKUP_IN_PROGRESS, APPROVED, INSPECTED_REFUNDED
)

data class SellerPayout(
    @SerializedName("id") val id: String,
    @SerializedName("amount") val amount: Double,
    @SerializedName("bankAccount") val bankAccount: String,
    @SerializedName("utrNumber") val utrNumber: String,
    @SerializedName("date") val date: String,
    @SerializedName("status") val status: String // SETTLED, PROCESSING
)


