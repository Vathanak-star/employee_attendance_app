package com.example.employeeattendenceapp.screens

import android.health.connect.datatypes.units.Length
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.StackedLineChart
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.observe
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import co.yml.charts.common.model.PlotType
import co.yml.charts.ui.piechart.charts.PieChart
import co.yml.charts.ui.piechart.models.PieChartConfig
import co.yml.charts.ui.piechart.models.PieChartData
import com.example.employeeattendenceapp.R
import com.example.employeeattendenceapp.api.AttendanceApi
import com.example.employeeattendenceapp.api.EmployeeApi
import com.example.employeeattendenceapp.model.Attendance
import com.example.employeeattendenceapp.model.Employee
import com.example.employeeattendenceapp.navigation.Screen
import com.example.employeeattendenceapp.viewModel.AttendanceViewModel
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.example.employeemangementapp.components.HeaderText
import com.example.employeemangementapp.components.NormalText
import com.example.employeemangementapp.components.SubHeaderText
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.text.toFloat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    employeeViewModel: EmployeeViewModel,
    attendanceViewModel: AttendanceViewModel
) {
    val currentUser = employeeViewModel.currentEmployee.observeAsState()
    val attendanceApi = AttendanceApi()
    val employeeAttendanceList = attendanceViewModel.employeeAttendanceList.collectAsState()

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val scroll = rememberScrollState()

    val attendance = AttendanceApi()
    val allAttendanceList by attendance.fetchAllList(employeeId = currentUser.value?.id ?: "No Id")
        .collectAsState(initial = emptyList())
    val presentList by attendance.fetchPresentList(employeeId = currentUser.value?.id ?: "No Id")
        .collectAsState(initial = emptyList())
    val LateList by attendance.fetchLateList(employeeId = currentUser.value?.id ?: "No Id")
        .collectAsState(initial = emptyList())
    val permissionList by attendance.fetchPermissionList(employeeId = currentUser.value?.id ?: "No Id")
        .collectAsState(initial = emptyList())
    var percentage by remember { mutableIntStateOf(0) }
    val currentDateTime = System.currentTimeMillis()
    val currentDate = convertMillisToDate(currentDateTime)
    var clockedInText by remember { mutableStateOf("Missing Attendance") }
    if (allAttendanceList.isNotEmpty()) {
        percentage = (presentList.size + LateList.size) * 100 / allAttendanceList.size
    }

    val context = LocalContext.current

    val pieChartData = PieChartData(
        slices = listOf(
            PieChartData.Slice("Present", presentList.size.toFloat() * 10, Color.Green),
            PieChartData.Slice("Late",LateList.size.toFloat() * 10, Color(0xFFFFA500)),
            PieChartData.Slice("Permission", permissionList.size.toFloat(), Color(0xFFF53844)),
        ),
        plotType = PlotType.Pie
    )

    val pieChartConfig = PieChartConfig(
        isAnimationEnable = true,
        showSliceLabels = true,
        animationDuration = 2000
    )


    LaunchedEffect(Unit) {
        attendanceViewModel.loadAttendance(currentUser.value?.id ?: "No Id")
        Log.d("HomeScreenUserID", currentUser.value?.id ?: "No Id")
        Log.d("HomeScreenUserID", "${allAttendanceList.size}")
        attendance.loadCurrentEmployeeList(currentUser.value?.id ?: "No Id")
        attendance.checkAttendanceClockIn(currentUser.value?.id ?: "No Id", dateNow = currentDate) {
            clockedInText = "Attendance Recorded"
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(route = Screen.QRScan.route)
                }
            ) {
                Icon(imageVector = Icons.Filled.DocumentScanner, contentDescription = null)
            }
        },

        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2337c6),
                    titleContentColor = Color.White,
                ),
                title = {
                    SubHeaderText("Dashboard", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(route = Screen.Login.route)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Localized description",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate(route = Screen.UpdateEmp.route + "?id=${currentUser.value?.id ?: "No Id"},fullName=${currentUser.value?.fullName ?: "No"},email=${currentUser.value?.email ?: "No"},password=${currentUser.value?.password ?: "No Id"},department=${currentUser.value?.department ?: "No Id"},joinDate=${currentUser.value?.joinDate ?: "No Id"}")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color.White)
                .verticalScroll(scroll)
                .height(1250.dp)
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ElevatedCard(
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 12.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF2337c6))
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    HeaderText("Welcome back,${currentUser.value?.fullName}", color = Color.White)
                    NormalText("Employee Dashboard", color = Color.White)
                }
            }

            Row(
                modifier = Modifier
                    .padding(vertical = 8.dp, horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 12.dp
                    ),
                    modifier = Modifier
                        .width(175.dp)
                        .height(120.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = Color(0xFF2337c6)),
                            contentAlignment = Alignment.Center,

                            ) {
                            Icon(
                                imageVector = Icons.Filled.StackedLineChart,
                                "icon",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        NormalText("Attendance", color = Color.Gray)
                        HeaderText("${percentage}%")
                    }
                }

                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 12.dp
                    ),
                    modifier = Modifier
                        .width(175.dp)
                        .height(120.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = Color.Green),
                            contentAlignment = Alignment.Center,

                            ) {
                            Icon(
                                imageVector = Icons.Filled.PersonAddAlt1,
                                "icon",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        NormalText("Present", color = Color.Gray)
                        HeaderText(presentList.size.toString())
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(vertical = 8.dp, horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 12.dp
                    ),
                    modifier = Modifier
                        .width(175.dp)
                        .height(120.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = Color(0xFFFFA500)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                "icon",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        NormalText("Late", color = Color.Gray)
                        HeaderText(LateList.size.toString())
                    }
                }

                ElevatedCard(
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 12.dp
                    ),
                    modifier = Modifier
                        .width(175.dp)
                        .height(120.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(shape = RoundedCornerShape(10.dp))
                                .background(color = Color.Red),
                            contentAlignment = Alignment.Center,

                            ) {
                            Icon(
                                imageVector = Icons.Filled.Dangerous,
                                "icon",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        NormalText("Permission", color = Color.Gray)
                        HeaderText(permissionList.size.toString())
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                SubHeaderText("Today's Attendance")
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(color = Color.DarkGray, shape = RoundedCornerShape(12.dp)),

                ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    NormalText("Status:", color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = if (clockedInText == "Attendance Recorded") Color.Green else Color.Red
                        )
                        Spacer(Modifier.width(6.dp))
                        HeaderText(
                            clockedInText,
                            color = if (clockedInText == "Attendance Recorded") Color.Green else Color.Red
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        NormalText("Before: 9:00 AM Present", color = Color.White)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TimerOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        NormalText("After: 9:00 AM Late", color = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                SubHeaderText("Attendance Chart")
            }

            PieChart(
                modifier = Modifier
                    .width(300.dp)
                    .height(300.dp),
                pieChartData,
                pieChartConfig
            )



            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                SubHeaderText("View Report")
            }

            Button(
                onClick = {
                    navController.navigate(route = Screen.Report.route)
                },
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2337c6)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Newspaper, "report")
                Spacer(modifier = Modifier.width(6.dp))
                SubHeaderText("Report", color = Color.White)
            }
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val attendanceModel = Attendance(
                        employeeId = currentUser.value?.id ?: "No ID",
                        employeeName = currentUser.value?.fullName ?: "No Name",
                        attendanceDate = currentDate,
                        location = "main_office",
                        attendanceStatus = "Permission"
                    )
                    attendanceApi.checkEmployeeCurrentAttendance(currentUser.value?.id ?: "No ID",currentDate){
                        Toast.makeText(context,"Permission Added", Toast.LENGTH_LONG).show()
                        attendanceViewModel.addAttendanceEmployee(attendanceModel)
                        Log.d("ScanSuccess","Current Time: $currentDate")
                        attendanceViewModel.loadAttendance(currentUser.value?.id ?: "No Id")
                        Log.d("HomeScreenUserID", currentUser.value?.id ?: "No Id")
                        Log.d("HomeScreenUserID", "${allAttendanceList.size}")
                        attendance.loadCurrentEmployeeList(currentUser.value?.id ?: "No Id")
                        attendance.checkAttendanceClockIn(currentUser.value?.id ?: "No Id", dateNow = currentDate) {
                            clockedInText = "Attendance Recorded"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.PersonOff, "permission")
                Spacer(modifier = Modifier.width(6.dp))
                SubHeaderText("Permission", color = Color.White)
            }
        }
    }
}
