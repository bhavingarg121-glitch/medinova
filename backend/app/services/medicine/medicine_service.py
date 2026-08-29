import logging
from typing import Dict, Any, Optional
from backend.app.database.mock_db import MEDICINES_DB

logger = logging.getLogger("medinova.services.medicine")

class MedicineService:
    @staticmethod
    def normalize_and_verify(extracted_data: Dict[str, Any]) -> Dict[str, Any]:
        """
        Verify the AI-extracted medicine info against canonical databases.
        Merges catalog definitions with extracted details (e.g. batch, expiry).
        """
        brand_name_query = extracted_data.get("brand_name", "").strip().lower()
        generic_name_query = extracted_data.get("generic_name", "").strip().lower()
        
        matched_med = None
        
        # Try matching by Brand Name in our Curated Seed Database
        for med in MEDICINES_DB:
            if med["brand_name"].lower() in brand_name_query or brand_name_query in med["brand_name"].lower():
                matched_med = med
                break
                
        # Fallback to Generic Name match
        if not matched_med:
            for med in MEDICINES_DB:
                if med["generic_name"].lower() in generic_name_query or generic_name_query in med["generic_name"].lower():
                    matched_med = med
                    break
                    
        if matched_med:
            logger.info(f"Successfully matched and canonicalized medicine: {matched_med['brand_name']}")
            # Merge database definitions with vision-scanned unique batch/expiry info
            return {
                "id": matched_med["id"],
                "brand_name": matched_med["brand_name"],
                "generic_name": matched_med["generic_name"],
                "salt": matched_med.get("salt", matched_med["generic_name"]),
                "strength": matched_med["strength"],
                "manufacturer": matched_med["manufacturer"],
                "dosage_form": matched_med["dosage_form"],
                "category": matched_med["category"],
                "uses": matched_med["uses"],
                "warnings": matched_med["warnings"],
                "storage": matched_med["storage"],
                "prescription_status": matched_med["prescription_status"],
                "country": matched_med["country"],
                "batch_number": extracted_data.get("batch_number", "UNKNOWN"),
                "expiry_date": extracted_data.get("expiry_date", "UNKNOWN"),
                "confidence_score": max(extracted_data.get("confidence_score", 0.0), 0.92),
                "verified": True
            }
            
        # If no database match is found, keep the AI-extracted metadata but flag it as unverified
        logger.warning(f"Could not verify medicine against DB: {extracted_data.get('brand_name')}")
        return {
            **extracted_data,
            "id": "med_unknown",
            "salt": extracted_data.get("generic_name", ""),
            "category": "Unknown",
            "prescription_status": "Rx",
            "country": "Unknown",
            "verified": False
        }

medicine_service = MedicineService()
