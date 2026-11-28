package com.example.hallbookingsystem.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hallbookingsystem.model.UserRole
import com.example.hallbookingsystem.ui.components.*
import com.example.hallbookingsystem.ui.theme.PrimaryTeal
import com.example.hallbookingsystem.viewmodel.AuthUiState

private val ErrorColor = Color(0xFFD32F2F)

@Composable private fun AuthCard(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White).systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Canvas(Modifier.fillMaxWidth().height(210.dp)) {
            val teal = PrimaryTeal
            drawRect(teal.copy(alpha = .12f)); drawRect(teal, topLeft = androidx.compose.ui.geometry.Offset(size.width*.16f,size.height*.48f), size = androidx.compose.ui.geometry.Size(size.width*.68f,size.height*.35f))
            for (i in 0..4) drawRect(Color.White, topLeft = androidx.compose.ui.geometry.Offset(size.width*(.23f+i*.12f),size.height*.55f), size = androidx.compose.ui.geometry.Size(size.width*.055f,size.height*.2f))
            drawRect(teal.copy(alpha = .75f), topLeft = androidx.compose.ui.geometry.Offset(size.width*.08f,size.height*.83f), size = androidx.compose.ui.geometry.Size(size.width*.84f,size.height*.035f))
        }
        Spacer(Modifier.height(20.dp)); Text("LAB & LECTURE HALL RESERVATION SYSTEM", fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp)); PrimaryButton("LOGIN", onClick = onLogin); Spacer(Modifier.height(12.dp)); PrimaryButton("REGISTER", onClick = onRegister)
    }
}

@Composable fun LoginScreen(state: AuthUiState, onLogin: (String,String,Boolean) -> Unit, onClearError: () -> Unit, onRegister: () -> Unit) {
    var userId by rememberSaveable { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var rememberMe by rememberSaveable { mutableStateOf(false) }; var forgot by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.White).systemBarsPadding().imePadding()) {
        Column(Modifier.fillMaxWidth().heightIn(min = maxHeight).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
            Text("LOGIN", Modifier.fillMaxWidth(), fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            AuthCard {
                AppTextField(userId, { userId = it; onClearError() }, "User ID")
                PasswordTextField(password, { password = it; onClearError() }, "Password")
                state.errorMessage?.let { Text(it, color = ErrorColor) }
                PrimaryButton("Sign In", !state.isLoading) { onLogin(userId, password, rememberMe) }
                if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = PrimaryTeal)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Forgot password?", Modifier.clickable { forgot = true }, color = PrimaryTeal, textDecoration = TextDecoration.Underline)
                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(rememberMe, { rememberMe = it }, colors = CheckboxDefaults.colors(checkedColor = PrimaryTeal)); Text("Remember Me") }
                }
                TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Create an account") }
            }
        }
    }
    if (forgot) AlertDialog(onDismissRequest = { forgot = false }, title = { Text("Password assistance") }, text = { Text("Please contact your university IT or department administrator to reset your password.") }, confirmButton = { TextButton(onClick = { forgot = false }) { Text("OK") } })
}

@Composable fun RegisterScreen(state: AuthUiState, onRegister: (String,String,String,String,UserRole?) -> Unit, onClearError: () -> Unit, onLogin: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }; var userId by rememberSaveable { mutableStateOf("") }; var roleName by rememberSaveable { mutableStateOf(UserRole.STUDENT.name) }
    var password by remember { mutableStateOf("") }; var confirm by remember { mutableStateOf("") }
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.White).systemBarsPadding().imePadding()) {
        Column(Modifier.fillMaxWidth().heightIn(min = maxHeight).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)) {
            Text("REGISTER", Modifier.fillMaxWidth(), fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            AuthCard {
                AppTextField(name, { name = it; onClearError() }, "Full Name")
                AppTextField(userId, { userId = it; onClearError() }, "User ID")
                PasswordTextField(password, { password = it; onClearError() }, "Password")
                PasswordTextField(confirm, { confirm = it; onClearError() }, "Confirm Password")
                Row(verticalAlignment = Alignment.CenterVertically) { UserRole.entries.forEach { option -> Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) { RadioButton(roleName == option.name, { roleName = option.name }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryTeal)); Text(option.name) } } }
                state.errorMessage?.let { Text(it, color = ErrorColor) }
                PrimaryButton("Register", !state.isLoading) { onRegister(name, userId, password, confirm, UserRole.entries.firstOrNull { it.name == roleName }) }
                if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = PrimaryTeal)
                TextButton(onClick = onLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Back to Login") }
            }
        }
    }
}
