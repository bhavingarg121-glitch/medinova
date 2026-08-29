from fastapi import APIRouter
from pydantic import BaseModel
from typing import List, Dict, Any, Optional
from backend.database.mock_db import HOSPITALS_DB

router = APIRouter(prefix="/emergency", tags=["Emergency"])

class EscalateRequest(BaseModel):
    symptoms: str
    location: Optional[str] = None

@router.get("/hospitals")
def get_hospitals():
    return {"hospitals": HOSPITALS_DB}

@router.post("/escalate")
def escalate_triage(req: EscalateRequest):
    symptoms_lower = req.symptoms.lower()
    
    # Deterministic Triage classification
    is_critical = any(kw in symptoms_lower for kw in [
        "chest pain", "pressure in chest", "shortness of breath", "breathing difficulty",
        "paralysis", "stroke", "severe bleeding", "unconscious", "head injury"
    ])
    
    is_urgent = any(kw in symptoms_lower for kw in [
        "high fever", "vomiting", "severe headache", "abdominal pain", "allergic reaction"
    ])
    
    if is_critical:
        risk_level = "RED"
        guidance = (
            "🚨 CRITICAL ALERT: Your symptoms suggest a potential medical emergency. "
            "Please call emergency services immediately or visit the nearest emergency facility. "
            "Do not drive yourself."
        )
        # Prioritize hospitals with cardiology and emergency care
        referred_hospitals = [h for h in HOSPITALS_DB if h["emergency_facility"] or "Cardiology" in h["specialties"]]
    elif is_urgent:
        risk_level = "YELLOW"
        guidance = (
            "⚠️ URGENT: Your symptoms need prompt medical attention. "
            "We recommend visiting an urgent care clinic or scheduling a consultation with a General Physician today."
        )
        referred_hospitals = HOSPITALS_DB
    else:
        risk_level = "GREEN"
        guidance = "Routine: Standard symptoms detected. Consider scheduling a routine appointment or chat with our AI assistant."
        referred_hospitals = HOSPITALS_DB
        
    # Sort hospitals by distance
    referred_hospitals = sorted(referred_hospitals, key=lambda x: x["distance_km"])
    
    return {
        "risk_level": risk_level,
        "guidance": guidance,
        "referred_hospitals": referred_hospitals
    }
