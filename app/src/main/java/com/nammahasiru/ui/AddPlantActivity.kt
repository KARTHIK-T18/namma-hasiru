package com.nammahasiru.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.nammahasiru.R
import com.nammahasiru.data.PlantEntity
import com.nammahasiru.viewmodel.PlantViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class AddPlantActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PLANT_ID = "extra_plant_id"
    }

    private lateinit var viewModel: PlantViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var photoUri: Uri? = null
    private var photoPath: String = ""
    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0
    private var editingPlant: PlantEntity? = null

    // FIX #9: Camera launcher using ActivityResultContracts (modern API)
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                findViewById<ImageView>(R.id.ivPlantPhoto).setImageURI(photoUri)
            }
        }

    // FIX #10: Location + Camera runtime permission launcher
    private val permLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val locationGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
            if (locationGranted) fetchLocation()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_plant)

        viewModel = ViewModelProvider(this)[PlantViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val plantId = intent.getIntExtra(EXTRA_PLANT_ID, -1)
        if (plantId != -1) {
            // Edit/status-update mode — load existing plant
            lifecycleScope.launch {
                editingPlant = viewModel.getById(plantId)
                editingPlant?.let { populateFields(it) }
            }
        }

        // Request permissions on entry
        permLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.CAMERA
            )
        )

        // Take photo button
        findViewById<Button>(R.id.btnTakePhoto).setOnClickListener {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                launchCamera()
            } else {
                permLauncher.launch(arrayOf(Manifest.permission.CAMERA))
            }
        }

        // Get GPS button
        findViewById<Button>(R.id.btnGetLocation).setOnClickListener { fetchLocation() }

        // Save button
        findViewById<Button>(R.id.btnSave).setOnClickListener { savePlant() }
    }

    // FIX #11: Actually call FusedLocationProviderClient
    private fun fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                currentLat = location.latitude
                currentLng = location.longitude
                findViewById<TextView>(R.id.tvLocation).text =
                    "GPS: %.5f, %.5f".format(currentLat, currentLng)
            } else {
                Toast.makeText(this, "Could not get location. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun launchCamera() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val photoFile = File.createTempFile("PLANT_${timeStamp}_", ".jpg", storageDir)
        photoPath = photoFile.absolutePath
        photoUri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", photoFile)
        cameraLauncher.launch(photoUri)
    }

    private fun populateFields(plant: PlantEntity) {
        findViewById<EditText>(R.id.etSpeciesName).setText(plant.speciesName)
        currentLat = plant.latitude
        currentLng = plant.longitude
        findViewById<TextView>(R.id.tvLocation).text =
            "GPS: %.5f, %.5f".format(plant.latitude, plant.longitude)
        photoPath = plant.photoPath
        val spinner = findViewById<Spinner>(R.id.spinnerStatus)
        val statuses = resources.getStringArray(R.array.plant_statuses)
        spinner.setSelection(statuses.indexOf(plant.status).coerceAtLeast(0))
    }

    private fun savePlant() {
        val species = findViewById<EditText>(R.id.etSpeciesName).text.toString().trim()
        if (species.isEmpty()) {
            Toast.makeText(this, "Please enter a species name", Toast.LENGTH_SHORT).show()
            return
        }
        if (currentLat == 0.0 && currentLng == 0.0) {
            Toast.makeText(this, "Please get GPS location first", Toast.LENGTH_SHORT).show()
            return
        }
        val status = findViewById<Spinner>(R.id.spinnerStatus).selectedItem.toString()
        val now = System.currentTimeMillis()

        if (editingPlant != null) {
            // Update existing
            val updated = editingPlant!!.copy(
                speciesName = species,
                status = status,
                photoPath = if (photoPath.isNotEmpty()) photoPath else editingPlant!!.photoPath,
                lastUpdated = now
            )
            viewModel.update(updated)
        } else {
            // Insert new plant and schedule 90-day reminder
            val plant = PlantEntity(
                speciesName = species,
                latitude = currentLat,
                longitude = currentLng,
                photoPath = photoPath,
                datePlanted = now,
                status = "Unknown",
                lastUpdated = now
            )
            viewModel.insertAndScheduleReminder(plant, applicationContext)
        }
        finish()
    }
}
