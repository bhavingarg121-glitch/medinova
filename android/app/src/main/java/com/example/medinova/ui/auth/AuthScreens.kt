package com.example.medinova.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.medinova.*
import com.example.medinova.data.DataRepository
import com.example.medinova.data.model.User
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0B132B), Color(0xFF1C2541))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Logo / Header Section
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "🏥 MediNova",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0EA5E9),
                        fontSize = 42.sp
                    )
                )
                Text(
                    text = "AI-Powered Healthcare Coordination",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Description Slider Mock
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541).copy(alpha = 0.8f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Unified Health Intelligence",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Scan medicine packages, track cabinet expiry schedules, consult verified doctors, and redistribution excess supplies with built-in AI interaction checks.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF94A3B8),
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.padding(top = 16.dp),
                        lineHeight = 20.sp
                    )
                }
            }

            // Button Action
            Button(
                onClick = { onNavigate(Login) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B132B)
                )
            }
        }
    }
}

@Composable
fun LoginScreen(
    repository: DataRepository,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("patient@medinova.com") }
    var password by remember { mutableStateOf("password123") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = "Sign in to access your health portal",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8)),
                modifier = Modifier.padding(bottom = 32.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    focusedLabelColor = Color(0xFF0EA5E9),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = Color(0xFF94A3B8)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    focusedLabelColor = Color(0xFF0EA5E9),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 16.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = ""
                    scope.launch {
                        val result = repository.login(email, password)
                        isLoading = false
                        if (result.isSuccess) {
                            val user = result.getOrNull()
                            if (user?.role == "DOCTOR") {
                                onNavigate(DoctorDashboard)
                            } else {
                                onNavigate(PatientDashboard)
                            }
                        } else {
                            errorMessage = result.exceptionOrNull()?.message ?: "Login failed"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                shape = RoundedCornerShape(8.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color(0xFF0B132B))
                } else {
                    Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B132B))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = { onNavigate(SignUp) }) {
                Text(
                    text = "Don't have an account? Sign Up",
                    color = Color(0xFF0EA5E9)
                )
            }
        }
    }
}

@Composable
fun SignUpScreen(
    repository: DataRepository,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("PATIENT") }
    var isDoctor = selectedRole == "DOCTOR"
    
    var dob by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            Text(
                text = "Join MediNova today",
                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8)),
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Role selection toggles
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("PATIENT", "DOCTOR", "CAREGIVER").forEach { role ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick = { selectedRole = role },
                        label = { Text(role) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0EA5E9),
                            selectedLabelColor = Color(0xFF0B132B),
                            containerColor = Color(0xFF1C2541),
                            labelColor = Color(0xFF94A3B8)
                        )
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    focusedLabelColor = Color(0xFF0EA5E9),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    focusedLabelColor = Color(0xFF0EA5E9),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password", color = Color(0xFF94A3B8)) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    focusedLabelColor = Color(0xFF0EA5E9),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isDoctor) {
                OutlinedTextField(
                    value = specialization,
                    onValueChange = { specialization = it },
                    label = { Text("Specialization (e.g. Cardiologist)", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = registrationNumber,
                    onValueChange = { registrationNumber = it },
                    label = { Text("Medical License Number", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
            } else {
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth (DD/MM/YYYY)", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (City)", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
            }

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 12.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    isLoading = true
                    errorMessage = ""
                    scope.launch {
                        val user = User(
                            email = email,
                            name = name,
                            role = selectedRole,
                            dob = dob,
                            location = location,
                            specialization = specialization,
                            registration_number = registrationNumber,
                            experience = if (isDoctor) 5 else null
                        )
                        val result = repository.signup(user, password)
                        isLoading = false
                        if (result.isSuccess) {
                            if (isDoctor) {
                                onNavigate(DoctorDashboard)
                            } else {
                                onNavigate(PatientDashboard)
                            }
                        } else {
                            errorMessage = result.exceptionOrNull()?.message ?: "Signup failed"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                shape = RoundedCornerShape(8.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color(0xFF0B132B))
                } else {
                    Text("Sign Up", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B132B))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = { onNavigate(Login) }) {
                Text(
                    text = "Already have an account? Login",
                    color = Color(0xFF0EA5E9)
                )
            }
        }
    }
}
