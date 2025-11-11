package com.example.employeeapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.employeeapp.databinding.ActivityDetailEmployeeBinding
import com.example.employeeapp.databinding.DialogCreateEmployeeBinding
import com.example.employeeapp.model.DeleteEmployeeResponse
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.model.UpdateEmployeeRequest

import com.example.employeeapp.network.ApiClient
import retrofit2.Call
import retrofit2.Response
import retrofit2.Callback

class DetailEmployeeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailEmployeeBinding

    // api client
    private val apiClient = ApiClient.getInstance()

    companion object {
        private const val EXTRA_EMPLOYEE_ID = "extra_employee_id"

        fun newIntent(context: Context, employeeId: Int): Intent =
            Intent(context, DetailEmployeeActivity::class.java)
                .putExtra(EXTRA_EMPLOYEE_ID, employeeId)

        fun start(context: Context, employeeId: Int) {
            context.startActivity(newIntent(context, employeeId))
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailEmployeeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding){

        }
        val employeeId = intent.getIntExtra("EXTRA_ID", -1)
        if(employeeId == -1){
            Toast.makeText(
                this,
                "ID tidak valid",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        getEmployeeDetail(employeeId)
        
        // Setup button listeners
        binding.btnUpdate.setOnClickListener {
            showUpdateDialog(employeeId)
        }
        
        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation(employeeId)
        }


    }
    private fun getEmployeeDetail(id: Int){
        val response = apiClient.getEmployeeById(id)

        response.enqueue(object: Callback<EmployeeDetailResponse> {
            override fun onResponse(
                call: Call<EmployeeDetailResponse>,
                response: Response<EmployeeDetailResponse>
            ) {
                if(!response.isSuccessful){
                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "HTTP ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                val body = response.body()
                val employee = body?.data

                //update ui
                binding.txtName.text = "Name: ${employee?.name}"
                binding.txtSalary.text = "Salary: ${employee?.salary}"
                binding.txtAge.text = "Age: ${employee?.age}"
            }
            
            override fun onFailure(
                call: Call<EmployeeDetailResponse>,
                t: Throwable
            ) {
                Toast.makeText(
                    this@DetailEmployeeActivity,
                    "Error: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }
    
    // =============================
    // SHOW UPDATE DIALOG
    // =============================
    private fun showUpdateDialog(employeeId: Int) {
        val dialogBinding = DialogCreateEmployeeBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
        
        // Pre-fill dengan data saat ini
        dialogBinding.etName.setText(binding.txtName.text.toString().replace("Name: ", ""))
        dialogBinding.etSalary.setText(binding.txtSalary.text.toString().replace("salary: ", ""))
        dialogBinding.etAge.setText(binding.txtAge.text.toString().replace("Age: ", ""))

        builder.setTitle("Update Employee")
        builder.setView(dialogBinding.root)

        builder.setPositiveButton("Update") { dialog, _ ->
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

            updateEmployee(employeeId, name, salary, age) {
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }
    
    // =============================
    // UPDATE EMPLOYEE (PUT)
    // =============================
    private fun updateEmployee(
        id: Int,
        name: String,
        salary: Int,
        age: Int,
        onSuccess: () -> Unit
    ) {
        val body = UpdateEmployeeRequest(name, salary, age)

        apiClient.updateEmployee(id, body)
            .enqueue(object : Callback<EmployeeDetailResponse> {

                override fun onResponse(
                    call: Call<EmployeeDetailResponse>,
                    response: Response<EmployeeDetailResponse>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@DetailEmployeeActivity,
                            "Update gagal: HTTP ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "Employee berhasil diupdate",
                        Toast.LENGTH_SHORT
                    ).show()

                    onSuccess()
                    getEmployeeDetail(id) // refresh data
                }

                override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "Gagal: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
    
    // =============================
    // SHOW DELETE CONFIRMATION
    // =============================
    private fun showDeleteConfirmation(employeeId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Apakah Anda yakin ingin menghapus employee ini?")
            .setPositiveButton("Hapus") { dialog, _ ->
                deleteEmployee(employeeId)
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    // =============================
    // DELETE EMPLOYEE (DELETE)
    // =============================
    private fun deleteEmployee(id: Int) {
        apiClient.deleteEmployee(id)
            .enqueue(object : Callback<DeleteEmployeeResponse> {

                override fun onResponse(
                    call: Call<DeleteEmployeeResponse>,
                    response: Response<DeleteEmployeeResponse>
                ) {
                    if (!response.isSuccessful) {
                        Toast.makeText(
                            this@DetailEmployeeActivity,
                            "Delete gagal: HTTP ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }

                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "Employee berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Kembali ke MainActivity
                    finish()
                }

                override fun onFailure(call: Call<DeleteEmployeeResponse>, t: Throwable) {
                    Toast.makeText(
                        this@DetailEmployeeActivity,
                        "Gagal: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}