from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any, Optional
from backend.database.mock_db import DOCTORS_DB
from backend.services.ai_orchestrator import ai_orchestrator

router = APIRouter(prefix="/consultations", tags=["Consultations"])

# In-memory store for appointments and medical histories during demo
APPOINTMENTS: List[Dict[str, Any]] = [
    {
        "id": "appt_01",
        "patient_email": "patient@medinova.com",
        "patient_name": "Bhavin Patel",
        "doctor_id": "doc_002",
        "doctor_name": "Dr. Anjali Sharma",
        "specialty": "General Physician",
        "time": "30/08/2026 11:00 AM",
        "status": "UPCOMING",
        "ai_summary": None,
        "is_verified": False,
        "notes": ""
    }
]

class ChatMessage(BaseModel):
    message: str
    history: List[Dict[str, str]] # [{'role': 'user'|'assistant', 'content': 'text'}]

class BookRequest(BaseModel):
    patient_email: str
    patient_name: str
    doctor_id: str
    time: str

class GenerateHandoffRequest(BaseModel):
    appointment_id: str
    history: List[Dict[str, str]]

class VerifyHandoffRequest(BaseModel):
    appointment_id: str
    action: str # VERIFIED, REJECTED, EDITED
    custom_summary: Optional[Dict[str, Any]] = None
    prescription_notes: Optional[str] = None

@router.get("/doctors")
def get_doctors():
    return {"doctors": DOCTORS_DB}

@router.post("/book")
def book_appointment(req: BookRequest):
    # Find doctor
    doctor = next((d for d in DOCTORS_DB if d["id"] == req.doctor_id), None)
    if not doctor:
        raise HTTPException(status_code=404, detail="Doctor not found")
        
    appt_id = f"appt_{len(APPOINTMENTS) + 1}"
    new_appt = {
        "id": appt_id,
        "patient_email": req.patient_email,
        "patient_name": req.patient_name,
        "doctor_id": req.doctor_id,
        "doctor_name": doctor["name"],
        "specialty": doctor["specialization"],
        "time": req.time,
        "status": "UPCOMING",
        "ai_summary": None,
        "is_verified": False,
        "notes": ""
    }
    APPOINTMENTS.append(new_appt)
    return {"message": "Appointment booked successfully", "appointment": new_appt}

@router.get("/appointments")
def get_appointments(email: str, role: str):
    role_upper = role.upper()
    if role_upper == "PATIENT":
        user_appts = [a for a in APPOINTMENTS if a["patient_email"] == email]
    elif role_upper == "DOCTOR":
        # Find doctor profile
        doc = next((d for d in DOCTORS_DB if d["registration_number"] == email or d["name"].lower() in email.lower()), None)
        doc_id = doc["id"] if doc else "doc_002"  # default back to general physician for demo
        user_appts = [a for a in APPOINTMENTS if a["doctor_id"] == doc_id]
    else:
        user_appts = APPOINTMENTS
        
    return {"appointments": user_appts}

@router.post("/chat")
def chat_assistant(req: ChatMessage):
    result = ai_orchestrator.chat_with_patient(req.message, req.history)
    return result

@router.post("/generate-handoff")
def generate_handoff(req: GenerateHandoffRequest):
    # Find appointment
    appt = next((a for a in APPOINTMENTS if a["id"] == req.appointment_id), None)
    if not appt:
        raise HTTPException(status_code=404, detail="Appointment not found")
        
    summary = ai_orchestrator.generate_doctor_handoff_summary(req.history)
    appt["ai_summary"] = summary
    return {"status": "success", "summary": summary}

@router.post("/verify-handoff")
def verify_handoff(req: VerifyHandoffRequest):
    appt = next((a for a in APPOINTMENTS if a["id"] == req.appointment_id), None)
    if not appt:
        raise HTTPException(status_code=404, detail="Appointment not found")
        
    action_upper = req.action.upper()
    if action_upper == "VERIFIED":
        appt["is_verified"] = True
        appt["status"] = "COMPLETED"
        if req.custom_summary:
            appt["ai_summary"] = req.custom_summary
        appt["notes"] = req.prescription_notes or "Appointment completed and AI summary verified."
    elif action_upper == "EDITED":
        appt["is_verified"] = True
        appt["status"] = "COMPLETED"
        if req.custom_summary:
            appt["ai_summary"] = req.custom_summary
        appt["notes"] = req.prescription_notes or "AI summary edited and saved by doctor."
    elif action_upper == "REJECTED":
        appt["is_verified"] = False
        appt["status"] = "COMPLETED"
        appt["ai_summary"] = None
        appt["notes"] = req.prescription_notes or "AI summary rejected by doctor. Notes captured manually."
    else:
        raise HTTPException(status_code=400, detail="Invalid action. Must be VERIFIED, EDITED, or REJECTED")
        
    return {"message": f"Appointment successfully {action_upper}", "appointment": appt}
