package com.nammahasiru.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.nammahasiru.data.PlantEntity
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val plantsCollection = firestore.collection("plants")

    suspend fun syncPlantToCloud(plant: PlantEntity) {
        plantsCollection.document(plant.id.toString()).set(plant).await()
    }

    suspend fun fetchPlantsFromCloud(): List<PlantEntity> {
        return try {
            val snapshot = plantsCollection.get().await()
            snapshot.toObjects(PlantEntity::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
