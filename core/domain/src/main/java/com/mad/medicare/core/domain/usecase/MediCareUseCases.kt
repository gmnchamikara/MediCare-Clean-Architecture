package com.mad.medicare.core.domain.usecase

import com.mad.medicare.core.model.*
import com.mad.medicare.core.domain.repository.MediCareRepository
import kotlinx.coroutines.flow.Flow

class GetProductsUseCase(private val repository: MediCareRepository) {
    operator fun invoke(): Flow<List<Product>> = repository.products
}

class GetProductDetailUseCase(private val repository: MediCareRepository) {
    suspend operator fun invoke(id: String): Product? = repository.getProductById(id)
}

class ManageCartUseCase(private val repository: MediCareRepository) {
    val cartItems: Flow<List<CartItem>> = repository.cartItems
    suspend fun add(product: Product, quantity: Int = 1) = repository.addToCart(product, quantity)
    suspend fun remove(productId: String) = repository.removeFromCart(productId)
    suspend fun update(productId: String, quantity: Int) = repository.updateQuantity(productId, quantity)
    suspend fun clear() = repository.clearCart()
}

class ManageAuthUseCase(private val repository: MediCareRepository) {
    val currentUser: Flow<User?> = repository.currentUser
    suspend fun login(emailOrPhone: String, pass: String) = repository.login(emailOrPhone, pass)
    suspend fun register(name: String, email: String, phone: String, pass: String) = repository.register(name, email, phone, pass)
    suspend fun logout() = repository.logout()
    suspend fun updateProfile(name: String, email: String, phone: String) = repository.updateProfile(name, email, phone)
    suspend fun addAddress(address: Address) = repository.addAddress(address)
    suspend fun deleteAddress(id: String) = repository.deleteAddress(id)
}

class ManagePrescriptionUseCase(private val repository: MediCareRepository) {
    val prescriptions: Flow<List<Prescription>> = repository.prescriptions
    suspend fun upload(imageUrl: String) = repository.uploadPrescription(imageUrl)
    suspend fun verify(id: String, approved: Boolean, reason: String?) = repository.verifyPrescription(id, approved, reason)
}

class ManageOrderUseCase(private val repository: MediCareRepository) {
    val orders: Flow<List<Order>> = repository.orders
    suspend fun placeOrder(items: List<CartItem>, address: Address, paymentMethod: PaymentMethod, prescriptionId: String?) =
        repository.placeOrder(items, address, paymentMethod, prescriptionId)
    suspend fun cancelOrder(orderId: String) = repository.cancelOrder(orderId)
}

class GetHealthInfoUseCase(private val repository: MediCareRepository) {
    val articles: Flow<List<HealthArticle>> = repository.articles
    val faqs: Flow<List<FaqItem>> = repository.faqs
    val promotions: Flow<List<Promotion>> = repository.promotions
    suspend fun submitTicket(subject: String, message: String) = repository.submitSupportTicket(subject, message)
    suspend fun submitFeedback(productId: String, rating: Int, comment: String) = repository.submitFeedback(productId, rating, comment)
}
