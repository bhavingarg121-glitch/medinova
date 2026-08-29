package com.example.medinova.ui.patient

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.scale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.medinova.*
import com.example.medinova.data.DataRepository
import com.example.medinova.data.model.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PatientDashboardScreen(
    repository: DataRepository,
    onNavigate: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = repository.loggedInUser
    var isSeniorMode by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }

    val headingSize = if (isSeniorMode) 28.sp else 22.sp
    val bodySize = if (isSeniorMode) 18.sp else 14.sp
    val buttonHeight = if (isSeniorMode) 70.dp else 56.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Card with User info
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Namaste,",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF94A3B8))
                            )
                            Text(
                                text = user?.name ?: "Bhavin Patel",
                                fontSize = headingSize,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        // Settings Row (Senior Mode & Language Selector)
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Senior Mode", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                Switch(
                                    checked = isSeniorMode,
                                    onCheckedChange = { isSeniorMode = it },
                                    modifier = Modifier.scale(0.8f)
                                )
                            }
                            Text(
                                text = if (selectedLanguage == "English") "Hindi (हिन्दी)" else "English (EN)",
                                color = Color(0xFF0EA5E9),
                                fontSize = 12.sp,
                                modifier = Modifier.clickable {
                                    selectedLanguage = if (selectedLanguage == "English") "Hindi" else "English"
                                }
                            )
                        }
                    }
                }
            }

            // Quick Emergency Trigger button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
                    .clickable { onNavigate(Emergency) },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🚨",
                        fontSize = 32.sp,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                    Column {
                        Text(
                            text = if (selectedLanguage == "English") "EMERGENCY REFERENCE" else "आपातकालीन संदर्भ",
                            fontSize = headingSize,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (selectedLanguage == "English") "Get hospital navigation and safety instructions" else "अस्पताल नेविगेशन और सुरक्षा निर्देश प्राप्त करें",
                            fontSize = bodySize,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Features Grid Layout
            Text(
                text = "Healthcare Services",
                fontSize = headingSize,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Service Row 1: Scan & Cabinet
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                ServiceCard(
                    title = "📸 Scan Medicine",
                    subtitle = "Vision OCR analyzer",
                    isSeniorMode = isSeniorMode,
                    modifier = Modifier.weight(1f).height(120.dp),
                    onClick = { onNavigate(Scanner) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                ServiceCard(
                    title = "💊 My Cabinet",
                    subtitle = "Reminders & expiry schedules",
                    isSeniorMode = isSeniorMode,
                    modifier = Modifier.weight(1f).height(120.dp),
                    onClick = { onNavigate(Cabinet) }
                )
            }

            // Service Row 2: Chat Assistant & Donation
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                ServiceCard(
                    title = "🤖 AI Triage",
                    subtitle = "Symptom checker & chat",
                    isSeniorMode = isSeniorMode,
                    modifier = Modifier.weight(1f).height(120.dp),
                    onClick = { onNavigate(Assistant) }
                )
                Spacer(modifier = Modifier.width(12.dp))
                ServiceCard(
                    title = "♻️ Redistribution",
                    subtitle = "Donate excess medicines",
                    isSeniorMode = isSeniorMode,
                    modifier = Modifier.weight(1f).height(120.dp),
                    onClick = { onNavigate(Redistribution) }
                )
            }

            // Log Out Button
            Button(
                onClick = {
                    repository.logout()
                    onNavigate(Login)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2541)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Logout from MediNova", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
            }
        }
    }
}



@Composable
fun ServiceCard(
    title: String,
    subtitle: String,
    isSeniorMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = if (isSeniorMode) 20.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = if (isSeniorMode) 14.sp else 11.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun ScannerScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scannedInfo by remember { mutableStateOf<MedicineInfo?>(null) }
    var safetyInfo by remember { mutableStateOf<SafetyResponse?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var cabinetAddSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔙",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
                )
                Text(
                    text = "Vision AI Scanner",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Main scanning view mock
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color(0xFF0EA5E9))
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📸", fontSize = 48.sp)
                            Text(
                                "Place medicine package in front of camera",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Trigger scanning buttons matching mock targets
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        isScanning = true
                        scannedInfo = null
                        safetyInfo = null
                        scope.launch {
                            val result = repository.scanMedicine(File("Azee500.jpg"))
                            isScanning = false
                            if (result.isSuccess) {
                                scannedInfo = result.getOrNull()
                                // Run safety checks automatically with current cabinet medications
                                val cabRes = repository.getCabinet(repository.loggedInUser?.email ?: "")
                                val currentGenerics = cabRes.getOrNull()?.map { it.generic_name } ?: emptyList()
                                val safetyRes = repository.checkSafety(scannedInfo!!.generic_name, currentGenerics)
                                if (safetyRes.isSuccess) {
                                    safetyInfo = safetyRes.getOrNull()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Scan Azee 500", color = Color(0xFF0B132B))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        isScanning = true
                        scannedInfo = null
                        safetyInfo = null
                        scope.launch {
                            val result = repository.scanMedicine(File("Aspirin.jpg"))
                            isScanning = false
                            if (result.isSuccess) {
                                scannedInfo = result.getOrNull()
                                val cabRes = repository.getCabinet(repository.loggedInUser?.email ?: "")
                                val currentGenerics = cabRes.getOrNull()?.map { it.generic_name } ?: emptyList()
                                // For mock test, make sure Warfarin is included in cabinet to trigger red safety check
                                val safetyRes = repository.checkSafety(scannedInfo!!.generic_name, currentGenerics + listOf("Warfarin"))
                                if (safetyRes.isSuccess) {
                                    safetyInfo = safetyRes.getOrNull()
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9))
                ) {
                    Text("Scan Aspirin", color = Color(0xFF0B132B))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Medicine Intelligence Card
            scannedInfo?.let { med ->
                Text(
                    text = "Medicine Intelligence Card",
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(med.brand_name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Confidence: ${(med.confidence_score * 100).toInt()}%", color = Color(0xFF10B981), fontSize = 12.sp)
                        }
                        Text("${med.generic_name} (${med.strength})", color = Color(0xFF94A3B8), fontSize = 14.sp)
                        Divider(color = Color(0xFF0B132B), modifier = Modifier.padding(vertical = 12.dp))

                        Text("Uses:", fontWeight = FontWeight.Bold, color = Color.White)
                        med.uses.forEach { Text("• $it", color = Color(0xFF94A3B8), fontSize = 12.sp) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Warnings:", fontWeight = FontWeight.Bold, color = Color.White)
                        med.warnings.forEach { Text("• $it", color = Color(0xFFF87171), fontSize = 12.sp) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Storage:", fontWeight = FontWeight.Bold, color = Color.White)
                        Text(med.storage, color = Color(0xFF94A3B8), fontSize = 12.sp)
                        
                        Divider(color = Color(0xFF0B132B), modifier = Modifier.padding(vertical = 12.dp))

                        // Interaction warning view
                        safetyInfo?.let { safety ->
                            val alertColor = when (safety.status) {
                                "RED" -> Color(0xFFEF4444)
                                "YELLOW" -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = alertColor.copy(alpha = 0.15f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(safety.message, color = alertColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    safety.interactions.forEach { item ->
                                        Text("Interaction with ${item.trigger_drug}: ${item.interaction}", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }

                        // Add to cabinet trigger
                        Button(
                            onClick = {
                                scope.launch {
                                    val addRes = repository.addToCabinet(repository.loggedInUser?.email ?: "", med.brand_name, med.generic_name, med.expiry_date)
                                    if (addRes.isSuccess) {
                                        cabinetAddSuccess = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text(if (cabinetAddSuccess) "Added to Cabinet ✓" else "Add to My Cabinet", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CabinetScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cabinetList by remember { mutableStateOf<List<CabinetItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        val res = repository.getCabinet(repository.loggedInUser?.email ?: "")
        cabinetList = res.getOrNull() ?: emptyList()
        isLoading = false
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔙",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
                )
                Text(
                    text = "My Medicine Cabinet",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF0EA5E9))
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(cabinetList) { item ->
                        val statusColor = when (item.status) {
                            "EXPIRED" -> Color(0xFFEF4444)
                            "EXPIRING_SOON" -> Color(0xFFF59E0B)
                            else -> Color(0xFF10B981)
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(item.brand_name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                                    Text(item.generic_name, color = Color(0xFF94A3B8), fontSize = 13.sp)
                                    Text("Expiry: ${item.expiry_date}", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(statusColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(item.status, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AssistantScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputMessage by remember { mutableStateOf("") }
    var chatHistory by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var suggestedSpecialist by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔙",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
                )
                Text(
                    text = "AI Health Assistant",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            // Quick Info Banner
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0EA5E9).copy(alpha = 0.1f))
            ) {
                Text(
                    text = "This is a tool for information organizing and triage - not a diagnostic engine. Always review answers with a verified doctor.",
                    color = Color(0xFF38BDF8),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            // Chat Area
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Bottom
            ) {
                items(chatHistory) { msg ->
                    val isUser = msg["role"] == "user"
                    val bubbleColor = if (isUser) Color(0xFF0EA5E9) else Color(0xFF1C2541)
                    val textColor = if (isUser) Color(0xFF0B132B) else Color.White
                    val align = if (isUser) Alignment.End else Alignment.Start
                    
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                        Card(
                            modifier = Modifier.padding(vertical = 4.dp).widthIn(max = 280.dp),
                            colors = CardDefaults.cardColors(containerColor = bubbleColor),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(msg["content"] ?: "", color = textColor, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                        }
                    }
                }
            }

            // Specialist referral suggestions
            if (suggestedSpecialist.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Suggested specialist: $suggestedSpecialist", color = Color(0xFFF87171), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { /* Demo trigger booking */ },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Book consultation", fontSize = 10.sp, color = Color.White)
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Describe your symptoms...", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0EA5E9),
                        unfocusedBorderColor = Color(0xFF1C2541),
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputMessage.isNotEmpty()) {
                            val userMsg = mapOf("role" to "user", "content" to inputMessage)
                            chatHistory = chatHistory + userMsg
                            val currentMessage = inputMessage
                            inputMessage = ""
                            isLoading = true
                            scope.launch {
                                val result = repository.chatWithAI(currentMessage, chatHistory.dropLast(1))
                                isLoading = false
                                if (result.isSuccess) {
                                    val response = result.getOrNull()
                                    response?.let {
                                        chatHistory = chatHistory + mapOf("role" to "assistant", "content" to it["reply"].orEmpty())
                                        suggestedSpecialist = it["suggested_specialist"].orEmpty()
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.background(Color(0xFF0EA5E9), CircleShape)
                ) {
                    Text(text = "➔", color = Color(0xFF0B132B), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 2.dp), textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun EmergencyScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var symptoms by remember { mutableStateOf("") }
    var triageResponse by remember { mutableStateOf<TriageResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B132B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔙",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
                )
                Text(
                    text = "Emergency Referral Navigation",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("What symptoms are you experiencing?", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0EA5E9),
                    unfocusedBorderColor = Color(0xFF1C2541),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    isLoading = true
                    triageResponse = null
                    scope.launch {
                        val result = repository.escalateEmergency(symptoms, "Hyderabad")
                        isLoading = false
                        if (result.isSuccess) {
                            triageResponse = result.getOrNull()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("Analyze & Locate Hospitals", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            triageResponse?.let { triage ->
                val cardColor = when (triage.risk_level) {
                    "RED" -> Color(0xFFEF4444)
                    "YELLOW" -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardColor.copy(alpha = 0.15f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Risk Assessment: ${triage.risk_level}", color = cardColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(triage.guidance, color = Color.White, modifier = Modifier.padding(top = 8.dp), fontSize = 13.sp)
                    }
                }

                Text(
                    text = "Nearest Suitable Hospital Facilities",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                triage.referred_hospitals.forEach { hospital ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(hospital.name, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("${hospital.distance_km} km away", color = Color(0xFF0EA5E9), fontSize = 12.sp)
                            }
                            Text(hospital.location, color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Row(modifier = Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("📞 Contact: ${hospital.contact}", color = Color.White, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                if (hospital.emergency_facility) {
                                    Box(
                                        modifier = Modifier.background(Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("ER Available", color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RedistributionScreen(
    repository: DataRepository,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var brandName by remember { mutableStateOf("") }
    var genericName by remember { mutableStateOf("") }
    var strength by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    
    var donationListings by remember { mutableStateOf<List<DonationListing>>(emptyList()) }
    
    var isLoading by remember { mutableStateOf(false) }
    var eligibilityMessage by remember { mutableStateOf("") }
    var isEligible by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val res = repository.getDonationListings()
        donationListings = res.getOrNull() ?: emptyList()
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
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔙",
                    fontSize = 24.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp)
                )
                Text(
                    text = "Medicine Redistribution",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.1f))
            ) {
                Text(
                    text = "Enforce verified redistribution. No unprescribed selling. Medicines are matched to certified NGOs & hospital inventories after verifying shelf-life & intact packaging consistency.",
                    color = Color(0xFF34D399),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text("Donate Excess Medicine", fontWeight = FontWeight.Bold, color = Color.White)

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Brand Name (e.g. Glycomet)", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = genericName,
                onValueChange = { genericName = it },
                label = { Text("Generic Name (e.g. Metformin)", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = strength,
                    onValueChange = { strength = it },
                    label = { Text("Strength (e.g. 500 mg)", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity (tabs)", color = Color(0xFF94A3B8)) },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = expiryDate,
                onValueChange = { expiryDate = it },
                label = { Text("Expiry Date (MM/YYYY)", color = Color(0xFF94A3B8)) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0EA5E9), unfocusedBorderColor = Color(0xFF1C2541), unfocusedTextColor = Color.White, focusedTextColor = Color.White)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    isLoading = true
                    eligibilityMessage = ""
                    scope.launch {
                        val result = repository.donateMedicine(
                            repository.loggedInUser?.email ?: "",
                            brandName,
                            genericName,
                            strength,
                            quantity.toIntOrNull() ?: 10,
                            expiryDate
                        )
                        isLoading = false
                        if (result.isSuccess) {
                            val map = result.getOrNull()
                            isEligible = map?.get("eligible") as? Boolean ?: true
                            eligibilityMessage = map?.get("message") as? String ?: "Submitted successfully."
                            // Refresh listings
                            val listingsRes = repository.getDonationListings()
                            donationListings = listingsRes.getOrNull() ?: emptyList()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Text("Scan Packaging & List Donation", color = Color.White)
                }
            }

            if (eligibilityMessage.isNotEmpty()) {
                val bannerColor = if (isEligible) Color(0xFF10B981) else Color(0xFFEF4444)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = bannerColor.copy(alpha = 0.15f))
                ) {
                    Text(eligibilityMessage, color = bannerColor, modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Active Verified Donations List", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))

            donationListings.forEach { listing ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2541))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(listing.brand_name, fontWeight = FontWeight.Bold, color = Color.White)
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(listing.verification_status, color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("${listing.generic_name} (${listing.strength}) - Qty: ${listing.quantity}", color = Color(0xFF94A3B8), fontSize = 12.sp)
                        Text("Expiry: ${listing.expiry_date}", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        listing.organization_matched?.let { org ->
                            Text("Matched to: $org", color = Color(0xFF0EA5E9), fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
            }
        }
    }
}
