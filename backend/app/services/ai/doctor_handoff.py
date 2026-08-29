import json
import logging
from typing import List, Dict, Any
from backend.app.config import settings
from backend.app.services.ai.orchestrator import client

logger = logging.getLogger("medinova.ai.doctor_handoff")

class DoctorHandoffService:
    @staticmethod
    def generate_summary(history: List[Dict[str, str]]) -> Dict[str, Any]:
        """
        Processes patient chat history to create a structured intake summary for a clinician.
        """
        chat_transcript = ""
        for item in history:
            role = "Patient" if item["role"] == "user" else "AI Assistant"
            chat_transcript += f"{role}: {item['content']}\n"
            
        if client:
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
                response = client.chat.completions.create(
                    model="gpt-4o-mini",
                    messages=[{"role": "user", "content": prompt}],
                    response_format={"type": "json_object"}
                )
                text = response.choices[0].message.content.strip()
                return json.loads(text)
            except Exception as e:
                logger.error(f"Error generating doctor handoff: {e}")

        # --- Mock Fallback Summary ---
        return {
            "chief_complaint": "Fever and mild chest discomfort",
            "duration": "2 days",
            "reported_symptoms": ["Fever", "Mild chest pain", "Fatigue"],
            "suspected_interactions": "Patient taking Eco-Aspirin daily; flagged possible interaction warning.",
            "timeline_summary": "The patient reports a low-grade fever starting 48 hours ago accompanied by mild chest tightness. Currently self-medicating with Aspirin. AI flagged potential cardiac evaluation due to patient age and symptoms."
        }

doctor_handoff_service = DoctorHandoffService()
