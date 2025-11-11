package com.example.employeeapp.network

import com.example.employeeapp.model.CreateEmployeeRequest
import com.example.employeeapp.model.DeleteEmployeeResponse
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.model.EmployeeResponse
import com.example.employeeapp.model.UpdateEmployeeRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    // digunakana karena kita mau call api dengan url = BASE_URL+ "/employees"
    @GET("employees")
    fun getAllEmployee(): Call<EmployeeResponse>


    // handle cal api untuk detail employee
    // url = base_url + "/employees/{id}"
    @GET("employees/{id}")
    fun getEmployeeById(
        @Path("id") id: Int
    ): Call<EmployeeDetailResponse>
    
    @POST("create")
    fun createEmployee(
        @Body body: CreateEmployeeRequest
    ): Call<EmployeeDetailResponse>
    
    @PUT("update/{id}")
    fun updateEmployee(
        @Path("id") id: Int,
        @Body body: UpdateEmployeeRequest
    ): Call<EmployeeDetailResponse>
    
    @DELETE("delete/{id}")
    fun deleteEmployee(
        @Path("id") id: Int
    ): Call<DeleteEmployeeResponse>

}