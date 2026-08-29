import os
from dotenv import load_dotenv

load_dotenv()

class Settings:
    PROJECT_NAME: str = "MediNova Backend API"
    VERSION: str = "1.0.0"
    API_V1_STR: str = "/api/v1"
    
    # OpenAI configurations
    OPENAI_API_KEY: str = os.getenv("OPENAI_API_KEY", "")
    
    # JWT authentication configurations
    JWT_SECRET: str = os.getenv("JWT_SECRET", "supersecretjwtkeyplaceholder")
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 60 * 24  # 1 day

    # Running configurations
    HOST: str = "0.0.0.0"
    PORT: int = int(os.getenv("PORT", 8000))

settings = Settings()
