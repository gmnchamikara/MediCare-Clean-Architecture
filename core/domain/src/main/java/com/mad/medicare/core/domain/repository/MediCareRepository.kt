package com.mad.medicare.core.domain.repository

import com.mad.medicare.core.model.*
import kotlinx.coroutines.flow.Flow

interface MediCareRepository {
    // Auth & Profile
    val currentUser: Flow<User?>
    suspend fun login(emailOrPhone: String, password: String): Result<User>
    suspend fun register(name: String, email: String, phone: String, password: String): Result<User>
    suspend fun logout()
    suspend fun updateProfile(name: String, email: String, phone: String): Result<User>
    suspend fun addAddress(address: Address): Result<List<Address>>
    suspend fun deleteAddress(addressId: String): Result<List<Address>>

    // Catalog & Products
    val products: Flow<List<Product>>
    suspend fun getProductById(productId: String): Product?
    suspend fun toggleFavorite(productId: String): Result<Boolean>

    // Cart
    val cartItems: Flow<List<CartItem>>
    suspend fun addToCart(product: Product, quantity: Int = 1)
    suspend fun removeFromCart(productId: String)
    suspend fun updateQuantity(productId: String, quantity: Int)
    suspend fun clearCart()

    // Prescription
    val prescriptions: Flow<List<Prescription>>
    suspend fun uploadPrescription(imageUrl: String): Result<Prescription>
    suspend fun verifyPrescription(prescriptionId: String, approved: Boolean, reason: String? = null)

    // Orders
    val orders: Flow<List<Order>>
    suspend fun placeOrder(
        items: List<CartItem>,
        deliveryAddress: Address,
        paymentMethod: PaymentMethod,
        prescriptionId: String?
    ): Result<Order>
    suspend fun cancelOrder(orderId: String): Result<Unit>

    // Healthcare Info & Support
    val articles: Flow<List<HealthArticle>>
    val faqs: Flow<List<FaqItem>>
    val promotions: Flow<List<Promotion>>
    suspend fun submitSupportTicket(subject: String, message: String): Result<Unit>
    suspend fun submitFeedback(productId: String, rating: Int, comment: String): Result<Unit>
}
