import os
import django
import sys

# Setup Django
sys.path.append('d:/Android/backend')
os.environ.setdefault("DJANGO_SETTINGS_MODULE", "student_api.settings")
django.setup()

from student_api.core.services import UserService
from django.contrib.auth import get_user_model

User = get_user_model()

def create_fixed():
    print("Creating Fixed Student...")
    data = {
        "full_name": "Fixed Test Student",
        "role": "student",
        "password": "password123",
        "email": "3000000@students.kcau.ac.ke",
        "reg_number": "30/00000"
    }
    
    try:
        # cleanup first
        if User.objects.filter(email=data['email']).exists():
             print("User exists, deleting...")
             User.objects.get(email=data['email']).delete()
             
        result = UserService.create_user_logic(data)
        print("Success!")
        print(f"Email: {result['email']}")
        print(f"Reg Number: {result['reg_number']}")
        
    except Exception as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    create_fixed()
