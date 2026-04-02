package com.example.employeeattendenceapp.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Attendance (
    @DocumentId
    val id: String = "",
    val employeeId: String = "",
    val employeeName: String = "",
    val attendanceDate: String = "",
    val attendanceStatus: String = "",
    val location: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null
)