package com.example.medinova.data.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val email: String,
    val name: String,
    val role: String,
    val dob: String? = null,
    val gender: String? = null,
    val location: String? = null,
    val specialization: String? = null,
    val qualification: String? = null,
    val registration_number: String? = null,
    val experience: Int? = null
)

@Serializable
data class MedicineInfo(
    val brand_name: String,
    val generic_name: String,
    val strength: String,
    val manufacturer: String,
    val dosage_form: String,
    val batch_number: String,
    val expiry_date: String,
    val confidence_score: Double,
    val uses: List<String>,
    val warnings: List<String>,
    val storage: String
)

@Serializable
data class CabinetItem(
    val id: String,
    val brand_name: String,
    val generic_name: String,
    val expiry_date: String,
    val status: String // ACTIVE, EXPIRED, EXPIRING_SOON
)

@Serializable
data class Doctor(
    val id: String,
    val name: String,
    val specialization: String,
    val qualification: String,
    val registration_number: String,
    val experience: Int,
    val clinic_hospital: String,
    val verification_status: String,
    val availability: List<String>
)

@Serializable
data class Appointment(
    val id: String,
    val patient_email: String,
    val patient_name: String,
    val doctor_id: String,
    val doctor_name: String,
    val specialty: String,
    val time: String,
    val status: String, // UPCOMING, COMPLETED
    val ai_summary: HandoffSummary? = null,
    val is_verified: Boolean = false,
    val notes: String = ""
)

@Serializable
data class HandoffSummary(
    val chief_complaint: String,
    val duration: String,
    val reported_symptoms: List<String>,
    val suspected_interactions: String,
    val timeline_summary: String
)

@Serializable
data class Hospital(
    val id: String,
    val name: String,
    val location: String,
    val distance_km: Double,
    val specialties: List<String>,
    val emergency_facility: Boolean,
    val contact: String,
    val verification_status: String
)

@Serializable
data class TriageResponse(
    val risk_level: String, // GREEN, YELLOW, RED
    val guidance: String,
    val referred_hospitals: List<Hospital>
)

@Serializable
data class DonationListing(
    val id: String,
    val donor_email: String,
    val brand_name: String,
    val generic_name: String,
    val strength: String,
    val quantity: Int,
    val expiry_date: String,
    val verification_status: String,
    val eligible: Boolean,
    val organization_matched: String? = null
)

@Serializable
data class InteractionItem(
    val trigger_drug: String,
    val severity: String, // YELLOW, RED
    val interaction: String
)

@Serializable
data class SafetyResponse(
    val status: String,
    val message: String,
    val interactions: List<InteractionItem>
)
