package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.CartItem
import com.example.ui.PaymentStatus
import com.example.ui.PriceMode
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.SelectorDropdown
import com.example.ui.theme.LocalPosColors
import com.example.util.Formatters
import com.example.util.PosStrings

@Composable
fun PosScreen(
    lang: AppLanguage,
    strings: PosStrings,
    products: List<ProductEntity>,
    brands: List<String>,
    categories: List<String>,
    selectedBrand: String?,
    selectedCategory: String?,
    searchQuery: String,
    cartItems: List<CartItem>,
    customerName: String,
    paymentStatus: PaymentStatus,
    onSelectBrand: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onZoomImage: (String) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onPaymentStatusChange: (PaymentStatus) -> Unit,
    onCartPriceModeChange: (Long, PriceMode) -> Unit,
    onCartUnitPriceChange: (Long, String) -> Unit,
    onIncrementQty: (Long) -> Unit,
    onDecrementQty: (Long) -> Unit,
    onQtyInput: (Long, String) -> Unit,
    onRemoveCartItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onCompleteSale: () -> Unit,
) {
    var showConfirmSale by remember { mutableStateOf(false) }
    var mobileCartExpanded by remember { mutableStateOf(true) }

    val grandTotal = remember(cartItems) { cartItems.sumOf { it.lineTotal } }
    val totalQtyCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        val isWide = maxWidth >= 760.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight(),
                ) {
                    PosFilterBar(
                        strings = strings,
                        brands = brands,
                        categories = categories,
                        selectedBrand = selectedBrand,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        onSelectBrand = onSelectBrand,
                        onSelectCategory = onSelectCategory,
                        onSearchChange = onSearchChange,
                    )
                    Spacer(Modifier.height(8.dp))
                    PosProductGrid(
                        lang = lang,
                        strings = strings,
                        products = products,
                        onAddToCart = onAddToCart,
                        onZoomImage = onZoomImage,
                        modifier = Modifier.weight(1f),
                    )
                }

                PosCartCard(
                    lang = lang,
                    strings = strings,
                    cartItems = cartItems,
                    customerName = customerName,
                    paymentStatus = paymentStatus,
                    grandTotal = grandTotal,
                    totalQtyCount = totalQtyCount,
                    isExpanded = true,
                    showExpandToggle = false,
                    onToggleExpand = {},
                    onCustomerNameChange = onCustomerNameChange,
                    onPaymentStatusChange = onPaymentStatusChange,
                    onCartPriceModeChange = onCartPriceModeChange,
                    onCartUnitPriceChange = onCartUnitPriceChange,
                    onIncrementQty = onIncrementQty,
                    onDecrementQty = onDecrementQty,
                    onQtyInput = onQtyInput,
                    onRemoveCartItem = onRemoveCartItem,
                    onClearCart = onClearCart,
                    onRequestCompleteSale = { showConfirmSale = true },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PosFilterBar(
                    strings = strings,
                    brands = brands,
                    categories = categories,
                    selectedBrand = selectedBrand,
                    selectedCategory = selectedCategory,
                    searchQuery = searchQuery,
                    onSelectBrand = onSelectBrand,
                    onSelectCategory = onSelectCategory,
                    onSearchChange = onSearchChange,
                )
                Spacer(Modifier.height(8.dp))

                PosProductGrid(
                    lang = lang,
                    strings = strings,
                    products = products,
                    onAddToCart = onAddToCart,
                    onZoomImage = onZoomImage,
                    modifier = Modifier
                        .weight(if (mobileCartExpanded && cartItems.isNotEmpty()) 0.95f else 1f)
                        .fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                PosCartCard(
                    lang = lang,
                    strings = strings,
                    cartItems = cartItems,
                    customerName = customerName,
                    paymentStatus = paymentStatus,
                    grandTotal = grandTotal,
                    totalQtyCount = totalQtyCount,
                    isExpanded = mobileCartExpanded,
                    showExpandToggle = true,
                    onToggleExpand = { mobileCartExpanded = !mobileCartExpanded },
                    onCustomerNameChange = onCustomerNameChange,
                    onPaymentStatusChange = onPaymentStatusChange,
                    onCartPriceModeChange = onCartPriceModeChange,
                    onCartUnitPriceChange = onCartUnitPriceChange,
                    onIncrementQty = onIncrementQty,
                    onDecrementQty = onDecrementQty,
                    onQtyInput = onQtyInput,
                    onRemoveCartItem = onRemoveCartItem,
                    onClearCart = onClearCart,
                    onRequestCompleteSale = { showConfirmSale = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (mobileCartExpanded && cartItems.isNotEmpty()) {
                                Modifier.heightIn(min = 220.dp, max = 330.dp)
                            } else {
                                Modifier
                            }
                        ),
                )
            }
        }
    }

    if (showConfirmSale) {
        ConfirmActionDialog(
            title = strings.confirmSaleTitle,
            message = "${strings.confirmSaleMessage}\n${strings.grandTotalLabel}: ${Formatters.formatCurrency(grandTotal, lang)}",
            confirmText = strings.confirmBtn,
            cancelText = strings.cancelBtn,
            onConfirm = {
                showConfirmSale = false
                onCompleteSale()
            },
            onDismiss = { showConfirmSale = false },
        )
    }
}

@Composable
private fun PosFilterBar(
    strings: PosStrings,
    brands: List<String>,
    categories: List<String>,
    selectedBrand: String?,
    selectedCategory: String?,
    searchQuery: String,
    onSelectBrand: (String?) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectorDropdown(
                label = strings.brandLabel.removeSuffix(" *"),
                selectedText = selectedBrand ?: strings.allBrands,
                options = brands,
                includeAllOption = strings.allBrands,
                onSelect = onSelectBrand,
                modifier = Modifier.weight(1f),
                testTag = "pos_brand_filter",
            )
            SelectorDropdown(
                label = strings.categoryLabel.removeSuffix(" *"),
                selectedText = selectedCategory ?: strings.allCategories,
                options = categories,
                includeAllOption = strings.allCategories,
                onSelect = onSelectCategory,
                modifier = Modifier.weight(1f),
                testTag = "pos_category_filter",
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = strings.searchPlaceholderPos,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("pos_search_input"),
            )
            Button(
                onClick = { focusManager.clearFocus() },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("pos_search_button"),
            ) {
                Text(strings.searchBtn)
            }
        }
    }
}

@Composable
private fun PosProductGrid(
    lang: AppLanguage,
    strings: PosStrings,
    products: List<ProductEntity>,
    onAddToCart: (ProductEntity) -> Unit,
    onZoomImage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (products.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(44.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.noInStockProducts,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            modifier = modifier,
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(products, key = { it.id }) { product ->
                PosProductCard(
                    lang = lang,
                    strings = strings,
                    product = product,
                    onTapCard = { onAddToCart(product) },
                    onTapImage = {
                        val img = product.imagePath
                        if (!img.isNullOrBlank()) onZoomImage(img)
                    },
                )
            }
        }
    }
}

@Composable
private fun PosProductCard(
    lang: AppLanguage,
    strings: PosStrings,
    product: ProductEntity,
    onTapCard: () -> Unit,
    onTapImage: () -> Unit,
) {
    val posColors = LocalPosColors.current
    val isLowStock = product.stock <= 5

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTapCard)
            .testTag("pos_product_card_${product.id}"),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ProductThumbnail(
                    imagePath = product.imagePath,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp),
                    cornerRadius = 10.dp,
                    onClick = if (!product.imagePath.isNullOrBlank()) onTapImage else null,
                )
                if (!product.imagePath.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .clickable(onClick = onTapImage),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = "Zoom image",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(14.dp),
                        )
                    }
                }
                Surface(
                    color = if (isLowStock) posColors.warningContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp),
                ) {
                    Text(
                        text = "${strings.inStockLabel}: ${Formatters.formatNumber(product.stock, lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isLowStock) posColors.warning else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = "${product.brand} • ${product.category}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = Formatters.formatCurrency(product.sellingPrice, lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add to cart",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PosCartCard(
    lang: AppLanguage,
    strings: PosStrings,
    cartItems: List<CartItem>,
    customerName: String,
    paymentStatus: PaymentStatus,
    grandTotal: Double,
    totalQtyCount: Int,
    isExpanded: Boolean,
    showExpandToggle: Boolean,
    onToggleExpand: () -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onPaymentStatusChange: (PaymentStatus) -> Unit,
    onCartPriceModeChange: (Long, PriceMode) -> Unit,
    onCartUnitPriceChange: (Long, String) -> Unit,
    onIncrementQty: (Long) -> Unit,
    onDecrementQty: (Long) -> Unit,
    onQtyInput: (Long, String) -> Unit,
    onRemoveCartItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onRequestCompleteSale: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val posColors = LocalPosColors.current

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            // Cart Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { if (showExpandToggle) it.clickable(onClick = onToggleExpand) else it },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingCart,
                        contentDescription = strings.cartTitle,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.cartTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (totalQtyCount > 0) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ) {
                            Text(Formatters.formatNumber(totalQtyCount, lang))
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cartItems.isNotEmpty()) {
                        TextButton(
                            onClick = onClearCart,
                            modifier = Modifier.testTag("clear_cart_button"),
                        ) {
                            Text(strings.clearCartBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (showExpandToggle) {
                        IconButton(
                            onClick = onToggleExpand,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                contentDescription = "Toggle cart",
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (cartItems.isEmpty()) {
                        Text(
                            text = strings.emptyCartTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 10.dp),
                        )
                    } else {
                        Spacer(Modifier.height(6.dp))

                        // Customer Name & Payment Status Row
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = onCustomerNameChange,
                            label = { Text(strings.customerNameLabel) },
                            placeholder = { Text(strings.customerNamePlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cart_customer_name_input"),
                        )

                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilterChip(
                                selected = paymentStatus == PaymentStatus.PAID,
                                onClick = { onPaymentStatusChange(PaymentStatus.PAID) },
                                label = {
                                    Text(
                                        text = strings.statusPaid,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = posColors.successContainer,
                                    selectedLabelColor = posColors.success,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("status_paid_chip"),
                            )
                            FilterChip(
                                selected = paymentStatus == PaymentStatus.UNPAID,
                                onClick = { onPaymentStatusChange(PaymentStatus.UNPAID) },
                                label = {
                                    Text(
                                        text = strings.statusUnpaid,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = posColors.warningContainer,
                                    selectedLabelColor = posColors.warning,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("status_unpaid_chip"),
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        HorizontalDivider()

                        // Scrollable Cart Items List (independent scroll!)
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (!showExpandToggle) Modifier.weight(1f) else Modifier.heightIn(max = 150.dp)),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            items(cartItems, key = { it.productId }) { item ->
                                CartLineItemCard(
                                    lang = lang,
                                    strings = strings,
                                    item = item,
                                    onPriceModeChange = { onCartPriceModeChange(item.productId, it) },
                                    onUnitPriceChange = { onCartUnitPriceChange(item.productId, it) },
                                    onIncrement = { onIncrementQty(item.productId) },
                                    onDecrement = { onDecrementQty(item.productId) },
                                    onQtyInput = { onQtyInput(item.productId, it) },
                                    onRemove = { onRemoveCartItem(item.productId) },
                                )
                            }
                        }
                    }
                }
            }

            // Always-visible Grand Total & Complete Sale footer when items exist
            if (cartItems.isNotEmpty()) {
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = strings.grandTotalLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = Formatters.formatCurrency(grandTotal, lang),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("cart_grand_total_text"),
                        )
                    }
                    Button(
                        onClick = onRequestCompleteSale,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = posColors.success,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("complete_sale_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.completeSaleBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLineItemCard(
    lang: AppLanguage,
    strings: PosStrings,
    item: CartItem,
    onPriceModeChange: (PriceMode) -> Unit,
    onUnitPriceChange: (String) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onQtyInput: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.productName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${strings.inStockLabel}: ${item.maxStock}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = Formatters.formatCurrency(item.lineTotal, lang),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("remove_cart_item_${item.productId}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Remove item",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // Price Mode Toggle (Retail vs Custom)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = item.priceMode == PriceMode.RETAIL,
                    onClick = { onPriceModeChange(PriceMode.RETAIL) },
                    label = { Text(strings.priceModeRetail, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = item.priceMode == PriceMode.CUSTOM,
                    onClick = { onPriceModeChange(PriceMode.CUSTOM) },
                    label = { Text(strings.priceModeCustom, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Unit Price Input & Quantity Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = item.unitPriceText,
                    onValueChange = onUnitPriceChange,
                    label = { Text(strings.unitPriceLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cart_unit_price_${item.productId}"),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutlinedButton(
                        onClick = onDecrement,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cart_qty_minus_${item.productId}"),
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                    }
                    OutlinedTextField(
                        value = item.quantityText,
                        onValueChange = onQtyInput,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .width(64.dp)
                            .testTag("cart_qty_input_${item.productId}"),
                    )
                    OutlinedButton(
                        onClick = onIncrement,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("cart_qty_plus_${item.productId}"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                    }
                }
            }
        }
    }
}
