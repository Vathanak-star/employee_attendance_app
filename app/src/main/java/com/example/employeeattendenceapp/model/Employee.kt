package com.example.employeeattendenceapp.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class Employee(
    @DocumentId
    val id: String = "",
    val fullName: String= "",
    val email: String = "",
    val password: String = "",
    val department: String = "",
    val joinDate: String = "",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @ServerTimestamp
    val updatedAt: Timestamp? = null
)