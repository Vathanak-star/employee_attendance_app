package com.example.employeeattendenceapp.api

import android.util.Log
import androidx.compose.runtime.Composable
import com.example.employeeattendenceapp.model.Attendance
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.repository.Result
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AttendanceApi {
    private val db = FirebaseFirestore.getInstance();
    private val attendanceCollection = db.collection("attendance")
    fun fetchAllList(employeeId: String): Flow<List<Attendance>>{
        return attendanceCollection
            .whereEqualTo("employeeId",employeeId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(Attendance::class.java)
                }
            }
    }

    fun fetchEmployeeAttendanceByDate(employeeId: String, attendanceDate: String) : Flow<List<Attendance>>{
        val result = attendanceCollection
            .whereEqualTo("employeeId",employeeId)
            .whereEqualTo("attendanceDate",attendanceDate)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()

        return result.map { snapshots ->
            if(snapshots.documents.isEmpty()){
                Log.d("AttendanceFlow", "Empty Snapshot received with ${snapshots.size()} documents")
                emptyList<Attendance>()
            }
            Log.d("AttendanceFlow", "Snapshot received with ${snapshots.size()} documents")
            snapshots.documents.mapNotNull { documentSnapshot ->
                documentSnapshot.toObject(Attendance::class.java)
            }
        };
    }

    suspend fun employeeAttendanceList(employeeId: String): List<Attendance>{
        return try {
            attendanceCollection
                .whereEqualTo("employeeId",employeeId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .map { it.toObject(Attendance::class.java) }
        }catch (e: Exception){
            emptyList()
        }

    }

    fun fetchPresentList(employeeId: String): Flow<List<Attendance>> {
        return attendanceCollection
            .whereEqualTo("employeeId",employeeId)
            .whereEqualTo("attendanceStatus","Present")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(Attendance::class.java)
                }
            }
    }
    fun fetchPermissionList(employeeId: String): Flow<List<Attendance>> {
        return attendanceCollection
            .whereEqualTo("employeeId",employeeId)
            .whereEqualTo("attendanceStatus","Permission")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(Attendance::class.java)
                }
            }
    }

    fun fetchLateList(employeeId: String): Flow<List<Attendance>> {
        return attendanceCollection
            .whereEqualTo("employeeId",employeeId)
            .whereEqualTo("attendanceStatus","Late")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshots ->
                snapshots.documents.mapNotNull { documentSnapshot ->
                    documentSnapshot.toObject(Attendance::class.java)
                }
            }
    }

    fun loadCurrentEmployeeList(empId: String){
        attendanceCollection
            .whereEqualTo("employeeId",empId)
            .get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                Log.d("Testing",queryDocumentSnapshots.documents.size.toString())
                Log.d("Testing",queryDocumentSnapshots.isEmpty.toString())
                Log.d("Testing",(!queryDocumentSnapshots.isEmpty).toString())
            }

    }

    fun checkAttendanceClockIn(empId: String,dateNow: String, onClockIn: () -> Unit){
        attendanceCollection
            .whereEqualTo("employeeId",empId)
            .whereEqualTo("attendanceDate",dateNow)
            .get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                if(!queryDocumentSnapshots.isEmpty){
                    onClockIn()
                }
            }

    }

    fun checkEmployeeCurrentAttendance(empId: String,dateNow: String, onNewScan: () -> Unit){
        attendanceCollection
            .whereEqualTo("employeeId",empId)
            .whereEqualTo("attendanceDate",dateNow)
            .get()
            .addOnSuccessListener { queryDocumentSnapshots ->
                if(queryDocumentSnapshots.isEmpty){
                    onNewScan()
                }
            }
    }
    suspend fun addAttendance(attendance: Attendance): Result<String>{
        return try {
            val docRef = attendanceCollection.add(attendance).await()
            Result.Success(docRef.id)
        }catch (e: Exception){
            Result.Error(e.message ?: "Failed to add attendance")
        }
    }
}