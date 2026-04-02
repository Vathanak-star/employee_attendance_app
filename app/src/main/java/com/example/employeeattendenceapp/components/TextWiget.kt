package com.example.employeemangementapp.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun HeaderText(text: String,modifier: Modifier? = Modifier,color: Color? = Color.Black){
    Text(
        text,
        color = color ?: Color.Black,
        modifier = modifier ?: Modifier,
        style = TextStyle(
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Default,
        )
    )
}

@Composable
fun SubHeaderText(text: String,modifier: Modifier? = Modifier,color: Color? = Color.Black){
    Text(
        text,
        color = color ?: Color.Black,
        modifier = modifier ?: Modifier,
        style = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Default,
        )
    )
}

@Composable
fun NormalText(text: String,modifier: Modifier? = Modifier,color: Color? = Color.Black){
    Text(
        text,
        color = color ?: Color.Black,
        modifier = modifier ?: Modifier,
        style = TextStyle(
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.Default,
        )
    )
}

@Composable
fun ClickableText(text: String,onClick: () -> Unit){
    Text(
        text,
        style = TextStyle(
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Default,
        ),
        modifier = Modifier.clickable(){
            onClick()
        }
    )
}


