package com.example.employeeapp

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.example.employeeapp.databinding.ActivityMainBinding
import com.example.employeeapp.databinding.DialogCreateEmployeeBinding
import com.example.employeeapp.model.*
import com.example.employeeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val apiClient = ApiClient.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getAllEmployee()

        binding.btnCreate.setOnClickListener {
            showCreateDialog()
        }
    }

    // =============================
    // GET ALL EMPLOYEE
    // =============================
    private fun getAllEmployee() {
        apiClient.getAllEmployee().enqueue(object : Callback<EmployeeResponse> {

            override fun onResponse(
                call: Call<EmployeeResponse>,
                response: Response<EmployeeResponse>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(
                        this@MainActivity,
                        "HTTP ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val employees = response.body()?.data.orEmpty()

                if (employees.isEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Data employee kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val names = employees.map { it.name }

                val adapter = ArrayAdapter(
                    this@MainActivity,
                    android.R.layout.simple_list_item_1,
                    names
                )

                binding.lvEmployee.adapter = adapter

                binding.lvEmployee.onItemClickListener =
                    AdapterView.OnItemClickListener { _, _, position, _ ->
                        val id = employees[position].id
                        val intent = Intent(
                            this@MainActivity,
                            DetailEmployeeActivity::class.java
                        )
                        intent.putExtra("EXTRA_ID", id)
                        startActivity(intent)
                    }
            }

            override fun onFailure(call: Call<EmployeeResponse>, t: Throwable) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // =============================
    // SHOW CREATE DIALOG
    // =============================
    private fun showCreateDialog() {
        val dialogBinding = DialogCreateEmployeeBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)

        builder.setTitle("Create Employee")
        builder.setView(dialogBinding.root)

        builder.setPositiveButton("Create") { dialog, _ ->
            val name = dialogBinding.etName.text.toString().trim()
            val salary = dialogBinding.etSalary.text.toString().toIntOrNull()
            val age = dialogBinding.etAge.text.toString().toIntOrNull()

            if (name.isEmpty() || salary == null || age == null) {
                Toast.makeText(
                    this,
                    "Isi semua data",
                    Toast.LENGTH_SHORT
                ).show()
                return@setPositiveButton
            }

            createEmployee(name, salary, age) {
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    // =============================
    // CREATE EMPLOYEE (POST)
    // =============================
    private fun createEmployee(
        name: String,
        salary: Int,
        age: Int,
        onSuccess: () -> Unit
    ) {
        val body = CreateEmployeeRequest(name, salary, age)

        apiClient.createEmployee(body)
            .enqueue(object : Callback<EmployeeDetailResponse> {

                override fun onResponse(
                    call: Call<EmployeeDetailResponse>,
                    response: Response<EmployeeDetailResponse>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@MainActivity,
                            "Create gagal: HTTP ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    response.body()?.data ?: return

                    onSuccess()
                    getAllEmployee() // refresh list
                }

                override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
