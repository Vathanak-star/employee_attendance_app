package com.example.employeeattendenceapp.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.navigation.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.employeeattendenceapp.screens.HomeScreen
import com.example.employeeattendenceapp.screens.LoginScreen
import com.example.employeeattendenceapp.screens.QRScanScreen
import com.example.employeeattendenceapp.screens.ReportScreen
import com.example.employeeattendenceapp.screens.UpdateEmployee
import com.example.employeeattendenceapp.viewModel.AttendanceViewModel
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel



@Composable
fun NavigationStack(employeeViewModel: EmployeeViewModel,attendanceViewModel: AttendanceViewModel) {
    val navController = rememberNavController();

    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(route = Screen.Login.route) {
            LoginScreen(navController,employeeViewModel)
        }

        composable(route = Screen.Home.route) {
            HomeScreen(navController,employeeViewModel,attendanceViewModel)
        }

        composable(
            route = Screen.UpdateEmp.route + "?id={id},fullName={fullName},email={email},password={password},department={department},joinDate={joinDate}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("fullName") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("email") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("password") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("department") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("joinDate") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) {
            UpdateEmployee(
                navController = navController,
                id = it.arguments?.getString("id"),
                fullName = it.arguments?.getString("fullName"),
                email = it.arguments?.getString("email"),
                password = it.arguments?.getString("password"),
                department = it.arguments?.getString("department"),
                joinDate = it.arguments?.getString("joinDate")
            )
        }

        composable(route = Screen.QRScan.route) {
            QRScanScreen(navController,employeeViewModel)
        }

        composable(route = Screen.Report.route) {
            ReportScreen(navController = navController, employeeViewModel = employeeViewModel)
        }
    }
}