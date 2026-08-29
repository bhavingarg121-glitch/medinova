import os
import json
import logging
import base64
from typing import List, Dict, Any, Optional
from openai import OpenAI
from backend.app.config import settings
from backend.app.database.mock_db import MEDICINES_DB

logger = logging.getLogger("medinova.ai.orchestrator")

if settings.OPENAI_API_KEY:
    client = OpenAI(api_key=settings.OPENAI_API_KEY)
    logger.info("OpenAI Client initialized successfully.")
else:
    client = None
    logger.warning("OPENAI_API_KEY not set. AI services will run in Mock Mode.")

class AIOrchestrator:
    @staticmethod
    def analyze_medicine_image(image_content: bytes, filename: str = "") -> Dict[str, Any]:
        """
        Analyze medication packaging using OpenAI Vision API.
        Extracts brand, generic, strength, manufacturer, batch, expiry, and confidence.
        """
        if client:
            try:
                base64_image = base64.b64encode(image_content).decode("utf-8")
                
                response = client.chat.completions.create(
                    model="gpt-4o-mini",
                    messages=[
                        {
                            "role": "user",
                            "content": [
                                {
                                    "type": "text",
                                    "text": (
                                        "You are a medical packaging analysis agent. Analyze this medicine packaging image and output a JSON dictionary "
                                        "strictly following this schema. Do not include any markdown or formatting other than raw JSON:\n"
                                        "{\n"
                                        "  \"brand_name\": \"Name of the medicine brand\",\n"
                                        "  \"generic_name\": \"Generic or salt name\",\n"
                                        "  \"strength\": \"Strength e.g. 500 mg\",\n"
                                        "  \"manufacturer\": \"Manufacturer name\",\n"
                                        "  \"dosage_form\": \"Tablet/Capsule/Syrup/etc\",\n"
                                        "  \"batch_number\": \"Batch ID\",\n"
                                        "  \"expiry_date\": \"Expiry date MM/YYYY\",\n"
                                        "  \"confidence_score\": 0.0 to 1.0 based on visibility,\n"
                                        "  \"uses\": [\"use 1\", \"use 2\"],\n"
                                        "  \"warnings\": [\"warning 1\", \"warning 2\"],\n"
                                        "  \"storage\": \"Storage conditions\"\n"
                                        "}\n"
                                        "If the image is too blurry or does not contain medicine, set brand_name to 'Unknown' and confidence_score < 0.5."
                                    )
                                },
                                {
                                    "type": "image_url",
                                    "image_url": {
                                        "url": f"data:image/jpeg;base64,{base64_image}"
                                    }
                                }
                            ]
                        }
                    ],
                    response_format={"type": "json_object"}
                )
                
                text = response.choices[0].message.content.strip()
                return json.loads(text)
            except Exception as e:
                logger.error(f"Error in OpenAI Vision: {e}")
                
        # --- Mock Fallback Logic ---
        fn_lower = filename.lower()
        matched_med = None
        
        if "azee" in fn_lower or "azithromycin" in fn_lower:
            matched_med = MEDICINES_DB[0]
        elif "calpol" in fn_lower or "paracetamol" in fn_lower:
            matched_med = MEDICINES_DB[0] # fallback if DB size is 1
            if len(MEDICINES_DB) > 1: matched_med = MEDICINES_DB[1]
        elif "glycomet" in fn_lower or "metformin" in fn_lower:
            matched_med = MEDICINES_DB[0]
            if len(MEDICINES_DB) > 2: matched_med = MEDICINES_DB[2]
        else:
            matched_med = MEDICINES_DB[0]
            
        return {
            "brand_name": matched_med["brand_name"],
            "generic_name": matched_med["generic_name"],
            "strength": matched_med["strength"],
            "manufacturer": matched_med["manufacturer"],
            "dosage_form": matched_med["dosage_form"],
            "batch_number": "B99827A",
            "expiry_date": "12/2028",
            "confidence_score": 0.95,
            "uses": matched_med.get("uses", ["Relief of symptoms"]),
            "warnings": matched_med.get("warnings", ["Consult doctor before use"]),
            "storage": matched_med.get("storage", "Store in cool place")
        }

    @staticmethod
    def chat_with_patient(message: str, history: List[Dict[str, str]] = None) -> Dict[str, Any]:
        """
        Interactive health AI chat assistant. Performs symptom triage.
        """
        if client:
            try:
                system_prompt = (
                    "You are MediNova Health Assistant, a medical triage and healthcare navigation chatbot. "
                    "Rule: Do not prescribe medicines or make definitive diagnoses. Educate, organize, and ask safety questions.\n"
                    "Respond with a JSON dictionary containing:\n"
                    "1. 'reply': Your supportive, conversational response.\n"
                    "2. 'severity': One of 'GREEN' (routine), 'YELLOW' (needs medical attention), or 'RED' (emergency warning).\n"
                    "3. 'suggested_specialist': A recommended specialist role (e.g. Cardiologist, General Physician) if relevant."
                )
                
                messages = [{"role": "system", "content": system_prompt}]
                if history:
                    for h in history:
                        messages.append({"role": h["role"], "content": h["content"]})
                messages.append({"role": "user", "content": message})
                
                response = client.chat.completions.create(
                    model="gpt-4o-mini",
                    messages=messages,
                    response_format={"type": "json_object"}
                )
                
                text = response.choices[0].message.content.strip()
                return json.loads(text)
            except Exception as e:
                logger.error(f"Error in OpenAI Chat: {e}")

        # --- Mock Chat Logic ---
        msg_lower = message.lower()
        reply = "I understand you are experiencing discomfort. Could you specify how long you've had these symptoms, and if you are currently taking any other medication?"
        severity = "GREEN"
        suggested_specialist = "General Physician"
        
        if "chest pain" in msg_lower or "heart" in msg_lower or "breath" in msg_lower:
            reply = "Warning: Chest pain or difficulty breathing can be a sign of a cardiovascular emergency. Please seek immediate medical help or go to the nearest emergency room."
            severity = "RED"
            suggested_specialist = "Cardiologist"
        elif "fever" in msg_lower or "cough" in msg_lower:
            reply = "I've noted your fever symptoms. Make sure to stay hydrated, rest, and consult a general physician if it persists beyond 3 days."
            severity = "YELLOW"
            suggested_specialist = "General Physician"

        return {
            "reply": reply,
            "severity": severity,
            "suggested_specialist": suggested_specialist
        }

ai_orchestrator = AIOrchestrator()
