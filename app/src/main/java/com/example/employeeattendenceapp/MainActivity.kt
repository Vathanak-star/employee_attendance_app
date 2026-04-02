package com.example.employeeattendenceapp

import android.Manifest
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelProvider
import com.example.employeeattendenceapp.navigation.NavigationStack
import com.example.employeeattendenceapp.ui.theme.EmployeeAttendenceAppTheme
import com.example.employeeattendenceapp.viewModel.AttendanceViewModel
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_LONG).show()
            finish()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        enableEdgeToEdge()
        val employeeViewModel = ViewModelProvider(this)[EmployeeViewModel::class.java]
        val attendanceViewModel = ViewModelProvider(this)[AttendanceViewModel::class.java]
        setContent {
            EmployeeAttendenceAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavigationStack(employeeViewModel,attendanceViewModel)
                }
            }
        }
    }
}