package com.chefos.app.data.repo

import android.database.Cursor
import com.chefos.app.data.PasswordHash
import com.chefos.app.data.Time
import com.chefos.app.data.db.ChefDatabase
import com.chefos.app.data.entity.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.json.JSONArray
import org.json.JSONObject

data class LineCost(
    val ingredientName: String,
    val quantity: Double,
    val unit: String,
    val cost: Double
)

data class RecipeCost(
    val recipe: Recipe,
    val lines: List<LineCost>,
    val total: Double,
    val perYield: Double
)

data class ScaledLine(
    val ingredientName: String,
    val quantity: Double,
    val unit: String,
    val cost: Double
)

data class DashboardData(
    val salesToday: Double = 0.0,
    val foodCostToday: Double = 0.0,
    val inventoryValue: Double = 0.0,
    val openTasks: Int = 0,
    val safetyFails: Int = 0,
    val lowStockCount: Int = 0,
    val expiringCount: Int = 0,
    val recentSales: List<SaleRecord> = emptyList(),
    val menuItems: List<MenuItem> = emptyList()
)

class ChefRepository(private val db: ChefDatabase) {

    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    suspend fun prepare() {
        if (!_ready.value) {
            withContext(Dispatchers.IO) {
                if (db.users().count() == 0) {
                    com.chefos.app.data.seed.Seeder(db).seed()
                }
            }
            _ready.value = true
        }
    }

    suspend fun login(username: String, password: String): User? = withContext(Dispatchers.IO) {
        val user = db.users().findUsername(username.trim()) ?: return@withContext null
        if (!user.active) return@withContext null
        if (PasswordHash.verify(password, user.passwordHash)) user else null
    }

    suspend fun users(): List<User> = withContext(Dispatchers.IO) { db.users().all() }
    suspend fun employees(): List<Employee> = withContext(Dispatchers.IO) { db.employees().all() }
    suspend fun ingredients(): List<Ingredient> = withContext(Dispatchers.IO) { db.ingredients().all() }
    suspend fun suppliers(): List<Supplier> = withContext(Dispatchers.IO) { db.suppliers().all() }
    suspend fun recipes(): List<Recipe> = withContext(Dispatchers.IO) { db.recipes().all() }
    suspend fun menuItems(): List<MenuItem> = withContext(Dispatchers.IO) { db.menuItems().all() }
    suspend fun stockBatches(): List<StockBatch> = withContext(Dispatchers.IO) { db.stockBatches().all() }
    suspend fun sales(): List<SaleRecord> = withContext(Dispatchers.IO) { db.salesRecords().all() }
    suspend fun waste(): List<WasteRecord> = withContext(Dispatchers.IO) { db.wasteRecords().all() }
    suspend fun tasks(): List<KitchenTask> = withContext(Dispatchers.IO) { db.kitchenTasks().all() }
    suspend fun temperatureLogs(): List<TemperatureLog> = withContext(Dispatchers.IO) { db.temperatureLogs().all() }
    suspend fun safetyLimits(): List<SafetyLimit> = withContext(Dispatchers.IO) { db.safetyLimits().all() }
    suspend fun cleaningLogs(): List<CleaningLog> = withContext(Dispatchers.IO) { db.cleaningLogs().all() }
    suspend fun attendance(): List<Attendance> = withContext(Dispatchers.IO) { db.attendance().all() }
    suspend fun trainingRecords(): List<TrainingRecord> = withContext(Dispatchers.IO) { db.trainingRecords().all() }
    suspend fun expenses(): List<OperationalExpense> = withContext(Dispatchers.IO) { db.operationalExpenses().all() }
    suspend fun auditLogs(): List<AuditLog> = withContext(Dispatchers.IO) { db.auditLogs().recent() }
    suspend fun settings(): Map<String, String> = withContext(Dispatchers.IO) {
        db.settings().all().associate { it.key to it.value }
    }

    suspend fun recipeLines(recipeId: Long): List<RecipeIngredient> =
        withContext(Dispatchers.IO) { db.recipeIngredients().forRecipe(recipeId) }

    suspend fun ingredient(id: Long): Ingredient? = withContext(Dispatchers.IO) { db.ingredients().find(id) }
    suspend fun recipe(id: Long): Recipe? = withContext(Dispatchers.IO) { db.recipes().find(id) }
    suspend fun menuItem(id: Long): MenuItem? = withContext(Dispatchers.IO) { db.menuItems().find(id) }
    suspend fun stockBatchesFor(ingredientId: Long): List<StockBatch> =
        withContext(Dispatchers.IO) { db.stockBatches().byIngredient(ingredientId) }

    suspend fun addIngredient(ingredient: Ingredient): Long = withContext(Dispatchers.IO) {
        db.ingredients().insert(ingredient.copy(createdAt = Time.now()))
    }

    suspend fun updateIngredient(ingredient: Ingredient) = withContext(Dispatchers.IO) {
        db.ingredients().update(ingredient)
    }

    suspend fun deleteIngredient(id: Long) = withContext(Dispatchers.IO) {
        db.ingredients().delete(id)
    }

    suspend fun addRecipe(recipe: Recipe): Long = withContext(Dispatchers.IO) {
        val now = Time.now()
        val id = db.recipes().insert(recipe.copy(createdAt = now, updatedAt = now))
        id
    }

    suspend fun replaceRecipeLines(recipeId: Long, lines: List<RecipeIngredient>) = withContext(Dispatchers.IO) {
        db.recipeIngredients().deleteForRecipe(recipeId)
        lines.forEach { db.recipeIngredients().insert(it.copy(recipeId = recipeId)) }
    }

    suspend fun deleteRecipe(id: Long) = withContext(Dispatchers.IO) {
        db.recipeIngredients().deleteForRecipe(id)
        db.recipes().delete(id)
    }

    suspend fun updateRecipe(recipe: Recipe) = withContext(Dispatchers.IO) {
        db.recipes().update(recipe.copy(updatedAt = Time.now()))
    }

    suspend fun addMenuItem(item: MenuItem): Long = withContext(Dispatchers.IO) {
        db.menuItems().insert(item)
    }

    suspend fun addSale(sale: SaleRecord): Long = withContext(Dispatchers.IO) {
        db.salesRecords().insert(sale.copy(createdAt = Time.now()))
    }

    suspend fun addWaste(waste: WasteRecord): Long = withContext(Dispatchers.IO) {
        db.wasteRecords().insert(waste.copy(createdAt = Time.now()))
    }

    suspend fun addTask(task: KitchenTask): Long = withContext(Dispatchers.IO) {
        db.kitchenTasks().insert(task.copy(createdAt = Time.now()))
    }

    suspend fun completeTask(id: Long, done: Boolean) = withContext(Dispatchers.IO) {
        val task = db.kitchenTasks().find(id) ?: return@withContext
        db.kitchenTasks().update(task.copy(status = if (done) "done" else "open", completedAt = if (done) Time.now() else null))
    }

    suspend fun addTemperatureLog(log: TemperatureLog): Long = withContext(Dispatchers.IO) {
        db.temperatureLogs().insert(log.copy(createdAt = Time.now()))
    }

    suspend fun addCleaningLog(log: CleaningLog): Long = withContext(Dispatchers.IO) {
        db.cleaningLogs().insert(log.copy(createdAt = Time.now()))
    }

    suspend fun completeCleaning(id: Long) = withContext(Dispatchers.IO) {
        val log = db.cleaningLogs().all().firstOrNull { it.id == id } ?: return@withContext
        db.cleaningLogs().update(log.copy(status = "done", completedAt = Time.now()))
    }

    suspend fun addAttendance(attendance: Attendance): Long = withContext(Dispatchers.IO) {
        db.attendance().insert(attendance)
    }

    suspend fun addTraining(record: TrainingRecord): Long = withContext(Dispatchers.IO) {
        db.trainingRecords().insert(record.copy(createdAt = Time.now()))
    }

    suspend fun addExpense(expense: OperationalExpense): Long = withContext(Dispatchers.IO) {
        db.operationalExpenses().insert(expense.copy(createdAt = Time.now()))
    }

    suspend fun addStock(
        ingredientId: Long,
        quantity: Double,
        unit: String,
        batchNo: String,
        expiryDate: String?,
        costPerUnit: Double,
        supplierId: Long?,
        location: String = "Dapur"
    ): Long = withContext(Dispatchers.IO) {
        val now = Time.now()
        val batchId = db.stockBatches().insert(
            StockBatch(0, ingredientId, batchNo, quantity, unit, expiryDate, location, costPerUnit, supplierId, now, now)
        )
        db.inventoryTransactions().insert(
            InventoryTransaction(0, ingredientId, batchId, "IN", quantity, unit, costPerUnit, "STOCK", batchId, "Penerimaan stok", now, null)
        )
        batchId
    }

    suspend fun addWasteBatch(
        ingredientId: Long,
        quantity: Double,
        unit: String,
        cost: Double,
        category: String,
        reason: String,
        station: String,
        date: String,
        corrective: String,
        recordedBy: Long?
    ): Long = withContext(Dispatchers.IO) {
        db.wasteRecords().insert(
            WasteRecord(
                0, ingredientId, null, quantity, unit, cost, category, reason, station, date, corrective, recordedBy, Time.now()
            )
        )
    }

    suspend fun stockOnHand(ingredientId: Long): Double = withContext(Dispatchers.IO) {
        db.stockBatches().byIngredient(ingredientId).sumOf { it.quantity }
    }

    private fun convertQty(qty: Double, from: String, to: String, density: Double?): Double? {
        if (from == to) return qty
        val mass = mapOf("g" to 1.0, "kg" to 1000.0, "ton" to 1_000_000.0)
        val volume = mapOf("ml" to 1.0, "cl" to 10.0, "dl" to 100.0, "l" to 1000.0, "liter" to 1000.0)
        val fromMass = mass[from] ?: mass[from.lowercase()]
        val toMass = mass[to] ?: mass[to.lowercase()]
        val fromVol = volume[from] ?: volume[from.lowercase()]
        val toVol = volume[to] ?: volume[to.lowercase()]
        return when {
            fromMass != null && toMass != null -> qty * fromMass / toMass
            fromVol != null && toVol != null -> qty * fromVol / toVol
            fromVol != null && toMass != null && density != null -> qty * fromVol * density / toMass
            fromMass != null && toVol != null && density != null -> qty * fromMass / density / toVol
            else -> null
        }
    }

    suspend fun ingredientCost(ingredientId: Long, quantity: Double, unit: String, override: Double? = null): Double {
        override?.let { return it }
        val ing = db.ingredients().find(ingredientId) ?: return 0.0
        val converted = convertQty(quantity, unit, ing.unit, ing.densityGPerMl) ?: return 0.0
        return converted * ing.costPerUnit
    }

    suspend fun recipeCost(recipeId: Long): RecipeCost = withContext(Dispatchers.IO) {
        val recipe = db.recipes().find(recipeId) ?: return@withContext RecipeCost(
            Recipe(
                0, "", "", "Main", "", "", 1.0, "pcs", null, 0, 0, "", "", null, "", "", "",
                0.0, 0.0, "active", "", ""
            ),
            emptyList(),
            0.0,
            0.0
        )
        val lines = db.recipeIngredients().forRecipe(recipeId).map { line ->
            val ing = db.ingredients().find(line.ingredientId)
            val cost = ingredientCost(line.ingredientId, line.quantity, line.unit, line.costOverride)
            LineCost(ing?.name ?: "Bahan", line.quantity, line.unit, cost)
        }
        val total = lines.sumOf { it.cost }
        RecipeCost(recipe, lines, total, if (recipe.yieldQty == 0.0) 0.0 else total / recipe.yieldQty)
    }

    suspend fun scaleRecipe(recipeId: Long, targetQty: Double): List<ScaledLine> = withContext(Dispatchers.IO) {
        val recipe = db.recipes().find(recipeId) ?: return@withContext emptyList()
        if (recipe.yieldQty <= 0.0) return@withContext emptyList()
        val factor = targetQty / recipe.yieldQty
        db.recipeIngredients().forRecipe(recipeId).map { line ->
            val ing = db.ingredients().find(line.ingredientId)
            val cost = ingredientCost(line.ingredientId, line.quantity * factor, line.unit, line.costOverride)
            ScaledLine(ing?.name ?: "Bahan", line.quantity * factor, line.unit, cost)
        }
    }

    suspend fun inventoryValue(): Double = withContext(Dispatchers.IO) {
        db.stockBatches().all().sumOf { it.quantity * it.costPerUnit }
    }

    suspend fun dashboard(): DashboardData = withContext(Dispatchers.IO) {
        val today = Time.today()
        val sales = db.salesRecords().all().filter { it.saleDate == today }
        val salesTotal = sales.sumOf { it.total }
        val foodCost = sales.sumOf { sale ->
            val menu = db.menuItems().find(sale.menuItemId) ?: return@sumOf 0.0
            val recipeId = menu.recipeId ?: return@sumOf 0.0
            val cost = recipeCost(recipeId).perYield
            cost * sale.qty
        }
        val batches = db.stockBatches().all()
        val stockValue = batches.sumOf { it.quantity * it.costPerUnit }
        val ingredientList = db.ingredients().all()
        val lowStock = ingredientList.filter { ing ->
            db.stockBatches().byIngredient(ing.id).sumOf { it.quantity } < ing.minStock
        }
        val expiring = batches.count {
            it.expiryDate != null && it.expiryDate >= today && it.expiryDate <= Time.addDays(today, 2)
        }
        val tasks = db.kitchenTasks().all()
        val fails = db.temperatureLogs().all().count { it.result == "fail" }
        DashboardData(
            salesToday = salesTotal,
            foodCostToday = foodCost,
            inventoryValue = stockValue,
            openTasks = tasks.count { it.status != "done" },
            safetyFails = fails,
            lowStockCount = lowStock.size,
            expiringCount = expiring,
            recentSales = db.salesRecords().all().take(20),
            menuItems = db.menuItems().all()
        )
    }

    suspend fun addUser(user: User): Long = withContext(Dispatchers.IO) {
        db.users().insert(user)
    }

    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) {
        db.users().update(user)
    }

    suspend fun deleteUser(id: Long) = withContext(Dispatchers.IO) {
        db.users().delete(id)
    }

    suspend fun addSupplier(supplier: Supplier): Long = withContext(Dispatchers.IO) {
        db.suppliers().insert(supplier.copy(createdAt = Time.now()))
    }

    suspend fun addRecipeFull(recipe: Recipe, lines: List<RecipeIngredient>): Long = withContext(Dispatchers.IO) {
        val now = Time.now()
        val id = db.recipes().insert(recipe.copy(createdAt = now, updatedAt = now))
        lines.forEach { db.recipeIngredients().insert(it.copy(recipeId = id)) }
        id
    }

    suspend fun addPurchaseOrder(po: PurchaseOrder, items: List<PurchaseOrderItem>): Long = withContext(Dispatchers.IO) {
        val now = Time.now()
        val id = db.purchaseOrders().insert(po.copy(createdAt = now))
        items.forEach { db.purchaseOrderItems().insert(it.copy(poId = id)) }
        id
    }

    suspend fun receivePurchaseOrder(poId: Long, received: List<Pair<Long, Double>>): Boolean = withContext(Dispatchers.IO) {
        val po = db.purchaseOrders().find(poId) ?: return@withContext false
        val items = db.purchaseOrderItems().forPo(poId)
        val now = Time.now()
        val grId = db.goodsReceiving().insert(
            GoodsReceiving(0, poId, now, po.supplierId, "Penerimaan", po.createdBy, now)
        )
        received.forEach { (poItemId, qty) ->
            val item = items.firstOrNull { it.id == poItemId } ?: return@withContext false
            val remaining = (item.quantity - qty).coerceAtLeast(0.0)
            val batchNo = "GR-$poId-${item.id}"
            db.stockBatches().insert(
                StockBatch(0, item.ingredientId, batchNo, qty, item.unit, null, "Dapur", item.unitPrice, po.supplierId, now, now)
            )
            db.receivingItems().insert(
                ReceivingItem(0, grId, item.id, item.ingredientId, batchNo, qty, item.unit, null, item.unitPrice)
            )
            val total = items.sumOf { receivedQty ->
                val it = items.first { x -> x.id == poItemId }
                val receivedForItem = received.filter { it.first == poItemId }.sumOf { it.second }
                if (it.id == poItemId) it.quantity - receivedForItem else 0.0
            }
            if (total <= 0.0) {
                // mark PO received when all items complete
                if (items.all { i -> received.filter { it.first == i.id }.sumOf { it.second } >= i.quantity }) {
                    db.purchaseOrders().update(po.copy(status = "received", total = items.sumOf { it.total }))
                }
            }
        }
        true
    }

    suspend fun executeProduction(planId: Long, producedQty: Double, wasteQty: Double): Boolean = withContext(Dispatchers.IO) {
        val plan = db.productionPlans().find(planId) ?: return@withContext false
        val recipe = db.recipes().find(plan.recipeId) ?: return@withContext false
        if (recipe.yieldQty <= 0.0) return@withContext false
        val factor = producedQty / recipe.yieldQty
        val lines = db.recipeIngredients().forRecipe(plan.recipeId)
        for (line in lines) {
            val required = line.quantity * factor
            val batches = db.stockBatches().byIngredient(line.ingredientId).sortedBy { it.expiryDate ?: "9999-99-99" }
            var remaining = required
            for (batch in batches) {
                if (remaining <= 0.0) break
                val use = minOf(remaining, batch.quantity)
                if (use <= 0.0) continue
                db.stockBatches().update(batch.copy(quantity = batch.quantity - use))
                db.inventoryTransactions().insert(
                    InventoryTransaction(0, line.ingredientId, batch.id, "OUT", use, batch.unit, batch.costPerUnit, "PRODUCTION", plan.id, "Produksi", Time.now(), null)
                )
                remaining -= use
            }
            if (remaining > 0.001) return@withContext false
        }
        if (wasteQty > 0.0) {
            db.inventoryTransactions().insert(
                InventoryTransaction(0, lines.firstOrNull()?.ingredientId ?: 0, null, "WASTE", wasteQty, recipe.yieldUnit, 0.0, "PRODUCTION", plan.id, "Waste produksi", Time.now(), null)
            )
        }
        val existing = db.productionRecords().byPlan(planId)
        if (existing == null) {
            db.productionRecords().insert(
                ProductionRecord(0, planId, producedQty, wasteQty, recipe.yieldUnit, plan.createdBy, "", Time.now())
            )
        } else {
            db.productionRecords().update(existing.copy(producedQty = producedQty, wasteQty = wasteQty))
        }
        db.productionPlans().update(plan.copy(status = "done"))
        true
    }

    suspend fun addEmployee(employee: Employee): Long = withContext(Dispatchers.IO) {
        db.employees().insert(employee.copy(createdAt = Time.now()))
    }

    suspend fun updateEmployee(employee: Employee) = withContext(Dispatchers.IO) {
        db.employees().update(employee)
    }

    suspend fun deleteEmployee(id: Long) = withContext(Dispatchers.IO) {
        db.employees().delete(id)
    }

    suspend fun shifts(): List<Shift> = withContext(Dispatchers.IO) { db.shifts().all() }

    suspend fun addShift(shift: Shift): Long = withContext(Dispatchers.IO) {
        db.shifts().insert(shift.copy(createdAt = Time.now()))
    }

    suspend fun productionPlans(): List<ProductionPlan> = withContext(Dispatchers.IO) { db.productionPlans().all() }

    suspend fun productionPlan(id: Long): ProductionPlan? = withContext(Dispatchers.IO) { db.productionPlans().find(id) }

    suspend fun addProductionPlan(plan: ProductionPlan): Long = withContext(Dispatchers.IO) {
        db.productionPlans().insert(plan.copy(createdAt = Time.now()))
    }

    suspend fun updateProductionPlan(plan: ProductionPlan) = withContext(Dispatchers.IO) {
        db.productionPlans().update(plan)
    }

    suspend fun deleteProductionPlan(id: Long) = withContext(Dispatchers.IO) {
        db.productionPlans().delete(id)
    }

    suspend fun productionRecord(planId: Long): ProductionRecord? = withContext(Dispatchers.IO) {
        db.productionRecords().byPlan(planId)
    }

    suspend fun purchaseOrders(): List<PurchaseOrder> = withContext(Dispatchers.IO) { db.purchaseOrders().all() }

    suspend fun purchaseOrder(id: Long): PurchaseOrder? = withContext(Dispatchers.IO) { db.purchaseOrders().find(id) }

    suspend fun purchaseOrderItems(poId: Long): List<PurchaseOrderItem> =
        withContext(Dispatchers.IO) { db.purchaseOrderItems().forPo(poId) }

    suspend fun updatePurchaseOrder(po: PurchaseOrder) = withContext(Dispatchers.IO) {
        db.purchaseOrders().update(po)
    }

    suspend fun deletePurchaseOrder(id: Long) = withContext(Dispatchers.IO) {
        db.purchaseOrderItems().deleteForPo(id)
        db.purchaseOrders().delete(id)
    }

    suspend fun goodsReceivings(): List<GoodsReceiving> = withContext(Dispatchers.IO) { db.goodsReceiving().all() }

    suspend fun receivingItems(grId: Long): List<ReceivingItem> =
        withContext(Dispatchers.IO) { db.receivingItems().forGr(grId) }

    suspend fun updateSupplier(supplier: Supplier) = withContext(Dispatchers.IO) {
        db.suppliers().update(supplier)
    }

    suspend fun deleteSupplier(id: Long) = withContext(Dispatchers.IO) {
        db.suppliers().delete(id)
    }

    suspend fun updateMenuItem(item: MenuItem) = withContext(Dispatchers.IO) {
        db.menuItems().update(item)
    }

    suspend fun deleteMenuItem(id: Long) = withContext(Dispatchers.IO) {
        db.menuItems().delete(id)
    }

    suspend fun addSafetyLimit(limit: SafetyLimit): Long = withContext(Dispatchers.IO) {
        db.safetyLimits().insert(limit)
    }

    suspend fun putSetting(key: String, value: String) = withContext(Dispatchers.IO) {
        db.settings().put(Setting(key, value, Time.now()))
    }

    suspend fun log(action: String, entity: String, entityId: Long? = null, details: String = "") =
        withContext(Dispatchers.IO) {
            db.auditLogs().insert(AuditLog(0, null, action, entity, entityId, details, Time.now()))
        }

    suspend fun addWasteWithStock(
        ingredientId: Long,
        quantity: Double,
        unit: String,
        cost: Double,
        category: String,
        reason: String,
        station: String,
        date: String,
        corrective: String,
        recordedBy: Long?,
        preferredBatchId: Long? = null
    ): Long = withContext(Dispatchers.IO) {
        val batches = db.stockBatches().byIngredient(ingredientId)
        val batch = if (preferredBatchId != null) batches.firstOrNull { it.id == preferredBatchId } else batches.sortedBy { it.expiryDate ?: "9999-99-99" }.firstOrNull()
        if (batch == null) return@withContext 0L
        val target = batch
        if (target.quantity + 0.0001 < quantity) return@withContext 0L
        val remaining = target.quantity - quantity
        if (remaining > 0.001) db.stockBatches().update(target.copy(quantity = remaining)) else db.stockBatches().delete(target.id)
        val unitCost = if (quantity > 0.0) cost / quantity else 0.0
        db.inventoryTransactions().insert(
            InventoryTransaction(
                0, ingredientId, target.id, "WASTE", quantity, unit, unitCost, "WASTE", null, reason, Time.now(), recordedBy
            )
        )
        db.wasteRecords().insert(
            WasteRecord(
                0, ingredientId, target.id, quantity, unit, cost, category, reason, station, date, corrective, recordedBy, Time.now()
            )
        )
    }

    suspend fun backupJson(): String = withContext(Dispatchers.IO) {
        val readable = db.readableDatabase()
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", Time.now())
        val tables = JSONArray()
        readable.query("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' AND name NOT LIKE 'room_%' AND name <> 'android_metadata'").use { cursor ->
            val names = mutableListOf<String>()
            while (cursor.moveToNext()) names += cursor.getString(0)
            for (table in names) {
                val rows = JSONArray()
                readable.query("SELECT * FROM \"$table\"").use { rowCursor ->
                    val columns = Array(rowCursor.columnCount) { rowCursor.getColumnName(it) }
                    while (rowCursor.moveToNext()) {
                        val row = JSONObject()
                        for (i in columns.indices) {
                            when (rowCursor.getType(i)) {
                                Cursor.FIELD_TYPE_NULL -> row.put(columns[i], JSONObject.NULL)
                                Cursor.FIELD_TYPE_INTEGER -> row.put(columns[i], rowCursor.getLong(i))
                                Cursor.FIELD_TYPE_FLOAT -> row.put(columns[i], rowCursor.getDouble(i))
                                else -> row.put(columns[i], rowCursor.getString(i))
                            }
                        }
                        rows.put(row)
                    }
                }
                val tableObject = JSONObject()
                tableObject.put("name", table)
                tableObject.put("rows", rows)
                tables.put(tableObject)
            }
        }
        root.put("tables", tables)
        root.toString()
    }

    suspend fun restoreJson(json: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(json)
            val tables = root.optJSONArray("tables") ?: return@withContext false
            val writable = db.writableDatabase()
            writable.beginTransaction()
            try {
                for (t in 0 until tables.length()) {
                    val tableObject = tables.getJSONObject(t)
                    val table = tableObject.getString("name")
                    writable.execSQL("DELETE FROM \"$table\"")
                    val rows = tableObject.getJSONArray("rows")
                    for (r in 0 until rows.length()) {
                        val row = rows.getJSONObject(r)
                        val columns = mutableListOf<String>()
                        val marks = mutableListOf<String>()
                        val args = mutableListOf<Any?>()
                        val keys = row.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            columns += key
                            marks += "?"
                            val value = row.opt(key)
                            args += when (value) {
                                JSONObject.NULL -> null
                                is Long -> value
                                is Double -> value
                                is Int -> value.toLong()
                                is String -> value
                                else -> value.toString()
                            }
                        }
                        if (columns.isEmpty()) continue
                        val sql = "INSERT INTO \"$table\" (${columns.joinToString(",") { "\"$it\"\"" }}) VALUES (${marks.joinToString(",")})"
                        writable.execSQL(sql, args.toTypedArray())
                    }
                }
                writable.setTransactionSuccessful()
                true
            } catch (e: Exception) {
                false
            } finally {
                writable.endTransaction()
            }
        } catch (e: Exception) {
            false
        }
    }
}
