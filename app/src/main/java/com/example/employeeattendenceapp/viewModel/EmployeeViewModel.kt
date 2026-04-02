package com.example.employeeattendenceapp.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeeattendenceapp.api.EmployeeApi
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.repository.Result
import com.example.employeeattendenceapp.repository.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EmployeeViewModel: ViewModel() {

    private val employeeApi = EmployeeApi()
    private var _currentEmployee = MutableLiveData<Employee?>()
    val currentEmployee: LiveData<Employee?> get() = _currentEmployee

    private val _uiState = MutableStateFlow(UIState())
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()
    fun fetchEmployee(employee: Employee){
        viewModelScope.launch {
            _currentEmployee.value = employee
        }

    }

    fun isSuccessHandle(){
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSuccess = false)
        }
    }

    fun updateUser(employee: Employee){
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            when(val result = employeeApi.updateEmployee(employee)) {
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