package com.example.rentacar

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import android.os.Build
class CarDetailsActivity : AppCompatActivity() {
    private val USER_NAME = "Bob"
    private lateinit var displayName : TextView
    private lateinit var displayDays: TextView
    private lateinit var displayCost: TextView
    private lateinit var displayYear: TextView
    private lateinit var displayTotal: TextView
    private lateinit var ivCar: ImageView
    private lateinit var etDays: EditText
    private lateinit var btnBook: Button

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        setContentView(R.layout.car)

        val car = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("CAR", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Car>("CAR")
        }
        if (car == null) {
            finish()
            return
        }

        val carIndex = intent.getIntExtra("INDEX", -1)
        val credits = intent.getIntExtra("CREDITS", 0)

        displayName.text = findViewById(R.id.displayName)
        displayYear.text = getString(R.string.year_format, car.year)
        displayCost.text = getString(R.string.cost_format, car.rentage)
        displayTotal.text = "Total: 0 credits (balance: $credits)"

        etDays.doAfterTextChanged {
            val days = it.toString().toIntOrNull() ?: 0
            displayTotal.text = "Total: ${car.rentage * days} credits (balance: $credits)"
        }
        btnBook.setOnClickListener {
            val days = etDays.text.toString().toIntOrNull() ?: 0
            val total = car.rentage * days

            if (days < 1){
                etDays.error = "Enter at least 1 day"
            } else if (total > MainActivity.MAX_RENTAL) {
                Toast.makeText(this, "A rental cannot exceed ${MainActivity.MAX_RENTAL} credits", Toast.LENGTH_SHORT).show()
            } else if (total > credits){
                Toast.makeText(this, "A rental cannot exceed ${MainActivity.MAX_RENTAL} credits", Toast.LENGTH_SHORT).show()
            } else {
                val result = Intent().apply {
                    putExtra("CAR", car.copy(rentedDays = days))
                    putExtra("INDEX", carIndex)
                }
                setResult(RESULT_OK, result)
                finish()
            }
        }
    }

}