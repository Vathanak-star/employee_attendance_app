package com.example.employeeattendenceapp.screens

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.employeeattendenceapp.R
import com.example.employeeattendenceapp.api.AttendanceApi
import com.example.employeeattendenceapp.model.Attendance
import com.example.employeeattendenceapp.navigation.Screen
import com.example.employeeattendenceapp.qr_code.QRCodeAnalyzer
import com.example.employeeattendenceapp.viewModel.AttendanceViewModel
import com.example.employeeattendenceapp.viewModel.EmployeeViewModel
import com.example.employeemangementapp.components.HeaderText
import com.example.employeemangementapp.components.SubHeaderText
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("ServiceCast")
@Composable
fun QRScanScreen(navController: NavController,employeeViewModel: EmployeeViewModel){
    val currentUser = employeeViewModel.currentEmployee.observeAsState()

    val attendanceViewModel: AttendanceViewModel = viewModel()
    val uiState by attendanceViewModel.uiState.collectAsState()
    val attendanceApi = AttendanceApi();

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val scope = rememberCoroutineScope()
    var scanResult by remember { mutableStateOf<String>("Attendance Recorded Finish") }

    val currentDateTime = System.currentTimeMillis()
    val currentDate = convertMillisToDate(currentDateTime)



    LaunchedEffect(scannedCode) {
        if(scannedCode != null){
            val attendance = Attendance(
                employeeId = currentUser.value?.id ?: "No ID",
                employeeName = currentUser.value?.fullName ?: "No Name",
                attendanceDate = currentDate,
                location = scannedCode ?: "Invalid Location Scan",
                attendanceStatus = checkTime()
            )
            attendanceApi.checkEmployeeCurrentAttendance(currentUser.value?.id ?: "No ID",currentDate){
                attendanceViewModel.addAttendanceEmployee(attendance)
                scanResult = "Success"
                Log.d("ScanSuccess", scannedCode?: "No Success Try again")
                Log.d("ScanSuccess","Current Time: $currentDate")
            }
        }

    }

    if(showSheet && scannedCode != null){
        ModalBottomSheet(
            onDismissRequest = {
                showSheet = false
                scannedCode = null
            },
            sheetState = sheetState
        ) {
            BottomSheetContent(
                scannedCode = scannedCode.orEmpty(),
                resultText = scanResult,
                onClose = {
                    showSheet = false
                    scannedCode = null
                    scanResult = "Attendance Recorded Finish"
                },
                onBack = {
                    navController.navigate(route = Screen.Home.route)
                }
            )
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
                    SubHeaderText("Attendance Scan", color = Color.White)
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate(route = Screen.Home.route)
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
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {

            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().apply {
                            setSurfaceProvider(previewView.surfaceProvider)
                        }
                        val analyzer = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build().also {
                                it.setAnalyzer(
                                    ContextCompat.getMainExecutor(ctx),
                                    QRCodeAnalyzer { qrCode ->
                                        if (!showSheet) {
                                            scannedCode = qrCode
                                            showSheet = true
                                        }
                                    }
                                )
                            }
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analyzer
                        )
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameSize = 280.dp.toPx()
                val left = (size.width - frameSize) / 2
                val top = (size.height - frameSize) / 2
                val right = left + frameSize
                val bottom = top + frameSize

                drawRect(
                    color = Color.Black.copy(alpha = 0.3f),
                    size = size
                )

                drawRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(frameSize, frameSize),
                    blendMode = BlendMode.Clear
                )

                val squareSize = 20.dp.toPx()
                val numSquares = 5
                val startOffset = squareSize / 2

                fun drawSquare(x: Float, y: Float) {
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(x - squareSize/2, y - squareSize/2),
                        size = Size(squareSize, squareSize)
                    )
                }

                for (i in 0 until numSquares) {
                    drawSquare(left + startOffset + i * squareSize, top + startOffset)
                    if (i > 0) {
                        drawSquare(left + startOffset, top + startOffset + i * squareSize)
                    }
                }

                for (i in 0 until numSquares) {
                    drawSquare(right - startOffset - i * squareSize, top + startOffset)
                    if (i > 0) {
                        drawSquare(right - startOffset, top + startOffset + i * squareSize)
                    }
                }

                for (i in 0 until numSquares) {
                    drawSquare(left + startOffset + i * squareSize, bottom - startOffset)
                    if (i > 0) {
                        drawSquare(left + startOffset, bottom - startOffset - i * squareSize)
                    }
                }

                for (i in 0 until numSquares) {
                    drawSquare(right - startOffset - i * squareSize, bottom - startOffset)
                    if (i > 0) {
                        drawSquare(right - startOffset, bottom - startOffset - i * squareSize)
                    }
                }
            }
        }
    }

}


@SuppressLint("NewApi")
fun checkTime(): String {
    val now = LocalTime.now()
    val cutOffTime = LocalTime.of(9,1)
    val lateTrue = now.isAfter(cutOffTime)
    return if(lateTrue){
        "Late"
    }else{
        "Present"
    }
}

@Composable
fun BottomSheetContent(
    scannedCode: String,
    resultText: String,
    onClose: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if(resultText == "Success"){
            Icon(imageVector = Icons.Filled.CheckCircle,contentDescription = null, tint = Color.Green, modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(8.dp))
            SubHeaderText("Result: ${resultText}")
        }else{
            Icon(imageVector = Icons.Filled.Warning,contentDescription = null, tint = Color(0xFFFFA500), modifier = Modifier.size(60.dp))
            Spacer(Modifier.height(8.dp))
            SubHeaderText("Result: ${resultText}")
        }
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.LocationOn,contentDescription = null, tint = Color.Red)
            Spacer(Modifier.width(8.dp))
            SubHeaderText(scannedCode)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(){
            OutlinedButton(onClick = onBack) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.ExitToApp,contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Back")
                }
                
            }
            Spacer(Modifier.width(60.dp))
            OutlinedButton(onClick = onClose) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.Close,contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Close")
                }
            }
        }

    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun BottomSheetPreview(){
    BottomSheetContent(
        "Main Office",
        "Attendance Recorded Today",
        onBack = {

        },
        onClose = {

        }
    )
}