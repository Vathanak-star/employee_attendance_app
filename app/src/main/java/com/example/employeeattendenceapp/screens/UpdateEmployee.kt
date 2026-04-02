package com.example.employeeattendenceapp.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.employeeattendenceapp.R
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.navigation.Screen
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.example.employeemangementapp.components.SubHeaderText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateEmployee(navController: NavController,id: String?,fullName:String?,email:String?,password:String?,department:String?,joinDate: String?) {
    val employeeViewModel: EmployeeViewModel = viewModel()
    val uiState by employeeViewModel.uiState.collectAsState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val departmentList: List<String> =
        listOf("Cleaner", "Cashier", "Mobile Developer", "Web Developer", "Accountant")
    var expanded2 by remember { mutableStateOf(false) }
    var selectedDepartmentItem by remember { mutableStateOf(departmentList[0]) }

    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var showModal by remember { mutableStateOf(false) }

    val fullNameTxt = remember { mutableStateOf("") }
    val emailTxt = remember { mutableStateOf("") }
    val passwordTxt = remember { mutableStateOf("") }
    val context = LocalContext.current
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    LaunchedEffect(Unit) {
        fullNameTxt.value = fullName.toString()
        emailTxt.value = email.toString()
        passwordTxt.value = password.toString()
        selectedDepartmentItem = department.toString()
        val dateLong = formatter.parse(joinDate.toString())?.time ?: 0L
        selectedDate = dateLong
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            Toast.makeText(context, "Employee Updated Success", Toast.LENGTH_LONG).show()
            Log.d("UpdateEmployee", "Created Successfully")
            employeeViewModel.isSuccessHandle()
            navController.navigate(Screen.Home.route) {
                popUpTo(Screen.UpdateEmp.route) { inclusive = true }
            }
        }
    }


    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),

        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2337c6),
                    titleContentColor = Color.White,
                ),
                title = {
                    SubHeaderText("Update Profile", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.UpdateEmp.route) { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Localized description",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Image(
                        painter = painterResource(id = R.drawable.mangement_logo),
                        "logo",
                        modifier = Modifier.size(34.dp)
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
            ) {

                //Full Name Text field
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PersonOutline,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    SubHeaderText("Full Name *")
                }
                OutlinedTextField(
                    value = fullNameTxt.value,
                    onValueChange = { fullNameTxt.value = it },
                    label = { Text("Enter full name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                //Email Address Text field
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    SubHeaderText("Email Address *")
                }
                OutlinedTextField(
                    value = emailTxt.value,
                    onValueChange = { emailTxt.value = it },
                    label = { Text("employee@email.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                //Password Text Field
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    SubHeaderText("Password *")
                }
                OutlinedTextField(
                    value = passwordTxt.value,
                    onValueChange = { passwordTxt.value = it },
                    label = { Text("Enter password") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))

                //Department Part Cat wheel
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Laptop,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    SubHeaderText("Department *")
                }
                Spacer(Modifier.height(3.dp))
                ExposedDropdownMenuBox(
                    modifier = Modifier.fillMaxWidth(),
                    expanded = expanded2,
                    onExpandedChange = { expanded2 = !expanded2 }
                ) {
                    OutlinedTextField(
                        // Apply menuAnchor to the anchor component
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        value = selectedDepartmentItem,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded2) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded2,
                        onDismissRequest = { expanded2 = false }
                    ) {
                        departmentList.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedDepartmentItem = option
                                    expanded2 = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                //Join Date
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarToday,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    SubHeaderText("Join Date *")
                }
                Spacer(Modifier.height(3.dp))
                OutlinedTextField(
                    value = selectedDate?.let { convertMillisToDate(it) } ?: "",
                    onValueChange = { },
                    placeholder = { Text("MM/DD/YYYY", color = Color.Black) },
                    enabled = false,
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Select date")
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = Color.Gray,
                        disabledTextColor = Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(selectedDate) {
                            awaitEachGesture {
                                awaitFirstDown(pass = PointerEventPass.Initial)
                                val upEvent =
                                    waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                if (upEvent != null) {
                                    showModal = true
                                }
                            }
                        }
                )

                if (showModal) {
                    DatePickerModal(
                        onDateSelected = { selectedDate = it },
                        onDismiss = { showModal = false }
                    )
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                //Button Add update Maybe
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        // Add Emp
                        Log.d(
                            "UpdateEmployee", "FullName: ${fullNameTxt.value} ," +
                                    "Email: ${emailTxt.value} ," +
                                    "Password: ${passwordTxt.value} ," +
                                    "department: ${selectedDepartmentItem} ," +
                                    "joinDate: ${selectedDate?.let { convertMillisToDate(it) } ?: ""}, "
                        )
                        val employee = Employee(
                            id = id.toString(),
                            fullName = fullNameTxt.value,
                            email = emailTxt.value,
                            password = passwordTxt.value,
                            department = selectedDepartmentItem,
                            joinDate = selectedDate?.let { convertMillisToDate(it) } ?: "")

                        if (fullNameTxt.value.isNotBlank() && emailTxt.value.isNotBlank() && passwordTxt.value.isNotBlank() && !uiState.isLoading && (selectedDate?.let {
                                convertMillisToDate(
                                    it
                                )
                            } ?: "").isNotBlank()) {
                            employeeViewModel.updateUser(employee)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2337c6)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        androidx.compose.material3.Icon(Icons.Filled.Add, "signup")
                        Spacer(modifier = Modifier.width(6.dp))
                        SubHeaderText("Update Employee", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DatePickerModal(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}
