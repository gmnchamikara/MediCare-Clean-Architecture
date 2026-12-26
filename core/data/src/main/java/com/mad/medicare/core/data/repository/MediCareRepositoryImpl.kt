package com.mad.medicare.core.data.repository

import com.mad.medicare.core.model.*
import com.mad.medicare.core.domain.repository.MediCareRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MediCareRepositoryImpl : MediCareRepository {

    private val initialAddresses = listOf(
        Address("addr_1", "Home", "No. 42, Galle Road", "Colombo 03", "Colombo", "00300", true),
        Address("addr_2", "Office", "15th Floor, Parkland, Union Place", "Colombo 02", "Colombo", "00200", false)
    )

    private val _currentUser = MutableStateFlow<User?>(
        User(
            id = "user_123",
            name = "Kasun Perera",
            email = "kasun.perera@gmail.com",
            phone = "+94771234567",
            addresses = initialAddresses,
            favoriteProductIds = listOf("prod_1", "prod_3")
        )
    )
    override val currentUser: Flow<User?> = _currentUser.asStateFlow()

    private val initialProducts = listOf(
        Product(
            id = "prod_1",
            name = "Panadol Extra (500mg)",
            category = ProductCategory.MEDICINES,
            brand = "GSK",
            price = 350.0,
            stockQuantity = 150,
            description = "Effective relief from severe pain including migraine, headache, backache and toothache.",
            usageInfo = "Take 1-2 tablets every 4 to 6 hours as needed. Do not exceed 8 tablets in 24 hours.",
            imageUrl = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_2",
            name = "Amoxicillin 500mg Capsules",
            category = ProductCategory.MEDICINES,
            brand = "CIC Pharmaceuticals",
            price = 1200.0,
            stockQuantity = 80,
            description = "Broad-spectrum antibiotic used to treat bacterial infections.",
            usageInfo = "Take one capsule 3 times daily as prescribed by your physician. Complete full course.",
            imageUrl = "https://images.unsplash.com/photo-1471864190281-a93a3070b6de?w=500",
            requiresPrescription = true
        ),
        Product(
            id = "prod_3",
            name = "Centrum Adults Multivitamin 100s",
            category = ProductCategory.VITAMINS_SUPPLEMENTS,
            brand = "Pfizer",
            price = 6800.0,
            stockQuantity = 45,
            description = "Complete multivitamin with essential micronutrients to support daily energy and immunity.",
            usageInfo = "Take one tablet daily with food.",
            imageUrl = "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_4",
            name = "Vitamin C 1000mg + Zinc",
            category = ProductCategory.VITAMINS_SUPPLEMENTS,
            brand = "Redoxon",
            price = 2400.0,
            stockQuantity = 60,
            description = "High strength immune support effervescent tablets.",
            usageInfo = "Dissolve one tablet in a glass of water daily.",
            imageUrl = "https://images.unsplash.com/photo-1550572017-edd951b55104?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_5",
            name = "Omron Digital Blood Pressure Monitor",
            category = ProductCategory.MEDICAL_EQUIPMENT,
            brand = "Omron Healthcare",
            price = 18500.0,
            stockQuantity = 15,
            description = "Clinically validated upper arm blood pressure monitor with advanced accuracy.",
            usageInfo = "Wrap cuff around upper arm, rest quietly, and press start.",
            imageUrl = "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_6",
            name = "Accu-Chek Instant Glucometer Kit",
            category = ProductCategory.MEDICAL_EQUIPMENT,
            brand = "Roche",
            price = 9500.0,
            stockQuantity = 25,
            description = "Easy blood glucose monitoring system with test strips and lancets.",
            usageInfo = "Insert test strip, apply small blood sample to edge, and read result in 4 seconds.",
            imageUrl = "https://images.unsplash.com/photo-1615485290382-441e4d049cb5?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_7",
            name = "Cetaphil Gentle Skin Cleanser 500ml",
            category = ProductCategory.SKINCARE,
            brand = "Galderma",
            price = 5400.0,
            stockQuantity = 30,
            description = "Soap-free daily facial and body cleanser for sensitive, dry skin.",
            usageInfo = "Apply to skin and gently massage, rinse with water.",
            imageUrl = "https://images.unsplash.com/photo-1608248597359-97424a107873?w=500",
            requiresPrescription = false
        ),
        Product(
            id = "prod_8",
            name = "Sensodyne Rapid Relief Toothpaste",
            category = ProductCategory.PERSONAL_CARE,
            brand = "Haleon",
            price = 1450.0,
            stockQuantity = 110,
            description = "Provides fast relief from tooth sensitivity in 60 days with twice-daily brushing.",
            usageInfo = "Brush twice daily for sensitive teeth.",
            imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=500",
            requiresPrescription = false
        )
    )

    private val _products = MutableStateFlow(initialProducts)
    override val products: Flow<List<Product>> = _products.asStateFlow()

    override suspend fun getProductById(productId: String): Product? {
        return _products.value.find { it.id == productId }
    }

    override suspend fun toggleFavorite(productId: String): Result<Boolean> {
        val user = _currentUser.value ?: return Result.failure(Exception("User not logged in"))
        val favs = user.favoriteProductIds.toMutableList()
        val isFav = if (favs.contains(productId)) {
            favs.remove(productId)
            false
        } else {
            favs.add(productId)
            true
        }
        _currentUser.update { it?.copy(favoriteProductIds = favs) }
        return Result.success(isFav)
    }

    private val _cartItems = MutableStateFlow<List<CartItem>>(
        listOf(CartItem(initialProducts[0], 2), CartItem(initialProducts[2], 1))
    )
    override val cartItems: Flow<List<CartItem>> = _cartItems.asStateFlow()

    override suspend fun addToCart(product: Product, quantity: Int) {
        _cartItems.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map { if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it }
            } else {
                current + CartItem(product, quantity)
            }
        }
    }

    override suspend fun removeFromCart(productId: String) {
        _cartItems.update { current -> current.filter { it.product.id != productId } }
    }

    override suspend fun updateQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(productId)
        } else {
            _cartItems.update { current ->
                current.map { if (it.product.id == productId) it.copy(quantity = quantity) else it }
            }
        }
    }

    override suspend fun clearCart() {
        _cartItems.value = emptyList()
    }

    private val _prescriptions = MutableStateFlow<List<Prescription>>(
        listOf(
            Prescription(
                id = "rx_001",
                userId = "user_123",
                imageUrl = "https://images.unsplash.com/photo-1583912267670-6674a71a6e5b?w=500",
                status = PrescriptionStatus.APPROVED,
                orderId = "ord_001"
            )
        )
    )
    override val prescriptions: Flow<List<Prescription>> = _prescriptions.asStateFlow()

    override suspend fun uploadPrescription(imageUrl: String): Result<Prescription> {
        val user = _currentUser.value ?: return Result.failure(Exception("User not logged in"))
        val newRx = Prescription(
            id = "rx_${System.currentTimeMillis()}",
            userId = user.id,
            imageUrl = imageUrl,
            status = PrescriptionStatus.PENDING
        )
        _prescriptions.update { listOf(newRx) + it }
        return Result.success(newRx)
    }

    override suspend fun verifyPrescription(prescriptionId: String, approved: Boolean, reason: String?) {
        _prescriptions.update { list ->
            list.map {
                if (it.id == prescriptionId) {
                    it.copy(
                        status = if (approved) PrescriptionStatus.APPROVED else PrescriptionStatus.REJECTED,
                        rejectionReason = reason
                    )
                } else it
            }
        }
    }

    private val _orders = MutableStateFlow<List<Order>>(
        listOf(
            Order(
                id = "ord_001",
                userId = "user_123",
                items = listOf(CartItem(initialProducts[1], 1)),
                totalAmount = 1200.0,
                status = OrderStatus.PROCESSING,
                deliveryAddress = initialAddresses[0],
                paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                prescriptionId = "rx_001"
            )
        )
    )
    override val orders: Flow<List<Order>> = _orders.asStateFlow()

    override suspend fun placeOrder(
        items: List<CartItem>,
        deliveryAddress: Address,
        paymentMethod: PaymentMethod,
        prescriptionId: String?
    ): Result<Order> {
        val user = _currentUser.value ?: return Result.failure(Exception("User not logged in"))
        val total = items.sumOf { it.totalPrice }
        val newOrder = Order(
            id = "ORD-${(1000..9999).random()}",
            userId = user.id,
            items = items,
            totalAmount = total,
            status = if (prescriptionId != null) OrderStatus.PRESCRIPTION_VERIFICATION else OrderStatus.ORDER_PLACED,
            deliveryAddress = deliveryAddress,
            paymentMethod = paymentMethod,
            prescriptionId = prescriptionId
        )
        _orders.update { listOf(newOrder) + it }
        clearCart()
        return Result.success(newOrder)
    }

    override suspend fun cancelOrder(orderId: String): Result<Unit> {
        val order = _orders.value.find { it.id == orderId } ?: return Result.failure(Exception("Order not found"))
        if (order.status == OrderStatus.DISPATCHED || order.status == OrderStatus.DELIVERED) {
            return Result.failure(Exception("Cannot cancel order after dispatch."))
        }
        _orders.update { list ->
            list.map { if (it.id == orderId) it.copy(status = OrderStatus.CANCELLED) else it }
        }
        return Result.success(Unit)
    }

    private val _articles = MutableStateFlow(
        listOf(
            HealthArticle(
                id = "art_1",
                title = "Managing Dengue Fever: Prevention & Hydration",
                category = "Public Health",
                summary = "Essential guidelines on recognizing early symptoms of dengue and maintaining proper hydration in Sri Lanka's tropical climate.",
                content = "Dengue fever is a mosquito-borne viral infection. Early detection is critical. Maintain high fluid intake with ORS, coconut water, and soups. Avoid NSAIDs like ibuprofen if dengue is suspected.",
                readTime = "4 min read",
                imageUrl = "https://images.unsplash.com/photo-1584515979956-d9f6e5d09982?w=500"
            ),
            HealthArticle(
                id = "art_2",
                title = "Understanding Hypertension and Blood Pressure Control",
                category = "Cardiology",
                summary = "Tips for monitoring blood pressure at home and keeping your cardiovascular system healthy.",
                content = "High blood pressure is known as the silent killer. Regular monitoring using a digital BP monitor, reducing sodium intake, and walking 30 minutes daily help maintain normal BP levels.",
                readTime = "5 min read",
                imageUrl = "https://images.unsplash.com/photo-1576091160550-2173dba999ef?w=500"
            )
        )
    )
    override val articles: Flow<List<HealthArticle>> = _articles.asStateFlow()

    private val _faqs = MutableStateFlow(
        listOf(
            FaqItem("faq_1", "How do I upload a medical prescription?", "Go to the prescription section or cart during checkout, tap 'Upload Prescription', and attach a clear photo of your doctor's prescription.", "Prescriptions"),
            FaqItem("faq_2", "What are the available delivery options?", "We offer island-wide home delivery (2-3 business days) and free pharmacy pickup at our Colombo flagship branch.", "Delivery"),
            FaqItem("faq_3", "What payment methods are supported?", "We accept Cash on Delivery (COD) and secure online card payments (Visa/Mastercard/LankaPay).", "Payments"),
            FaqItem("faq_4", "Can I cancel my order?", "You can cancel any order before it is dispatched from our pharmacy warehouse.", "Orders")
        )
    )
    override val faqs: Flow<List<FaqItem>> = _faqs.asStateFlow()

    private val _promotions = MutableStateFlow(
        listOf(
            Promotion("promo_1", "Weekend Wellness Fest", "Get 15% off on all Vitamins and Supplements this weekend!", 15, "WELLNESS15", "https://images.unsplash.com/photo-1584017911766-d451b3d0e843?w=500", "Valid till Sunday"),
            Promotion("promo_2", "First Order Special", "Enjoy free delivery and Rs. 500 off on your very first MediCare order.", 10, "MEDICAREFIRST", "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?w=500", "No Expiry")
        )
    )
    override val promotions: Flow<List<Promotion>> = _promotions.asStateFlow()

    override suspend fun login(emailOrPhone: String, password: String): Result<User> {
        val user = _currentUser.value ?: User("user_123", "Kasun Perera", emailOrPhone, emailOrPhone, initialAddresses)
        _currentUser.value = user
        return Result.success(user)
    }

    override suspend fun register(name: String, email: String, phone: String, password: String): Result<User> {
        val newUser = User(id = "user_${System.currentTimeMillis()}", name = name, email = email, phone = phone, addresses = initialAddresses)
        _currentUser.value = newUser
        return Result.success(newUser)
    }

    override suspend fun logout() {
        _currentUser.value = null
    }

    override suspend fun updateProfile(name: String, email: String, phone: String): Result<User> {
        val updated = _currentUser.value?.copy(name = name, email = email, phone = phone) ?: return Result.failure(Exception("No user"))
        _currentUser.value = updated
        return Result.success(updated)
    }

    override suspend fun addAddress(address: Address): Result<List<Address>> {
        val user = _currentUser.value ?: return Result.failure(Exception("No user"))
        val newAddresses = user.addresses + address
        _currentUser.update { it?.copy(addresses = newAddresses) }
        return Result.success(newAddresses)
    }

    override suspend fun deleteAddress(addressId: String): Result<List<Address>> {
        val user = _currentUser.value ?: return Result.failure(Exception("No user"))
        val newAddresses = user.addresses.filter { it.id != addressId }
        _currentUser.update { it?.copy(addresses = newAddresses) }
        return Result.success(newAddresses)
    }

    override suspend fun submitSupportTicket(subject: String, message: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun submitFeedback(productId: String, rating: Int, comment: String): Result<Unit> {
        return Result.success(Unit)
    }
}
