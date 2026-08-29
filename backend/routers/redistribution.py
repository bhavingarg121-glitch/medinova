from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import List, Dict, Any, Optional
from datetime import datetime

router = APIRouter(prefix="/redistribution", tags=["Medicine Redistribution"])

# In-memory listings database for prototype
DONATION_LISTINGS: List[Dict[str, Any]] = [
    {
        "id": "list_01",
        "donor_email": "donor@medinova.com",
        "brand_name": "Glycomet 500",
        "generic_name": "Metformin",
        "strength": "500 mg",
        "quantity": 30,
        "expiry_date": "12/2027",
        "verification_status": "VERIFIED",
        "eligible": True,
        "organization_matched": "Red Cross Pharmacy NGO"
    }
]

class DonationRequest(BaseModel):
    donor_email: str
    brand_name: str
    generic_name: str
    strength: str
    quantity: int
    expiry_date: str # MM/YYYY

@router.get("/listings")
def get_listings():
    return {"listings": DONATION_LISTINGS}

@router.post("/donate")
def list_donation(req: DonationRequest):
    # Perform Eligibility checks based on Expiry
    # We require the medicine to have at least 3 months of shelf life left (prototype context: Aug 2026)
    eligible = True
    reason = "Medicine is active and eligible for donation."
    
    try:
        month, year = map(int, req.expiry_date.split("/"))
        # Assuming current date is 29 August 2026
        current_year = 2026
        current_month = 8
        
        months_left = (year - current_year) * 12 + (month - current_month)
        
        if months_left < 0:
            eligible = False
            reason = "Expired medicine cannot be donated."
        elif months_left < 3:
            eligible = False
            reason = "Medicine is expiring too soon (less than 3 months shelf-life remaining)."
    except Exception:
        eligible = False
        reason = "Invalid expiry date format. Use MM/YYYY."

    if not eligible:
        return {
            "eligible": False,
            "message": f"Donation rejected: {reason}",
            "listing": None
        }
        
    list_id = f"list_{len(DONATION_LISTINGS) + 1}"
    new_listing = {
        "id": list_id,
        "donor_email": req.donor_email,
        "brand_name": req.brand_name,
        "generic_name": req.generic_name,
        "strength": req.strength,
        "quantity": req.quantity,
        "expiry_date": req.expiry_date,
        "verification_status": "VERIFIED" if eligible else "FAILED_VERIFICATION",
        "eligible": eligible,
        "organization_matched": "HealthCare Foundation India"
    }
    
    DONATION_LISTINGS.append(new_listing)
    
    return {
        "eligible": True,
        "message": "Medicine approved and verified for redistribution!",
        "listing": new_listing
    }
