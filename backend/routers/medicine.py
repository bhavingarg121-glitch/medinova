from fastapi import APIRouter, UploadFile, File, Form, HTTPException
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
from backend.services.ai_orchestrator import ai_orchestrator
from backend.services.safety_engine import safety_engine

router = APIRouter(prefix="/medicines", tags=["Medicines"])

# Simple in-memory user medicine cabinets
USER_CABINETS: Dict[str, List[Dict[str, Any]]] = {
    "patient@medinova.com": [
        {
            "id": "cab_01",
            "brand_name": "Calpol 650",
            "generic_name": "Paracetamol",
            "expiry_date": "10/2026",
            "status": "ACTIVE"
        },
        {
            "id": "cab_02",
            "brand_name": "Eco-Aspirin 75",
            "generic_name": "Aspirin",
            "expiry_date": "08/2027",
            "status": "ACTIVE"
        }
    ]
}

class SafetyCheckRequest(BaseModel):
    scanned_generic: str
    current_generics: List[str]

class AddToCabinetRequest(BaseModel):
    email: str
    brand_name: str
    generic_name: str
    expiry_date: str

@router.post("/scan")
async def scan_medicine(file: UploadFile = File(...)):
    try:
        content = await file.read()
        analysis = ai_orchestrator.analyze_medicine_image(content, filename=file.filename)
        return {"status": "success", "data": analysis}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to analyze image: {str(e)}")

@router.post("/safety-check")
def check_safety(req: SafetyCheckRequest):
    interactions = safety_engine.check_interactions(req.scanned_generic, req.current_generics)
    
    # Assess overall status
    if not interactions:
        status = "GREEN"
        message = "No interactions detected in our database. Always consult your doctor."
    elif any(item["severity"] == "RED" for item in interactions):
        status = "RED"
        message = "WARNING: Critical interaction detected! Do NOT combine these medications without doctor approval."
    else:
        status = "YELLOW"
        message = "Caution: Potential mild interactions detected. Monitor symptoms."
        
    return {
        "status": status,
        "message": message,
        "interactions": interactions
    }

@router.get("/cabinet")
def get_cabinet(email: str):
    cabinet = USER_CABINETS.get(email, [])
    
    # Clean/verify expiry dates (2026 prototype context)
    # Highlight items as EXPIRED if expiry is past, or EXPIRING_SOON
    # Simple mock check: if expiry has 2025 or earlier, it's expired. If late 2026, it's expiring soon.
    processed_cabinet = []
    for item in cabinet:
        expiry = item["expiry_date"]
        try:
            month, year = map(int, expiry.split("/"))
            if year < 2026 or (year == 2026 and month < 8):
                status = "EXPIRED"
            elif year == 2026 and month <= 12:
                status = "EXPIRING_SOON"
            else:
                status = "ACTIVE"
        except:
            status = "ACTIVE"
            
        processed_cabinet.append({
            **item,
            "status": status
        })
        
    return {"cabinet": processed_cabinet}

@router.post("/cabinet/add")
def add_to_cabinet(req: AddToCabinetRequest):
    if req.email not in USER_CABINETS:
        USER_CABINETS[req.email] = []
        
    new_item = {
        "id": f"cab_{len(USER_CABINETS[req.email]) + 1}",
        "brand_name": req.brand_name,
        "generic_name": req.generic_name,
        "expiry_date": req.expiry_date,
        "status": "ACTIVE"
    }
    USER_CABINETS[req.email].append(new_item)
    return {"message": "Added to cabinet successfully", "item": new_item}

@router.post("/analyze-prescription")
async def analyze_prescription(file: UploadFile = File(...)):
    try:
        content = await file.read()
        analysis = ai_orchestrator.analyze_prescription(content, filename=file.filename)
        return {"status": "success", "data": analysis}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to analyze prescription: {str(e)}")

@router.post("/analyze-report")
async def analyze_report(file: UploadFile = File(...)):
    try:
        content = await file.read()
        analysis = ai_orchestrator.analyze_medical_report(content, filename=file.filename)
        return {"status": "success", "data": analysis}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to analyze report: {str(e)}")
