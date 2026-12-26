package com.mad.medicare.core.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val addresses: List<Address> = emptyList(),
    val favoriteProductIds: List<String> = emptyList()
) {
    fun validate(): Boolean = name.isNotBlank() && (email.isNotBlank() || phone.isNotBlank())
}

data class Address(
    val id: String,
    val title: String, // e.g. "Home", "Office"
    val street: String,
    val city: String,
    val district: String,
    val postalCode: String,
    val isDefault: Boolean = false
) {
    fun isValid(): Boolean = street.isNotBlank() && city.isNotBlank() && postalCode.isNotBlank()
}

data class Product(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val brand: String,
    val price: Double, // in LKR
    val stockQuantity: Int,
    val description: String,
    val usageInfo: String,
    val imageUrl: String,
    val requiresPrescription: Boolean = false,
    val rating: Double = 4.8,
    val reviewCount: Int = 24
) {
    fun isInStock(): Boolean = stockQuantity > 0
}

enum class ProductCategory {
    MEDICINES,
    VITAMINS_SUPPLEMENTS,
    MEDICAL_EQUIPMENT,
    SKINCARE,
    PERSONAL_CARE
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val totalPrice: Double
        get() = product.price * quantity
}

enum class PrescriptionStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class Prescription(
    val id: String,
    val userId: String,
    val imageUrl: String,
    val status: PrescriptionStatus = PrescriptionStatus.PENDING,
    val orderId: String? = null,
    val uploadDate: Long = System.currentTimeMillis(),
    val rejectionReason: String? = null
)

enum class OrderStatus {
    ORDER_PLACED,
    PRESCRIPTION_VERIFICATION,
    PROCESSING,
    DISPATCHED,
    DELIVERED,
    CANCELLED
}

data class Order(
    val id: String,
    val userId: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val status: OrderStatus = OrderStatus.ORDER_PLACED,
    val deliveryAddress: Address,
    val paymentMethod: PaymentMethod,
    val prescriptionId: String? = null,
    val orderDate: Long = System.currentTimeMillis(),
    val estimatedDeliveryDate: String = "2-3 Business Days"
) {
    fun canBeCancelled(): Boolean = status == OrderStatus.ORDER_PLACED || status == OrderStatus.PRESCRIPTION_VERIFICATION
}

enum class PaymentMethod {
    CASH_ON_DELIVERY,
    ONLINE_PAYMENT
}

data class HealthArticle(
    val id: String,
    val title: String,
    val category: String,
    val summary: String,
    val content: String,
    val readTime: String,
    val imageUrl: String
)

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String,
    val category: String
)

data class Promotion(
    val id: String,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val promoCode: String,
    val imageUrl: String,
    val expiryDate: String
)

data class SupportTicket(
    val id: String,
    val userId: String,
    val subject: String,
    val message: String,
    val status: String = "Open",
    val date: Long = System.currentTimeMillis()
)

data class ProductFeedback(
    val id: String,
    val productId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val date: Long = System.currentTimeMillis()
)
