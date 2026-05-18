package com.azhar.refreshmentcenter.data.repository

import com.azhar.refreshmentcenter.data.model.MenuItemModel
import com.azhar.refreshmentcenter.data.remote.FirebaseDataSource
import com.azhar.refreshmentcenter.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val source = FirebaseDataSource(firestore)
    private val col get() = firestore.collection(Constants.MENU_ITEMS)

    /** Real-time menu items stream. */
    fun observeMenu(): Flow<List<MenuItemModel>> =
        source.observeCollection(Constants.MENU_ITEMS) { it.orderBy("createdAt", Query.Direction.DESCENDING) }
            .map { docs -> docs.mapNotNull { it.toObject(MenuItemModel::class.java) } }

    suspend fun upsert(item: MenuItemModel): MenuItemModel {
        val id = item.id.ifBlank { col.document().id }
        val saved = item.copy(
            id = id,
            createdAt = if (item.createdAt == 0L) System.currentTimeMillis() else item.createdAt,
            updatedAt = System.currentTimeMillis()
        )
        col.document(id).set(saved).await()
        return saved
    }

    suspend fun delete(id: String) { col.document(id).delete().await() }

    suspend fun setAvailability(id: String, available: Boolean) {
        col.document(id).update("available", available, "updatedAt", System.currentTimeMillis()).await()
    }

    /** Inserts sample menu items if the collection is empty. Safe to call at app launch. */
    suspend fun seedSampleData() {
        val existing = col.limit(1).get().await()
        if (!existing.isEmpty) return
        val now = System.currentTimeMillis()
        val samples = listOf(
            MenuItemModel(name = "Mango Shake", category = "Shakes", price = 250.0,
                description = "Fresh mango shake with milk and a hint of sugar.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Banana Shake", category = "Shakes", price = 220.0,
                description = "Creamy banana shake.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Dahi Bhalay", category = "Chaat", price = 180.0,
                description = "Soft bhalay topped with chilled yogurt and chutneys.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Chana Chaat", category = "Chaat", price = 150.0,
                description = "Spicy & tangy chickpea chaat.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Fruit Chaat", category = "Chaat", price = 200.0,
                description = "Mixed seasonal fruits with chaat masala.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Cream Chaat", category = "Chaat", price = 230.0,
                description = "Fruit chaat blended with sweet cream.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Rabri Doodh Bottle", category = "Drinks", price = 350.0,
                description = "Thick rabri doodh in a 500ml bottle.", isAvailable = true, createdAt = now),
            MenuItemModel(name = "Yakhni", category = "Winter Specials", price = 280.0,
                description = "Warm chicken yakhni soup.", isAvailable = true, isWinterSpecial = true, createdAt = now),
            MenuItemModel(name = "Hot Soup", category = "Winter Specials", price = 250.0,
                description = "Chef's special hot soup.", isAvailable = true, isWinterSpecial = true, createdAt = now)
        )
        samples.forEach { upsert(it) }
    }
}

