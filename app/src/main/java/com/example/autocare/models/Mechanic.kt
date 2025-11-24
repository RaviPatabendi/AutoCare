package com.example.autocare.models

data class Mechanic(
    val email: String = "",
    val garageName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val rating: Double = 0.0,
    val contact: String = "",
    val isListed: Boolean = true
)
