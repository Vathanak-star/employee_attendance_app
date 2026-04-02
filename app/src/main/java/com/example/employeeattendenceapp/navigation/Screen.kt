package com.example.employeeattendenceapp.navigation

sealed class Screen(val route: String) {
    object  Login: Screen("login_screen")
    object  Home: Screen("home_screen")

    object UpdateEmp: Screen("update_employee")
    object  QRScan: Screen("qr_scan_screen")
    object  Report: Screen("report_screen")
}