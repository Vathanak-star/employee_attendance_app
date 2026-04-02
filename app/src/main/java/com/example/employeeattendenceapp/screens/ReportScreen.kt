package com.example.employeeattendenceapp.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.employeeattendenceapp.R
import com.example.employeeattendenceapp.api.AttendanceApi
import com.example.employeeattendenceapp.model.Attendance
import com.example.employeeattendenceapp.navigation.Screen
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.example.employeemangementapp.components.HeaderText
import com.example.employeemangementapp.components.NormalText
import com.example.employeemangementapp.components.SubHeaderText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(navController: NavController, employeeViewModel: EmployeeViewModel) {
    val currentUser = employeeViewModel.currentEmployee.observeAsState()
    val attendanceApi = AttendanceApi()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    var selectedDate by remember { mutableStateOf<Long?>(null) }
    var showModal by remember { mutableStateOf(false) }

    val allAttendanceList by attendanceApi.fetchAllList(currentUser.value?.id ?: "No ID")
        .collectAsState(initial = emptyList())
    val attendanceByDate by attendanceApi.fetchEmployeeAttendanceByDate(
        currentUser.value?.id ?: "No ID", selectedDate?.let { convertMillisToDate(it) } ?: "")
        .collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        attendanceApi.loadCurrentEmployeeList(currentUser.value?.id ?: "No ID")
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
                    SubHeaderText("Report", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Report.route) { inclusive = true }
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
                modifier = Modifier.padding(16.dp)
            ) {
                SubHeaderText("View Attendance Report")
                Spacer(Modifier.height(3.dp))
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
                    SubHeaderText("Filter Attendance By Date: ")
                }
                Spacer(Modifier.height(9.dp))
                OutlinedTextField(
                    value = selectedDate?.let {
                        convertMillisToDate(
                            it
                        )
                    } ?: "",
                    onValueChange = {

                    },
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
            }

            OutlinedButton(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                onClick = {
                    selectedDate = null
                }
            ) {
                SubHeaderText("Reset Date")
            }
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = null
                )
                Spacer(Modifier.width(6.dp))
                SubHeaderText("List of Attendance: ")
            }

            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                items(if (selectedDate == null) allAttendanceList else  attendanceByDate) { attendanceList ->
                    ElevatedCard(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFFF8E7))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                SubHeaderText(attendanceList.employeeName, color = Color.Black)
                                NormalText("Attendance Date: ${attendanceList.attendanceDate}")
                            }

                            Box(
                                modifier = Modifier
                                    .clip(shape = RoundedCornerShape(10.dp))
                                    .background(
                                        color = when(attendanceList.attendanceStatus){
                                            "Present" -> Color(0xFF52A447)
                                            "Late" -> Color(0xFFFFA500)
                                            else -> Color.Red
                                        }

                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                NormalText(
                                    attendanceList.attendanceStatus,
                                    color = Color.White,
                                    modifier = Modifier.padding(
                                        horizontal = 8.dp,
                                        vertical = 4.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }


        }
    }
}
