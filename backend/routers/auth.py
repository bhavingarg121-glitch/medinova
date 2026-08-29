from fastapi import APIRouter, HTTPException, status
from pydantic import BaseModel, EmailStr
from typing import Optional, Dict, Any

router = APIRouter(prefix="/auth", tags=["Authentication"])

# In-memory store for users during demo run
USERS_DB: Dict[str, Dict[str, Any]] = {
    "patient@medinova.com": {
        "email": "patient@medinova.com",
        "name": "Bhavin Patel",
        "role": "PATIENT",
        "password": "password123",
        "dob": "15/08/1990",
        "gender": "Male",
        "location": "Hyderabad, India"
    },
    "doctor@medinova.com": {
        "email": "doctor@medinova.com",
        "name": "Dr. Anjali Sharma",
        "role": "DOCTOR",
        "password": "password123",
        "specialization": "General Physician",
        "qualification": "MBBS, MD",
        "registration_number": "DMC/44391",
        "experience": 10
    }
}

class UserRegister(BaseModel):
    email: EmailStr
    password: str
    name: str
    role: str # PATIENT, DOCTOR, CAREGIVER
    dob: Optional[str] = None
    gender: Optional[str] = None
    location: Optional[str] = None
    specialization: Optional[str] = None
    qualification: Optional[str] = None
    registration_number: Optional[str] = None
    experience: Optional[int] = None

class UserLogin(BaseModel):
    email: EmailStr
    password: str

@router.post("/signup")
def signup(user: UserRegister):
    if user.email in USERS_DB:
        raise HTTPException(status_code=400, detail="User already registered")
        
    role_upper = user.role.upper()
    if role_upper not in ["PATIENT", "DOCTOR", "CAREGIVER", "ADMIN"]:
        raise HTTPException(status_code=400, detail="Invalid role. Must be PATIENT, DOCTOR, CAREGIVER, or ADMIN")
        
    user_data = {
        "email": user.email,
        "name": user.name,
        "role": role_upper,
        "password": user.password,
        "dob": user.dob,
        "gender": user.gender,
        "location": user.location,
        "specialization": user.specialization,
        "qualification": user.qualification,
        "registration_number": user.registration_number,
        "experience": user.experience
    }
    
    USERS_DB[user.email] = user_data
    return {"message": "Registration successful", "user": {"email": user.email, "name": user.name, "role": role_upper}}

@router.post("/login")
def login(credentials: UserLogin):
    user = USERS_DB.get(credentials.email)
    if not user or user["password"] != credentials.password:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid email or password")
        
    return {
        "message": "Login successful",
        "user": {
            "email": user["email"],
            "name": user["name"],
            "role": user["role"],
            "dob": user.get("dob"),
            "gender": user.get("gender"),
            "location": user.get("location"),
            "specialization": user.get("specialization"),
            "qualification": user.get("qualification"),
            "registration_number": user.get("registration_number"),
            "experience": user.get("experience")
        }
    }
