package com.mad.medicare.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mad.medicare.core.data.repository.MediCareRepositoryImpl
import com.mad.medicare.core.model.*
import com.mad.medicare.core.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MediCareViewModel : ViewModel() {
    private val repository = MediCareRepositoryImpl()

    private val getProductsUseCase = GetProductsUseCase(repository)
    private val getProductDetailUseCase = GetProductDetailUseCase(repository)
    private val manageCartUseCase = ManageCartUseCase(repository)
    private val manageAuthUseCase = ManageAuthUseCase(repository)
    private val managePrescriptionUseCase = ManagePrescriptionUseCase(repository)
    private val manageOrderUseCase = ManageOrderUseCase(repository)
    private val getHealthInfoUseCase = GetHealthInfoUseCase(repository)

    // UI States
    val currentUser = manageAuthUseCase.currentUser
    val products = getProductsUseCase()
    val cartItems = manageCartUseCase.cartItems
    val prescriptions = managePrescriptionUseCase.prescriptions
    val orders = manageOrderUseCase.orders
    val articles = getHealthInfoUseCase.articles
    val faqs = getHealthInfoUseCase.faqs
    val promotions = getHealthInfoUseCase.promotions

    // Selected category filter
    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()

    // Search query filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered products
    val filteredProducts: StateFlow<List<Product>> = combine(products, _selectedCategory, _searchQuery) { prods, cat, query ->
        prods.filter { prod ->
            val matchesCat = cat == null || prod.category == cat
            val matchesQuery = query.isBlank() || prod.name.contains(query, ignoreCase = true) || prod.brand.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart total calculation
    val cartSubtotal: StateFlow<Double> = cartItems.map { items ->
        items.sumOf { it.totalPrice }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val deliveryFee: StateFlow<Double> = cartSubtotal.map { subtotal ->
        if (subtotal > 5000.0 || subtotal == 0.0) 0.0 else 350.0 // Free delivery over Rs. 5000 in Sri Lanka
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 350.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, deliveryFee) { sub, del -> sub + del }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Actions
    fun setCategory(category: ProductCategory?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun login(emailOrPhone: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = manageAuthUseCase.login(emailOrPhone, pass)
            if (result.isSuccess) onResult(true, null) else onResult(false, result.exceptionOrNull()?.message)
        }
    }

    fun register(name: String, email: String, phone: String, pass: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = manageAuthUseCase.register(name, email, phone, pass)
            if (result.isSuccess) onResult(true, null) else onResult(false, result.exceptionOrNull()?.message)
        }
    }

    fun logout() {
        viewModelScope.launch { manageAuthUseCase.logout() }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        viewModelScope.launch { manageAuthUseCase.updateProfile(name, email, phone) }
    }

    fun addAddress(address: Address) {
        viewModelScope.launch { manageAuthUseCase.addAddress(address) }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch { manageAuthUseCase.deleteAddress(id) }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch { manageCartUseCase.add(product, quantity) }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch { manageCartUseCase.remove(productId) }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch { manageCartUseCase.update(productId, quantity) }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch { repository.toggleFavorite(productId) }
    }

    fun uploadPrescription(imageUrl: String, onUploaded: (Prescription) -> Unit) {
        viewModelScope.launch {
            val res = managePrescriptionUseCase.upload(imageUrl)
            res.getOrNull()?.let { onUploaded(it) }
        }
    }

    fun verifyPrescription(prescriptionId: String, approved: Boolean, reason: String? = null) {
        viewModelScope.launch { managePrescriptionUseCase.verify(prescriptionId, approved, reason) }
    }

    fun placeOrder(address: Address, paymentMethod: PaymentMethod, prescriptionId: String?, onResult: (Boolean, Order?) -> Unit) {
        viewModelScope.launch {
            val items = cartItems.first()
            val res = manageOrderUseCase.placeOrder(items, address, paymentMethod, prescriptionId)
            if (res.isSuccess) {
                onResult(true, res.getOrNull())
            } else {
                onResult(false, null)
            }
        }
    }

    fun cancelOrder(orderId: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val res = manageOrderUseCase.cancelOrder(orderId)
            if (res.isSuccess) onResult(true, null) else onResult(false, res.exceptionOrNull()?.message)
        }
    }

    fun submitSupportTicket(subject: String, message: String) {
        viewModelScope.launch { getHealthInfoUseCase.submitTicket(subject, message) }
    }

    fun submitFeedback(productId: String, rating: Int, comment: String) {
        viewModelScope.launch { getHealthInfoUseCase.submitFeedback(productId, rating, comment) }
    }
}
