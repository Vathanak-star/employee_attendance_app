package com.example.employeeattendenceapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeeattendenceapp.api.AttendanceApi
import com.example.employeeattendenceapp.model.Attendance
import com.example.employeeattendenceapp.repository.Result
import com.example.employeeattendenceapp.repository.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AttendanceViewModel: ViewModel() {
    private val attendanceApi = AttendanceApi()
    private val _uiState = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    private val _employeeAttendanceList = MutableStateFlow<List<Attendance>>(emptyList())
    val employeeAttendanceList: StateFlow<List<Attendance>> = _employeeAttendanceList.asStateFlow()

    fun loadAttendance(employeeId: String){
        viewModelScope.launch {
            _employeeAttendanceList.value = attendanceApi.employeeAttendanceList(employeeId)
        }
    }
    fun addAttendanceEmployee(attendance: Attendance){
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when(val result = attendanceApi.addAttendance(attendance)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSuccess = true,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }

    }
}