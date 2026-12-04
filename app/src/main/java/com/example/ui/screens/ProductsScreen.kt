package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.ProductFormState
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.SelectorDropdown
import com.example.ui.theme.LocalPosColors
import com.example.util.Formatters
import com.example.util.PosStrings

@Composable
fun ProductsScreen(
    lang: AppLanguage,
    strings: PosStrings,
    form: ProductFormState,
    brands: List<String>,
    categories: List<String>,
    products: List<ProductEntity>,
    searchQuery: String,
    onUpdateForm: ((ProductFormState) -> ProductFormState) -> Unit,
    onPickImage: (android.net.Uri) -> Unit,
    onRemoveImage: () -> Unit,
    onSaveProduct: () -> Unit,
    onClearForm: () -> Unit,
    onSearchChange: (String) -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onZoomImage: (String) -> Unit,
) {
    var pendingDelete by remember { mutableStateOf<ProductEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) onPickImage(uri)
        },
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Add / Edit Product Form Card
        item(key = "product_form") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (form.editId == null) strings.addProductTitle else strings.editProductTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    // Name Language Selector
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.productNameLangLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = form.nameLang == AppLanguage.BN,
                                onClick = { onUpdateForm { it.copy(nameLang = AppLanguage.BN) } },
                                label = { Text(strings.langBnOption) },
                                modifier = Modifier.testTag("product_lang_bn_chip"),
                            )
                            FilterChip(
                                selected = form.nameLang == AppLanguage.EN,
                                onClick = { onUpdateForm { it.copy(nameLang = AppLanguage.EN) } },
                                label = { Text(strings.langEnOption) },
                                modifier = Modifier.testTag("product_lang_en_chip"),
                            )
                        }
                    }

                    val nameLabel = if (form.nameLang == AppLanguage.BN) strings.productNameLabelBn else strings.productNameLabelEn
                    val nameHint = if (form.nameLang == AppLanguage.BN) strings.productNameHintBn else strings.productNameHintEn

                    OutlinedTextField(
                        value = form.name,
                        onValueChange = { v -> onUpdateForm { it.copy(name = v) } },
                        label = { Text(nameLabel) },
                        placeholder = { Text(nameHint) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_name_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SelectorDropdown(
                            label = strings.brandLabel,
                            selectedText = form.brand.ifBlank { "—" },
                            options = brands,
                            onSelect = { chosen ->
                                if (chosen != null) onUpdateForm { it.copy(brand = chosen) }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "product_brand_dropdown",
                        )
                        SelectorDropdown(
                            label = strings.categoryLabel,
                            selectedText = form.category.ifBlank { "—" },
                            options = categories,
                            onSelect = { chosen ->
                                if (chosen != null) onUpdateForm { it.copy(category = chosen) }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "product_category_dropdown",
                        )
                    }

                    OutlinedTextField(
                        value = form.barcode,
                        onValueChange = { v -> onUpdateForm { it.copy(barcode = v) } },
                        label = { Text(strings.barcodeLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_barcode_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = form.costPrice,
                            onValueChange = { v -> onUpdateForm { it.copy(costPrice = v) } },
                            label = { Text(strings.costPriceLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_cost_input"),
                        )
                        OutlinedTextField(
                            value = form.sellingPrice,
                            onValueChange = { v -> onUpdateForm { it.copy(sellingPrice = v) } },
                            label = { Text(strings.sellingPriceLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_sell_input"),
                        )
                    }

                    OutlinedTextField(
                        value = form.stock,
                        onValueChange = { v -> onUpdateForm { it.copy(stock = v.filter { ch -> ch.isDigit() }) } },
                        label = { Text(strings.stockQtyLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_stock_input"),
                    )

                    // Image Picker Row + Preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ProductThumbnail(
                            imagePath = form.imagePath,
                            contentDescription = "Product preview",
                            modifier = Modifier.size(64.dp),
                            onClick = {
                                val path = form.imagePath
                                if (!path.isNullOrBlank()) onZoomImage(path)
                            },
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    enabled = !form.isUploadingImage,
                                    modifier = Modifier.testTag("product_pick_image_button"),
                                ) {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.pickImageBtn)
                                }

                                if (!form.imagePath.isNullOrBlank()) {
                                    TextButton(onClick = onRemoveImage) {
                                        Text(strings.removeImageBtn, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (form.isUploadingImage) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 4.dp),
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text(strings.uploadingImageMsg, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onSaveProduct,
                            enabled = !form.isUploadingImage,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_product_button"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (form.editId == null) strings.saveProductBtn else strings.updateProductBtn)
                        }

                        OutlinedButton(
                            onClick = onClearForm,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("clear_product_form_button"),
                        ) {
                            Text(strings.clearFormBtn)
                        }
                    }
                }
            }
        }

        // All Products Header + Search
        item(key = "products_search_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${strings.allProductsTitle} (${Formatters.formatNumber(products.size, lang)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchProductsHint) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("products_search_input"),
                )
            }
        }

        // Products List
        items(products, key = { it.id }) { product ->
            ProductListItemCard(
                lang = lang,
                strings = strings,
                product = product,
                onZoomImage = {
                    val path = product.imagePath
                    if (!path.isNullOrBlank()) onZoomImage(path)
                },
                onEdit = { onEditProduct(product) },
                onDelete = { pendingDelete = product },
            )
        }
    }

    pendingDelete?.let { target ->
        ConfirmActionDialog(
            title = strings.confirmDeleteProductTitle,
            message = "${strings.confirmDeleteProductMsg}\n(${target.name})",
            confirmText = strings.deleteBtn,
            cancelText = strings.cancelBtn,
            isDestructive = true,
            onConfirm = {
                onDeleteProduct(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ProductListItemCard(
    lang: AppLanguage,
    strings: PosStrings,
    product: ProductEntity,
    onZoomImage: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val posColors = LocalPosColors.current
    val isLowStock = product.stock <= 5

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ProductThumbnail(
                imagePath = product.imagePath,
                contentDescription = product.name,
                modifier = Modifier.size(58.dp),
                onClick = if (!product.imagePath.isNullOrBlank()) onZoomImage else null,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${product.brand} • ${product.category}" +
                        if (product.barcode.isNotBlank()) " • ${product.barcode}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${Formatters.formatCurrency(product.costPrice, lang)} → ${Formatters.formatCurrency(product.sellingPrice, lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        color = if (isLowStock) posColors.warningContainer else posColors.successContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "${strings.inStockLabel}: ${Formatters.formatNumber(product.stock, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isLowStock) posColors.warning else posColors.success,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_product_${product.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = strings.editBtn,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_product_${product.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = strings.deleteBtn,
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
