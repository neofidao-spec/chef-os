package com.chefos.app.data.seed

import com.chefos.app.data.PasswordHash
import com.chefos.app.data.Time
import com.chefos.app.data.db.ChefDatabase
import com.chefos.app.data.entity.*

class Seeder(private val db: ChefDatabase) {

    suspend fun seed() {
        val users = db.users()
        if (users.count() > 0) return

        val now = Time.now()
        val today = Time.today()

        val adminId = users.insert(
            User(0, "admin", PasswordHash.hash("Admin@12345"), "admin", "Administrator", true, now)
        )
        val execId = users.insert(
            User(0, "exec", PasswordHash.hash("chefos123"), "executive_chef", "Executive Chef", true, now)
        )
        val headId = users.insert(
            User(0, "head", PasswordHash.hash("chefos123"), "head_chef", "Head Chef", true, now)
        )
        val sousId = users.insert(
            User(0, "sous", PasswordHash.hash("chefos123"), "sous_chef", "Sous Chef", true, now)
        )
        val cdpId = users.insert(
            User(0, "cdp", PasswordHash.hash("chefos123"), "chef_de_partie", "Chef de Partie", true, now)
        )
        val staffId = users.insert(
            User(0, "staff", PasswordHash.hash("chefos123"), "kitchen_staff", "Kitchen Staff", true, now)
        )

        val categories = listOf(
            "Daging", "Sayur", "Bahan Pokok", "Bumbu"
        ).map { db.categories().insert(IngredientCategory(0, it)) }

        val ingredientNames = listOf(
            "Ayam" to "kg", "Daging Sapi" to "kg", "Babi" to "kg", "Tepung" to "kg",
            "Beras" to "kg", "Minyak Goreng" to "L", "Bawang Merah" to "kg",
            "Bawang Putih" to "kg", "Cabai" to "kg", "Bayam" to "kg",
            "Telur" to "pcs", "Keju" to "kg"
        )
        val costs = mapOf(
            "Ayam" to 25000.0, "Daging Sapi" to 60000.0, "Babi" to 45000.0,
            "Tepung" to 12000.0, "Beras" to 15000.0, "Minyak Goreng" to 18000.0,
            "Bawang Merah" to 15000.0, "Bawang Putih" to 20000.0, "Cabai" to 30000.0,
            "Bayam" to 12000.0, "Telur" to 2000.0, "Keju" to 80000.0
        )
        val ingredientIds = mutableMapOf<String, Long>()
        ingredientNames.forEach { (name, unit) ->
            val categoryId = when {
                name == "Ayam" || name == "Daging Sapi" || name == "Babi" -> categories[0]
                name == "Bayam" -> categories[1]
                name == "Telur" || name == "Beras" || name == "Tepung" || name == "Keju" -> categories[2]
                else -> categories[3]
            }
            ingredientIds[name] = db.ingredients().insert(
                    Ingredient(
                        id = 0,
                        name = name,
                        categoryId = categoryId,
                        unit = unit,
                        costPerUnit = costs[name] ?: 0.0,
                        densityGPerMl = if (unit == "L") 0.92 else null,
                        packSize = if (unit == "pcs") 1.0 else null,
                        storageLocation = "Dapur",
                        minStock = if (unit == "pcs") 12.0 else 5.0,
                        maxStock = null,
                        shelfLifeDays = if (name == "Bawang Merah" || name == "Bawang Putih") 30 else 7,
                        perishable = name != "Beras" && name != "Tepung" && name != "Keju",
                        notes = "",
                        createdAt = now
                    )
                )
        }

        val supplierIds = listOf(
                "Supplier Daging Sehat",
                "Supplier Bahan Pokok",
                "Supplier Sayur"
            ).map { name ->
                db.suppliers().insert(
                    Supplier(0, name, "Budi", "081234567890", "budi@example.com", "Jl. Contoh No. 1", "7 hari", true, now)
                )
            }

        suspend fun recipe(
            code: String, name: String, category: String, yieldQty: Double, yieldUnit: String,
            prep: Int, cook: Int, loss: Double, lines: List<Triple<String, Double, String>>
        ): Long {
            val id = db.recipes().insert(
                Recipe(
                    0, code, name, category, "Resep standar dapur", "",
                    yieldQty, yieldUnit, yieldQty, prep, cook, "Panir/kukus", "Chiller", 24,
                    "Sebelum dikonsumsi", "Penyajian rata", "Suju internal dan warna matang",
                    loss, 0.0, "active", now, now
                )
            )
            lines.forEach { (ingredient, qty, unit) ->
                db.recipeIngredients().insert(
                    RecipeIngredient(0, id, ingredientIds.getValue(ingredient), qty, unit, null, "")
                )
            }
            return id
        }

        val chickenRecipe = recipe(
            "RSK-001", "Chicken Grill", "Main", 10.0, "pcs", 20, 35, 0.05,
            listOf(
                Triple("Ayam", 2.0, "kg"),
                Triple("Bawang Merah", 0.3, "kg"),
                Triple("Cabai", 0.1, "kg"),
                Triple("Minyak Goreng", 0.2, "L")
            )
        )
        val beefRecipe = recipe(
            "RSK-002", "Beef Steak", "Main", 8.0, "pcs", 25, 20, 0.03,
            listOf(
                Triple("Daging Sapi", 1.6, "kg"),
                Triple("Bawang Merah", 0.2, "kg"),
                Triple("Minyak Goreng", 0.15, "L")
            )
        )
        val riceRecipe = recipe(
            "RSK-003", "Nasi Goreng Ayam", "Main", 10.0, "pcs", 15, 10, 0.0,
            listOf(
                Triple("Beras", 1.5, "kg"),
                Triple("Telur", 6.0, "pcs"),
                Triple("Ayam", 0.5, "kg"),
                Triple("Bawang Merah", 0.2, "kg")
            )
        )
        val soupRecipe = recipe(
            "RSK-004", "Sup Ayam Bayam", "Soup", 10.0, "pcs", 20, 40, 0.02,
            listOf(
                Triple("Ayam", 1.5, "kg"),
                Triple("Bayam", 0.3, "kg"),
                Triple("Bawang Putih", 0.1, "kg"),
                Triple("Minyak Goreng", 0.1, "L")
            )
        )

        val batch1 = db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Ayam"), "BATCH-AYAM-01", 20.0, "kg", Time.offsetDays(30), "Chiller", 25000.0, supplierIds[0], Time.offsetDays(-1), now)
        )
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Daging Sapi"), "BATCH-DOG-01", 12.0, "kg", Time.offsetDays(45), "Chiller", 60000.0, supplierIds[0], Time.offsetDays(-1), now)
        )
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Beras"), "BATCH-BERA-01", 30.0, "kg", null, "Gudang", 15000.0, supplierIds[1], Time.offsetDays(-10), now)
        )
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Tepung"), "BATCH-TEP-01", 25.0, "kg", null, "Gudang", 12000.0, supplierIds[1], Time.offsetDays(-20), now)
        )
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Telur"), "BATCH-TEL-01", 120.0, "pcs", Time.offsetDays(21), "Chiller", 2000.0, supplierIds[1], Time.offsetDays(-1), now)
        )
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Bayam"), "BATCH-BAY-01", 6.0, "kg", Time.offsetDays(3), "Chiller", 12000.0, supplierIds[2], Time.offsetDays(-1), now)
        )
        // One deliberately expired batch for expiry alerts.
        db.stockBatches().insert(
            StockBatch(0, ingredientIds.getValue("Cabai"), "BATCH-CAB-01", 3.0, "kg", Time.offsetDays(-2), "Chiller", 30000.0, supplierIds[2], Time.offsetDays(-40), now)
        )

        val chickenMenu = db.menuItems().insert(
            MenuItem(0, "MENU-001", "Chicken Grill", "Main", chickenRecipe, 45000.0, 0.0, true, "Ayam grill dengan sisa bumbu")
        )
        db.menuItems().insert(
            MenuItem(0, "MENU-002", "Beef Steak", "Main", beefRecipe, 85000.0, 0.0, true, "Steak sapi dengan sayur")
        )
        val riceMenu = db.menuItems().insert(
            MenuItem(0, "MENU-003", "Nasi Goreng Ayam", "Main", riceRecipe, 30000.0, 0.0, true, "Nasi goreng porsi dapur")
        )
        db.menuItems().insert(
            MenuItem(0, "MENU-004", "Sup Ayam Bayam", "Soup", soupRecipe, 25000.0, 0.0, true, "Sup hangat dengan bayam")
        )

        val menus = db.menuItems().all()

        for (day in 0..13) {
            val date = Time.offsetDays(-day)
            listOf(
                "Chicken Grill" to 4.0,
                "Beef Steak" to 2.0,
                "Nasi Goreng Ayam" to 8.0,
                "Sup Ayam Bayam" to 5.0
            ).forEach { (name, qty) ->
                val menu = menus.firstOrNull { it.name == name } ?: return@forEach
                val price = menu.sellingPrice
                db.salesRecords().insert(
                    SaleRecord(0, menu.id, date, qty, price, qty * price, "Dapur", "", now)
                )
            }
        }

        val wasteCost = 25000.0
        db.wasteRecords().insert(
            WasteRecord(0, ingredientIds.getValue("Bayam"), null, 1.0, "kg", wasteCost, "Expired", "Telah lewat masa simpan", "Dapur", today, "Perbaiki jadwal penyimpanan", execId, now)
        )
        db.wasteRecords().insert(
            WasteRecord(0, ingredientIds.getValue("Cabai"), null, 0.5, "kg", 15000.0, "Terbuang", "Terbuang saat persiapan", "Dapur", Time.offsetDays(-1), "Tambah pemeriksaan sebelum potong", staffId, now)
        )

        val task1 = db.kitchenTasks().insert(
            KitchenTask(0, "Siapkan alat dapur", today, "Dapur", 1, "high", "open", "08:00", "", "", execId, now)
        )
        db.kitchenTasks().insert(
            KitchenTask(0, "Cek suhu chiller", today, "Chiller", 2, "normal", "open", "09:00", "", "", headId, now)
        )
        db.kitchenTasks().insert(
            KitchenTask(0, "Siapkan bahan untuk lunch", today, "Dapur", 3, "high", "done", "10:00", now, "Selesai oleh tim", execId, now)
        )
        db.kitchenTasks().insert(
            KitchenTask(0, "Rapikan gudang", Time.offsetDays(1), "Gudang", 4, "low", "open", null, "", "", headId, now)
        )

        db.temperatureLogs().insert(
            TemperatureLog(0, "Chiller", "Suhu pendingin", 3.0, "C", now, 1, "ok", "", now)
        )
        db.temperatureLogs().insert(
            TemperatureLog(0, "Chiller", "Suhu pendingin", 9.0, "C", Time.offsetDays(-1) + " 08:00:00", 2, "fail", "Pindahkan bahan dan periksa sulir", now)
        )
        db.temperatureLogs().insert(
            TemperatureLog(0, "Pelayan", "Suhu panas", 68.0, "C", Time.offsetDays(-2) + " 12:00:00", 3, "ok", "", now)
        )
        db.temperatureLogs().insert(
            TemperatureLog(0, "Pelayan", "Suhu panas", 62.0, "C", Time.offsetDays(-3) + " 12:00:00", 4, "fail", "Periksa waktu penyimpanan", now)
        )

        db.safetyLimits().insert(SafetyLimit(0, "Chiller", "Suhu pendingin", -2.0, 5.0, "C", "Chiller penyimpanan"))
        db.safetyLimits().insert(SafetyLimit(0, "Pelayan", "Suhu panas", 60.0, 90.0, "C", "Pelayan makanan panas"))
        db.safetyLimits().insert(SafetyLimit(0, "Frozen", "Suhu beku", -20.0, -15.0, "C", "Freezer"))

        db.cleaningLogs().insert(
            CleaningLog(0, "Dapur", "Cuci meja dan alat", today + " 07:00:00", null, 1, "scheduled", "", now)
        )
        db.cleaningLogs().insert(
            CleaningLog(0, "Chiller", "Pembersihan dalam", today + " 15:00:00", now + " 15:10:00", 2, "done", "Selesai", now)
        )

        repeat(6) { index ->
            db.attendance().insert(
                Attendance(0, index.toLong() + 1, today, null, "07:00:00", "15:00:00", "present", "")
            )
        }

        db.trainingRecords().insert(
            TrainingRecord(0, 1, "Food Safety Basic", "Sertifikasi", Time.offsetDays(-120), 90.0, Time.offsetDays(120), "Lengkap", now)
        )
        db.trainingRecords().insert(
            TrainingRecord(0, 2, "Alergen & Hygiene", "Pelatihan", Time.offsetDays(-60), 85.0, Time.offsetDays(180), "Lengkap", now)
        )

        db.operationalExpenses().insert(
            OperationalExpense(0, today, "Tenaga kerja", "Gaji karyawan harian", 1200000.0, "Internal", "Biaya tenaga kerja", now)
        )
        db.operationalExpenses().insert(
            OperationalExpense(0, Time.offsetDays(-1), "Listrik", "Listrik dapur", 250000.0, "PLN", "", now)
        )
        db.operationalExpenses().insert(
            OperationalExpense(0, Time.offsetDays(-2), "Gas", "Gas penggorengan", 120000.0, "Distribusi", "", now)
        )

        db.settings().put(Setting("company_name", "CHEF OS Kitchen", now))
        db.settings().put(Setting("target_food_cost_pct", "30", now))
        db.settings().put(Setting("currency", "IDR", now))
        db.settings().put(Setting("low_stock_days", "3", now))

        db.auditLogs().insert(
            AuditLog(0, adminId, "SEED", "system", 0, "Data demo dibuat untuk CHEF OS offline", now)
        )
    }
}
