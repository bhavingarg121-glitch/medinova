from fastapi import APIRouter, HTTPException, Depends, Header, status
from pydantic import BaseModel, EmailStr
from typing import Optional, Dict, Any
import bcrypt
from backend.app.utils.jwt import create_access_token, decode_access_token

router = APIRouter(prefix="/auth", tags=["Authentication"])

# In-memory users DB (pre-populated with mock users)
# Passwords hashed with bcrypt
HASHED_PWD = bcrypt.hashpw(b"password123", bcrypt.gensalt()).decode("utf-8")

USERS_DB: Dict[str, Dict[str, Any]] = {
    "patient@medinova.com": {
        "email": "patient@medinova.com",
        "name": "Bhavin Patel",
        "role": "PATIENT",
        "password_hash": HASHED_PWD,
        "dob": "15/08/1990",
        "gender": "Male",
        "location": "Hyderabad, India"
    },
    "doctor@medinova.com": {
        "email": "doctor@medinova.com",
        "name": "Dr. Anjali Sharma",
        "role": "DOCTOR",
        "password_hash": HASHED_PWD,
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
    role: str # PATIENT, DOCTOR, CAREGIVER, PROVIDER, ADMIN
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

# Dependency to verify token and extract user
def get_current_user(authorization: Optional[str] = Header(None)) -> Dict[str, Any]:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid token headers")
        
    token = authorization.split(" ")[1]
    payload = decode_access_token(token)
    if not payload or "sub" not in payload:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Expired or invalid authentication session")
        
    user = USERS_DB.get(payload["sub"])
    if not user:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="User session not found")
        
    return user

@router.post("/signup")
def signup(user: UserRegister):
    if user.email in USERS_DB:
        raise HTTPException(status_code=400, detail="Email is already registered")
        
    role_upper = user.role.upper()
    if role_upper not in ["PATIENT", "DOCTOR", "CAREGIVER", "PROVIDER", "ADMIN"]:
        raise HTTPException(status_code=400, detail="Invalid role. Must be PATIENT, DOCTOR, CAREGIVER, PROVIDER, or ADMIN")
        
    pwd_bytes = user.password.encode("utf-8")
    pwd_hash = bcrypt.hashpw(pwd_bytes, bcrypt.gensalt()).decode("utf-8")
    
    user_data = {
        "email": user.email,
        "name": user.name,
        "role": role_upper,
        "password_hash": pwd_hash,
        "dob": user.dob,
        "gender": user.gender,
        "location": user.location,
        "specialization": user.specialization,
        "qualification": user.qualification,
        "registration_number": user.registration_number,
        "experience": user.experience
    }
    
    USERS_DB[user.email] = user_data
    token = create_access_token({"sub": user.email, "role": role_upper})
    
    return {
        "message": "Registration successful",
        "token": token,
        "user": {"email": user.email, "name": user.name, "role": role_upper}
    }

@router.post("/login")
def login(credentials: UserLogin):
    user = USERS_DB.get(credentials.email)
    if not user:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid email or password")
        
    pwd_bytes = credentials.password.encode("utf-8")
    hash_bytes = user["password_hash"].encode("utf-8")
    
    if not bcrypt.checkpw(pwd_bytes, hash_bytes):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid email or password")
        
    token = create_access_token({"sub": user["email"], "role": user["role"]})
    
    return {
        "message": "Login successful",
        "token": token,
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

@router.post("/logout")
def logout():
    return {"message": "Logged out successfully"}

@router.post("/verify-email")
def verify_email(email: EmailStr):
    return {"message": f"Verification code sent to {email}"}

@router.post("/forgot-password")
def forgot_password(email: EmailStr):
    return {"message": f"Reset code sent to {email}"}

@router.post("/reset-password")
def reset_password(email: EmailStr, new_password: str):
    user = USERS_DB.get(email)
    if not user:
         raise HTTPException(status_code=404, detail="User not found")
    pwd_bytes = new_password.encode("utf-8")
    pwd_hash = bcrypt.hashpw(pwd_bytes, bcrypt.gensalt()).decode("utf-8")
    user["password_hash"] = pwd_hash
    return {"message": "Password reset successful"}

@router.get("/me")
def get_me(user: Dict[str, Any] = Depends(get_current_user)):
    return {
        "email": user["email"],
        "name": user["name"],
        "role": user["role"],
        "dob": user.get("dob"),
        "gender": user.get("gender"),
        "location": user.get("location")
    }
