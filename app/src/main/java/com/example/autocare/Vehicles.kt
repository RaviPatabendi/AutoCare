package com.example.autocare

import com.google.firebase.database.Exclude
import java.io.Serializable

data class Vehicles(
    val make: String = "",
    val model: String = "",
    val year: String = "",
    val licensePlate: String = "",
    val color: String = "",
    val mileage: String = "0",

    val serviceDate: String = "",
    val insuranceStatus: String = "Active",
    val licenseStatus: String = "Active",

    var id: String = ""
) : Serializable {   // <-- IMPORTANT

    @Exclude
    override fun toString(): String {
        return "$make $model ($licensePlate)"
    }
}