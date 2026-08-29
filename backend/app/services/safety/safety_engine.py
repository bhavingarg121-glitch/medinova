import logging
from typing import List, Dict, Any
from backend.app.database.mock_db import DRUG_INTERACTIONS
from backend.app.services.ai.orchestrator import client

logger = logging.getLogger("medinova.services.safety")

class SafetyEngine:
    @staticmethod
    def check_interactions(scanned_generic: str, current_generics: List[str]) -> Dict[str, Any]:
        """
        DETERMINISTIC RULES: Check interactions between scanned drug and cabinet.
        Then, if there is a match, use OpenAI to explain it in friendly plain language.
        """
        scanned_norm = scanned_generic.strip().lower()
        current_norms = [c.strip().lower() for c in current_generics]
        
        matches = []
        severity = "GREEN"
        raw_warnings = []
        
        for rule in DRUG_INTERACTIONS:
            drug_a = rule["drug_a"].lower()
            drug_b = rule["drug_b"].lower()
            
            match_a = (scanned_norm == drug_a and any(c == drug_b for c in current_norms))
            match_b = (scanned_norm == drug_b and any(c == drug_a for c in current_norms))
            
            if match_a or match_b:
                trigger = rule["drug_b"] if scanned_norm == drug_a else rule["drug_a"]
                matches.append({
                    "trigger_drug": trigger,
                    "severity": rule["severity"],
                    "interaction": rule["interaction"]
                })
                raw_warnings.append(rule["interaction"])
                if rule["severity"] == "RED":
                    severity = "RED"
                elif severity != "RED" and rule["severity"] == "YELLOW":
                    severity = "YELLOW"
                    
        # Plain language explanation generation
        explanation = "No safety interactions detected with your active medicine cabinet. Always verify with your physician."
        
        if matches:
            explanation = f"Caution: We detected potential interactions. " + " ".join(raw_warnings)
            if client:
                try:
                    prompt = (
                        "Translate this clinical drug interaction warning into simple, friendly, easy-to-understand "
                        "language for a patient. Emphasize that they should contact their doctor before combining:\n"
                        f"Clinical interaction text: {explanation}"
                    )
                    response = client.chat.completions.create(
                        model="gpt-4o-mini",
                        messages=[{"role": "user", "content": prompt}]
                    )
                    explanation = response.choices[0].message.content.strip()
                except Exception as e:
                    logger.error(f"Error in OpenAI interaction explanation: {e}")
                    
        return {
            "status": severity,
            "message": explanation,
            "interactions": matches
        }

safety_engine = SafetyEngine()
