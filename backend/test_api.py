import sys
from fastapi.testclient import TestClient
from backend.app.main import app

client = TestClient(app)

def test_read_root():
    response = client.get("/")
    assert response.status_code == 200
    assert response.json()["status"] == "online"
    print("[OK] Root endpoint working")

def test_auth_endpoints():
    response = client.post("/api/v1/auth/login", json={
        "email": "patient@medinova.com",
        "password": "password123"
    })
    assert response.status_code == 200
    assert response.json()["user"]["name"] == "Bhavin Patel"
    print("[OK] Auth login endpoint working")

def test_medicine_endpoints():
    response = client.post("/api/v1/medicines/safety-check", json={
        "scanned_generic": "Aspirin",
        "current_generics": ["Warfarin"]
    })
    assert response.status_code == 200
    assert response.json()["status"] == "RED"
    print("[OK] Medicine safety check working")

def test_emergency_endpoints():
    response = client.post("/api/v1/emergency/escalate", json={
        "symptoms": "I have chest pain and shortness of breath",
        "location": "Hyderabad"
    })
    assert response.status_code == 200
    assert response.json()["risk_level"] == "RED"
    assert len(response.json()["referred_hospitals"]) > 0
    print("[OK] Emergency triage escalation working")

def test_redistribution_endpoints():
    response = client.post("/api/v1/redistribution/donate", json={
        "donor_email": "patient@medinova.com",
        "brand_name": "Glycomet 500",
        "generic_name": "Metformin",
        "strength": "500 mg",
        "quantity": 30,
        "expiry_date": "12/2027"
    })
    assert response.status_code == 200
    assert response.json()["eligible"] is True
    print("[OK] Medicine redistribution eligibility checker working")

if __name__ == "__main__":
    print("Running MediNova backend sanity tests...")
    try:
        test_read_root()
        test_auth_endpoints()
        test_medicine_endpoints()
        test_emergency_endpoints()
        test_redistribution_endpoints()
        print("\nAll sanity tests PASSED successfully!")
        sys.exit(0)
    except AssertionError as e:
        print(f"\nSanity test FAILED: {e}")
        sys.exit(1)
    except Exception as e:
        print(f"\nUnexpected error running sanity tests: {e}")
        sys.exit(1)
