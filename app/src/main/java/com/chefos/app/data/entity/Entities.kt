package com.chefos.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val role: String,
    val displayName: String,
    val active: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeCode: String,
    val name: String,
    val position: String,
    val station: String = "",
    val phone: String = "",
    val email: String = "",
    val hireDate: String? = null,
    val active: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "ingredient_categories")
data class IngredientCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)

@Entity(tableName = "ingredients")
data class Ingredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryId: Long? = null,
    val unit: String = "g",
    val costPerUnit: Double = 0.0,
    val densityGPerMl: Double? = null,
    val packSize: Double? = null,
    val storageLocation: String = "Dapur",
    val minStock: Double = 0.0,
    val maxStock: Double? = null,
    val shelfLifeDays: Int? = null,
    val perishable: Boolean = true,
    val notes: String = "",
    val createdAt: String
)

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val contactPerson: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val paymentTerms: String = "",
    val active: Boolean = true,
    val createdAt: String
)

@Entity(tableName = "supplier_prices")
data class SupplierPrice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long,
    val ingredientId: Long,
    val unit: String,
    val price: Double,
    val validFrom: String,
    val validTo: String? = null,
    val note: String = ""
)

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val category: String = "Main",
    val description: String = "",
    val imageUrl: String = "",
    val yieldQty: Double = 1.0,
    val yieldUnit: String = "pcs",
    val portionSize: Double? = null,
    val prepTimeMin: Int = 0,
    val cookTimeMin: Int = 0,
    val cookingMethod: String = "",
    val storageMethod: String = "",
    val shelfLifeHours: Int? = null,
    val allergens: String = "",
    val standardPlating: String = "",
    val qcPoints: String = "",
    val yieldLossPct: Double = 0.0,
    val cookingLossPct: Double = 0.0,
    val status: String = "active",
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "recipe_ingredients")
data class RecipeIngredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val ingredientId: Long,
    val quantity: Double,
    val unit: String,
    val costOverride: Double? = null,
    val note: String = ""
)

@Entity(tableName = "stock_batches")
data class StockBatch(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ingredientId: Long,
    val batchNo: String,
    val quantity: Double,
    val unit: String,
    val expiryDate: String? = null,
    val location: String = "Dapur",
    val costPerUnit: Double = 0.0,
    val supplierId: Long? = null,
    val receivedDate: String,
    val createdAt: String
)

@Entity(tableName = "inventory_transactions")
data class InventoryTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ingredientId: Long,
    val batchId: Long? = null,
    val type: String,
    val quantity: Double,
    val unit: String,
    val unitCost: Double = 0.0,
    val refType: String = "",
    val refId: Long? = null,
    val note: String = "",
    val createdAt: String,
    val userId: Long? = null
)

@Entity(tableName = "purchase_orders")
data class PurchaseOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val supplierId: Long,
    val orderDate: String,
    val promisedDate: String? = null,
    val status: String = "draft",
    val total: Double = 0.0,
    val notes: String = "",
    val createdBy: Long? = null,
    val createdAt: String
)

@Entity(tableName = "purchase_order_items")
data class PurchaseOrderItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val poId: Long,
    val ingredientId: Long,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val total: Double
)

@Entity(tableName = "goods_receiving")
data class GoodsReceiving(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val poId: Long,
    val receivedDate: String,
    val supplierId: Long,
    val notes: String = "",
    val createdBy: Long? = null,
    val createdAt: String
)

@Entity(tableName = "receiving_items")
data class ReceivingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val grId: Long,
    val poItemId: Long,
    val ingredientId: Long,
    val batchNo: String,
    val quantity: Double,
    val unit: String,
    val expiryDate: String? = null,
    val costPerUnit: Double
)

@Entity(tableName = "production_plans")
data class ProductionPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val planDate: String,
    val recipeId: Long,
    val plannedQty: Double,
    val station: String = "Dapur",
    val eventName: String = "Regular",
    val notes: String = "",
    val status: String = "planned",
    val createdBy: Long? = null,
    val createdAt: String
)

@Entity(tableName = "production_records")
data class ProductionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val producedQty: Double,
    val wasteQty: Double = 0.0,
    val unit: String = "pcs",
    val recordedBy: Long? = null,
    val notes: String = "",
    val createdAt: String
)

@Entity(tableName = "menu_items")
data class MenuItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val category: String = "Main",
    val recipeId: Long? = null,
    val sellingPrice: Double = 0.0,
    val taxRate: Double = 0.0,
    val active: Boolean = true,
    val description: String = ""
)

@Entity(tableName = "sales_records")
data class SaleRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val menuItemId: Long,
    val saleDate: String,
    val qty: Double,
    val unitPrice: Double,
    val total: Double,
    val channel: String = "Dapur",
    val note: String = "",
    val createdAt: String
)

@Entity(tableName = "waste_records")
data class WasteRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ingredientId: Long,
    val batchId: Long? = null,
    val quantity: Double,
    val unit: String,
    val cost: Double = 0.0,
    val category: String = "Expired",
    val reason: String = "Telah lewat masa simpan",
    val station: String = "Dapur",
    val wasteDate: String,
    val correctiveAction: String = "",
    val recordedBy: Long? = null,
    val createdAt: String
)

@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val name: String,
    val startTime: String,
    val endTime: String,
    val createdAt: String
)

@Entity(tableName = "kitchen_tasks")
data class KitchenTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val date: String,
    val station: String = "Dapur",
    val assigneeId: Long? = null,
    val priority: String = "normal",
    val status: String = "open",
    val dueTime: String? = null,
    val completedAt: String? = null,
    val notes: String = "",
    val createdBy: Long? = null,
    val createdAt: String
)

@Entity(tableName = "temperature_logs")
data class TemperatureLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val processArea: String,
    val parameter: String,
    val temperature: Double,
    val unit: String = "C",
    val checkedAt: String,
    val employeeId: Long? = null,
    val result: String = "ok",
    val correctiveAction: String = "",
    val createdAt: String
)

@Entity(tableName = "safety_limits")
data class SafetyLimit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val processArea: String,
    val parameter: String,
    val minTemp: Double? = null,
    val maxTemp: Double? = null,
    val unit: String = "C",
    val note: String = ""
)

@Entity(tableName = "cleaning_logs")
data class CleaningLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val area: String,
    val task: String,
    val scheduledAt: String,
    val completedAt: String? = null,
    val employeeId: Long? = null,
    val status: String = "scheduled",
    val notes: String = "",
    val createdAt: String
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val date: String,
    val shiftId: Long? = null,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val status: String = "present",
    val notes: String = ""
)

@Entity(tableName = "training_records")
data class TrainingRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: Long,
    val title: String,
    val category: String = "Sertifikasi",
    val conductedDate: String? = null,
    val score: Double? = null,
    val expiryDate: String? = null,
    val notes: String = "",
    val createdAt: String
)

@Entity(tableName = "operational_expenses")
data class OperationalExpense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val category: String,
    val description: String,
    val amount: Double,
    val vendor: String = "",
    val note: String = "",
    val createdAt: String
)

@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String,
    val updatedAt: String
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long? = null,
    val action: String,
    val entity: String,
    val entityId: Long? = null,
    val details: String = "",
    val createdAt: String
)
