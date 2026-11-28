package com.example.hallbookingsystem.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import com.example.hallbookingsystem.model.Hall
import com.example.hallbookingsystem.model.SessionType

@Composable fun HallCard(hall: Hall, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(hall.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(hall.building, color = Color(0xFFBDBDBD), fontSize = 14.sp)
                }
                Surface(color = Color(0xFF00878A), shape = RoundedCornerShape(50)) {
                    Text(if (hall.type == SessionType.LECTURE) "Lecture Hall" else "Lab", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color.White, fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = if (hall.hasAc) Color(0xFF2E7D32) else Color(0xFF616161), shape = RoundedCornerShape(50)) {
                    Text(if (hall.hasAc) "AC Available" else "Non-AC", Modifier.padding(horizontal = 10.dp, vertical = 5.dp), color = Color.White, fontSize = 12.sp)
                }
                Text("Capacity: ${hall.capacity} students", color = Color(0xFFBDBDBD), fontSize = 14.sp)
            }
        }
    }
}
