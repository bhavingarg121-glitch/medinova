from fastapi import APIRouter, UploadFile, File, Form, HTTPException, Depends
from pydantic import BaseModel
from typing import List, Optional, Dict, Any
from backend.app.services.ai.orchestrator import ai_orchestrator
from backend.app.services.medicine.medicine_service import medicine_service
from backend.app.services.safety.safety_engine import safety_engine
from backend.app.routers.auth import get_current_user

router = APIRouter(prefix="/medicines", tags=["Medicines"])

# User active cabinets (in-memory)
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
        # 1. Vision AI extraction
        ai_extracted = ai_orchestrator.analyze_medicine_image(content, filename=file.filename)
        # 2. Database verification and normalization
        normalized = medicine_service.normalize_and_verify(ai_extracted)
        return {"status": "success", "data": normalized}
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to scan medicine: {str(e)}")

@router.post("/safety-check")
def check_safety(req: SafetyCheckRequest):
    # Safety Engine Interaction check (deterministic rule checker + AI explanation)
    result = safety_engine.check_interactions(req.scanned_generic, req.current_generics)
    return result

@router.get("/cabinet")
def get_cabinet(email: str):
    cabinet = USER_CABINETS.get(email, [])
    processed_cabinet = []
    
    # Assess expiry dates for 2026 context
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
