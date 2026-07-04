package com.example.pc02delgado24100644.data.model

import com.google.firebase.Timestamp

data class Conversion(
    val uid: String = "",
    val amount: Double = 0.0,
    val fromCurrency: String = "",
    val toCurrency: String = "",
    val result: Double = 0.0,
    val rate: Double = 0.0,
    val timestamp: Timestamp = Timestamp.now()
)
