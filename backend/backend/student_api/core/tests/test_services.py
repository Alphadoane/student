"""
Tests for core business logic services: UserService and EnrollmentService.
"""
from django.test import TestCase
from student_api.core.models import User, Role, UserRole, SystemSettings
from student_api.core.services import UserService, EnrollmentService
from student_api.academics.models import Faculty, Department, Program, Student


class UserServiceTest(TestCase):
    """Tests for UserService.create_user_logic"""

    def setUp(self):
        self.faculty = Faculty.objects.create(name="FOCIM")
        self.dept = Department.objects.create(faculty=self.faculty, name="Software Engineering")
        self.program = Program.objects.create(
            department=self.dept, code="BSc.SE",
            name="Bachelor of Science in Software Engineering",
            duration_years=4,
        )

    def test_create_student_user(self):
        result = UserService.create_user_logic({
            "full_name": "Jane Student",
            "role": "student",
            "password": "securepass",
        })
        self.assertEqual(result["role"], "student")
        self.assertIn("@", result["email"])
        user = User.objects.get(email=result["email"])
        self.assertEqual(user.first_name, "Jane")
        self.assertTrue(Student.objects.filter(user=user).exists())

    def test_create_admin_user(self):
        result = UserService.create_user_logic({
            "full_name": "Admin Boss",
            "role": "admin",
            "email": "boss@test.ac.ke",
            "password": "adminpass",
        })
        user = User.objects.get(email="boss@test.ac.ke")
        self.assertTrue(user.is_staff)
        self.assertTrue(user.is_superuser)

    def test_create_staff_user(self):
        result = UserService.create_user_logic({
            "full_name": "Staff Member",
            "role": "staff",
            "password": "staffpass",
            "department": "CS",
        })
        user = User.objects.get(email=result["email"])
        self.assertTrue(user.is_staff)
        self.assertFalse(user.is_superuser)

    def test_duplicate_email_raises_error(self):
        User.objects.create_user(email="dupe@test.ac.ke", password="pass")
        with self.assertRaises(ValueError):
            UserService.create_user_logic({
                "full_name": "Dupe User",
                "email": "dupe@test.ac.ke",
                "password": "pass",
            })

    def test_auto_email_generation(self):
        result = UserService.create_user_logic({
            "full_name": "Auto Email",
            "role": "student",
        })
        # Email should be auto-generated with domain from SystemSettings
        domain = SystemSettings.get_domain()
        self.assertTrue(result["email"].endswith(f"@{domain}"))

    def test_missing_full_name_raises_error(self):
        with self.assertRaises(ValueError):
            UserService.create_user_logic({"role": "student"})
