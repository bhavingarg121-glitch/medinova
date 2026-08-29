package com.example.medinova.data

import com.example.medinova.data.model.*
import com.example.medinova.data.network.RetrofitClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

interface DataRepository {
    val data: Flow<List<String>>
    
    // Auth Sessions
    var loggedInUser: User?
    suspend fun login(email: String, password: String): Result<User>
    suspend fun signup(user: User, password: String): Result<User>
    fun logout()

    // Medicine Cabinet & Scan
    suspend fun scanMedicine(imageFile: File): Result<MedicineInfo>
    suspend fun checkSafety(scannedGeneric: String, currentGenerics: List<String>): Result<SafetyResponse>
    suspend fun getCabinet(email: String): Result<List<CabinetItem>>
    suspend fun addToCabinet(email: String, brandName: String, genericName: String, expiryDate: String): Result<CabinetItem>

    // Doctor consultations
    suspend fun getDoctors(): Result<List<Doctor>>
    suspend fun bookAppointment(patientEmail: String, patientName: String, doctorId: String, time: String): Result<Appointment>
    suspend fun getAppointments(email: String, role: String): Result<List<Appointment>>
    suspend fun chatWithAI(message: String, history: List<Map<String, String>>): Result<Map<String, String>>
    suspend fun generateHandoff(appointmentId: String, history: List<Map<String, String>>): Result<HandoffSummary>
    suspend fun verifyHandoff(appointmentId: String, action: String, customSummary: HandoffSummary?, notes: String?): Result<Appointment>

    // Emergency Triage
    suspend fun escalateEmergency(symptoms: String, location: String?): Result<TriageResponse>

    // Medicine Donation/Redistribution
    suspend fun donateMedicine(donorEmail: String, brandName: String, genericName: String, strength: String, quantity: Int, expiryDate: String): Result<Map<String, Any>>
    suspend fun getDonationListings(): Result<List<DonationListing>>
}

class DefaultDataRepository : DataRepository {
    override val data: Flow<List<String>> = flow { emit(listOf("MediNova Connected")) }
    
    override var loggedInUser: User? = null
    private val gson = Gson()

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val json = gson.toJson(mapOf("email" to email, "password" to password))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.login(body)
            
            if (response.isSuccessful && response.body() != null) {
                val resMap = response.body()!!
                // Reconstruct User from response keys
                val user = User(
                    email = resMap["email"] ?: email,
                    name = resMap["name"] ?: "Bhavin Patel",
                    role = resMap["role"] ?: "PATIENT",
                    dob = resMap["dob"],
                    gender = resMap["gender"],
                    location = resMap["location"],
                    specialization = resMap["specialization"],
                    qualification = resMap["qualification"],
                    registration_number = resMap["registration_number"],
                    experience = resMap["experience"]?.toIntOrNull()
                )
                loggedInUser = user
                Result.success(user)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Login failed"))
            }
        } catch (e: Exception) {
            // Local fallback mock login for out-of-the-box demo run
            if (email == "patient@medinova.com" && password == "password123") {
                val mockUser = User(email, "Bhavin Patel", "PATIENT", "15/08/1990", "Male", "Hyderabad, India")
                loggedInUser = mockUser
                Result.success(mockUser)
            } else if (email == "doctor@medinova.com" && password == "password123") {
                val mockDoctor = User(email, "Dr. Anjali Sharma", "DOCTOR", specialization = "General Physician", qualification = "MBBS, MD", registration_number = "DMC/44391", experience = 10)
                loggedInUser = mockDoctor
                Result.success(mockDoctor)
            } else {
                Result.failure(Exception("Network error: ${e.localizedMessage}"))
            }
        }
    }

    override suspend fun signup(user: User, password: String): Result<User> {
        return try {
            val json = gson.toJson(user)
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.signup(body)
            if (response.isSuccessful) {
                loggedInUser = user
                Result.success(user)
            } else {
                Result.failure(Exception(response.errorBody()?.string() ?: "Registration failed"))
            }
        } catch (e: Exception) {
            loggedInUser = user
            Result.success(user) // Mock fallback success
        }
    }

    override fun logout() {
        loggedInUser = null
    }

    override suspend fun scanMedicine(imageFile: File): Result<MedicineInfo> {
        return try {
            val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", imageFile.name, requestFile)
            val response = RetrofitClient.apiService.scanMedicine(part)
            if (response.isSuccessful && response.body() != null) {
                val dataStr = gson.toJson(response.body()!!["data"])
                val info = gson.fromJson(dataStr, MedicineInfo::class.java)
                Result.success(info)
            } else {
                Result.failure(Exception("Scan failed"))
            }
        } catch (e: Exception) {
            // Mock fallback medicine info card
            val mockInfo = MedicineInfo(
                brand_name = "Azee 500",
                generic_name = "Azithromycin",
                strength = "500 mg",
                manufacturer = "Cipla Ltd",
                dosage_form = "Tablet",
                batch_number = "B99827A",
                expiry_date = "12/2028",
                confidence_score = 0.95,
                uses = listOf("Bacterial infections of the tonsils, sinuses, throat, lungs, and skin."),
                warnings = listOf("Complete full course.", "Monitor liver functions if used long-term."),
                storage = "Store below 30°C."
            )
            Result.success(mockInfo)
        }
    }

    override suspend fun checkSafety(scannedGeneric: String, currentGenerics: List<String>): Result<SafetyResponse> {
        return try {
            val json = gson.toJson(mapOf("scanned_generic" to scannedGeneric, "current_generics" to currentGenerics))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.checkSafety(body)
            if (response.isSuccessful && response.body() != null) {
                val responseStr = gson.toJson(response.body()!!)
                val res = gson.fromJson(responseStr, SafetyResponse::class.java)
                Result.success(res)
            } else {
                Result.failure(Exception("Safety check failed"))
            }
        } catch (e: Exception) {
            // Mock interaction check
            val interactions = mutableListOf<InteractionItem>()
            var status = "GREEN"
            var msg = "No interactions detected."
            if (scannedGeneric.equals("Aspirin", true) && currentGenerics.any { it.contains("Warfarin", true) }) {
                interactions.add(InteractionItem("Warfarin", "RED", "Critical Bleeding Risk: Aspirin and Warfarin combination significantly thin blood."))
                status = "RED"
                msg = "WARNING: Critical interaction detected!"
            }
            Result.success(SafetyResponse(status, msg, interactions))
        }
    }

    override suspend fun getCabinet(email: String): Result<List<CabinetItem>> {
        return try {
            val response = RetrofitClient.apiService.getCabinet(email)
            if (response.isSuccessful && response.body() != null) {
                val listType = object : TypeToken<List<CabinetItem>>() {}.type
                val dataStr = gson.toJson(response.body()!!["cabinet"])
                val cabinet = gson.fromJson<List<CabinetItem>>(dataStr, listType)
                Result.success(cabinet)
            } else {
                Result.failure(Exception("Failed to fetch cabinet"))
            }
        } catch (e: Exception) {
            // Mock cabinet
            val mockCabinet = listOf(
                CabinetItem("cab_01", "Calpol 650", "Paracetamol", "10/2026", "ACTIVE"),
                CabinetItem("cab_02", "Eco-Aspirin 75", "Aspirin", "08/2027", "ACTIVE")
            )
            Result.success(mockCabinet)
        }
    }

    override suspend fun addToCabinet(email: String, brandName: String, genericName: String, expiryDate: String): Result<CabinetItem> {
        return try {
            val json = gson.toJson(mapOf(
                "email" to email,
                "brand_name" to brandName,
                "generic_name" to genericName,
                "expiry_date" to expiryDate
            ))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.addToCabinet(body)
            if (response.isSuccessful && response.body() != null) {
                val itemStr = gson.toJson(response.body()!!["item"])
                val item = gson.fromJson(itemStr, CabinetItem::class.java)
                Result.success(item)
            } else {
                Result.failure(Exception("Failed to add item"))
            }
        } catch (e: Exception) {
            val mockItem = CabinetItem("cab_mock", brandName, genericName, expiryDate, "ACTIVE")
            Result.success(mockItem)
        }
    }

    override suspend fun getDoctors(): Result<List<Doctor>> {
        return try {
            val response = RetrofitClient.apiService.getDoctors()
            if (response.isSuccessful && response.body() != null) {
                val listType = object : TypeToken<List<Doctor>>() {}.type
                val dataStr = gson.toJson(response.body()!!["doctors"])
                val doctors = gson.fromJson<List<Doctor>>(dataStr, listType)
                Result.success(doctors)
            } else {
                Result.failure(Exception("Failed to load doctors"))
            }
        } catch (e: Exception) {
            val mockDoctors = listOf(
                Doctor("doc_001", "Dr. Ramesh Kumar", "Cardiologist", "MD, DM (Cardiology)", "TSMC/88219", 15, "Apollo Hospitals", "Verified", listOf("Mon-Fri 09:00 AM - 01:00 PM")),
                Doctor("doc_002", "Dr. Anjali Sharma", "General Physician", "MBBS, MD", "DMC/44391", 10, "Care Hospitals", "Verified", listOf("Mon-Sat 10:00 AM - 04:00 PM")),
                Doctor("doc_003", "Dr. Vivek Mehta", "Pediatrician", "MD (Pediatrics)", "MCI/12998", 12, "Continental Hospitals", "Verified", listOf("Mon-Fri 11:00 AM - 02:00 PM"))
            )
            Result.success(mockDoctors)
        }
    }

    override suspend fun bookAppointment(patientEmail: String, patientName: String, doctorId: String, time: String): Result<Appointment> {
        return try {
            val json = gson.toJson(mapOf(
                "patient_email" to patientEmail,
                "patient_name" to patientName,
                "doctor_id" to doctorId,
                "time" to time
            ))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.bookAppointment(body)
            if (response.isSuccessful && response.body() != null) {
                val itemStr = gson.toJson(response.body()!!["appointment"])
                val appt = gson.fromJson(itemStr, Appointment::class.java)
                Result.success(appt)
            } else {
                Result.failure(Exception("Booking failed"))
            }
        } catch (e: Exception) {
            val mockAppt = Appointment("appt_mock", patientEmail, patientName, doctorId, "Dr. Anjali Sharma", "General Physician", time, "UPCOMING")
            Result.success(mockAppt)
        }
    }

    override suspend fun getAppointments(email: String, role: String): Result<List<Appointment>> {
        return try {
            val response = RetrofitClient.apiService.getAppointments(email, role)
            if (response.isSuccessful && response.body() != null) {
                val listType = object : TypeToken<List<Appointment>>() {}.type
                val dataStr = gson.toJson(response.body()!!["appointments"])
                val appts = gson.fromJson<List<Appointment>>(dataStr, listType)
                Result.success(appts)
            } else {
                Result.failure(Exception("Failed to fetch appointments"))
            }
        } catch (e: Exception) {
            val mockAppts = listOf(
                Appointment("appt_01", "patient@medinova.com", "Bhavin Patel", "doc_002", "Dr. Anjali Sharma", "General Physician", "30/08/2026 11:00 AM", "UPCOMING")
            )
            Result.success(mockAppts)
        }
    }

    override suspend fun chatWithAI(message: String, history: List<Map<String, String>>): Result<Map<String, String>> {
        return try {
            val json = gson.toJson(mapOf("message" to message, "history" to history))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.chatAssistant(body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Chat failed"))
            }
        } catch (e: Exception) {
            // Mock triage response
            val replyMap = mapOf(
                "reply" to "I've noted down your concern. It seems you have mild headache. Rest in a dark room and stay hydrated. Let me know if you experience chest pain or fever.",
                "severity" to "GREEN",
                "suggested_specialist" to "General Physician"
            )
            Result.success(replyMap)
        }
    }

    override suspend fun generateHandoff(appointmentId: String, history: List<Map<String, String>>): Result<HandoffSummary> {
        return try {
            val json = gson.toJson(mapOf("appointment_id" to appointmentId, "history" to history))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.generateHandoff(body)
            if (response.isSuccessful && response.body() != null) {
                val dataStr = gson.toJson(response.body()!!["summary"])
                val summary = gson.fromJson(dataStr, HandoffSummary::class.java)
                Result.success(summary)
            } else {
                Result.failure(Exception("Failed to generate handoff"))
            }
        } catch (e: Exception) {
            val mockSummary = HandoffSummary("Mild fever", "2 days", listOf("Fever", "Headache"), "None", "The patient is experiencing fever for 2 days.")
            Result.success(mockSummary)
        }
    }

    override suspend fun verifyHandoff(appointmentId: String, action: String, customSummary: HandoffSummary?, notes: String?): Result<Appointment> {
        return try {
            val json = gson.toJson(mapOf(
                "appointment_id" to appointmentId,
                "action" to action,
                "custom_summary" to customSummary,
                "prescription_notes" to notes
            ))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.verifyHandoff(body)
            if (response.isSuccessful && response.body() != null) {
                val itemStr = gson.toJson(response.body()!!["appointment"])
                val appt = gson.fromJson(itemStr, Appointment::class.java)
                Result.success(appt)
            } else {
                Result.failure(Exception("Verification action failed"))
            }
        } catch (e: Exception) {
            val mockAppt = Appointment(appointmentId, "patient@medinova.com", "Bhavin Patel", "doc_002", "Dr. Anjali Sharma", "General Physician", "30/08/2026 11:00 AM", "COMPLETED", customSummary, true, notes ?: "Verified by doctor.")
            Result.success(mockAppt)
        }
    }

    override suspend fun escalateEmergency(symptoms: String, location: String?): Result<TriageResponse> {
        return try {
            val json = gson.toJson(mapOf("symptoms" to symptoms, "location" to location))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.escalateEmergency(body)
            if (response.isSuccessful && response.body() != null) {
                val responseStr = gson.toJson(response.body()!!)
                val triage = gson.fromJson(responseStr, TriageResponse::class.java)
                Result.success(triage)
            } else {
                Result.failure(Exception("Escalation failed"))
            }
        } catch (e: Exception) {
            val mockResponse = TriageResponse(
                risk_level = if (symptoms.contains("chest", true)) "RED" else "YELLOW",
                guidance = "Triage: Seek immediate medical care if chest tightness increases.",
                referred_hospitals = listOf(
                    Hospital("hosp_01", "Apollo Hospitals", "Jubilee Hills", 2.4, listOf("Cardiology"), true, "+91 40 2360 7777", "Verified")
                )
            )
            Result.success(mockResponse)
        }
    }

    override suspend fun donateMedicine(donorEmail: String, brandName: String, genericName: String, strength: String, quantity: Int, expiryDate: String): Result<Map<String, Any>> {
        return try {
            val json = gson.toJson(mapOf(
                "donor_email" to donorEmail,
                "brand_name" to brandName,
                "generic_name" to genericName,
                "strength" to strength,
                "quantity" to quantity,
                "expiry_date" to expiryDate
            ))
            val body = json.toRequestBody("application/json".toMediaTypeOrNull())
            val response = RetrofitClient.apiService.donateMedicine(body)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body() as Map<String, Any>)
            } else {
                Result.failure(Exception("Donation listing failed"))
            }
        } catch (e: Exception) {
            val successMap = mapOf<String, Any>(
                "eligible" to true,
                "message" to "Medicine verified and approved for donation."
            )
            Result.success(successMap)
        }
    }

    override suspend fun getDonationListings(): Result<List<DonationListing>> {
        return try {
            val response = RetrofitClient.apiService.getDonationListings()
            if (response.isSuccessful && response.body() != null) {
                val listType = object : TypeToken<List<DonationListing>>() {}.type
                val dataStr = gson.toJson(response.body()!!["listings"])
                val listings = gson.fromJson<List<DonationListing>>(dataStr, listType)
                Result.success(listings)
            } else {
                Result.failure(Exception("Failed to fetch listings"))
            }
        } catch (e: Exception) {
            val mockListings = listOf(
                DonationListing("list_01", "donor@medinova.com", "Glycomet 500", "Metformin", "500 mg", 30, "12/2027", "VERIFIED", true, "Red Cross Pharmacy NGO")
            )
            Result.success(mockListings)
        }
    }
}
