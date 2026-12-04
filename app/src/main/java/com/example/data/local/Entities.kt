package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameLang: String = "bn",
    val brand: String,
    val category: String,
    val barcode: String = "",
    val imagePath: String? = null,
    val costPrice: Double,
    val sellingPrice: Double,
    val stock: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sales",
    indices = [Index(value = ["dateKey"]), Index(value = ["timestamp"])]
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerName: String = "",
    val paymentStatus: String = "PAID",
    val totalAmount: Double,
    val totalCost: Double,
    val totalProfit: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
)

@Entity(
    tableName = "sale_items",
    indices = [Index(value = ["saleId"]), Index(value = ["productId"])]
)
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long,
    val productName: String,
    val brand: String,
    val category: String,
    val quantity: Int,
    val costPrice: Double,
    val retailPrice: Double,
    val unitPrice: Double,
    val priceMode: String = "retail",
    val lineTotal: Double,
    val lineProfit: Double,
)

data class SaleWithItems(
    @Embedded val sale: SaleEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "saleId"
    )
    val items: List<SaleItemEntity>
)

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["dateKey"]), Index(value = ["timestamp"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val description: String = "",
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
)

@Entity(tableName = "dealers")
data class DealerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val shopName: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
