package com.example.employeeapp.model

import com.google.gson.annotations.SerializedName

data class DeleteEmployeeResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("message")
    val message: String
)
