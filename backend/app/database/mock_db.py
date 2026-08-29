import os
import json
from typing import List, Dict, Any

# Resolve seed paths relative to project root
BASE_DIR = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DATA_DIR = os.path.join(os.path.dirname(BASE_DIR), "data", "seed")

def load_seed_file(filename: str, fallback_data: List[Any]) -> List[Any]:
    filepath = os.path.join(DATA_DIR, filename)
    if os.path.exists(filepath):
        try:
            with open(filepath, "r", encoding="utf-8") as f:
                return json.load(f)
        except Exception:
            pass
    return fallback_data

# Static Fallbacks
FALLBACK_MEDICINES = [
    {
        "id": "med_001",
        "brand_name": "Azee 500",
        "generic_name": "Azithromycin",
        "salt": "Azithromycin Dihydrate",
        "strength": "500 mg",
        "manufacturer": "Cipla Ltd",
        "dosage_form": "Tablet",
        "category": "Antibiotic",
        "uses": ["Bacterial infections"],
        "warnings": ["Hepatic dysfunction risk"],
        "storage": "Store below 30°C",
        "prescription_status": "Rx",
        "country": "India"
    }
]

FALLBACK_DOCTORS = [
    {
        "id": "doc_002",
        "name": "Dr. Anjali Sharma",
        "specialization": "General Physician",
        "qualification": "MBBS, MD",
        "registration_number": "DMC/44391",
        "experience": 10,
        "clinic_hospital": "Care Hospitals",
        "verification_status": "Verified",
        "availability": ["Mon-Sat 10:00 AM - 04:00 PM"]
    }
]

FALLBACK_HOSPITALS = [
    {
        "id": "hosp_001",
        "name": "Apollo Hospitals, Jubilee Hills",
        "location": "Jubilee Hills, Hyderabad",
        "distance_km": 2.4,
        "specialties": ["Cardiology", "Emergency Care"],
        "emergency_facility": True,
        "contact": "+91 40 2360 7777",
        "verification_status": "Verified"
    }
]

# Loaded Seed Databases
MEDICINES_DB: List[Dict[str, Any]] = load_seed_file("medicines.json", FALLBACK_MEDICINES)
DOCTORS_DB: List[Dict[str, Any]] = load_seed_file("doctors.json", FALLBACK_DOCTORS)
HOSPITALS_DB: List[Dict[str, Any]] = load_seed_file("hospitals.json", FALLBACK_HOSPITALS)

# Hardcoded Drug-Drug Interactions
DRUG_INTERACTIONS = [
    {
        "drug_a": "Azithromycin",
        "drug_b": "Aspirin",
        "severity": "YELLOW",
        "interaction": "Concomitant use may increase the risk of gastrointestinal bleeding or alter coagulation parameters, though clinically minor. Monitor for signs of bleeding."
    },
    {
        "drug_a": "Metformin",
        "drug_b": "Aspirin",
        "severity": "YELLOW",
        "interaction": "Aspirin may slightly increase Metformin levels in the blood. Monitor blood glucose closely for potential hypoglycemia."
    },
    {
        "drug_a": "Aspirin",
        "drug_b": "Warfarin",
        "severity": "RED",
        "interaction": "SEVERE RISK. Both are blood thinners. Simultaneous use significantly increases the risk of severe gastrointestinal and internal bleeding. Avoid combination unless strictly monitored by a cardiologist."
    }
]
