package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.DealerEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SaleEntity
import com.example.data.local.SaleItemEntity
import com.example.data.local.SaleWithItems
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.DEFAULT_BRANDS
import com.example.data.preferences.DEFAULT_CATEGORIES
import com.example.data.preferences.InvoiceSettings
import com.example.data.preferences.PosAppSettings
import com.example.data.preferences.PosPreferences
import com.example.data.sync.LocalOnlySyncHook
import com.example.data.sync.RemoteSyncHook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

data class CartLineRequest(
    val productId: Long,
    val productName: String,
    val brand: String,
    val category: String,
    val quantity: Int,
    val costPrice: Double,
    val retailPrice: Double,
    val unitPrice: Double,
    val priceMode: String,
)

class InsufficientStockException(val productName: String) : IllegalStateException(productName)

class PosRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: PosPreferences,
    private val syncHook: RemoteSyncHook = LocalOnlySyncHook(),
) {
    private val productDao = db.productDao()
    private val saleDao = db.saleDao()
    private val expenseDao = db.expenseDao()
    private val dealerDao = db.dealerDao()

    val settingsFlow: Flow<PosAppSettings> = prefs.settingsFlow
    val productsFlow: Flow<List<ProductEntity>> = productDao.observeAllProducts()
    val salesFlow: Flow<List<SaleWithItems>> = saleDao.observeAllSalesWithItems()
    val expensesFlow: Flow<List<ExpenseEntity>> = expenseDao.observeAllExpenses()
    val dealersFlow: Flow<List<DealerEntity>> = dealerDao.observeAllDealers()

    suspend fun ensureSeeded() {
        val currentSettings = prefs.getSnapshot()
        if (!currentSettings.isSeeded && productDao.countProducts() == 0) {
            seedSampleData()
            prefs.markSeeded(true)
        }
    }

    suspend fun resetSampleData() {
        db.withTransaction {
            saleDao.clearSaleItems()
            saleDao.clearSales()
            expenseDao.clearAll()
            dealerDao.clearAll()
            productDao.clearAll()
        }
        prefs.setBrands(DEFAULT_BRANDS)
        prefs.setCategories(DEFAULT_CATEGORIES)
        seedSampleData()
        prefs.markSeeded(true)
    }

    private suspend fun seedSampleData() {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        val todayKey = dateFmt.format(Date(now))
        cal.timeInMillis = now
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayMillis = cal.timeInMillis
        val yesterdayKey = dateFmt.format(Date(yesterdayMillis))

        cal.timeInMillis = now
        cal.add(Calendar.DAY_OF_YEAR, -2)
        val twoDaysAgoMillis = cal.timeInMillis
        val twoDaysAgoKey = dateFmt.format(Date(twoDaysAgoMillis))

        val sampleProducts = listOf(
            ProductEntity(
                name = "Lakme 9to5 Matte Lipstick",
                nameLang = "en",
                brand = "Lakme",
                category = "Lipstick & Makeup",
                barcode = "LC-1001",
                imagePath = "drawable:img_cosmetics_serum_1796411854800",
                costPrice = 320.0,
                sellingPrice = 450.0,
                stock = 18,
                createdAt = now - 500_000,
                updatedAt = now - 500_000,
            ),
            ProductEntity(
                name = "ভিটামিন সি গ্লো সিরাম (৩০ মিলি)",
                nameLang = "bn",
                brand = "Garnier",
                category = "Skincare",
                barcode = "LC-1002",
                imagePath = "drawable:img_cosmetics_serum_1796411854800",
                costPrice = 380.0,
                sellingPrice = 520.0,
                stock = 4, // Low stock to highlight filter immediately
                createdAt = now - 450_000,
                updatedAt = now - 450_000,
            ),
            ProductEntity(
                name = "Pond's BB+ Compact Powder",
                nameLang = "en",
                brand = "Pond's",
                category = "Lipstick & Makeup",
                barcode = "LC-1003",
                imagePath = "drawable:img_makeup_palette_1796411855966",
                costPrice = 210.0,
                sellingPrice = 290.0,
                stock = 14,
                createdAt = now - 400_000,
                updatedAt = now - 400_000,
            ),
            ProductEntity(
                name = "প্রিমিয়াম স্পাইরাল নোটবুক A5",
                nameLang = "bn",
                brand = "Bashundhara",
                category = "Notebooks & Paper",
                barcode = "ST-2001",
                imagePath = "drawable:img_stationery_notebook_1796411855226",
                costPrice = 85.0,
                sellingPrice = 130.0,
                stock = 26,
                createdAt = now - 350_000,
                updatedAt = now - 350_000,
            ),
            ProductEntity(
                name = "ম্যাটাডোর হাই-স্কুল জেল পেন (বক্স)",
                nameLang = "bn",
                brand = "Matador",
                category = "Pens & Markers",
                barcode = "ST-2002",
                imagePath = "drawable:img_stationery_notebook_1796411855226",
                costPrice = 90.0,
                sellingPrice = 120.0,
                stock = 3, // Low stock item
                createdAt = now - 300_000,
                updatedAt = now - 300_000,
            ),
            ProductEntity(
                name = "Nivea Soft Moisturizing Cream 100ml",
                nameLang = "en",
                brand = "Nivea",
                category = "Skincare",
                barcode = "LC-1004",
                imagePath = "drawable:img_makeup_palette_1796411855966",
                costPrice = 195.0,
                sellingPrice = 260.0,
                stock = 11,
                createdAt = now - 250_000,
                updatedAt = now - 250_000,
            ),
            ProductEntity(
                name = "Faber-Castell 24 Color Pencils",
                nameLang = "en",
                brand = "Faber-Castell",
                category = "Art & School Supplies",
                barcode = "ST-2003",
                imagePath = "drawable:img_stationery_notebook_1796411855226",
                costPrice = 240.0,
                sellingPrice = 340.0,
                stock = 9,
                createdAt = now - 200_000,
                updatedAt = now - 200_000,
            ),
            ProductEntity(
                name = "গুড লাক পার্মানেন্ট মার্কার সেট",
                nameLang = "bn",
                brand = "Good Luck",
                category = "Pens & Markers",
                barcode = "ST-2004",
                imagePath = "drawable:img_stationery_notebook_1796411855226",
                costPrice = 110.0,
                sellingPrice = 160.0,
                stock = 15,
                createdAt = now - 150_000,
                updatedAt = now - 150_000,
            ),
        )
        productDao.insertProducts(sampleProducts)
        val inserted = productDao.getAllProductsOnce()

        val sampleDealers = listOf(
            DealerEntity(
                name = "রহমান ট্রেডার্স (কসমেটিকস)",
                phone = "01711-234567",
                shopName = "Rahman Beauty Wholesale",
                address = "চকবাজার, ঢাকা",
                notes = "Lakme, Pond's, Garnier ও স্কিনকেয়ার সরবরাহকারী",
                createdAt = now - 600_000,
            ),
            DealerEntity(
                name = "করিম স্টেশনারী হাউজ",
                phone = "01819-876543",
                shopName = "Karim Paper & Pen Mart",
                address = "বাংলাবাজার, ঢাকা",
                notes = "Matador, Good Luck, খাতা ও অফিস স্টেশনারী",
                createdAt = now - 550_000,
            ),
            DealerEntity(
                name = "তানভীর এন্টারপ্রাইজ",
                phone = "01912-345678",
                shopName = "Tanvir Distribution",
                address = "নিউ মার্কেট, ঢাকা",
                notes = "আর্ট সাপ্লাই ও পারফিউম হোলসেল",
                createdAt = now - 500_000,
            ),
        )
        dealerDao.insertDealers(sampleDealers)

        val p0 = inserted.getOrNull(0)
        val p1 = inserted.getOrNull(1)
        val p3 = inserted.getOrNull(3)
        val p4 = inserted.getOrNull(4)
        val p5 = inserted.getOrNull(5)

        if (p0 != null && p1 != null && p3 != null && p4 != null && p5 != null) {
            val sale1Id = saleDao.insertSale(
                SaleEntity(
                    invoiceNumber = "INV-${todayKey.replace("-", "")}-0001",
                    customerName = "সাদিয়া আক্তার",
                    paymentStatus = "PAID",
                    totalAmount = 970.0,
                    totalCost = 700.0,
                    totalProfit = 270.0,
                    timestamp = now - 3_600_000,
                    dateKey = todayKey,
                )
            )
            saleDao.insertSaleItems(
                listOf(
                    SaleItemEntity(
                        saleId = sale1Id,
                        productId = p0.id,
                        productName = p0.name,
                        brand = p0.brand,
                        category = p0.category,
                        quantity = 1,
                        costPrice = p0.costPrice,
                        retailPrice = p0.sellingPrice,
                        unitPrice = 450.0,
                        priceMode = "retail",
                        lineTotal = 450.0,
                        lineProfit = 130.0,
                    ),
                    SaleItemEntity(
                        saleId = sale1Id,
                        productId = p1.id,
                        productName = p1.name,
                        brand = p1.brand,
                        category = p1.category,
                        quantity = 1,
                        costPrice = p1.costPrice,
                        retailPrice = p1.sellingPrice,
                        unitPrice = 520.0,
                        priceMode = "retail",
                        lineTotal = 520.0,
                        lineProfit = 140.0,
                    ),
                )
            )

            val sale2Id = saleDao.insertSale(
                SaleEntity(
                    invoiceNumber = "INV-${todayKey.replace("-", "")}-0002",
                    customerName = "তানহা স্টোর",
                    paymentStatus = "UNPAID",
                    totalAmount = 380.0,
                    totalCost = 260.0,
                    totalProfit = 120.0,
                    timestamp = now - 1_800_000,
                    dateKey = todayKey,
                )
            )
            saleDao.insertSaleItems(
                listOf(
                    SaleItemEntity(
                        saleId = sale2Id,
                        productId = p3.id,
                        productName = p3.name,
                        brand = p3.brand,
                        category = p3.category,
                        quantity = 2,
                        costPrice = p3.costPrice,
                        retailPrice = p3.sellingPrice,
                        unitPrice = 130.0,
                        priceMode = "retail",
                        lineTotal = 260.0,
                        lineProfit = 90.0,
                    ),
                    SaleItemEntity(
                        saleId = sale2Id,
                        productId = p4.id,
                        productName = p4.name,
                        brand = p4.brand,
                        category = p4.category,
                        quantity = 1,
                        costPrice = p4.costPrice,
                        retailPrice = p4.sellingPrice,
                        unitPrice = 120.0,
                        priceMode = "retail",
                        lineTotal = 120.0,
                        lineProfit = 30.0,
                    ),
                )
            )

            val sale3Id = saleDao.insertSale(
                SaleEntity(
                    invoiceNumber = "INV-${yesterdayKey.replace("-", "")}-0003",
                    customerName = "মাহমুদুল হাসান",
                    paymentStatus = "PAID",
                    totalAmount = 500.0,
                    totalCost = 390.0,
                    totalProfit = 110.0,
                    timestamp = yesterdayMillis,
                    dateKey = yesterdayKey,
                )
            )
            saleDao.insertSaleItems(
                listOf(
                    SaleItemEntity(
                        saleId = sale3Id,
                        productId = p5.id,
                        productName = p5.name,
                        brand = p5.brand,
                        category = p5.category,
                        quantity = 2,
                        costPrice = p5.costPrice,
                        retailPrice = p5.sellingPrice,
                        unitPrice = 250.0,
                        priceMode = "custom",
                        lineTotal = 500.0,
                        lineProfit = 110.0,
                    ),
                )
            )
        }

        expenseDao.insertExpenses(
            listOf(
                ExpenseEntity(
                    category = "দোকান ভাড়া ও বিদ্যুৎ / Electricity",
                    description = "দৈনিক বিদ্যুৎ ও জেনারেটর চার্জ",
                    amount = 180.0,
                    timestamp = now - 2_400_000,
                    dateKey = todayKey,
                ),
                ExpenseEntity(
                    category = "চা-নাস্তা / Refreshment",
                    description = "কাস্টমার ও স্টাফ নাস্তা",
                    amount = 75.0,
                    timestamp = yesterdayMillis,
                    dateKey = yesterdayKey,
                ),
                ExpenseEntity(
                    category = "পরিবহন / Transport",
                    description = "চকবাজার থেকে মালামাল আনা",
                    amount = 220.0,
                    timestamp = twoDaysAgoMillis,
                    dateKey = twoDaysAgoKey,
                ),
            )
        )
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)

    suspend fun setDarkTheme(isDark: Boolean) = prefs.setDarkTheme(isDark)

    suspend fun saveInvoiceSettings(settings: InvoiceSettings) = prefs.saveInvoiceSettings(settings)

    suspend fun addBrand(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val current = prefs.getSnapshot().brands
        if (current.none { it.equals(clean, ignoreCase = true) }) {
            prefs.setBrands(current + clean)
        }
    }

    suspend fun renameBrand(oldName: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty() || clean == oldName) return
        db.withTransaction {
            productDao.renameBrandInProducts(oldName, clean, System.currentTimeMillis())
        }
        val updated = prefs.getSnapshot().brands.map { if (it == oldName) clean else it }.distinct()
        prefs.setBrands(updated)
    }

    suspend fun deleteBrand(name: String) {
        val updated = prefs.getSnapshot().brands.filterNot { it == name }
        prefs.setBrands(updated)
    }

    suspend fun addCategory(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val current = prefs.getSnapshot().categories
        if (current.none { it.equals(clean, ignoreCase = true) }) {
            prefs.setCategories(current + clean)
        }
    }

    suspend fun renameCategory(oldName: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty() || clean == oldName) return
        db.withTransaction {
            productDao.renameCategoryInProducts(oldName, clean, System.currentTimeMillis())
        }
        val updated = prefs.getSnapshot().categories.map { if (it == oldName) clean else it }.distinct()
        prefs.setCategories(updated)
    }

    suspend fun deleteCategory(name: String) {
        val updated = prefs.getSnapshot().categories.filterNot { it == name }
        prefs.setCategories(updated)
    }

    suspend fun saveProduct(product: ProductEntity): Long {
        val now = System.currentTimeMillis()
        val id = if (product.id == 0L) {
            productDao.insertProduct(product.copy(createdAt = now, updatedAt = now))
        } else {
            val updated = product.copy(updatedAt = now)
            productDao.updateProduct(updated)
            product.id
        }
        if (product.brand.isNotBlank()) addBrand(product.brand)
        if (product.category.isNotBlank()) addCategory(product.category)
        productDao.getProductById(id)?.let { syncHook.onProductUpserted(it) }
        return id
    }

    suspend fun deleteProduct(productId: Long) {
        productDao.deleteProductById(productId)
        syncHook.onProductDeleted(productId)
    }

    suspend fun addStock(productId: Long, delta: Int) {
        if (delta <= 0) return
        val now = System.currentTimeMillis()
        productDao.addStock(productId, delta, now)
        productDao.getProductById(productId)?.let { syncHook.onProductUpserted(it) }
    }

    suspend fun completeSale(
        customerName: String,
        paymentStatus: String,
        lines: List<CartLineRequest>,
    ): SaleWithItems {
        val now = System.currentTimeMillis()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val compactDate = dateKey.replace("-", "")

        val result = db.withTransaction {
            for (line in lines) {
                val updatedRows = productDao.deductStock(line.productId, line.quantity, now)
                if (updatedRows == 0) {
                    throw InsufficientStockException(line.productName)
                }
            }

            val seq = saleDao.countSales() + 1
            val invoiceNumber = "INV-$compactDate-${seq.toString().padStart(4, '0')}"

            var totalAmount = 0.0
            var totalCost = 0.0
            for (line in lines) {
                totalAmount += line.unitPrice * line.quantity
                totalCost += line.costPrice * line.quantity
            }
            val totalProfit = totalAmount - totalCost

            val saleEntity = SaleEntity(
                invoiceNumber = invoiceNumber,
                customerName = customerName.trim(),
                paymentStatus = paymentStatus,
                totalAmount = totalAmount,
                totalCost = totalCost,
                totalProfit = totalProfit,
                timestamp = now,
                dateKey = dateKey,
            )
            val saleId = saleDao.insertSale(saleEntity)

            val saleItems = lines.map { line ->
                val lineTotal = line.unitPrice * line.quantity
                val lineProfit = (line.unitPrice - line.costPrice) * line.quantity
                SaleItemEntity(
                    saleId = saleId,
                    productId = line.productId,
                    productName = line.productName,
                    brand = line.brand,
                    category = line.category,
                    quantity = line.quantity,
                    costPrice = line.costPrice,
                    retailPrice = line.retailPrice,
                    unitPrice = line.unitPrice,
                    priceMode = line.priceMode,
                    lineTotal = lineTotal,
                    lineProfit = lineProfit,
                )
            }
            saleDao.insertSaleItems(saleItems)
            SaleWithItems(sale = saleEntity.copy(id = saleId), items = saleItems)
        }
        syncHook.onSaleCompleted(result)
        return result
    }

    suspend fun addExpense(category: String, description: String, amount: Double): Long {
        val now = System.currentTimeMillis()
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        val entity = ExpenseEntity(
            category = category.trim(),
            description = description.trim(),
            amount = amount,
            timestamp = now,
            dateKey = dateKey,
        )
        val id = expenseDao.insertExpense(entity)
        syncHook.onExpenseAdded(entity.copy(id = id))
        return id
    }

    suspend fun deleteExpense(id: Long) {
        expenseDao.deleteExpenseById(id)
        syncHook.onExpenseDeleted(id)
    }

    suspend fun saveDealer(dealer: DealerEntity): Long {
        val now = System.currentTimeMillis()
        val saved = if (dealer.id == 0L) {
            val entity = dealer.copy(createdAt = now)
            val id = dealerDao.insertDealer(entity)
            entity.copy(id = id)
        } else {
            dealerDao.updateDealer(dealer)
            dealer
        }
        syncHook.onDealerUpserted(saved)
        return saved.id
    }

    suspend fun deleteDealer(id: Long) {
        dealerDao.deleteDealerById(id)
        syncHook.onDealerDeleted(id)
    }

    /**
     * Compresses and resizes a selected photo from Android Photo Picker into app-internal storage.
     */
    suspend fun compressAndSaveProductImage(uri: Uri): String = withContext(Dispatchers.IO) {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val maxDim = 800
        val srcMax = max(boundsOptions.outWidth, boundsOptions.outHeight)
        var sampleSize = 1
        while (srcMax / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: throw IllegalStateException("Could not decode selected image")

        val scale = if (max(decoded.width, decoded.height) > maxDim) {
            maxDim.toFloat() / max(decoded.width, decoded.height).toFloat()
        } else 1f

        val finalBitmap = if (scale < 1f) {
            val w = (decoded.width * scale).toInt().coerceAtLeast(1)
            val h = (decoded.height * scale).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(decoded, w, h, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val dir = File(context.filesDir, "product_images").apply { mkdirs() }
        val outFile = File(dir, "prod_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, fos)
        }
        finalBitmap.recycle()
        outFile.absolutePath
    }
}
