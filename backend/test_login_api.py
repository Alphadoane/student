import requests
import json

BASE_URL = "http://10.101.241.10:8000"
EMAIL = "3000000@students.kcau.ac.ke"
PASSWORD = "password123"

def test_login(endpoint, name):
    url = f"{BASE_URL}{endpoint}"
    print(f"Testing {name}: {url}")
    try:
        response = requests.post(url, json={"username": EMAIL, "password": PASSWORD})
        print(f"Status Code: {response.status_code}")
        try:
            print(f"Response: {json.dumps(response.json(), indent=2)}")
        except:
             print(f"Response (Text): {response.text}")
             
        if response.status_code == 200:
            print("SUCCESS: Login successful")
        else:
            print("FAILURE: Login failed")
            
    except Exception as e:
        print(f"ERROR: {e}")
    print("-" * 40)

if __name__ == "__main__":
    # Test Custom Login
    test_login("/api/auth/login", "Custom Login Endpoint")
    
    # Test JWT Login
    test_login("/api/auth/jwt/login", "JWT Login Endpoint")
