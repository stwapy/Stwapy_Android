package com.stwapy.app.data.api

import com.stwapy.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface StwapyApiService {

    // Central Auth Endpoints
    @POST("auth/login")
    suspend fun login(
        @Body body: Map<String, String>
    ): Response<ApiResponse<AuthResponseData>>

    @POST("auth/register")
    suspend fun register(
        @Body body: Map<String, String>
    ): Response<ApiResponse<AuthResponseData>>

    @POST("auth/firebase-sync")
    suspend fun firebaseSync(
        @Body body: Map<String, String?>
    ): Response<ApiResponse<AuthResponseData>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<Map<String, Any>>>

    // Odisha Marketplace Endpoints (via Central Gateway)
    @GET("odisha/listings")
    suspend fun getListings(
        @Query("search") search: String? = null,
        @Query("categoryId") categoryId: String? = null,
        @Query("district") district: String? = null,
        @Query("institutionId") institutionId: String? = null,
        @Query("condition") condition: String? = null,
        @Query("sortBy") sortBy: String? = null
    ): Response<ApiResponse<List<Listing>>>

    @GET("odisha/listings/{id}")
    suspend fun getListingDetails(
        @Path("id") id: String
    ): Response<ApiResponse<Listing>>

    @POST("odisha/listings")
    suspend fun createListing(
        @Body body: Map<String, Any>
    ): Response<ApiResponse<Listing>>

    @GET("odisha/categories")
    suspend fun getCategories(): Response<ApiResponse<List<Category>>>

    @GET("odisha/locations/districts")
    suspend fun getDistricts(): Response<ApiResponse<List<District>>>

    @GET("odisha/locations/institutions")
    suspend fun getInstitutions(): Response<ApiResponse<List<Institution>>>

    @POST("odisha/favorites")
    suspend fun toggleFavorite(
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, Any>>>

    @GET("odisha/conversations")
    suspend fun getConversations(): Response<ApiResponse<List<Conversation>>>

    @GET("odisha/conversations/{id}/messages")
    suspend fun getMessages(
        @Path("id") conversationId: String
    ): Response<ApiResponse<List<ChatMessage>>>

    @POST("odisha/conversations/messages")
    suspend fun sendMessage(
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, Any>>>

    @POST("odisha/verification/submit")
    suspend fun submitVerification(
        @Body body: Map<String, String>
    ): Response<ApiResponse<Map<String, Any>>>

    // --- E-Commerce Cart & Checkout APIs ---
    @GET("odisha/cart")
    suspend fun getCart(): Response<ApiResponse<CartSummary>>

    @POST("odisha/cart/items")
    suspend fun addToCart(
        @Body body: Map<String, Any>
    ): Response<ApiResponse<CartSummary>>

    @PATCH("odisha/cart/items/{itemId}")
    suspend fun updateCartQuantity(
        @Path("itemId") itemId: String,
        @Body body: Map<String, Int>
    ): Response<ApiResponse<CartSummary>>

    @DELETE("odisha/cart/items/{itemId}")
    suspend fun removeFromCart(
        @Path("itemId") itemId: String
    ): Response<ApiResponse<CartSummary>>

    // --- Delivery Addresses ---
    @GET("auth/addresses")
    suspend fun getAddresses(): Response<ApiResponse<List<DeliveryAddress>>>

    @POST("auth/addresses")
    suspend fun createAddress(
        @Body body: DeliveryAddress
    ): Response<ApiResponse<DeliveryAddress>>

    // --- Orders & Lifecycle ---
    @POST("odisha/orders/checkout")
    suspend fun createOrder(
        @Body body: Map<String, Any>
    ): Response<ApiResponse<Order>>

    @GET("odisha/orders")
    suspend fun getOrders(): Response<ApiResponse<List<Order>>>

    @GET("odisha/orders/{orderId}")
    suspend fun getOrderDetails(
        @Path("orderId") orderId: String
    ): Response<ApiResponse<Order>>

    @POST("odisha/orders/{orderId}/cancel")
    suspend fun cancelOrder(
        @Path("orderId") orderId: String,
        @Body body: Map<String, String>
    ): Response<ApiResponse<Order>>

    // --- Returns & Refunds ---
    @POST("odisha/orders/{orderId}/return")
    suspend fun submitReturnRequest(
        @Path("orderId") orderId: String,
        @Body body: Map<String, Any>
    ): Response<ApiResponse<ReturnRequestDto>>
}

