package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.DealerEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SaleWithItems
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.InvoiceSettings
import com.example.data.preferences.PosAppSettings
import com.example.data.preferences.PosPreferences
import com.example.data.repository.CartLineRequest
import com.example.data.repository.InsufficientStockException
import com.example.data.repository.PosRepository
import com.example.util.Formatters
import com.example.util.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.max

enum class MainTab {
    POS,
    PRODUCTS,
    STOCK,
    REPORTS,
    EXPENSES,
}

enum class PriceMode(val key: String) {
    RETAIL("retail"),
    CUSTOM("custom"),
}

enum class PaymentStatus(val key: String) {
    PAID("PAID"),
    UNPAID("UNPAID"),
}

data class CartItem(
    val productId: Long,
    val productName: String,
    val brand: String,
    val category: String,
    val costPrice: Double,
    val retailPrice: Double,
    val unitPriceText: String,
    val priceMode: PriceMode,
    val quantity: Int,
    val quantityText: String,
    val maxStock: Int,
) {
    val unitPrice: Double
        get() = max(0.0, Formatters.safeDouble(unitPriceText))

    val lineTotal: Double
        get() = unitPrice * quantity
}

data class ProductFormState(
    val editId: Long? = null,
    val nameLang: AppLanguage = AppLanguage.BN,
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val barcode: String = "",
    val imagePath: String? = null,
    val isUploadingImage: Boolean = false,
    val costPrice: String = "",
    val sellingPrice: String = "",
    val stock: String = "0",
)

data class ProductSalesRow(
    val productId: Long,
    val productName: String,
    val brand: String,
    val category: String,
    val qtySold: Int,
    val totalRevenue: Double,
    val totalProfit: Double,
)

data class ReportData(
    val fromDate: String,
    val toDate: String,
    val totalSales: Double,
    val grossProfit: Double,
    val totalExpenses: Double,
    val netProfit: Double,
    val salesCount: Int,
    val sales: List<SaleWithItems>,
    val productSales: List<ProductSalesRow>,
    val expenses: List<ExpenseEntity>,
)

data class StockSummary(
    val totalProducts: Int = 0,
    val totalUnits: Int = 0,
    val totalCostValue: Double = 0.0,
    val lowStockCount: Int = 0,
)

class PosViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PosRepository

    init {
        val db = AppDatabase.getInstance(application)
        val prefs = PosPreferences(application)
        repository = PosRepository(application, db, prefs)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val settings: StateFlow<PosAppSettings> = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PosAppSettings(),
    )

    val allProducts: StateFlow<List<ProductEntity>> = repository.productsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val allSales: StateFlow<List<SaleWithItems>> = repository.salesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.expensesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val allDealers: StateFlow<List<DealerEntity>> = repository.dealersFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _selectedTab = MutableStateFlow(MainTab.POS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    // POS State
    private val _posBrandFilter = MutableStateFlow<String?>(null)
    val posBrandFilter: StateFlow<String?> = _posBrandFilter.asStateFlow()

    private val _posCategoryFilter = MutableStateFlow<String?>(null)
    val posCategoryFilter: StateFlow<String?> = _posCategoryFilter.asStateFlow()

    private val _posSearchQuery = MutableStateFlow("")
    val posSearchQuery: StateFlow<String> = _posSearchQuery.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _customerName = MutableStateFlow("")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _paymentStatus = MutableStateFlow(PaymentStatus.PAID)
    val paymentStatus: StateFlow<PaymentStatus> = _paymentStatus.asStateFlow()

    // Product Form & Search State
    private val _productForm = MutableStateFlow(ProductFormState())
    val productForm: StateFlow<ProductFormState> = _productForm.asStateFlow()

    private val _productsSearch = MutableStateFlow("")
    val productsSearch: StateFlow<String> = _productsSearch.asStateFlow()

    // Stock State
    private val _stockSearch = MutableStateFlow("")
    val stockSearch: StateFlow<String> = _stockSearch.asStateFlow()

    private val _lowStockOnly = MutableStateFlow(false)
    val lowStockOnly: StateFlow<Boolean> = _lowStockOnly.asStateFlow()

    private val _stockAddInputs = MutableStateFlow<Map<Long, String>>(emptyMap())
    val stockAddInputs: StateFlow<Map<Long, String>> = _stockAddInputs.asStateFlow()

    // Reports State
    private val todayKey: String = Formatters.formatDateKey(System.currentTimeMillis())
    private val sevenDaysAgoKey: String = run {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        Formatters.formatDateKey(cal.timeInMillis)
    }

    private val _reportFromInput = MutableStateFlow(sevenDaysAgoKey)
    val reportFromInput: StateFlow<String> = _reportFromInput.asStateFlow()

    private val _reportToInput = MutableStateFlow(todayKey)
    val reportToInput: StateFlow<String> = _reportToInput.asStateFlow()

    private val _appliedReportRange = MutableStateFlow(sevenDaysAgoKey to todayKey)

    // Expenses State
    private val _expenseCategory = MutableStateFlow("")
    val expenseCategory: StateFlow<String> = _expenseCategory.asStateFlow()

    private val _expenseDescription = MutableStateFlow("")
    val expenseDescription: StateFlow<String> = _expenseDescription.asStateFlow()

    private val _expenseAmount = MutableStateFlow("")
    val expenseAmount: StateFlow<String> = _expenseAmount.asStateFlow()

    // Modals State
    private val _showDealersModal = MutableStateFlow(false)
    val showDealersModal: StateFlow<Boolean> = _showDealersModal.asStateFlow()

    private val _showSettingsModal = MutableStateFlow(false)
    val showSettingsModal: StateFlow<Boolean> = _showSettingsModal.asStateFlow()

    private val _activeInvoice = MutableStateFlow<SaleWithItems?>(null)
    val activeInvoice: StateFlow<SaleWithItems?> = _activeInvoice.asStateFlow()

    private val _zoomImageRef = MutableStateFlow<String?>(null)
    val zoomImageRef: StateFlow<String?> = _zoomImageRef.asStateFlow()

    private val _dealerSearch = MutableStateFlow("")
    val dealerSearch: StateFlow<String> = _dealerSearch.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Derived Flows
    val availableBrands: StateFlow<List<String>> = combine(settings, allProducts) { s, prods ->
        (s.brands + prods.map { it.brand })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val availableCategories: StateFlow<List<String>> = combine(settings, allProducts) { s, prods ->
        (s.categories + prods.map { it.category })
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val posProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _posBrandFilter,
        _posCategoryFilter,
        _posSearchQuery,
    ) { products, brand, category, query ->
        val q = query.trim().lowercase()
        products.filter { p ->
            p.stock > 0 &&
                (brand == null || p.brand.equals(brand, ignoreCase = true)) &&
                (category == null || p.category.equals(category, ignoreCase = true)) &&
                (q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.brand.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.barcode.lowercase().contains(q) ||
                    p.id.toString().contains(q))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredProductsList: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _productsSearch,
    ) { products, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) products
        else products.filter { p ->
            p.name.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                p.barcode.lowercase().contains(q) ||
                p.id.toString().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stockSummary: StateFlow<StockSummary> = combine(allProducts) { (products) ->
        StockSummary(
            totalProducts = products.size,
            totalUnits = products.sumOf { max(0, it.stock) },
            totalCostValue = products.sumOf { max(0, it.stock) * max(0.0, it.costPrice) },
            lowStockCount = products.count { it.stock <= 5 },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StockSummary())

    val filteredStockProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _stockSearch,
        _lowStockOnly,
    ) { products, query, lowOnly ->
        val q = query.trim().lowercase()
        products.filter { p ->
            (!lowOnly || p.stock <= 5) &&
                (q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.brand.lowercase().contains(q) ||
                    p.category.lowercase().contains(q) ||
                    p.barcode.lowercase().contains(q))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val reportData: StateFlow<ReportData> = combine(
        allSales,
        allExpenses,
        _appliedReportRange,
    ) { sales, expenses, (fromRaw, toRaw) ->
        val from = minOf(fromRaw, toRaw)
        val to = maxOf(fromRaw, toRaw)
        val filteredSales = sales.filter { it.sale.dateKey in from..to }
        val filteredExpenses = expenses.filter { it.dateKey in from..to }

        val totalSales = filteredSales.sumOf { it.sale.totalAmount }
        val grossProfit = filteredSales.sumOf { it.sale.totalProfit }
        val totalExpenses = filteredExpenses.sumOf { it.amount }
        val netProfit = grossProfit - totalExpenses

        val productMap = linkedMapOf<Long, ProductSalesRow>()
        for (saleWithItems in filteredSales) {
            for (item in saleWithItems.items) {
                val existing = productMap[item.productId]
                productMap[item.productId] = if (existing == null) {
                    ProductSalesRow(
                        productId = item.productId,
                        productName = item.productName,
                        brand = item.brand,
                        category = item.category,
                        qtySold = item.quantity,
                        totalRevenue = item.lineTotal,
                        totalProfit = item.lineProfit,
                    )
                } else {
                    existing.copy(
                        qtySold = existing.qtySold + item.quantity,
                        totalRevenue = existing.totalRevenue + item.lineTotal,
                        totalProfit = existing.totalProfit + item.lineProfit,
                    )
                }
            }
        }

        ReportData(
            fromDate = from,
            toDate = to,
            totalSales = totalSales,
            grossProfit = grossProfit,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            salesCount = filteredSales.size,
            sales = filteredSales,
            productSales = productMap.values.sortedByDescending { it.totalRevenue },
            expenses = filteredExpenses,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ReportData(
            fromDate = sevenDaysAgoKey,
            toDate = todayKey,
            totalSales = 0.0,
            grossProfit = 0.0,
            totalExpenses = 0.0,
            netProfit = 0.0,
            salesCount = 0,
            sales = emptyList(),
            productSales = emptyList(),
            expenses = emptyList(),
        ),
    )

    val filteredDealers: StateFlow<List<DealerEntity>> = combine(
        allDealers,
        _dealerSearch,
    ) { dealers, query ->
        val q = query.trim().lowercase()
        if (q.isEmpty()) dealers
        else dealers.filter { d ->
            d.name.lowercase().contains(q) ||
                d.phone.lowercase().contains(q) ||
                d.shopName.lowercase().contains(q) ||
                d.address.lowercase().contains(q) ||
                d.notes.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Navigation & Theme/Language Actions
    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun toggleLanguage() {
        val next = if (settings.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        viewModelScope.launch { repository.setLanguage(next) }
    }

    fun toggleDarkTheme() {
        val next = !settings.value.isDarkTheme
        viewModelScope.launch { repository.setDarkTheme(next) }
    }

    // POS Actions
    fun setPosBrandFilter(brand: String?) {
        _posBrandFilter.value = brand
    }

    fun setPosCategoryFilter(category: String?) {
        _posCategoryFilter.value = category
    }

    fun setPosSearchQuery(query: String) {
        _posSearchQuery.value = query
    }

    fun setCustomerName(name: String) {
        _customerName.value = name
    }

    fun setPaymentStatus(status: PaymentStatus) {
        _paymentStatus.value = status
    }

    fun addProductToCart(product: ProductEntity) {
        val strings = stringsFor(settings.value.language)
        if (product.stock <= 0) {
            emitMessage("${strings.insufficientStockMsg} (${product.name})")
            return
        }
        val current = _cartItems.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.productId == product.id }
        if (existingIdx >= 0) {
            val existing = current[existingIdx]
            if (existing.quantity + 1 > product.stock) {
                emitMessage("${strings.insufficientStockMsg} (${product.name}: ${product.stock})")
                return
            }
            val newQty = existing.quantity + 1
            current[existingIdx] = existing.copy(
                quantity = newQty,
                quantityText = newQty.toString(),
                maxStock = product.stock,
            )
        } else {
            val priceStr = formatEditablePrice(product.sellingPrice)
            current.add(
                CartItem(
                    productId = product.id,
                    productName = product.name,
                    brand = product.brand,
                    category = product.category,
                    costPrice = product.costPrice,
                    retailPrice = product.sellingPrice,
                    unitPriceText = priceStr,
                    priceMode = PriceMode.RETAIL,
                    quantity = 1,
                    quantityText = "1",
                    maxStock = product.stock,
                )
            )
        }
        _cartItems.value = current
    }

    fun setCartItemPriceMode(productId: Long, mode: PriceMode) {
        _cartItems.update { list ->
            list.map { item ->
                if (item.productId != productId) item
                else if (mode == PriceMode.RETAIL) {
                    item.copy(
                        priceMode = PriceMode.RETAIL,
                        unitPriceText = formatEditablePrice(item.retailPrice),
                    )
                } else {
                    item.copy(priceMode = PriceMode.CUSTOM)
                }
            }
        }
    }

    fun updateCartItemUnitPrice(productId: Long, priceText: String) {
        _cartItems.update { list ->
            list.map { item ->
                if (item.productId != productId) item
                else item.copy(
                    priceMode = PriceMode.CUSTOM,
                    unitPriceText = priceText,
                )
            }
        }
    }

    fun incrementCartItemQty(productId: Long) {
        val strings = stringsFor(settings.value.language)
        val latestProducts = allProducts.value.associateBy { it.id }
        _cartItems.update { list ->
            list.map { item ->
                if (item.productId != productId) item
                else {
                    val liveMax = latestProducts[productId]?.stock ?: item.maxStock
                    if (item.quantity + 1 > liveMax) {
                        emitMessage("${strings.insufficientStockMsg} (${item.productName}: $liveMax)")
                        item.copy(maxStock = liveMax)
                    } else {
                        val next = item.quantity + 1
                        item.copy(
                            quantity = next,
                            quantityText = next.toString(),
                            maxStock = liveMax,
                        )
                    }
                }
            }
        }
    }

    fun decrementCartItemQty(productId: Long) {
        _cartItems.update { list ->
            list.map { item ->
                if (item.productId != productId) item
                else {
                    val next = (item.quantity - 1).coerceAtLeast(1)
                    item.copy(quantity = next, quantityText = next.toString())
                }
            }
        }
    }

    fun updateCartItemQtyInput(productId: Long, raw: String) {
        val strings = stringsFor(settings.value.language)
        val latestProducts = allProducts.value.associateBy { it.id }
        val digitsOnly = raw.filter { it.isDigit() }
        _cartItems.update { list ->
            list.map { item ->
                if (item.productId != productId) item
                else {
                    val liveMax = max(1, latestProducts[productId]?.stock ?: item.maxStock)
                    if (digitsOnly.isEmpty()) {
                        item.copy(quantityText = "", quantity = 1, maxStock = liveMax)
                    } else {
                        val parsed = digitsOnly.toIntOrNull() ?: 1
                        if (parsed > liveMax) {
                            emitMessage("${strings.insufficientStockMsg} (${item.productName}: $liveMax)")
                        }
                        val clamped = parsed.coerceIn(1, liveMax)
                        item.copy(
                            quantity = clamped,
                            quantityText = if (parsed > liveMax) clamped.toString() else digitsOnly,
                            maxStock = liveMax,
                        )
                    }
                }
            }
        }
    }

    fun removeCartItem(productId: Long) {
        _cartItems.update { list -> list.filterNot { it.productId == productId } }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _customerName.value = ""
        _paymentStatus.value = PaymentStatus.PAID
    }

    fun completeSale() {
        val strings = stringsFor(settings.value.language)
        val items = _cartItems.value
        if (items.isEmpty()) return

        viewModelScope.launch {
            try {
                val lines = items.map { item ->
                    CartLineRequest(
                        productId = item.productId,
                        productName = item.productName,
                        brand = item.brand,
                        category = item.category,
                        quantity = item.quantity.coerceAtLeast(1),
                        costPrice = item.costPrice,
                        retailPrice = item.retailPrice,
                        unitPrice = item.unitPrice,
                        priceMode = item.priceMode.key,
                    )
                }
                val completed = repository.completeSale(
                    customerName = _customerName.value,
                    paymentStatus = _paymentStatus.value.key,
                    lines = lines,
                )
                clearCart()
                emitMessage(strings.saleCompletedMsg)
                if (settings.value.invoiceSettings.showAfterSale) {
                    _activeInvoice.value = completed
                }
            } catch (e: InsufficientStockException) {
                emitMessage("${strings.insufficientStockMsg} (${e.productName})")
            } catch (_: Exception) {
                emitMessage(strings.insufficientStockMsg)
            }
        }
    }

    // Product Form Actions
    fun updateProductForm(transform: (ProductFormState) -> ProductFormState) {
        _productForm.update(transform)
    }

    fun editProduct(product: ProductEntity) {
        _productForm.value = ProductFormState(
            editId = product.id,
            nameLang = AppLanguage.fromCode(product.nameLang),
            name = product.name,
            brand = product.brand,
            category = product.category,
            barcode = product.barcode,
            imagePath = product.imagePath,
            isUploadingImage = false,
            costPrice = formatEditablePrice(product.costPrice),
            sellingPrice = formatEditablePrice(product.sellingPrice),
            stock = product.stock.toString(),
        )
    }

    fun clearProductForm() {
        _productForm.value = ProductFormState(
            nameLang = settings.value.language,
        )
    }

    fun onProductImagePicked(uri: Uri) {
        _productForm.update { it.copy(isUploadingImage = true) }
        viewModelScope.launch {
            try {
                val savedPath = repository.compressAndSaveProductImage(uri)
                _productForm.update {
                    it.copy(imagePath = savedPath, isUploadingImage = false)
                }
            } catch (_: Exception) {
                _productForm.update { it.copy(isUploadingImage = false) }
            }
        }
    }

    fun removeProductImage() {
        _productForm.update { it.copy(imagePath = null) }
    }

    fun saveProductForm(): Boolean {
        val strings = stringsFor(settings.value.language)
        val form = _productForm.value
        if (form.isUploadingImage) return false

        val cleanName = form.name.trim()
        val cleanBrand = form.brand.trim()
        val cleanCategory = form.category.trim()
        val cost = form.costPrice.trim().toDoubleOrNull()
        val sell = form.sellingPrice.trim().toDoubleOrNull()
        val stockQty = form.stock.trim().toIntOrNull()

        if (cleanName.isEmpty() || cleanBrand.isEmpty() || cleanCategory.isEmpty() ||
            cost == null || cost < 0.0 ||
            sell == null || sell < 0.0 ||
            stockQty == null || stockQty < 0
        ) {
            emitMessage(strings.validationProductMsg)
            return false
        }

        viewModelScope.launch {
            repository.saveProduct(
                ProductEntity(
                    id = form.editId ?: 0L,
                    name = cleanName,
                    nameLang = form.nameLang.code,
                    brand = cleanBrand,
                    category = cleanCategory,
                    barcode = form.barcode.trim(),
                    imagePath = form.imagePath,
                    costPrice = cost,
                    sellingPrice = sell,
                    stock = stockQty,
                )
            )
            clearProductForm()
            emitMessage(strings.productSavedMsg)
        }
        return true
    }

    fun deleteProduct(productId: Long) {
        val strings = stringsFor(settings.value.language)
        viewModelScope.launch {
            repository.deleteProduct(productId)
            if (_productForm.value.editId == productId) {
                clearProductForm()
            }
            emitMessage(strings.productDeletedMsg)
        }
    }

    fun setProductsSearch(query: String) {
        _productsSearch.value = query
    }

    // Stock Actions
    fun setStockSearch(query: String) {
        _stockSearch.value = query
    }

    fun toggleLowStockOnly() {
        _lowStockOnly.update { !it }
    }

    fun setLowStockOnly(value: Boolean) {
        _lowStockOnly.value = value
    }

    fun setStockAddInput(productId: Long, value: String) {
        val digits = value.filter { it.isDigit() }
        _stockAddInputs.update { it + (productId to digits) }
    }

    fun addStock(productId: Long) {
        val strings = stringsFor(settings.value.language)
        val raw = _stockAddInputs.value[productId] ?: "1"
        val qty = (raw.toIntOrNull() ?: 1).coerceAtLeast(1)
        viewModelScope.launch {
            repository.addStock(productId, qty)
            _stockAddInputs.update { it + (productId to "1") }
            emitMessage(strings.stockAddedMsg)
        }
    }

    // Reports Actions
    fun setReportFromInput(dateKey: String) {
        _reportFromInput.value = dateKey
    }

    fun setReportToInput(dateKey: String) {
        _reportToInput.value = dateKey
    }

    fun applyReportRange() {
        _appliedReportRange.value = _reportFromInput.value to _reportToInput.value
    }

    // Expenses Actions
    fun setExpenseCategory(cat: String) {
        _expenseCategory.value = cat
    }

    fun setExpenseDescription(desc: String) {
        _expenseDescription.value = desc
    }

    fun setExpenseAmount(amount: String) {
        _expenseAmount.value = amount
    }

    fun saveExpense() {
        val strings = stringsFor(settings.value.language)
        val cat = _expenseCategory.value.trim()
        val amount = _expenseAmount.value.trim().toDoubleOrNull()
        if (cat.isEmpty() || amount == null || amount <= 0.0 || amount.isNaN() || amount.isInfinite()) {
            emitMessage(strings.validationExpenseMsg)
            return
        }
        val desc = _expenseDescription.value.trim()
        viewModelScope.launch {
            repository.addExpense(cat, desc, amount)
            _expenseCategory.value = ""
            _expenseDescription.value = ""
            _expenseAmount.value = ""
            emitMessage(strings.expenseSavedMsg)
        }
    }

    fun deleteExpense(id: Long) {
        val strings = stringsFor(settings.value.language)
        viewModelScope.launch {
            repository.deleteExpense(id)
            emitMessage(strings.expenseDeletedMsg)
        }
    }

    // Dealers Actions
    fun openDealersModal() {
        _showDealersModal.value = true
    }

    fun closeDealersModal() {
        _showDealersModal.value = false
    }

    fun setDealerSearch(query: String) {
        _dealerSearch.value = query
    }

    fun saveDealer(dealer: DealerEntity): Boolean {
        val strings = stringsFor(settings.value.language)
        if (dealer.name.trim().isEmpty()) {
            emitMessage(strings.validationDealerMsg)
            return false
        }
        viewModelScope.launch {
            repository.saveDealer(
                dealer.copy(
                    name = dealer.name.trim(),
                    phone = dealer.phone.trim(),
                    shopName = dealer.shopName.trim(),
                    address = dealer.address.trim(),
                    notes = dealer.notes.trim(),
                )
            )
            emitMessage(strings.dealerSavedMsg)
        }
        return true
    }

    fun deleteDealer(id: Long) {
        val strings = stringsFor(settings.value.language)
        viewModelScope.launch {
            repository.deleteDealer(id)
            emitMessage(strings.dealerDeletedMsg)
        }
    }

    // Settings & Catalog Actions
    fun openSettingsModal() {
        _showSettingsModal.value = true
    }

    fun closeSettingsModal() {
        _showSettingsModal.value = false
    }

    fun addBrand(name: String) {
        viewModelScope.launch { repository.addBrand(name) }
    }

    fun renameBrand(oldName: String, newName: String) {
        viewModelScope.launch { repository.renameBrand(oldName, newName) }
    }

    fun deleteBrand(name: String) {
        viewModelScope.launch { repository.deleteBrand(name) }
    }

    fun addCategory(name: String) {
        viewModelScope.launch { repository.addCategory(name) }
    }

    fun renameCategory(oldName: String, newName: String) {
        viewModelScope.launch { repository.renameCategory(oldName, newName) }
    }

    fun deleteCategory(name: String) {
        viewModelScope.launch { repository.deleteCategory(name) }
    }

    fun saveInvoiceSettings(invoiceSettings: InvoiceSettings) {
        val strings = stringsFor(settings.value.language)
        viewModelScope.launch {
            repository.saveInvoiceSettings(invoiceSettings)
            emitMessage(strings.settingsSavedMsg)
        }
    }

    fun resetSampleData() {
        val strings = stringsFor(settings.value.language)
        viewModelScope.launch {
            repository.resetSampleData()
            clearCart()
            clearProductForm()
            emitMessage(strings.sampleDataRestoredMsg)
        }
    }

    // Invoice & Image Viewer
    fun showInvoice(sale: SaleWithItems) {
        _activeInvoice.value = sale
    }

    fun closeInvoice() {
        _activeInvoice.value = null
    }

    fun openImageViewer(imageRef: String) {
        _zoomImageRef.value = imageRef
    }

    fun closeImageViewer() {
        _zoomImageRef.value = null
    }

    private fun emitMessage(message: String) {
        _messages.tryEmit(message)
    }

    private fun formatEditablePrice(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    }
}
