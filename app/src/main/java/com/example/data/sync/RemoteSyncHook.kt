package com.example.data.sync

import com.example.data.local.DealerEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.ProductEntity
import com.example.data.local.SaleWithItems

/**
 * Clean service/data hook interface so the POS app can later push or pull records
 * with a Google Apps Script Web App, REST API, or cloud database without changing UI/ViewModel code.
 */
interface RemoteSyncHook {
    suspend fun onProductUpserted(product: ProductEntity)
    suspend fun onProductDeleted(productId: Long)
    suspend fun onSaleCompleted(sale: SaleWithItems)
    suspend fun onExpenseAdded(expense: ExpenseEntity)
    suspend fun onExpenseDeleted(expenseId: Long)
    suspend fun onDealerUpserted(dealer: DealerEntity)
    suspend fun onDealerDeleted(dealerId: Long)
}

class LocalOnlySyncHook : RemoteSyncHook {
    override suspend fun onProductUpserted(product: ProductEntity) = Unit
    override suspend fun onProductDeleted(productId: Long) = Unit
    override suspend fun onSaleCompleted(sale: SaleWithItems) = Unit
    override suspend fun onExpenseAdded(expense: ExpenseEntity) = Unit
    override suspend fun onExpenseDeleted(expenseId: Long) = Unit
    override suspend fun onDealerUpserted(dealer: DealerEntity) = Unit
    override suspend fun onDealerDeleted(dealerId: Long) = Unit
}
