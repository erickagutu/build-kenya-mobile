package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BrandId
import com.example.data.CartItem
import com.example.data.CatalogData
import com.example.data.CatalogRepository
import com.example.data.CategoryId
import com.example.data.MockCatalogRepository
import com.example.data.Product
import com.example.data.QuoteLineItem
import com.example.data.ShopFilters
import com.example.data.SortOption
import com.example.data.StockStatus
import com.example.data.SubmittedQuote
import com.example.data.UiState
import com.example.ui.util.isNetworkConnected
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CartUiState(
    val items: List<CartItem> = emptyList()
) {
    val totalItemCount: Int get() = items.sumOf { it.quantity }
    val lineCount: Int get() = items.size
    val baseSubtotal: Double get() = items.sumOf { it.baseLineTotal }
    val totalSavings: Double get() = items.sumOf { it.lineSavings }
    val estimatedTotal: Double get() = items.sumOf { it.lineTotal }
}

data class QuoteFormState(
    val fullName: String = "",
    val company: String = "",
    val phone: String = "",
    val email: String = "",
    val deliveryLocation: String = "",
    val requiredDate: String = "",
    val items: List<QuoteLineItem> = listOf(QuoteLineItem(id = UUID.randomUUID().toString())),
    val notes: String = "",
    val attachmentName: String? = null,
    val attachmentUriString: String? = null,
    val errors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val submittedQuote: SubmittedQuote? = null
)

data class EnquiryFormState(
    val name: String = "",
    val contact: String = "",
    val subject: String = "General Enquiry",
    val message: String = "",
    val errors: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val confirmationRef: String? = null
)

class BuildKenyaViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Repository boundary — swap MockCatalogRepository for a Retrofit implementation later
    private val repository: CatalogRepository = MockCatalogRepository()

    private val _catalogState = MutableStateFlow<UiState<CatalogData>>(UiState.Loading)
    val catalogState: StateFlow<UiState<CatalogData>> = _catalogState.asStateFlow()

    private val _shopFilters = MutableStateFlow(ShopFilters())
    val shopFilters: StateFlow<ShopFilters> = _shopFilters.asStateFlow()

    private val _cartState = MutableStateFlow(CartUiState())
    val cartState: StateFlow<CartUiState> = _cartState.asStateFlow()

    private val _quoteForm = MutableStateFlow(QuoteFormState())
    val quoteForm: StateFlow<QuoteFormState> = _quoteForm.asStateFlow()

    private val _enquiryForm = MutableStateFlow(EnquiryFormState())
    val enquiryForm: StateFlow<EnquiryFormState> = _enquiryForm.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        _catalogState,
        _shopFilters
    ) { state, filters ->
        val allProducts = (state as? UiState.Success)?.data?.products.orEmpty()
        applyFiltersAndSort(allProducts, filters)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<Product>> = _catalogState
        .map { (it as? UiState.Success)?.data?.products.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadCatalog()
    }

    fun loadCatalog(forceErrorForDemo: Boolean = false, forceOfflineCheck: Boolean = true) {
        viewModelScope.launch {
            _catalogState.value = UiState.Loading
            if (forceOfflineCheck && !isNetworkConnected(getApplication())) {
                _catalogState.value = UiState.NoInternet
                return@launch
            }
            if (forceErrorForDemo) {
                _catalogState.value = UiState.Error("Unable to load catalogue rates right now. Please retry.")
                return@launch
            }
            repository.fetchCatalog()
                .onSuccess { data -> _catalogState.value = UiState.Success(data) }
                .onFailure { err ->
                    _catalogState.value = UiState.Error(
                        err.message ?: "Something went wrong while loading products."
                    )
                }
        }
    }

    fun findProductById(productId: String): Product? {
        return (_catalogState.value as? UiState.Success)?.data?.products?.firstOrNull { it.id == productId }
    }

    // -------------------------------------------------------------------------
    // Shop Search, Filter & Sort
    // -------------------------------------------------------------------------
    fun updateSearchQuery(query: String) {
        _shopFilters.update { it.copy(query = query) }
    }

    fun toggleCategoryFilter(categoryId: CategoryId) {
        _shopFilters.update { current ->
            val updated = current.selectedCategories.toMutableSet()
            if (!updated.add(categoryId)) updated.remove(categoryId)
            current.copy(selectedCategories = updated)
        }
    }

    fun setSingleCategoryFilter(categoryId: CategoryId?) {
        _shopFilters.update {
            it.copy(
                selectedCategories = if (categoryId == null) emptySet() else setOf(categoryId),
                selectedBrands = emptySet()
            )
        }
    }

    fun setSingleBrandFilter(brandId: BrandId?) {
        _shopFilters.update {
            it.copy(
                selectedBrands = if (brandId == null) emptySet() else setOf(brandId),
                selectedCategories = emptySet()
            )
        }
    }

    fun toggleBrandFilter(brandId: BrandId) {
        _shopFilters.update { current ->
            val updated = current.selectedBrands.toMutableSet()
            if (!updated.add(brandId)) updated.remove(brandId)
            current.copy(selectedBrands = updated)
        }
    }

    fun applyModalFilters(
        categories: Set<CategoryId>,
        brands: Set<BrandId>,
        maxPriceKsh: Double?,
        inStockOnly: Boolean
    ) {
        _shopFilters.update {
            it.copy(
                selectedCategories = categories,
                selectedBrands = brands,
                maxPriceKsh = maxPriceKsh,
                inStockOnly = inStockOnly
            )
        }
    }

    fun updateMaxPriceFilter(maxPrice: Double?) {
        _shopFilters.update { it.copy(maxPriceKsh = maxPrice) }
    }

    fun toggleInStockOnly() {
        _shopFilters.update { it.copy(inStockOnly = !it.inStockOnly) }
    }

    fun updateSortOption(option: SortOption) {
        _shopFilters.update { it.copy(sortOption = option) }
    }

    fun resetShopFilters() {
        _shopFilters.value = ShopFilters()
    }

    private fun applyFiltersAndSort(products: List<Product>, filters: ShopFilters): List<Product> {
        val q = filters.query.trim().lowercase()
        val filtered = products.filter { product ->
            val matchesQuery = q.isEmpty() ||
                product.name.lowercase().contains(q) ||
                product.categoryId.displayName.lowercase().contains(q) ||
                product.brandId.displayName.lowercase().contains(q) ||
                product.description.lowercase().contains(q)
            val matchesCat = filters.selectedCategories.isEmpty() ||
                product.categoryId in filters.selectedCategories
            val matchesBrand = filters.selectedBrands.isEmpty() ||
                product.brandId in filters.selectedBrands
            val matchesPrice = filters.maxPriceKsh == null ||
                product.basePriceKsh <= filters.maxPriceKsh
            val matchesStock = !filters.inStockOnly ||
                product.stockStatus == StockStatus.IN_STOCK ||
                product.stockStatus == StockStatus.LOW_STOCK
            matchesQuery && matchesCat && matchesBrand && matchesPrice && matchesStock
        }
        return when (filters.sortOption) {
            SortOption.FEATURED -> filtered.sortedWith(
                compareByDescending<Product> { it.isFeatured }
                    .thenBy { it.stockStatus == StockStatus.OUT_OF_STOCK }
                    .thenBy { it.name }
            )
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.basePriceKsh }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.basePriceKsh }
            SortOption.NAME_AZ -> filtered.sortedBy { it.name }
        }
    }

    // -------------------------------------------------------------------------
    // Cart Management (Tier-Aware Pricing)
    // -------------------------------------------------------------------------
    fun addToCart(product: Product, quantity: Int = 1) {
        val addQty = quantity.coerceAtLeast(1)
        _cartState.update { state ->
            val existingIndex = state.items.indexOfFirst { it.product.id == product.id }
            val updated = if (existingIndex >= 0) {
                state.items.toMutableList().apply {
                    val existing = this[existingIndex]
                    this[existingIndex] = existing.copy(quantity = existing.quantity + addQty)
                }
            } else {
                state.items + CartItem(product = product, quantity = addQty)
            }
            state.copy(items = updated)
        }
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        _cartState.update { state ->
            if (newQuantity <= 0) {
                state.copy(items = state.items.filterNot { it.product.id == productId })
            } else {
                state.copy(
                    items = state.items.map { item ->
                        if (item.product.id == productId) item.copy(quantity = newQuantity) else item
                    }
                )
            }
        }
    }

    fun removeFromCart(productId: String) {
        _cartState.update { state ->
            state.copy(items = state.items.filterNot { it.product.id == productId })
        }
    }

    fun clearCart() {
        _cartState.value = CartUiState()
    }

    // -------------------------------------------------------------------------
    // Bulk Quote Form
    // -------------------------------------------------------------------------
    fun prefillQuoteWithProduct(product: Product, quantity: Int) {
        val newItem = QuoteLineItem(
            id = UUID.randomUUID().toString(),
            productName = product.name,
            quantity = quantity.coerceAtLeast(1).toString(),
            unit = product.unitPlural
        )
        _quoteForm.update { state ->
            val cleanedExisting = state.items.filter { it.productName.isNotBlank() }
            state.copy(
                items = cleanedExisting + newItem,
                submittedQuote = null,
                errors = state.errors - "items"
            )
        }
    }

    fun updateQuoteField(
        fullName: String? = null,
        company: String? = null,
        phone: String? = null,
        email: String? = null,
        deliveryLocation: String? = null,
        requiredDate: String? = null,
        notes: String? = null
    ) {
        _quoteForm.update { s ->
            s.copy(
                fullName = fullName ?: s.fullName,
                company = company ?: s.company,
                phone = phone ?: s.phone,
                email = email ?: s.email,
                deliveryLocation = deliveryLocation ?: s.deliveryLocation,
                requiredDate = requiredDate ?: s.requiredDate,
                notes = notes ?: s.notes,
                errors = s.errors.toMutableMap().apply {
                    if (fullName != null) remove("fullName")
                    if (phone != null) remove("phone")
                    if (email != null) remove("email")
                    if (deliveryLocation != null) remove("deliveryLocation")
                    if (requiredDate != null) remove("requiredDate")
                }
            )
        }
    }

    fun addQuoteLineItem() {
        _quoteForm.update { s ->
            s.copy(items = s.items + QuoteLineItem(id = UUID.randomUUID().toString()))
        }
    }

    fun removeQuoteLineItem(id: String) {
        _quoteForm.update { s ->
            if (s.items.size <= 1) s else s.copy(items = s.items.filterNot { it.id == id })
        }
    }

    fun updateQuoteLineItem(
        id: String,
        productName: String? = null,
        quantity: String? = null,
        unit: String? = null
    ) {
        _quoteForm.update { s ->
            s.copy(
                items = s.items.map { item ->
                    if (item.id == id) {
                        item.copy(
                            productName = productName ?: item.productName,
                            quantity = quantity?.filter { it.isDigit() } ?: item.quantity,
                            unit = unit ?: item.unit
                        )
                    } else item
                },
                errors = s.errors - "items"
            )
        }
    }

    fun setQuoteAttachment(name: String?, uriString: String?) {
        _quoteForm.update { it.copy(attachmentName = name, attachmentUriString = uriString) }
    }

    fun submitQuote() {
        val form = _quoteForm.value
        val errors = mutableMapOf<String, String>()
        if (form.fullName.trim().length < 2) {
            errors["fullName"] = "Enter your full name"
        }
        val cleanPhone = form.phone.filter { it.isDigit() || it == '+' }
        if (cleanPhone.length < 9) {
            errors["phone"] = "Enter a valid Kenyan phone number"
        }
        val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        if (!emailRegex.matches(form.email.trim())) {
            errors["email"] = "Enter a valid email address"
        }
        if (form.deliveryLocation.trim().length < 3) {
            errors["deliveryLocation"] = "Specify town, estate, or site location"
        }
        if (form.requiredDate.isBlank()) {
            errors["requiredDate"] = "Select your required delivery date"
        }
        val validItems = form.items.filter {
            it.productName.isNotBlank() && (it.quantity.toIntOrNull() ?: 0) > 0
        }
        if (validItems.isEmpty()) {
            errors["items"] = "Add at least one material with a valid quantity"
        }

        if (errors.isNotEmpty()) {
            _quoteForm.update { it.copy(errors = errors, submitError = null) }
            return
        }

        viewModelScope.launch {
            _quoteForm.update { it.copy(isSubmitting = true, submitError = null) }
            repository.submitQuoteRequest(
                fullName = form.fullName,
                company = form.company,
                phone = form.phone,
                email = form.email,
                deliveryLocation = form.deliveryLocation,
                requiredDate = form.requiredDate,
                items = validItems,
                notes = form.notes,
                attachmentName = form.attachmentName
            ).onSuccess { submitted ->
                _quoteForm.update { it.copy(isSubmitting = false, submittedQuote = submitted) }
            }.onFailure { err ->
                _quoteForm.update {
                    it.copy(
                        isSubmitting = false,
                        submitError = err.message ?: "Could not submit quote request."
                    )
                }
            }
        }
    }

    fun startNewQuote() {
        _quoteForm.value = QuoteFormState()
    }

    // -------------------------------------------------------------------------
    // Contact Enquiry Form
    // -------------------------------------------------------------------------
    fun updateEnquiryField(
        name: String? = null,
        contact: String? = null,
        subject: String? = null,
        message: String? = null
    ) {
        _enquiryForm.update { s ->
            s.copy(
                name = name ?: s.name,
                contact = contact ?: s.contact,
                subject = subject ?: s.subject,
                message = message ?: s.message,
                errors = s.errors.toMutableMap().apply {
                    if (name != null) remove("name")
                    if (contact != null) remove("contact")
                    if (message != null) remove("message")
                }
            )
        }
    }

    fun submitEnquiry() {
        val form = _enquiryForm.value
        val errors = mutableMapOf<String, String>()
        if (form.name.trim().length < 2) errors["name"] = "Please enter your name"
        if (form.contact.trim().length < 6) errors["contact"] = "Enter phone number or email"
        if (form.message.trim().length < 10) errors["message"] = "Write a brief message (min 10 characters)"

        if (errors.isNotEmpty()) {
            _enquiryForm.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _enquiryForm.update { it.copy(isSubmitting = true) }
            repository.submitEnquiry(form.name, form.contact, form.subject, form.message)
                .onSuccess { ref ->
                    _enquiryForm.value = EnquiryFormState(confirmationRef = ref)
                }
                .onFailure {
                    _enquiryForm.update { it.copy(isSubmitting = false) }
                }
        }
    }

    fun dismissEnquiryConfirmation() {
        _enquiryForm.update { it.copy(confirmationRef = null) }
    }
}
