package com.chefos.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chefos.app.data.Time
import com.chefos.app.data.entity.Ingredient
import com.chefos.app.data.entity.Recipe
import com.chefos.app.data.entity.RecipeIngredient
import com.chefos.app.data.repo.ChefRepository
import com.chefos.app.ui.components.Money
import com.chefos.app.ui.components.ScreenScaffold
import kotlinx.coroutines.launch

@Composable
fun RecipesScreen(repository: ChefRepository, refresh: Int) {
    val scope = rememberCoroutineScope()
    var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var ingredients by remember { mutableStateOf<List<Ingredient>>(emptyList()) }
    var costs by remember { mutableStateOf<Map<Long, Double>>(emptyMap()) }
    var showCreate by remember { mutableStateOf(false) }
    var linesRecipeId by remember { mutableStateOf<Long?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Main") }
    var description by remember { mutableStateOf("") }
    var yieldQty by remember { mutableStateOf("1") }
    var yieldUnit by remember { mutableStateOf("pcs") }
    var prepText by remember { mutableStateOf("0") }
    var cookText by remember { mutableStateOf("0") }

    var lineIngredientId by remember { mutableStateOf<Long?>(null) }
    var lineQty by remember { mutableStateOf("") }
    var lineUnit by remember { mutableStateOf("") }
    var lineCost by remember { mutableStateOf("") }
    var lineNote by remember { mutableStateOf("") }
    var lines by remember { mutableStateOf<List<RecipeIngredient>>(emptyList()) }
    var menuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(repository, refresh) {
        val loaded = repository.recipes()
        recipes = loaded
        ingredients = repository.ingredients()
        val loadedCosts = mutableMapOf<Long, Double>()
        for (recipe in loaded) {
            loadedCosts[recipe.id] = runCatching { repository.recipeCost(recipe.id).perYield }.getOrDefault(0.0)
        }
        costs = loadedCosts
    }

    LaunchedEffect(linesRecipeId) {
        linesRecipeId?.let { lines = repository.recipeLines(it) }
    }

    val selectedLineIngredient = ingredients.firstOrNull { it.id == lineIngredientId }

    ScreenScaffold(
        title = "Resep",
        subtitle = "Resep, bahan, dan biaya porsi",
        actions = {
            TextButton(onClick = {
                code = ""
                name = ""
                category = "Main"
                description = ""
                yieldQty = "1"
                yieldUnit = "pcs"
                prepText = "0"
                cookText = "0"
                showCreate = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah")
                Spacer(Modifier.width(4.dp))
                Text("Resep")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) }
            if (recipes.isEmpty()) {
                Text("Belum ada resep.")
            } else {
                recipes.forEach { recipe ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(recipe.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${recipe.code} • ${recipe.category} • hasil ${recipe.yieldQty} ${recipe.yieldUnit}")
                            Text("Biaya per hasil: ${Money(costs[recipe.id] ?: 0.0)}")
                            Text("Status: ${recipe.status}", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { linesRecipeId = recipe.id }) { Text("Edit bahan") }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Tambah resep") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Kode") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Kategori") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = yieldQty, onValueChange = { yieldQty = it }, label = { Text("Hasil") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = yieldUnit, onValueChange = { yieldUnit = it }, label = { Text("Satuan") }, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = prepText, onValueChange = { prepText = it }, label = { Text("Prep menit") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cookText, onValueChange = { cookText = it }, label = { Text("Cook menit") }, modifier = Modifier.weight(1f))
                    }
                    Text("Setelah simpan, ubah bahan resep.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val y = yieldQty.toDoubleOrNull() ?: 1.0
                    scope.launch {
                        val newId = repository.addRecipe(
                            Recipe(
                                code = code.trim(),
                                name = name.trim(),
                                category = category.trim().ifBlank { "Main" },
                                description = description,
                                yieldQty = y,
                                yieldUnit = yieldUnit.ifBlank { "pcs" },
                                prepTimeMin = prepText.toIntOrNull() ?: 0,
                                cookTimeMin = cookText.toIntOrNull() ?: 0,
                                createdAt = Time.now(),
                                updatedAt = Time.now()
                            )
                        )
                        if (newId > 0) {
                            showCreate = false
                            linesRecipeId = newId
                            message = "Resep dibuat. Lengkapi bahan resep."
                        } else {
                            message = "Gagal membuat resep"
                        }
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Batal") } }
        )
    }

    linesRecipeId?.let { recipeId ->
        AlertDialog(
            onDismissRequest = { linesRecipeId = null },
            title = { Text("Bahan resep") },
            text = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Button(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (selectedLineIngredient == null) "Pilih bahan" else "${selectedLineIngredient.name} (${selectedLineIngredient.unit})")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            ingredients.forEach { item ->
                                DropdownMenuItem(text = { Text("${item.name} (${item.unit})") }, onClick = {
                                    lineIngredientId = item.id
                                    lineUnit = item.unit
                                    menuOpen = false
                                })
                            }
                        }
                    }
                    OutlinedTextField(value = lineQty, onValueChange = { lineQty = it }, label = { Text("Qty") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lineCost, onValueChange = { lineCost = it }, label = { Text("Override biaya satuan (opsional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = lineNote, onValueChange = { lineNote = it }, label = { Text("Catatan") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val ing = selectedLineIngredient
                        val qty = lineQty.toDoubleOrNull()
                        if (ing == null || qty == null || qty <= 0.0) {
                            message = "Pilih bahan dan qty lebih dari nol"
                        } else {
                            lines = lines + RecipeIngredient(
                                recipeId = recipeId,
                                ingredientId = ing.id,
                                quantity = qty,
                                unit = lineUnit.ifBlank { ing.unit },
                                costOverride = lineCost.toDoubleOrNull(),
                                note = lineNote
                            )
                            lineQty = ""
                            lineCost = ""
                            lineNote = ""
                        }
                    }) { Text("Tambah baris") }
                    if (lines.isEmpty()) {
                        Text("Belum ada baris bahan.")
                    } else {
                        lines.forEachIndexed { index, line ->
                            val ing = ingredients.firstOrNull { it.id == line.ingredientId }
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${ing?.name ?: "Bahan"} • ${line.quantity} ${line.unit}")
                                    TextButton(onClick = { lines = lines.toMutableList().apply { removeAt(index) } }) { Text("Hapus") }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val id = linesRecipeId
                    if (id != null) {
                        scope.launch {
                            repository.replaceRecipeLines(id, lines)
                            linesRecipeId = null
                            message = "Bahan resep diperbarui"
                            val loaded = repository.recipes()
                            recipes = loaded
                            val loadedCosts = mutableMapOf<Long, Double>()
                            for (recipe in loaded) loadedCosts[recipe.id] = runCatching { repository.recipeCost(recipe.id).perYield }.getOrDefault(0.0)
                            costs = loadedCosts
                        }
                    }
                }) { Text("Simpan bahan") }
            },
            dismissButton = { TextButton(onClick = { linesRecipeId = null }) { Text("Batal") } }
        )
    }
}