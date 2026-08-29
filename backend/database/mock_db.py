from typing import Dict, List, Any

# Curated Medicines
MEDICINES_DB: List[Dict[str, Any]] = [
    {
        "id": "med_001",
        "brand_name": "Azee 500",
        "generic_name": "Azithromycin",
        "salt": "Azithromycin Dihydrate",
        "strength": "500 mg",
        "manufacturer": "Cipla Ltd",
        "dosage_form": "Tablet",
        "category": "Antibiotic",
        "uses": [
            "Bacterial infections of the tonsils, sinuses, throat, middle ear, lungs, skin, and soft tissues.",
            "Sexually transmitted diseases like urethritis and cervicitis."
        ],
        "warnings": [
            "Do not use if you have history of cholestatic jaundice or hepatic dysfunction.",
            "May cause QT interval prolongation. Use with caution in patients with cardiac arrhythmias.",
            "Complete the full course of treatment as prescribed, even if you feel better early."
        ],
        "storage": "Store below 30°C. Protect from moisture and light. Keep out of reach of children.",
        "prescription_status": "Rx (Prescription Only)",
        "country": "India"
    },
    {
        "id": "med_002",
        "brand_name": "Calpol 650",
        "generic_name": "Paracetamol",
        "salt": "Paracetamol / Acetaminophen",
        "strength": "650 mg",
        "manufacturer": "GlaxoSmithKline Pharmaceuticals Ltd",
        "dosage_form": "Tablet",
        "category": "Analgesic / Antipyretic",
        "uses": [
            "Relief of mild to moderate pain (headache, toothache, backache, periods, muscle pain).",
            "Reducing fever."
        ],
        "warnings": [
            "Do not exceed the recommended daily dose of 4g. Overdose can cause severe liver damage.",
            "Do not take with other medicines containing paracetamol.",
            "Avoid alcohol while taking this medicine."
        ],
        "storage": "Store in a cool, dry place. Keep below 25°C.",
        "prescription_status": "OTC (Over The Counter)",
        "country": "India"
    },
    {
        "id": "med_003",
        "brand_name": "Glycomet 500",
        "generic_name": "Metformin",
        "salt": "Metformin Hydrochloride",
        "strength": "500 mg",
        "manufacturer": "USV Private Ltd",
        "dosage_form": "Tablet",
        "category": "Anti-diabetic",
        "uses": [
            "Management of Type 2 Diabetes Mellitus.",
            "Improve insulin sensitivity and lower blood glucose."
        ],
        "warnings": [
            "Risk of lactic acidosis, a rare but serious metabolic complication.",
            "Not recommended in patients with severe renal impairment (eGFR < 30 mL/min).",
            "Monitor kidney and liver functions periodically."
        ],
        "storage": "Store at room temperature (15-30°C) in a dry place.",
        "prescription_status": "Rx (Prescription Only)",
        "country": "India"
    },
    {
        "id": "med_004",
        "brand_name": "Eco-Aspirin 75",
        "generic_name": "Aspirin",
        "salt": "Acetylsalicylic Acid",
        "strength": "75 mg",
        "manufacturer": "USV Private Ltd",
        "dosage_form": "Tablet",
        "category": "Antiplatelet / Blood Thinner",
        "uses": [
            "Prevention of cardiovascular events (heart attacks, strokes) in high-risk patients.",
            "Management of acute myocardial infarction."
        ],
        "warnings": [
            "Can cause gastrointestinal bleeding and ulcers. Use with caution in patients with history of ulcers.",
            "Avoid in children under 16 due to the risk of Reye's syndrome.",
            "Inform doctor if you have bleeding disorders, asthma, or kidney issues."
        ],
        "storage": "Store below 25°C in a dry place.",
        "prescription_status": "Rx (Prescription Only)",
        "country": "India"
    }
]

# Drug-Drug Interactions
DRUG_INTERACTIONS: List[Dict[str, Any]] = [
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

# Curated Hospitals Directory
HOSPITALS_DB: List[Dict[str, Any]] = [
    {
        "id": "hosp_001",
        "name": "Apollo Hospitals, Jubilee Hills",
        "location": "Jubilee Hills, Hyderabad",
        "distance_km": 2.4,
        "specialties": ["Cardiology", "Neurology", "Oncology", "Emergency Care"],
        "emergency_facility": True,
        "contact": "+91 40 2360 7777",
        "verification_status": "Verified"
    },
    {
        "id": "hosp_002",
        "name": "Care Hospitals, Gachibowli",
        "location": "Gachibowli, Hyderabad",
        "distance_km": 4.1,
        "specialties": ["Orthopedics", "Gastroenterology", "Nephrology", "Trauma Care"],
        "emergency_facility": True,
        "contact": "+91 40 6165 6565",
        "verification_status": "Verified"
    },
    {
        "id": "hosp_003",
        "name": "Continental Hospitals",
        "location": "IT District, Gachibowli, Hyderabad",
        "distance_km": 6.8,
        "specialties": ["Cardiology", "Pulmonology", "Pediatrics", "Critical Care"],
        "emergency_facility": True,
        "contact": "+91 40 6700 0000",
        "verification_status": "Verified"
    }
]

# Curated Doctors Directory
DOCTORS_DB: List[Dict[str, Any]] = [
    {
        "id": "doc_001",
        "name": "Dr. Ramesh Kumar",
        "specialization": "Cardiologist",
        "qualification": "MD, DM (Cardiology)",
        "registration_number": "TSMC/88219",
        "experience": 15,
        "clinic_hospital": "Apollo Hospitals",
        "verification_status": "Verified",
        "availability": ["Mon-Fri 09:00 AM - 01:00 PM", "Mon-Fri 04:00 PM - 06:00 PM"]
    },
    {
        "id": "doc_002",
        "name": "Dr. Anjali Sharma",
        "specialization": "General Physician",
        "qualification": "MBBS, MD (General Medicine)",
        "registration_number": "DMC/44391",
        "experience": 10,
        "clinic_hospital": "Care Hospitals",
        "verification_status": "Verified",
        "availability": ["Mon-Sat 10:00 AM - 04:00 PM"]
    },
    {
        "id": "doc_003",
        "name": "Dr. Vivek Mehta",
        "specialization": "Pediatrician",
        "qualification": "MD (Pediatrics)",
        "registration_number": "MCI/12998",
        "experience": 12,
        "clinic_hospital": "Continental Hospitals",
        "verification_status": "Verified",
        "availability": ["Mon-Fri 11:00 AM - 02:00 PM"]
    }
]
