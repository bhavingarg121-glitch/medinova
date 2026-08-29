from fastapi import APIRouter
from backend.app.database.mock_db import DOCTORS_DB

router = APIRouter(prefix="/doctors", tags=["Doctors"])

@router.get("/")
def get_doctors():
    return {"doctors": DOCTORS_DB}
