package com.example.employeeattendenceapp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeeattendenceapp.R
import com.example.employeeattendenceapp.api.EmployeeApi
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.navigation.Screen
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.example.employeemangementapp.components.ClickableText
import com.example.employeemangementapp.components.HeaderText
import com.example.employeemangementapp.components.NormalText
import com.example.employeemangementapp.components.SubHeaderText

@Composable
fun LoginScreen(navController: NavController,employeeViewModel: EmployeeViewModel){
    val employeeApi = EmployeeApi()

    val isLoading = remember { mutableStateOf(false) }
    val emailTxt = remember { mutableStateOf("") }
    val passwordTxt = remember { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White),

        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.mangement_logo),
                contentDescription = "app_logo",
                Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            HeaderText("Employee Attendance App")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .padding(24.dp)
        ) {
            SubHeaderText("Email Address")
            Spacer(modifier = Modifier.height(3.dp))
            OutlinedTextField(
                value = emailTxt.value,
                onValueChange = {emailTxt.value = it},
                label = { Text("Enter your email")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            SubHeaderText("Password")
            Spacer(modifier = Modifier.height(3.dp))
            OutlinedTextField(
                value = passwordTxt.value,
                onValueChange = {passwordTxt.value = it},
                label = { Text("Enter your password")},
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if(emailTxt.value.isNotBlank() && passwordTxt.value.isNotBlank()){
                        isLoading.value = true
                        employeeApi.Login(emailTxt.value,passwordTxt.value){ document ->
                            val currentUser = Employee(
                                id = document.id,
                                fullName = document.getString("fullName") ?: "No available",
                                email = document.getString("email") ?: "Not available",
                                password = document.getString("password") ?: "No Password",
                                department = document.getString("department") ?: "Not available",
                                joinDate = document.getString("joinDate") ?: "Not available",
                            )
                            employeeViewModel.fetchEmployee(currentUser)
                            navController.navigate(route = Screen.Home.route)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2337c6)),
                shape = RoundedCornerShape(16.dp)
            ) {
                if(isLoading.value){
                    CircularProgressIndicator(
                        modifier = Modifier,
                        color = Color.White,
                    )
                }else{
                    Icon(Icons.AutoMirrored.Filled.Login,"signup")
                    Spacer(modifier = Modifier.width(6.dp))
                    SubHeaderText("Login", color = Color.White)
                }

            }
        }

    }
}