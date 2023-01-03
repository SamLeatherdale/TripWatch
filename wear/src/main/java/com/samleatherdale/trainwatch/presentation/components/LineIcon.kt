package com.samleatherdale.trainwatch.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.samleatherdale.trainwatch.model.TripPlannerTransportation
import com.samleatherdale.trainwatch.presentation.theme.getLineColor

@Composable
fun LineIcon(transport: TripPlannerTransportation) {
    Box(
        modifier = Modifier
            .background(
                color = getLineColor(transport),
                shape = CircleShape
            )
            .border(
                width = 1.dp, color = Color.White, shape = CircleShape
            )
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Text(
            text = transport.resolveName(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}