package com.example.rentacar

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import android.content.Intent
import android.os.Build
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
enum class SortMode { DEFAULT, RATING, YEAR, COST }
class MainActivity : AppCompatActivity() {
    companion object {
        const val MAX_RENTAL = 400
        const val START_CREDITS = 500
    }

    private var cars = mutableListOf(
        Car("Toyota Corolla", "Ascent Sport", 2021, 4, 42000, 55,R.drawable.car_1),
        Car("Mazda CX-5", "Touring", 2022, 5, 28000, 80, R.drawable.car_2),
        Car("Hyundai i30", "N Line", 2020, 4, 61000, 400,R.drawable.car_3),
        Car("Tesla Model 3", "Long Range", 2023, 5, 15000, 120, R.drawable.car_4),
        Car("Ford Ranger", "XLT", 2019, 3, 95000, 90, R.drawable.car_5),
    )
    private var sortMode = SortMode.DEFAULT
    private var position = 0
    private var credits = START_CREDITS
    private var searchText = ""
    private lateinit var displayBalance: TextView
    private lateinit var displayName: TextView
    private lateinit var displayModel: TextView
    private lateinit var displayYear: TextView
    private lateinit var displayRating: TextView
    private lateinit var displayMileage: TextView
    private lateinit var displayCost: TextView
    private lateinit var displayAvailable: TextView
    private lateinit var displayCounter: TextView
    private lateinit var displayFavourites: TextView
    private lateinit var displayBookings: TextView
    private lateinit var ivCar: ImageView
    private lateinit var searchView: SearchView
    private lateinit var btnBack: Button
    private lateinit var btnNext: Button
    private lateinit var btnFavourite: Button
    private lateinit var btnRent: Button
    private lateinit var btnCancelBooking: Button
    private lateinit var btnSortRating: Button
    private lateinit var btnSortYear: Button
    private lateinit var btnSortCost: Button

    // This code gets the results from CarDetailsActivity
    private val detailsLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val rentedCar = result.data?.let {
            if (Build.VERSION.SDK_INT >= 33) it.getParcelableExtra("CAR", Car::class.java)
            else @Suppress("DEPRECATION") it.getParcelableExtra<Car>("CAR")
        }
        val carIndex = result.data?.getIntExtra("INDEX", -1) ?: -1
        if (result.resultCode == RESULT_OK && rentedCar != null && carIndex in cars.indices) {
            val total = rentedCar.rentage * rentedCar.rentedDays
            if (total > MAX_RENTAL) {
                toast(R.string.err_max_rental, MAX_RENTAL)
            } else if (total > credits) {
                toast(R.string.err_insufficient_credit, total, credits)
            } else {
                credits -= total
                cars[carIndex] = rentedCar.copy(available = false)
                toast(R.string.booked_toast, rentedCar.name, rentedCar.rentedDays, total)
            }
        } else {
            toast(R.string.booking_cancelled)
        }
        showCar()
    }
    private fun order(): List<Int> {
        val shown = cars.indices.filter {
            cars[it].available && (searchText.isBlank() ||
                    cars[it].name.contains(searchText, ignoreCase = true) ||
                    cars[it].model.contains(searchText, ignoreCase = true))
        }
        return when (sortMode) {
            SortMode.DEFAULT -> shown
            SortMode.RATING -> shown.sortedByDescending { cars[it].rating }
            SortMode.YEAR -> shown.sortedByDescending { cars[it].year }
            SortMode.COST -> shown.sortedBy { cars[it].rentage }
        }
    }
    private fun currentIndex() = order()[position]

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        if (savedInstanceState != null) {
            @Suppress("DEPRECATION")
            val saved = if (Build.VERSION.SDK_INT >= 33) {
                savedInstanceState.getParcelableArrayList("cars", Car::class.java)
            } else {
                savedInstanceState.getParcelableArrayList<Car>("cars")
            }
            if (saved != null) cars = saved.toMutableList()
            credits = savedInstanceState.getInt("credits", START_CREDITS)
            position = savedInstanceState.getInt("position", 0)
            sortMode = SortMode.values()[savedInstanceState.getInt("sortMode", 0)]
            searchText = savedInstanceState.getString("searchText", "")
        }

        displayBalance = findViewById(R.id.displayBalance)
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
        btnRent = findViewById(R.id.btnRent)
        btnCancelBooking = findViewById(R.id.btnCancelBooking)
        btnSortRating = findViewById(R.id.btnSortRating)
        btnSortYear = findViewById(R.id.btnSortYear)
        btnSortCost = findViewById(R.id.btnSortCost)
        val btnToggle = findViewById<Button>(R.id.btnToggleDarkmode)
        displayFavourites = findViewById(R.id.displayFavourites)
        displayBookings = findViewById(R.id.displayBookings)
        ivCar = findViewById(R.id.ivCar)
        searchView = findViewById(R.id.searchView)

        btnBack.setOnClickListener {
            if (position > 0) {
                position--
                showCar()
            }
        }
        btnNext.setOnClickListener {
            if (position < order().lastIndex) {
                position++
                showCar()
            }
        }

        btnFavourite.setOnClickListener {
            val index = currentIndex() ?: return@setOnClickListener
            cars[index] = cars[index].copy(favourite = !cars[index].favourite)
            toast(if (cars[index].favourite) R.string.added_favourite else R.string.removed_favourite)
            showCar()
        }

        ivCar.setOnLongClickListener {
            btnFavourite.performClick()
            true
        }
        btnCancelBooking.setOnClickListener { chooseBookingToCancel() }
        displayFavourites.setOnClickListener { chooseFavourite() }

        btnRent.setOnClickListener {
            val index = currentIndex()
            val intent = Intent(this, CarDetailsActivity::class.java).apply {
                putExtra("CAR", cars[index])
                putExtra("INDEX", index)
                putExtra("CREDITS", credits)
            }
            detailsLauncher.launch(intent)
        }

        btnSortRating.setOnClickListener { setSort(SortMode.RATING)}
        btnSortYear.setOnClickListener { setSort(SortMode.YEAR)}
        btnSortCost.setOnClickListener { setSort(SortMode.COST)}

        searchView.setQuery(searchText, false)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                searchText = newText ?: ""
                position = 0
                showCar()
                return true
            }
        })

        btnToggle.setOnClickListener {
            val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            val isCurrentlyDark = currentNightMode == Configuration.UI_MODE_NIGHT_YES

            if (isCurrentlyDark) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
        }
        showCar()
    }
    private fun setSort(mode: SortMode) {
        val current = currentIndex()
        sortMode = if (sortMode == mode) SortMode.DEFAULT else mode
        position = 0
        showCar()
    }
        private fun chooseFavourite(){
        val favs = cars.indices.filter {cars[it].favourite && cars[it].available}
            if (favs.isEmpty()) return
            AlertDialog.Builder(this)
                .setTitle(R.string.favourites_title)
                .setItems(favs.map {cars[it].name}.toTypedArray()) { _, which ->
                    var p = order().indexOf(favs[which])
                    if (p == -1) {
                        searchView.setQuery("", false)
                        searchText = ""
                        p = order().indexOf(favs[which])
                    }
                    if (p >= 0) position = p
                    showCar()
                }
                .show()
    }
        private fun chooseBookingToCancel() {
            val booked = cars.indices.filter {!cars[it].available}
            if(booked.isEmpty()) return
            AlertDialog.Builder(this)
                .setTitle(R.string.cancel_which_booking)
                .setItems(booked.map {
                    getString(R.string.cancel_item, cars[it].name, cars[it].rentage * cars[it].rentedDays)
                }.toTypedArray()) { _, which ->
                    val index = booked[which]
                    val refund = cars[index].rentage * cars[index].rentedDays
                    credits += refund
                    cars[index] = cars[index].copy(available = true, rentedDays = 0)
                    toast(R.string.refund_toast, refund)
                    showCar()
                }
                .show()
        }


        override fun onSaveInstanceState(outState: Bundle) {
            super.onSaveInstanceState(outState)
            outState.putParcelableArrayList("cars", ArrayList(cars))
            outState.putInt("credits", credits)
            outState.putInt("position", position)
            outState.putInt("sortMode", sortMode.ordinal)
            outState.putString("searchText", searchText)
        }

    private fun showCar() {
        displayBalance.text = getString(R.string.balance_credits, credits)
        var list = order()
        if (position > list.lastIndex) position = 0
        if (list.isEmpty()){
            displayName.text = getString(R.string.no_cars_available)
            displayModel.text = ""
            displayYear.text = ""
            displayRating.text = ""
            displayMileage.text = ""
            displayCost.text = ""
            displayAvailable.text = ""
            displayCounter.text = getString(R.string.counter_format, 0, 0)
            ivCar.setImageDrawable(null)
            btnFavourite.isEnabled = false
            btnRent.isEnabled = false
            btnBack.isEnabled = false
            btnNext.isEnabled = false
        } else {
            var car = cars[list[position]]
            ivCar.setImageResource(car.imageRes)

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
            displayAvailable.text =
                getString(if (car.available) R.string.available else R.string.unavailable)
            displayAvailable.setTextColor(
                ContextCompat.getColor(
                    this,
                    if (car.available) R.color.available_green else R.color.unavailable_red
                )
            )
            btnFavourite.text =
                getString(if (car.favourite) R.string.favourited else R.string.favourite)
            btnRent.isEnabled = true
            btnFavourite.isEnabled = true
            displayCounter.text = getString(R.string.counter_format, position + 1, cars.size)
            btnBack.isEnabled = position > 0
            btnNext.isEnabled = position < cars.lastIndex
        }
        val favNames = cars.filter { it.favourite && it.available }.map { it.name }
        displayFavourites.text = if (favNames.isEmpty()) "Favourites: none yet" else "Favourites (tap): " + favNames.joinToString(", ")

        val booked = cars.filter { !it.available }
        displayBookings.text = if (booked.isEmpty()) "No bookings yet" else booked.joinToString("\n") {
            "${it.name}: ${it.rentedDays} day(s), ${it.rentage * it.rentedDays} credits"
        }
        btnCancelBooking.isEnabled = booked.isNotEmpty()
    }
    private fun toast(@StringRes id: Int, vararg args: Any) =
        Toast.makeText(this, getString(id, *args), Toast.LENGTH_SHORT).show()
}


