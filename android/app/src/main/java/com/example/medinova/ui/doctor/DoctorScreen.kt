package com.example.medinova.ui.doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.medinova.*
import com.example.medinova.data.DataRepository
import com.example.medinova.data.model.Appointment
import com.example.medinova.data.model.HandoffSummary
import kotlinx.coroutines.launch

@Composable
fun DoctorDashboardScreen(
    repository: DataRepository,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val doctorUser = repository.loggedInUser
    var appointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
    var selectedAppt by remember { mutableStateOf<Appointment?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Intake verification states
    var isEditingSummary by remember { mutableStateOf(false) }
    var verifiedMessage by remember { mutableStateOf("") }
    
    // Custom intake edit states
    var chiefComplaint by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var timelineSummary by remember { mutableStateOf("") }
    var rxNotes by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

    fun loadAppointments() {
        scope.launch {
            val res = repository.getAppointments(doctorUser?.email ?: "", "DOCTOR")
            appointments = res.getOrNull() ?: emptyList()
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadAppointments()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header Info
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Doctor Dashboard", color = Color(0xFF0EA5E9), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(doctorUser?.name ?: "Dr. Anjali Sharma", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = "${doctorUser?.specialization ?: "General Physician"} | License: ${doctorUser?.registration_number ?: "DMC/44391"}",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text(
                        text = "Logout",
                        color = Color(0xFFEF4444),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            repository.logout()
                            onNavigate(Login)
                        }
                    )
                }
            }

            if (selectedAppt == null) {
                // Appointments List View
                Text("Today's Appointment Schedule", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))
                
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF0EA5E9))
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(appointments) { appt ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable {
                                        selectedAppt = appt
                                        verifiedMessage = ""
                                        isEditingSummary = false
                                        rxNotes = ""
                                        
                                        // Load existing summary defaults
                                        // For demo, we auto-trigger pre-consultation summary if not already populated
                                        if (appt.ai_summary == null) {
                                            scope.launch {
                                                val mockChatHistory = listOf(
                                                    mapOf("role" to "user", "content" to "I have high fever and mild chest discomfort for 2 days."),
                                                    mapOf("role" to "assistant", "content" to "I flagged high risk due to chest tightness. Consult immediately.")
                                                )
                                                val sumRes = repository.generateHandoff(appt.id, mockChatHistory)
                                                if (sumRes.isSuccess) {
                                                    val freshAppt = appt.copy(ai_summary = sumRes.getOrNull())
                                                    selectedAppt = freshAppt
                                                    chiefComplaint = freshAppt.ai_summary?.chief_complaint ?: ""
                                                    duration = freshAppt.ai_summary?.duration ?: ""
                                                    timelineSummary = freshAppt.ai_summary?.timeline_summary ?: ""
                                                }
                                            }
                                        } else {
                                            chiefComplaint = appt.ai_summary.chief_complaint
                                            duration = appt.ai_summary.duration
                                            timelineSummary = appt.ai_summary.timeline_summary
                                        }
                                    },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541))
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(appt.patient_name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                                        Text(appt.time, color = Color(0xFF94A3B8), fontSize = 12.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (appt.status == "UPCOMING") Color(0xFF0EA5E9).copy(alpha = 0.2f) else Color(0xFF10B981).copy(alpha = 0.2f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = appt.status,
                                            color = if (appt.status == "UPCOMING") Color(0xFF0EA5E9) else Color(0xFF10B981),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Pre-consultation AI Intake Detail View (Human-in-the-loop)
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔙 Back to List",
                            color = Color(0xFF0EA5E9),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                selectedAppt = null
                                loadAppointments()
                            }
                        )
                        Text(
                            text = "AI Patient Summary",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Intake Summary for ${selectedAppt!!.patient_name}", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Human-in-the-loop card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (!isEditingSummary) {
                                Text("Chief Complaint:", fontWeight = FontWeight.Bold, color = Color(0xFF0EA5E9), fontSize = 12.sp)
                                Text(chiefComplaint, color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(bottom = 12.dp))

                                Text("Symptom Duration:", fontWeight = FontWeight.Bold, color = Color(0xFF0EA5E9), fontSize = 12.sp)
                                Text(duration, color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(bottom = 12.dp))

                                Text("Suspected Interactions:", fontWeight = FontWeight.Bold, color = Color(0xFF0EA5E9), fontSize = 12.sp)
                                Text(selectedAppt!!.ai_summary?.suspected_interactions ?: "None flagged", color = Color(0xFFF87171), fontSize = 14.sp, modifier = Modifier.padding(bottom = 12.dp))

                                Text("AI Clinical Narrative:", fontWeight = FontWeight.Bold, color = Color(0xFF0EA5E9), fontSize = 12.sp)
                                Text(timelineSummary, color = Color.White, fontSize = 14.sp)
                            } else {
                                // Editing Form fields
                                OutlinedTextField(
                                    value = chiefComplaint,
                                    onValueChange = { chiefComplaint = it },
                                    label = { Text("Chief Complaint", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF0B132B), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = duration,
                                    onValueChange = { duration = it },
                                    label = { Text("Symptom Duration", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF0B132B), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = timelineSummary,
                                    onValueChange = { timelineSummary = it },
                                    label = { Text("AI Clinical Narrative", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth().height(100.dp).padding(bottom = 8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF0B132B), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Doctor Verification Actions", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (verifiedMessage.isEmpty()) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = repository.verifyHandoff(selectedAppt!!.id, "VERIFIED", null, "AI summary verified directly.")
                                        if (res.isSuccess) {
                                            verifiedMessage = "Summary Verified & Completed ✓"
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                            ) {
                                Text("✓ Verify", color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (isEditingSummary) {
                                        // Save edits
                                        scope.launch {
                                            val custom = HandoffSummary(chiefComplaint, duration, emptyList(), "None", timelineSummary)
                                            val res = repository.verifyHandoff(selectedAppt!!.id, "EDITED", custom, "AI summary edited by physician.")
                                            if (res.isSuccess) {
                                                verifiedMessage = "Summary Saved & Completed ✓"
                                                isEditingSummary = false
                                            }
                                        }
                                    } else {
                                        isEditingSummary = true
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                            ) {
                                Text(if (isEditingSummary) "Save Edits" else "✏️ Edit", color = Color(0xFF0B132B))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    scope.launch {
                                        val res = repository.verifyHandoff(selectedAppt!!.id, "REJECTED", null, "AI summary rejected by physician.")
                                        if (res.isSuccess) {
                                            verifiedMessage = "Summary Rejected & Notes Captured Manually ✗"
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                            ) {
                                Text("Reject", color = Color.White)
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.2f))
                        ) {
                            Text(verifiedMessage, color = Color(0xFF10B981), fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp), fontSize = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Consultation Notes / Prescription", fontWeight = FontWeight.Bold, color = Color.White)
                    OutlinedTextField(
                        value = rxNotes,
                        onValueChange = { rxNotes = it },
                        placeholder = { Text("Type prescriptions, dosages, and recommendations...", color = Color(0xFF94A3B8)) },
                        modifier = Modifier.fillMaxWidth().height(120.dp).padding(top = 8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0EA5E9),
                            unfocusedBorderColor = Color(0xFF1C2541),
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White
                        )
                    )
                }
            }
        }
    }
}
