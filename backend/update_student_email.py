#!/usr/bin/env python
"""
Update existing student email to match new registration number format
"""
import os
import django

os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'student_api.settings')
django.setup()

from student_api.core.models import User
from student_api.academics.models import Student

# Find student with admission number 22/04168
student = Student.objects.filter(admission_number='22/04168').first()

if student:
    user = student.user
    old_email = user.email
    
    # Convert 22/04168 to 2204168@students.kcau.ac.ke
    new_email = student.admission_number.replace('/', '').replace('-', '') + '@students.kcau.ac.ke'
    
    user.email = new_email
    user.save()
    
    print(f'[SUCCESS] Updated student email')
    print(f'  Old: {old_email}')
    print(f'  New: {new_email}')
else:
    print('[ERROR] Student with admission number 22/04168 not found')
