package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.model.User
import com.example.hallbookingsystem.model.UserRole

@Composable fun SettingsScreen(currentUser: User, onLogout: () -> Unit) {
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Color(0xFF242424))) {
        Text("Settings", Modifier.fillMaxWidth().background(Color(0xFF00878A)).statusBarsPadding().padding(horizontal = 20.dp, vertical = 20.dp), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxSize().weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Profile", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    ProfileField("Full Name", currentUser.name)
                    ProfileField("User ID", currentUser.userId)
                    ProfileField("Role", if (currentUser.role == UserRole.STUDENT) "Student" else "Lecturer")
                }
            }
            Surface(Modifier.fillMaxWidth(), color = Color(0xFF3D3D3D), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("App Info", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    ProfileField("Application Version", "1.0.0")
                }
            }
            Button(onClick = { showLogoutConfirmation = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))) { Text("Logout", color = Color.White) }
        }
    }
    if (showLogoutConfirmation) AlertDialog(
        onDismissRequest = { showLogoutConfirmation = false },
        title = { Text("Log out?") },
        text = { Text("Are you sure you want to log out of your account?") },
        confirmButton = { TextButton(onClick = { showLogoutConfirmation = false; onLogout() }) { Text("Logout", color = Color(0xFFD32F2F)) } },
        dismissButton = { TextButton(onClick = { showLogoutConfirmation = false }) { Text("Cancel") } },
    )
}

@Composable private fun ProfileField(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = Color(0xFFBDBDBD), fontSize = 13.sp)
        Text(value, color = Color.White, fontSize = 16.sp)
    }
}
