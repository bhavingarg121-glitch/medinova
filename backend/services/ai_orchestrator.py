import io
import json
import logging
from typing import List, Dict, Any, Optional
from PIL import Image
import google.generativeai as genai
from backend.config import settings
from backend.database.mock_db import MEDICINES_DB

logger = logging.getLogger("medinova.ai_orchestrator")

if settings.GEMINI_API_KEY:
    genai.configure(api_key=settings.GEMINI_API_KEY)
    # Using gemini-1.5-flash as it's the standard model for quick vision/text tasks
    model_text = genai.GenerativeModel("gemini-1.5-flash")
    model_vision = genai.GenerativeModel("gemini-1.5-flash")
else:
    model_text = None
    model_vision = None
    logger.warning("GEMINI_API_KEY not set. AI services will run in Mock Mode.")

class AIOrchestrator:
    @staticmethod
    def analyze_medicine_image(image_content: bytes, filename: str = "") -> Dict[str, Any]:
        """
        Analyze an image of a medicine packaging or strip.
        Attempts to extract key medical metadata.
        """
        # If API key is available, attempt real vision call
        if model_vision:
            try:
                image = Image.open(io.BytesIO(image_content))
                prompt = (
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
                    "If the image is too blurry or doesn't look like medicine, set brand_name to 'Unknown' and confidence_score to less than 0.5."
                )
                response = model_vision.generate_content([prompt, image])
                text = response.text.strip()
                # Clean markdown wrapper if LLM returned it
                if text.startswith("```json"):
                    text = text[7:]
                if text.endswith("```"):
                    text = text[:-3]
                return json.loads(text.strip())
            except Exception as e:
                logger.error(f"Error in Gemini Vision OCR: {e}")
                # Fall through to mock logic on exception
        
        # --- Mock / Fallback Logic ---
        # Match based on file name or simple heuristics for debugging
        fn_lower = filename.lower()
        matched_med = None
        
        if "azee" in fn_lower or "azithromycin" in fn_lower:
            matched_med = MEDICINES_DB[0]
        elif "calpol" in fn_lower or "paracetamol" in fn_lower:
            matched_med = MEDICINES_DB[1]
        elif "glycomet" in fn_lower or "metformin" in fn_lower:
            matched_med = MEDICINES_DB[2]
        elif "aspirin" in fn_lower or "eco" in fn_lower:
            matched_med = MEDICINES_DB[3]
        else:
            # Random selection from DB for visual demo
            import random
            matched_med = random.choice(MEDICINES_DB)
            
        return {
            "brand_name": matched_med["brand_name"],
            "generic_name": matched_med["generic_name"],
            "strength": matched_med["strength"],
            "manufacturer": matched_med["manufacturer"],
            "dosage_form": matched_med["dosage_form"],
            "batch_number": "B99827A",
            "expiry_date": "12/2028",
            "confidence_score": 0.95,
            "uses": matched_med["uses"],
            "warnings": matched_med["warnings"],
            "storage": matched_med["storage"]
        }

    @staticmethod
    def chat_with_patient(message: str, history: List[Dict[str, str]] = None) -> Dict[str, Any]:
        """
        Interactive health AI assistant chat. Evaluates patient symptoms.
        """
        if model_text:
            try:
                # Format conversation history
                formatted_history = ""
                if history:
                    for h in history:
                        role = "Patient" if h["role"] == "user" else "Assistant"
                        formatted_history += f"{role}: {h['content']}\n"
                
                prompt = (
                    "You are MediNova Health Assistant, a medical triage and healthcare navigation chatbot. "
                    "Rule: Do not prescribe medicines or make definitive diagnoses. Educate, organize, and ask safety questions.\n"
                    f"Conversation History:\n{formatted_history}"
                    f"Patient: {message}\n\n"
                    "Respond with a JSON dictionary containing:\n"
                    "1. 'reply': Your supportive, conversational response explaining concepts or asking follow-ups.\n"
                    "2. 'severity': One of 'GREEN' (routine), 'YELLOW' (needs medical attention), or 'RED' (emergency warning).\n"
                    "3. 'suggested_specialist': A recommended specialist role (e.g. Cardiologist, General Physician) if relevant."
                )
                
                response = model_text.generate_content(prompt)
                text = response.text.strip()
                if text.startswith("```json"):
                    text = text[7:]
                if text.endswith("```"):
                    text = text[:-3]
                return json.loads(text.strip())
            except Exception as e:
                logger.error(f"Error in Gemini Chat: {e}")
                # Fall through to mock logic

        # --- Mock Chat Logic ---
        msg_lower = message.lower()
        reply = "I understand you are experiencing discomfort. Could you specify how long you've had these symptoms, and if you are currently taking any other medication?"
        severity = "GREEN"
        suggested_specialist = "General Physician"
        
        if "chest pain" in msg_lower or "heart" in msg_lower or "breath" in msg_lower:
            reply = "⚠️ Warning: Chest pain or difficulty breathing can be a sign of a cardiovascular emergency. Please seek immediate medical help or go to the nearest emergency room."
            severity = "RED"
            suggested_specialist = "Cardiologist"
        elif "fever" in msg_lower or "cough" in msg_lower:
            reply = "I've noted your fever symptoms. A fever is usually a sign that your body is fighting off an infection. Make sure to stay hydrated, rest, and consult a general physician if it persists beyond 3 days."
            severity = "YELLOW"
            suggested_specialist = "General Physician"
        elif "child" in msg_lower or "baby" in msg_lower:
            reply = "For children, symptoms can progress quickly. It is always safest to consult a pediatrician."
            severity = "YELLOW"
            suggested_specialist = "Pediatrician"

        return {
            "reply": reply,
            "severity": severity,
            "suggested_specialist": suggested_specialist
        }

    @staticmethod
    def generate_doctor_handoff_summary(history: List[Dict[str, str]]) -> Dict[str, Any]:
        """
        Generate structured intake summary for a doctor.
        """
        chat_transcript = ""
        for item in history:
            role = "Patient" if item["role"] == "user" else "AI"
            chat_transcript += f"{role}: {item['content']}\n"
            
        if model_text:
            try:
                prompt = (
                    "You are a medical scribe. Analyze this patient-AI chat transcript and create a structured "
                    "pre-consultation intake summary for a human doctor. Output a JSON containing:\n"
                    "{\n"
                    "  \"chief_complaint\": \"Primary symptom/reason for visit\",\n"
                    "  \"duration\": \"Duration of symptoms\",\n"
                    "  \"reported_symptoms\": [\"symptom 1\", \"symptom 2\"],\n"
                    "  \"suspected_interactions\": \"Any safety/medication concerns noted\",\n"
                    "  \"timeline_summary\": \"A brief summary paragraph for the doctor\"\n"
                    "}\n"
                    f"Chat Transcript:\n{chat_transcript}"
                )
                response = model_text.generate_content(prompt)
                text = response.text.strip()
                if text.startswith("```json"):
                    text = text[7:]
                if text.endswith("```"):
                    text = text[:-3]
                return json.loads(text.strip())
            except Exception as e:
                logger.error(f"Error generating intake summary: {e}")

        # --- Mock Summary Logic ---
        return {
            "chief_complaint": "Fever and mild chest discomfort",
            "duration": "2 days",
            "reported_symptoms": ["Fever", "Mild chest pain", "Fatigue"],
            "suspected_interactions": "Patient taking Eco-Aspirin daily; flagged possible interaction warning.",
            "timeline_summary": "The patient reports a low-grade fever starting 48 hours ago accompanied by mild chest tightness. Currently self-medicating with Aspirin. AI flagged potential cardiac evaluation due to patient age and symptoms."
        }

    @staticmethod
    def analyze_prescription(image_content: bytes, filename: str = "") -> Dict[str, Any]:
        """
        Analyze uploaded prescription images to extract dosage schedule.
        """
        if model_vision:
            try:
                image = Image.open(io.BytesIO(image_content))
                prompt = (
                    "Analyze this medical prescription image and extract the medication schedules. Output a JSON dict:\n"
                    "{\n"
                    "  \"doctor_name\": \"Doctor Name or Unknown\",\n"
                    "  \"date\": \"Prescription Date\",\n"
                    "  \"medications\": [\n"
                    "    {\n"
                    "      \"name\": \"Medicine Name\",\n"
                    "      \"dosage\": \"e.g. 500mg\",\n"
                    "      \"frequency\": \"e.g. Twice daily / 1-0-1\",\n"
                    "      \"duration\": \"e.g. 5 days\",\n"
                    "      \"instructions\": \"e.g. Take after food\"\n"
                    "    }\n"
                    "  ]\n"
                    "}"
                )
                response = model_vision.generate_content([prompt, image])
                text = response.text.strip()
                if text.startswith("```json"):
                    text = text[7:]
                if text.endswith("```"):
                    text = text[:-3]
                return json.loads(text.strip())
            except Exception as e:
                logger.error(f"Error in prescription analysis: {e}")

        # --- Mock Prescription Logic ---
        return {
            "doctor_name": "Dr. Anjali Sharma",
            "date": "29/08/2026",
            "medications": [
                {
                    "name": "Azee 500",
                    "dosage": "500 mg",
                    "frequency": "1-0-0 (Once daily)",
                    "duration": "5 days",
                    "instructions": "Take in the morning before food"
                },
                {
                    "name": "Calpol 650",
                    "dosage": "650 mg",
                    "frequency": "1-0-1 (Twice daily)",
                    "duration": "3 days",
                    "instructions": "Take after meals if fever persists"
                }
            ]
        }

    @staticmethod
    def analyze_medical_report(image_content: bytes, filename: str = "") -> Dict[str, Any]:
        """
        Translate complex medical lab terms into user-friendly explanations.
        """
        if model_vision:
            try:
                image = Image.open(io.BytesIO(image_content))
                prompt = (
                    "Analyze this medical lab report image. Output a JSON dict:\n"
                    "{\n"
                    "  \"report_type\": \"e.g. Complete Blood Count (CBC)\",\n"
                    "  \"findings\": [\n"
                    "    {\n"
                    "      \"parameter\": \"e.g. Hemoglobin\",\n"
                    "      \"value\": \"e.g. 11.2 g/dL\",\n"
                    "      \"status\": \"NORMAL / LOW / HIGH\",\n"
                    "      \"explanation\": \"Simple translation of what this parameter represents.\"\n"
                    "    }\n"
                    "  ],\n"
                    "  \"recommendation\": \"A friendly reminder to discuss these findings with a certified doctor.\"\n"
                    "}"
                )
                response = model_vision.generate_content([prompt, image])
                text = response.text.strip()
                if text.startswith("```json"):
                    text = text[7:]
                if text.endswith("```"):
                    text = text[:-3]
                return json.loads(text.strip())
            except Exception as e:
                logger.error(f"Error in report analysis: {e}")

        # --- Mock Report Logic ---
        return {
            "report_type": "Lipid Profile / Blood Test",
            "findings": [
                {
                    "parameter": "Hemoglobin",
                    "value": "11.5 g/dL",
                    "status": "LOW",
                    "explanation": "A protein in red blood cells that carries oxygen throughout the body. A low level may indicate mild anemia."
                },
                {
                    "parameter": "Total Cholesterol",
                    "value": "195 mg/dL",
                    "status": "NORMAL",
                    "explanation": "A type of fat present in the blood. Yours is in a healthy range, below the 200 mg/dL limit."
                }
            ],
            "recommendation": "Some parameters show values slightly outside the reference range. Please consult Dr. Anjali Sharma for a detailed interpretation."
        }

ai_orchestrator = AIOrchestrator()
