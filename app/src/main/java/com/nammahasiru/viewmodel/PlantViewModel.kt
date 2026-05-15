package com.nammahasiru.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.nammahasiru.data.AppDatabase
import com.nammahasiru.data.PlantEntity
import com.nammahasiru.repository.PlantRepository
import com.nammahasiru.worker.ReminderWorker
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PlantRepository
    val allPlants: LiveData<List<PlantEntity>>

    init {
        val plantDao = AppDatabase.getDatabase(application).plantDao()
        repository = PlantRepository(plantDao)
        allPlants = repository.allPlants.asLiveData()
    }

    suspend fun getById(id: Int): PlantEntity? = repository.getPlantById(id)

    fun insert(plant: PlantEntity) = viewModelScope.launch {
        repository.insertPlant(plant)
    }

    fun update(plant: PlantEntity) = viewModelScope.launch {
        repository.updatePlant(plant)
    }

    fun delete(plant: PlantEntity) = viewModelScope.launch {
        repository.deletePlant(plant)
    }

    // FIX #13: Insert plant and schedule WorkManager 90-day reminder in one call
    fun insertAndScheduleReminder(plant: PlantEntity, context: Context) =
        viewModelScope.launch {
            repository.insertPlant(plant)

            val data = workDataOf(
                "PLANT_ID" to plant.id,
                "SPECIES_NAME" to plant.speciesName
            )

            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(90, TimeUnit.DAYS)
                .setInputData(data)
                .addTag("reminder_${plant.id}")
                .build()

            WorkManager.getInstance(context).enqueue(request)
        }
}
