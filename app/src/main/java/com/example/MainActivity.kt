package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.AppLanguage
import com.example.ui.MainTab
import com.example.ui.PosViewModel
import com.example.ui.components.ImageZoomViewerModal
import com.example.ui.modals.DealersModal
import com.example.ui.modals.InvoiceModal
import com.example.ui.modals.SettingsModal
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.PosScreen
import com.example.ui.screens.ProductsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.StockScreen
import com.example.ui.theme.LuckyPosTheme
import com.example.util.Formatters
import com.example.util.PosStrings
import com.example.util.stringsFor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PosViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            LuckyPosTheme(darkTheme = settings.isDarkTheme) {
                LuckyPosApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun LuckyPosApp(viewModel: PosViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lang = settings.language
    val strings = remember(lang) { stringsFor(lang) }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val brands by viewModel.availableBrands.collectAsStateWithLifecycle()
    val categories by viewModel.availableCategories.collectAsStateWithLifecycle()

    val posProducts by viewModel.posProducts.collectAsStateWithLifecycle()
    val posBrandFilter by viewModel.posBrandFilter.collectAsStateWithLifecycle()
    val posCategoryFilter by viewModel.posCategoryFilter.collectAsStateWithLifecycle()
    val posSearchQuery by viewModel.posSearchQuery.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val customerName by viewModel.customerName.collectAsStateWithLifecycle()
    val paymentStatus by viewModel.paymentStatus.collectAsStateWithLifecycle()

    val productForm by viewModel.productForm.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProductsList.collectAsStateWithLifecycle()
    val productsSearch by viewModel.productsSearch.collectAsStateWithLifecycle()

    val stockSummary by viewModel.stockSummary.collectAsStateWithLifecycle()
    val filteredStock by viewModel.filteredStockProducts.collectAsStateWithLifecycle()
    val stockSearch by viewModel.stockSearch.collectAsStateWithLifecycle()
    val lowStockOnly by viewModel.lowStockOnly.collectAsStateWithLifecycle()
    val stockAddInputs by viewModel.stockAddInputs.collectAsStateWithLifecycle()

    val reportFromInput by viewModel.reportFromInput.collectAsStateWithLifecycle()
    val reportToInput by viewModel.reportToInput.collectAsStateWithLifecycle()
    val reportData by viewModel.reportData.collectAsStateWithLifecycle()

    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    val expenseCategory by viewModel.expenseCategory.collectAsStateWithLifecycle()
    val expenseDesc by viewModel.expenseDescription.collectAsStateWithLifecycle()
    val expenseAmount by viewModel.expenseAmount.collectAsStateWithLifecycle()

    val showDealers by viewModel.showDealersModal.collectAsStateWithLifecycle()
    val dealers by viewModel.filteredDealers.collectAsStateWithLifecycle()
    val dealerSearch by viewModel.dealerSearch.collectAsStateWithLifecycle()

    val showSettings by viewModel.showSettingsModal.collectAsStateWithLifecycle()
    val activeInvoice by viewModel.activeInvoice.collectAsStateWithLifecycle()
    val zoomImageRef by viewModel.zoomImageRef.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Custom state-switching BackHandler requirement on secondary tabs
    BackHandler(enabled = selectedTab != MainTab.POS) {
        viewModel.selectTab(MainTab.POS)
    }

    val navItems = remember(strings) {
        listOf(
            Triple(MainTab.POS, strings.tabPos, Icons.Filled.PointOfSale to Icons.Outlined.PointOfSale),
            Triple(MainTab.PRODUCTS, strings.tabProducts, Icons.Filled.Inventory2 to Icons.Outlined.Inventory2),
            Triple(MainTab.STOCK, strings.tabStock, Icons.Filled.Inventory to Icons.Outlined.Inventory),
            Triple(MainTab.REPORTS, strings.tabReports, Icons.Filled.Assessment to Icons.Outlined.Assessment),
            Triple(MainTab.EXPENSES, strings.tabExpenses, Icons.Filled.Receipt to Icons.Outlined.Receipt),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                ShopHeaderBar(
                    lang = lang,
                    isDarkTheme = settings.isDarkTheme,
                    strings = strings,
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleTheme = { viewModel.toggleDarkTheme() },
                    onOpenDealers = { viewModel.openDealersModal() },
                    onOpenSettings = { viewModel.openSettingsModal() },
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        MainTab.POS -> PosScreen(
                            lang = lang,
                            strings = strings,
                            products = posProducts,
                            brands = brands,
                            categories = categories,
                            selectedBrand = posBrandFilter,
                            selectedCategory = posCategoryFilter,
                            searchQuery = posSearchQuery,
                            cartItems = cartItems,
                            customerName = customerName,
                            paymentStatus = paymentStatus,
                            onSelectBrand = { viewModel.setPosBrandFilter(it) },
                            onSelectCategory = { viewModel.setPosCategoryFilter(it) },
                            onSearchChange = { viewModel.setPosSearchQuery(it) },
                            onAddToCart = { viewModel.addProductToCart(it) },
                            onZoomImage = { viewModel.openImageViewer(it) },
                            onCustomerNameChange = { viewModel.setCustomerName(it) },
                            onPaymentStatusChange = { viewModel.setPaymentStatus(it) },
                            onCartPriceModeChange = { id, mode -> viewModel.setCartItemPriceMode(id, mode) },
                            onCartUnitPriceChange = { id, price -> viewModel.updateCartItemUnitPrice(id, price) },
                            onIncrementQty = { viewModel.incrementCartItemQty(it) },
                            onDecrementQty = { viewModel.decrementCartItemQty(it) },
                            onQtyInput = { id, qty -> viewModel.updateCartItemQtyInput(id, qty) },
                            onRemoveCartItem = { viewModel.removeCartItem(it) },
                            onClearCart = { viewModel.clearCart() },
                            onCompleteSale = { viewModel.completeSale() },
                        )

                        MainTab.PRODUCTS -> ProductsScreen(
                            lang = lang,
                            strings = strings,
                            form = productForm,
                            brands = brands,
                            categories = categories,
                            products = filteredProducts,
                            searchQuery = productsSearch,
                            onUpdateForm = { viewModel.updateProductForm(it) },
                            onPickImage = { viewModel.onProductImagePicked(it) },
                            onRemoveImage = { viewModel.removeProductImage() },
                            onSaveProduct = { viewModel.saveProductForm() },
                            onClearForm = { viewModel.clearProductForm() },
                            onSearchChange = { viewModel.setProductsSearch(it) },
                            onEditProduct = { viewModel.editProduct(it) },
                            onDeleteProduct = { viewModel.deleteProduct(it) },
                            onZoomImage = { viewModel.openImageViewer(it) },
                        )

                        MainTab.STOCK -> StockScreen(
                            lang = lang,
                            strings = strings,
                            summary = stockSummary,
                            products = filteredStock,
                            searchQuery = stockSearch,
                            lowStockOnly = lowStockOnly,
                            addQuantities = stockAddInputs,
                            onSearchChange = { viewModel.setStockSearch(it) },
                            onToggleLowStock = { viewModel.toggleLowStockOnly() },
                            onAddQtyChange = { id, qty -> viewModel.setStockAddInput(id, qty) },
                            onAddStock = { viewModel.addStock(it) },
                        )

                        MainTab.REPORTS -> ReportsScreen(
                            lang = lang,
                            strings = strings,
                            fromDateInput = reportFromInput,
                            toDateInput = reportToInput,
                            report = reportData,
                            onFromDateChange = { viewModel.setReportFromInput(it) },
                            onToDateChange = { viewModel.setReportToInput(it) },
                            onShowReport = { viewModel.applyReportRange() },
                            onViewInvoice = { viewModel.showInvoice(it) },
                            onDeleteExpense = { viewModel.deleteExpense(it) },
                        )

                        MainTab.EXPENSES -> ExpensesScreen(
                            lang = lang,
                            strings = strings,
                            category = expenseCategory,
                            description = expenseDesc,
                            amount = expenseAmount,
                            expenses = allExpenses,
                            onCategoryChange = { viewModel.setExpenseCategory(it) },
                            onDescriptionChange = { viewModel.setExpenseDescription(it) },
                            onAmountChange = { viewModel.setExpenseAmount(it) },
                            onSaveExpense = { viewModel.saveExpense() },
                            onDeleteExpense = { viewModel.deleteExpense(it) },
                        )
                    }
                }
            }
        }
    }

    if (showDealers) {
        DealersModal(
            lang = lang,
            strings = strings,
            dealers = dealers,
            searchQuery = dealerSearch,
            onSearchChange = { viewModel.setDealerSearch(it) },
            onSaveDealer = { viewModel.saveDealer(it) },
            onDeleteDealer = { viewModel.deleteDealer(it) },
            onDismiss = { viewModel.closeDealersModal() },
        )
    }

    if (showSettings) {
        SettingsModal(
            strings = strings,
            brands = brands,
            categories = categories,
            invoiceSettings = settings.invoiceSettings,
            onAddBrand = { viewModel.addBrand(it) },
            onRenameBrand = { old, new -> viewModel.renameBrand(old, new) },
            onDeleteBrand = { viewModel.deleteBrand(it) },
            onAddCategory = { viewModel.addCategory(it) },
            onRenameCategory = { old, new -> viewModel.renameCategory(old, new) },
            onDeleteCategory = { viewModel.deleteCategory(it) },
            onSaveInvoiceSettings = { viewModel.saveInvoiceSettings(it) },
            onResetSampleData = { viewModel.resetSampleData() },
            onDismiss = { viewModel.closeSettingsModal() },
        )
    }

    activeInvoice?.let { sale ->
        InvoiceModal(
            saleWithItems = sale,
            settings = settings.invoiceSettings,
            lang = lang,
            strings = strings,
            onDismiss = { viewModel.closeInvoice() },
        )
    }

    zoomImageRef?.let { ref ->
        ImageZoomViewerModal(
            imagePath = ref,
            onDismiss = { viewModel.closeImageViewer() },
        )
    }
}

@Composable
private fun ShopHeaderBar(
    lang: AppLanguage,
    isDarkTheme: Boolean,
    strings: PosStrings,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenDealers: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val headerBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.88f),
        )
    )
    Surface(
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pos_logo_1796411853838),
                        contentDescription = strings.shopName,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Column {
                        Text(
                            text = strings.shopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${strings.shopSubtitle} • ${Formatters.formatHeaderDate(System.currentTimeMillis(), lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Compact action strip: Language Toggle, Day/Night Toggle, Dealers, Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_language_button"),
                ) {
                    Text(
                        text = if (lang == AppLanguage.BN) "BN / EN" else "EN / BN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                FilledTonalButton(
                    onClick = onToggleTheme,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_theme_button"),
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = if (isDarkTheme) strings.dayMode else strings.nightMode,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isDarkTheme) strings.dayMode else strings.nightMode,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                Spacer(Modifier.weight(1f))

                FilledTonalButton(
                    onClick = onOpenDealers,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("header_dealers_button"),
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = strings.dealersBtn, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.dealersBtn, style = MaterialTheme.typography.labelMedium)
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("header_settings_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = strings.settingsBtn,
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
