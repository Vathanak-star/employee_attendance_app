package com.example.employeeattendenceapp.api

import android.util.Log
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.repository.Result
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EmployeeApi {
    private val db = FirebaseFirestore.getInstance();
    private val employeeCollection = db.collection("employee")

    suspend fun updateEmployee(employee: Employee): Result<Unit>{
        return try {
            employeeCollection.document(employee.id)
                .set(employee, SetOptions.merge())
                .await()
            Result.Success(Unit)
        }catch (e: Exception){
            Result.Error(e.message ?: "Failed to update Employee")
        }
    }
    fun Login(email: String,password: String,onLogin: (document: DocumentSnapshot) -> Unit){
        employeeCollection
            .whereEqualTo("email",email)
            .whereEqualTo("password",password)
            .get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                if(!queryDocumentSnapshots.isEmpty){
                    val document = queryDocumentSnapshots.documents[0]
                    Log.d("LoginSuccess","First Document Data: ${document.getString("fullName")}")
                    onLogin(document)
                }
            }
    }
}