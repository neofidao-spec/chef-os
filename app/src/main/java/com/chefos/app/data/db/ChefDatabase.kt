package com.chefos.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chefos.app.data.dao.*
import com.chefos.app.data.entity.*

@Database(
    entities = [
        User::class, Employee::class, IngredientCategory::class, Ingredient::class,
        Supplier::class, SupplierPrice::class, Recipe::class, RecipeIngredient::class,
        StockBatch::class, InventoryTransaction::class, PurchaseOrder::class,
        PurchaseOrderItem::class, GoodsReceiving::class, ReceivingItem::class,
        ProductionPlan::class, ProductionRecord::class, MenuItem::class, SaleRecord::class,
        WasteRecord::class, Shift::class, KitchenTask::class, TemperatureLog::class,
        SafetyLimit::class, CleaningLog::class, Attendance::class, TrainingRecord::class,
        OperationalExpense::class, Setting::class, AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChefDatabase : RoomDatabase() {
    abstract fun users(): UserDao
    abstract fun employees(): EmployeeDao
    abstract fun categories(): CategoryDao
    abstract fun ingredients(): IngredientDao
    abstract fun suppliers(): SupplierDao
    abstract fun supplierPrices(): SupplierPriceDao
    abstract fun recipes(): RecipeDao
    abstract fun recipeIngredients(): RecipeIngredientDao
    abstract fun stockBatches(): StockBatchDao
    abstract fun inventoryTransactions(): InventoryTransactionDao
    abstract fun purchaseOrders(): PurchaseOrderDao
    abstract fun purchaseOrderItems(): PurchaseOrderItemDao
    abstract fun goodsReceiving(): GoodsReceivingDao
    abstract fun receivingItems(): ReceivingItemDao
    abstract fun productionPlans(): ProductionPlanDao
    abstract fun productionRecords(): ProductionRecordDao
    abstract fun menuItems(): MenuItemDao
    abstract fun salesRecords(): SaleRecordDao
    abstract fun wasteRecords(): WasteRecordDao
    abstract fun shifts(): ShiftDao
    abstract fun kitchenTasks(): KitchenTaskDao
    abstract fun temperatureLogs(): TemperatureLogDao
    abstract fun safetyLimits(): SafetyLimitDao
    abstract fun cleaningLogs(): CleaningLogDao
    abstract fun attendance(): AttendanceDao
    abstract fun trainingRecords(): TrainingRecordDao
    abstract fun operationalExpenses(): OperationalExpenseDao
    abstract fun settings(): SettingDao
    abstract fun auditLogs(): AuditLogDao

    fun readableDatabase(): SupportSQLiteDatabase = openHelper.readableDatabase
    fun writableDatabase(): SupportSQLiteDatabase = openHelper.writableDatabase

    companion object {
        @Volatile private var instance: ChefDatabase? = null
        fun get(context: Context): ChefDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChefDatabase::class.java,
                    "chefos.db"
                ).build().also { instance = it }
            }
    }
}
