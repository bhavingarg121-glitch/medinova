from typing import List, Dict, Any
from backend.database.mock_db import DRUG_INTERACTIONS

class SafetyEngine:
    @staticmethod
    def check_interactions(scanned_generic: str, current_generics: List[str]) -> List[Dict[str, Any]]:
        """
        Check if the scanned generic drug interacts with any of the user's current generic drugs.
        """
        interactions_found = []
        
        # Normalize comparison strings
        scanned_normalized = scanned_generic.strip().lower()
        current_normalized = [g.strip().lower() for g in current_generics]
        
        for item in DRUG_INTERACTIONS:
            drug_a = item["drug_a"].lower()
            drug_b = item["drug_b"].lower()
            
            # Check if scanned matches drug_a and any current matches drug_b, or vice-versa
            match_a = (scanned_normalized == drug_a and any(c == drug_b for c in current_normalized))
            match_b = (scanned_normalized == drug_b and any(c == drug_a for c in current_normalized))
            
            if match_a or match_b:
                # Find which current drug caused the match
                trigger_drug = item["drug_b"] if scanned_normalized == drug_a else item["drug_a"]
                interactions_found.append({
                    "trigger_drug": trigger_drug,
                    "severity": item["severity"],
                    "interaction": item["interaction"]
                })
                
        return interactions_found

safety_engine = SafetyEngine()
