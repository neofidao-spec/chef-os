package com.chefos.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.chefos.app.data.entity.*

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY id") suspend fun all(): List<User>
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1") suspend fun findUsername(username: String): User?
    @Query("SELECT COUNT(*) FROM users") suspend fun count(): Int
    @Insert suspend fun insert(user: User): Long
    @Update suspend fun update(user: User)
    @Query("DELETE FROM users WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY name") suspend fun all(): List<Employee>
    @Query("SELECT * FROM employees WHERE id = :id LIMIT 1") suspend fun find(id: Long): Employee?
    @Insert suspend fun insert(employee: Employee): Long
    @Update suspend fun update(employee: Employee)
    @Query("DELETE FROM employees WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM ingredient_categories ORDER BY name") suspend fun all(): List<IngredientCategory>
    @Insert suspend fun insert(category: IngredientCategory): Long
}

@Dao
interface IngredientDao {
    @Query("SELECT * FROM ingredients ORDER BY name") suspend fun all(): List<Ingredient>
    @Query("SELECT * FROM ingredients WHERE id = :id LIMIT 1") suspend fun find(id: Long): Ingredient?
    @Insert suspend fun insert(ingredient: Ingredient): Long
    @Update suspend fun update(ingredient: Ingredient)
    @Query("DELETE FROM ingredients WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface SupplierDao {
    @Query("SELECT * FROM suppliers ORDER BY name") suspend fun all(): List<Supplier>
    @Insert suspend fun insert(supplier: Supplier): Long
    @Update suspend fun update(supplier: Supplier)
    @Query("DELETE FROM suppliers WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface SupplierPriceDao {
    @Insert suspend fun insert(price: SupplierPrice): Long
}

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes ORDER BY name") suspend fun all(): List<Recipe>
    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1") suspend fun find(id: Long): Recipe?
    @Insert suspend fun insert(recipe: Recipe): Long
    @Update suspend fun update(recipe: Recipe)
    @Query("DELETE FROM recipes WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface RecipeIngredientDao {
    @Query("SELECT * FROM recipe_ingredients WHERE recipeId = :recipeId ORDER BY id") suspend fun forRecipe(recipeId: Long): List<RecipeIngredient>
    @Insert suspend fun insert(line: RecipeIngredient): Long
    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId") suspend fun deleteForRecipe(recipeId: Long)
}

@Dao
interface StockBatchDao {
    @Query("SELECT * FROM stock_batches ORDER BY expiryDate, id") suspend fun all(): List<StockBatch>
    @Query("SELECT * FROM stock_batches WHERE ingredientId = :ingredientId ORDER BY expiryDate, id") suspend fun byIngredient(ingredientId: Long): List<StockBatch>
    @Insert suspend fun insert(batch: StockBatch): Long
    @Update suspend fun update(batch: StockBatch)
    @Query("DELETE FROM stock_batches WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface InventoryTransactionDao {
    @Query("SELECT * FROM inventory_transactions ORDER BY id DESC") suspend fun all(): List<InventoryTransaction>
    @Insert suspend fun insert(tx: InventoryTransaction): Long
}

@Dao
interface PurchaseOrderDao {
    @Query("SELECT * FROM purchase_orders ORDER BY id DESC") suspend fun all(): List<PurchaseOrder>
    @Query("SELECT * FROM purchase_orders WHERE id = :id LIMIT 1") suspend fun find(id: Long): PurchaseOrder?
    @Insert suspend fun insert(po: PurchaseOrder): Long
    @Update suspend fun update(po: PurchaseOrder)
    @Query("DELETE FROM purchase_orders WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface PurchaseOrderItemDao {
    @Query("SELECT * FROM purchase_order_items WHERE poId = :poId ORDER BY id") suspend fun forPo(poId: Long): List<PurchaseOrderItem>
    @Insert suspend fun insert(item: PurchaseOrderItem): Long
    @Query("DELETE FROM purchase_order_items WHERE poId = :poId") suspend fun deleteForPo(poId: Long)
}

@Dao
interface GoodsReceivingDao {
    @Query("SELECT * FROM goods_receiving ORDER BY id DESC") suspend fun all(): List<GoodsReceiving>
    @Insert suspend fun insert(gr: GoodsReceiving): Long
}

@Dao
interface ReceivingItemDao {
    @Query("SELECT * FROM receiving_items WHERE grId = :grId ORDER BY id") suspend fun forGr(grId: Long): List<ReceivingItem>
    @Insert suspend fun insert(item: ReceivingItem): Long
}

@Dao
interface ProductionPlanDao {
    @Query("SELECT * FROM production_plans ORDER BY planDate DESC, id DESC") suspend fun all(): List<ProductionPlan>
    @Query("SELECT * FROM production_plans WHERE id = :id LIMIT 1") suspend fun find(id: Long): ProductionPlan?
    @Insert suspend fun insert(plan: ProductionPlan): Long
    @Update suspend fun update(plan: ProductionPlan)
    @Query("DELETE FROM production_plans WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface ProductionRecordDao {
    @Query("SELECT * FROM production_records WHERE planId = :planId LIMIT 1") suspend fun byPlan(planId: Long): ProductionRecord?
    @Insert suspend fun insert(record: ProductionRecord): Long
    @Update suspend fun update(record: ProductionRecord)
}

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY name") suspend fun all(): List<MenuItem>
    @Query("SELECT * FROM menu_items WHERE id = :id LIMIT 1") suspend fun find(id: Long): MenuItem?
    @Insert suspend fun insert(item: MenuItem): Long
    @Update suspend fun update(item: MenuItem)
    @Query("DELETE FROM menu_items WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface SaleRecordDao {
    @Query("SELECT * FROM sales_records ORDER BY saleDate DESC, id DESC") suspend fun all(): List<SaleRecord>
    @Insert suspend fun insert(sale: SaleRecord): Long
}

@Dao
interface WasteRecordDao {
    @Query("SELECT * FROM waste_records ORDER BY wasteDate DESC, id DESC") suspend fun all(): List<WasteRecord>
    @Insert suspend fun insert(waste: WasteRecord): Long
}

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts ORDER BY date, startTime") suspend fun all(): List<Shift>
    @Insert suspend fun insert(shift: Shift): Long
    @Update suspend fun update(shift: Shift)
    @Query("DELETE FROM shifts WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface KitchenTaskDao {
    @Query("SELECT * FROM kitchen_tasks ORDER BY date, id") suspend fun all(): List<KitchenTask>
    @Query("SELECT * FROM kitchen_tasks WHERE id = :id LIMIT 1") suspend fun find(id: Long): KitchenTask?
    @Insert suspend fun insert(task: KitchenTask): Long
    @Update suspend fun update(task: KitchenTask)
    @Query("DELETE FROM kitchen_tasks WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface TemperatureLogDao {
    @Query("SELECT * FROM temperature_logs ORDER BY checkedAt DESC, id DESC") suspend fun all(): List<TemperatureLog>
    @Insert suspend fun insert(log: TemperatureLog): Long
}

@Dao
interface SafetyLimitDao {
    @Query("SELECT * FROM safety_limits ORDER BY processArea, parameter") suspend fun all(): List<SafetyLimit>
    @Insert suspend fun insert(limit: SafetyLimit): Long
    @Query("DELETE FROM safety_limits WHERE id = :id") suspend fun delete(id: Long)
}

@Dao
interface CleaningLogDao {
    @Query("SELECT * FROM cleaning_logs ORDER BY scheduledAt DESC") suspend fun all(): List<CleaningLog>
    @Insert suspend fun insert(log: CleaningLog): Long
    @Update suspend fun update(log: CleaningLog)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance ORDER BY date DESC, employeeId") suspend fun all(): List<Attendance>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(attendance: Attendance): Long
}

@Dao
interface TrainingRecordDao {
    @Query("SELECT * FROM training_records ORDER BY conductedDate DESC, id DESC") suspend fun all(): List<TrainingRecord>
    @Insert suspend fun insert(record: TrainingRecord): Long
}

@Dao
interface OperationalExpenseDao {
    @Query("SELECT * FROM operational_expenses ORDER BY date DESC, id DESC") suspend fun all(): List<OperationalExpense>
    @Insert suspend fun insert(expense: OperationalExpense): Long
}

@Dao
interface SettingDao {
    @Query("SELECT value FROM settings WHERE key = :key LIMIT 1") suspend fun get(key: String): String?
    @Query("SELECT * FROM settings ORDER BY key") suspend fun all(): List<Setting>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun put(setting: Setting)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY id DESC LIMIT 200") suspend fun recent(): List<AuditLog>
    @Insert suspend fun insert(log: AuditLog): Long
}
