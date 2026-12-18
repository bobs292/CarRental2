package com.example.rentacar

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Color
import android.widget.Button
import android.widget.TextView
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import android.content.Intent
import android.os.Build

data class Car(
    val name: String,
    val model: String,
    val year: Int,
    val rating: Int,
    val mileage: Int,
    val rentage: Int,
    var available: Boolean = true,
    var favourite: Boolean = false,
) : java.io.Serializable
enum class SortMode { DEFAULT, RATING, YEAR, COST }
class MainActivity : AppCompatActivity() {
    private var cars = mutableListOf(
        Car("Toyota Corolla", "Ascent Sport", 2021, 4, 42000, 55),
        Car("Mazda CX-5", "Touring", 2022, 5, 28000, 80),
        Car("Hyundai i30", "N Line", 2020, 4, 61000, 60),
        Car("Tesla Model 3", "Long Range", 2023, 5, 15000, 120),
        Car("Ford Ranger", "XLT", 2019, 3, 95000, 90),
    )
    private var sortMode = SortMode.DEFAULT
    private var position = 0

    private lateinit var displayName: TextView
    private lateinit var displayModel: TextView
    private lateinit var displayYear: TextView
    private lateinit var displayRating: TextView
    private lateinit var displayMileage: TextView
    private lateinit var displayCost: TextView
    private lateinit var displayAvailable: TextView
    private lateinit var displayCounter: TextView
    private lateinit var btnBack: Button
    private lateinit var btnNext: Button
    private lateinit var btnFavourite: Button
    private lateinit var btnRent: Button
    private lateinit var btnSortRating: Button
    private lateinit var btnSortYear: Button
    private lateinit var btnSortCost: Button

    private fun order(): List<Int> = when (sortMode) {
        SortMode.DEFAULT -> cars.indices.toList()
        SortMode.RATING -> cars.indices.sortedByDescending { cars[it].rating }
        SortMode.YEAR -> cars.indices.sortedByDescending { cars[it].year }
        SortMode.COST -> cars.indices.sortedByDescending { cars[it].rentage }
    }

    private fun currentIndex() = order()[position]
    private var index = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val sharedPrefs = getSharedPreferences("ThemePrefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPrefs.getBoolean("isDarkMode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        displayName = findViewById(R.id.displayName)
        displayModel = findViewById(R.id.displayModel)
        displayYear = findViewById(R.id.displayYear)
        displayRating = findViewById(R.id.displayRating)
        displayMileage = findViewById(R.id.displayMileage)
        displayCost = findViewById(R.id.displayCost)
        displayAvailable = findViewById(R.id.displayAvailable)
        displayCounter = findViewById(R.id.displayCounter)
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)
        btnFavourite = findViewById(R.id.btnFavourite)

        index = savedInstanceState?.getInt("index") ?: 0

        val btnToggle = findViewById<Button>(R.id.btnToggleDarkmode)

        btnBack.setOnClickListener {
            if (index > 0) {
                index--
                showCar()
            }
        }
        btnNext.setOnClickListener {
            if (index < cars.lastIndex) {
                index++
                showCar()
            }
        }
        btnFavourite.setOnClickListener {
            cars[index] = cars[index].copy(favourite = !cars[index].favourite)
            showCar()
        }
        btnRent.setOnClickListener {
            val car = cars[index]
            val intent = Intent(this, CarDetailsActivity::class.java).apply {
                putExtra("CAR", car)
            }
            startActivity(intent)
        }

        btnSortRating.setOnClickListener { setSort(SortMode.RATING) }
        btnSortYear.setOnClickListener { setSort(SortMode.YEAR) }
        btnSortCost.setOnClickListener { setSort(SortMode.COST) }

        btnToggle.setOnClickListener {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val isCurrentlyDark = currentNightMode == Configuration.UI_MODE_NIGHT_YES

            if (isCurrentlyDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                sharedPrefs.edit().putBoolean("isDarkMode", false).apply()
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                sharedPrefs.edit().putBoolean("isDarkMode", true).apply()
            }

        }
        showCar()
    }
    class CarDetailsActivity : AppCompatActivity() {
        private lateinit var displayName: TextView
        private lateinit var displayCost: TextView
        private lateinit var displayYear: TextView

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.car)

            val car = if (Build.VERSION.SDK_INT >= 33) {
                intent.getSerializableExtra("CAR", Car::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getSerializableExtra("CAR") as? Car
            }
            val name = intent.getStringExtra("CAR_NAME")
            val price = intent.getDoubleExtra("CAR_PRICE", 0.0)
            val year = intent.getIntExtra("CAR_YEAR", 0)

            findViewById<TextView>(R.id.displayName).text = name
            findViewById<TextView>(R.id.displayCost).text = "Price: $$price"
            findViewById<TextView>(R.id.displayYear).text = "Year: $year"
        }
    }
    private fun setSort(mode: SortMode) {
        val current = currentIndex()
        sortMode = if (sortMode == mode) SortMode.DEFAULT else mode
        position = order().indexOf(current)
        showCar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("index", index)
        outState.putBooleanArray("favourites", cars.map { it.favourite }.toBooleanArray())
    }
    private fun showCar() {
        val car = cars[index]

        displayName.text = car.name
        displayModel.text = car.model
        displayYear.text = getString(R.string.year_format, car.year)
        displayRating.text = getString(
            R.string.rating_format,
            "★".repeat(car.rating),
            "☆".repeat(5 - car.rating),
        )
        displayMileage.text = getString(R.string.mileage_format, car.mileage)
        displayCost.text = getString(R.string.cost_format, car.rentage)
        displayAvailable.text = getString(if (car.available) R.string.available else R.string.unavailable)
        displayAvailable.setTextColor(
            if (car.available) Color.parseColor("#2E7D32") else Color.parseColor("#C62828")
        )
        btnFavourite.text = getString(if (car.favourite) R.string.favourited else R.string.favourite)

        displayCounter.text = getString(R.string.counter_format, position + 1, cars.size)
        btnBack.isEnabled = position > 0
        btnNext.isEnabled = position < cars.lastIndex
    }


}


