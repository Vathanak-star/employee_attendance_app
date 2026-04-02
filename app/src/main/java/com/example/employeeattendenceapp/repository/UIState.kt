package com.example.employeeattendenceapp.repository

data class UIState (
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)