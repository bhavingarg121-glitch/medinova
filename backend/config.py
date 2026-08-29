import os
from dotenv import load_dotenv

load_dotenv()

class Settings:
    PROJECT_NAME: str = "MediNova Backend API"
    VERSION: str = "1.0.0"
    API_V1_STR: str = "/api/v1"
    
    # AI API keys
    GEMINI_API_KEY: str = os.getenv("GEMINI_API_KEY", "")
    
    # Running configurations
    HOST: str = "0.0.0.0"
    PORT: int = int(os.getenv("PORT", 8000))

settings = Settings()
