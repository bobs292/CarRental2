package com.example.rentacar

import android.os.Build
import android.os.Parcel
import android.os.Parcelable

data class Car (
    val name: String,
    val model: String,
    val year: Int,
    val rating: Int,
    val mileage: Int,
    val rentage: Int,
    val imageRes: Int,
    var available: Boolean = true,
    var favourite: Boolean = false,
    var rentedDays: Int = 0,
) : Parcelable {

    private constructor(p: Parcel) : this(
    name = p.readString() ?: "",
    model = p.readString() ?: "",
    year = p.readInt(),
    rating = p.readInt(),
    mileage = p.readInt(),
    rentage = p.readInt(),
    imageRes = p.readInt(),
    available = p.readByte() != 0.toByte(),
    favourite = p.readByte() != 0.toByte(),
    rentedDays = p.readInt()
    )
    override fun writeToParcel(p: Parcel, flags: Int) {
        p.writeString(name)
        p.writeString(model)
        p.writeInt(year)
        p.writeInt(rating)
        p.writeInt(mileage)
        p.writeInt(rentage)
        p.writeInt(imageRes)
        p.writeByte(if (available) 1 else 0)
        p.writeByte(if (favourite) 1 else 0)
        p.writeInt(rentedDays)
    }
    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<Car> {
        override fun createFromParcel(parcel: Parcel) = Car(parcel)
        override fun newArray(size: Int): Array<Car?> = arrayOfNulls(size)
    }

    val car = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra("CAR", Car::class.java)
    } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra<Car>("CAR")
    }
}
