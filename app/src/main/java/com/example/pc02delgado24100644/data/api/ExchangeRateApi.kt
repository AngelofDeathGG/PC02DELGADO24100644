package com.example.pc02delgado24100644.data.api

import retrofit2.http.GET
import retrofit2.http.Query

data class ExchangeRateResponse(
    val base: String,
    val rates: Map<String, Double>,
    val timestamp: Long
)

interface ExchangeRateApi {
    @GET("latest.json")
    suspend fun getLatestRates(@Query("app_id") appId: String): ExchangeRateResponse
}
