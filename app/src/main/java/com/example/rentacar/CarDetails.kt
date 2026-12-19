package com.example.rentacar

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import android.widget.Toast
class CarDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.car)

        val car: Car? = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("CAR", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("CAR")
        }
        val index = intent.getIntExtra("INDEX", -1)
        val credits = intent.getIntExtra("CREDITS", 0)

        if (car == null || index == -1) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        findViewById<TextView>(R.id.displayName).text = car.name
        findViewById<TextView>(R.id.displayModel).text = car.model
        findViewById<TextView>(R.id.displayYear).text = car.year.toString()
        findViewById<TextView>(R.id.displayRating).text = "★".repeat(car.rating) + "☆".repeat(5 - car.rating)
        findViewById<TextView>(R.id.displayMileage).text = getString(R.string.km, car.mileage)
        findViewById<TextView>(R.id.displayCost).text = getString(R.string.credits_day, car.rentage)
        findViewById<TextView>(R.id.displayAvailable).text = if (car.available) "Available" else "Unavailable"

        val etDays = findViewById<EditText>(R.id.etDays)
        val displayTotal = findViewById<TextView>(R.id.displayTotal)

        etDays.doAfterTextChanged {
            val days = it.toString().toIntOrNull() ?: 0
            displayTotal.text =
                getString(R.string.total_credits_you_have, car.rentage * days, credits)
        }
        findViewById<Button>(R.id.btnBook).setOnClickListener {
            val days = etDays.text.toString().toIntOrNull() ?: 0
            val total = car.rentage * days

            if (!car.available) {
                Toast.makeText(this, "${car.name} is currently unavailable", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (days <= 0) {
                etDays.error = "Enter at least 1 day"
                return@setOnClickListener
            }
            if (total > MainActivity.MAX_RENTAL) {
                Toast.makeText(this, "A rental cannot exceed ${MainActivity.MAX_RENTAL} credits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (total > credits) {
                Toast.makeText(this, "Insufficient credit: need $total, you have $credits", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = Intent().apply {
                putExtra("CAR", car.copy(rentedDays = days))
                putExtra("INDEX", index)
            }
            setResult(RESULT_OK, result)
            finish()
        }

        findViewById<Button>(R.id.btnCancelBooking).setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}