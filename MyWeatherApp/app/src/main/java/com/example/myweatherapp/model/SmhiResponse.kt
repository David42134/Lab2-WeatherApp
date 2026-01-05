package com.example.myweatherapp.model

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class SmhiResponse(
    val timeSeries: List<TimeSeries>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class TimeSeries(
    val validTime: String,
    val parameters: List<Parameter>
)

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class Parameter(
    val name: String,
    val values: List<Double>
)
