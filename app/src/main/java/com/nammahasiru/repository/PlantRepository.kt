package com.nammahasiru.repository

import com.nammahasiru.data.PlantDao
import com.nammahasiru.data.PlantEntity
import kotlinx.coroutines.flow.Flow

class PlantRepository(private val plantDao: PlantDao) {

    val allPlants: Flow<List<PlantEntity>> = plantDao.getAllPlants()

    suspend fun getPlantById(id: Int): PlantEntity? = plantDao.getPlantById(id)

    suspend fun insertPlant(plant: PlantEntity) = plantDao.insertPlant(plant)

    suspend fun updatePlant(plant: PlantEntity) = plantDao.updatePlant(plant)

    suspend fun deletePlant(plant: PlantEntity) = plantDao.deletePlant(plant)
}
