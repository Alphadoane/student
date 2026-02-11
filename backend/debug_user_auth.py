import os
import django
import sys

# Setup Django
sys.path.append('d:/Android/backend')
os.environ.setdefault("DJANGO_SETTINGS_MODULE", "student_api.settings")
django.setup()

from django.contrib.auth import get_user_model, authenticate

User = get_user_model()
EMAIL = "3061327@students.kcau.ac.ke"
PASSWORD = "password123"

def debug_auth():
    print(f"Listing all users...")
    users = User.objects.all()
    for u in users:
        print(f" - {u.email} (Active: {u.is_active})")
        
    print(f"Debugging Auth for {EMAIL}...")
    try:
        user = User.objects.get(email=EMAIL)
        # ... (rest of logic)
        print(f"User Found: {user.email}")
        print(f"Is Active: {user.is_active}")
        print(f"Password Hash: {user.password[:20]}...")
        
        auth_user = authenticate(email=EMAIL, password=PASSWORD)
        if auth_user:
            print("SUCCESS: authenticate() returned user.")
        else:
            print("FAILURE: authenticate() returned None.")
            
    except User.DoesNotExist:
        print("FAILURE: User not found in database.")
    except Exception as e:
        print(f"ERROR: {e}")

if __name__ == "__main__":
    debug_auth()
