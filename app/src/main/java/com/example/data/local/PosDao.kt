package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY updatedAt DESC, id DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    suspend fun getAllProductsOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Long)

    @Query("DELETE FROM products")
    suspend fun clearAll()

    @Query("UPDATE products SET stock = stock + :delta, updatedAt = :updatedAt WHERE id = :id")
    suspend fun addStock(id: Long, delta: Int, updatedAt: Long)

    @Query("UPDATE products SET stock = stock - :qty, updatedAt = :updatedAt WHERE id = :id AND stock >= :qty")
    suspend fun deductStock(id: Long, qty: Int, updatedAt: Long): Int

    @Query("UPDATE products SET brand = :newName, updatedAt = :updatedAt WHERE brand = :oldName")
    suspend fun renameBrandInProducts(oldName: String, newName: String, updatedAt: Long)

    @Query("UPDATE products SET category = :newName, updatedAt = :updatedAt WHERE category = :oldName")
    suspend fun renameCategoryInProducts(oldName: String, newName: String, updatedAt: Long)
}

@Dao
interface SaleDao {
    @Transaction
    @Query("SELECT * FROM sales ORDER BY timestamp DESC, id DESC")
    fun observeAllSalesWithItems(): Flow<List<SaleWithItems>>

    @Transaction
    @Query("SELECT * FROM sales WHERE dateKey BETWEEN :fromDate AND :toDate ORDER BY timestamp DESC, id DESC")
    fun observeSalesInRange(fromDate: String, toDate: String): Flow<List<SaleWithItems>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleItems(items: List<SaleItemEntity>)

    @Query("SELECT COUNT(*) FROM sales")
    suspend fun countSales(): Int

    @Query("DELETE FROM sale_items")
    suspend fun clearSaleItems()

    @Query("DELETE FROM sales")
    suspend fun clearSales()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC, id DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE dateKey BETWEEN :fromDate AND :toDate ORDER BY timestamp DESC, id DESC")
    fun observeExpensesInRange(fromDate: String, toDate: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearAll()
}

@Dao
interface DealerDao {
    @Query("SELECT * FROM dealers ORDER BY id DESC")
    fun observeAllDealers(): Flow<List<DealerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDealer(dealer: DealerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDealers(dealers: List<DealerEntity>)

    @Update
    suspend fun updateDealer(dealer: DealerEntity)

    @Query("DELETE FROM dealers WHERE id = :id")
    suspend fun deleteDealerById(id: Long)

    @Query("DELETE FROM dealers")
    suspend fun clearAll()
}
