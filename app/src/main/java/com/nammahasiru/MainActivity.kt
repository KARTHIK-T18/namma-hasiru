package com.nammahasiru

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.nammahasiru.ui.AddPlantActivity
import com.nammahasiru.ui.PlantAdapter
import com.nammahasiru.viewmodel.PlantViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: PlantViewModel
    private lateinit var adapter: PlantAdapter

    // FIX #4: Runtime permission launcher for notifications (Android 13+)
    private val notificationPermLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled silently */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Request POST_NOTIFICATIONS on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // FIX #5: Set up ViewModel
        viewModel = ViewModelProvider(this)[PlantViewModel::class.java]

        // FIX #6: Wire RecyclerView with adapter
        val rvPlants = findViewById<RecyclerView>(R.id.rvPlants)
        adapter = PlantAdapter { plant ->
            // Launch status-update screen (opens AddPlantActivity in edit mode)
            val intent = Intent(this, AddPlantActivity::class.java)
            intent.putExtra(AddPlantActivity.EXTRA_PLANT_ID, plant.id)
            startActivity(intent)
        }
        rvPlants.layoutManager = LinearLayoutManager(this)
        rvPlants.adapter = adapter

        // FIX #7: Observe plant list and compute survival score live
        val tvTotal = findViewById<TextView>(R.id.tvTotalPlanted)
        val tvSurvival = findViewById<TextView>(R.id.tvSurvivalRate)

        viewModel.allPlants.observe(this) { plants ->
            adapter.submitList(plants)
            tvTotal.text = "Total Planted: ${plants.size}"
            val alive = plants.count { it.status.equals("Alive", ignoreCase = true) }
            val rate = if (plants.isNotEmpty()) (alive * 100 / plants.size) else 0
            tvSurvival.text = "Survival Rate: $rate%"
        }

        // FIX #8: FAB opens AddPlantActivity
        findViewById<FloatingActionButton>(R.id.fabAddPlant).setOnClickListener {
            startActivity(Intent(this, AddPlantActivity::class.java))
        }
    }
}
