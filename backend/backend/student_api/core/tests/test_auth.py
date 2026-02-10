"""
Tests for Authentication API endpoints.
Covers: login, profile, impersonation, and user creation.
"""
from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from student_api.core.models import User, Role, UserRole
from student_api.academics.models import Faculty, Department, Program, Student
from datetime import date


class AuthTestBase(TestCase):
    """Shared setup for auth tests."""

    def setUp(self):
        self.client = APIClient()
        # Create a student user
        self.student_password = "testpass123"
        self.student_user = User.objects.create_user(
            email="student@test.ac.ke", password=self.student_password
        )
        self.student_user.first_name = "John"
        self.student_user.last_name = "Doe"
        self.student_user.save()

        # Create student profile
        self.faculty = Faculty.objects.create(name="Science")
        self.dept = Department.objects.create(faculty=self.faculty, name="CS")
        self.program = Program.objects.create(
            department=self.dept, code="CS101", name="BSc CS", duration_years=4
        )
        self.student = Student.objects.create(
            user=self.student_user,
            admission_number="KCA/1234/2026",
            program=self.program,
            admission_date=date.today(),
            status="active",
        )

        # Create admin user
        self.admin_password = "adminpass123"
        self.admin_user = User.objects.create_superuser(
            email="admin@test.ac.ke", password=self.admin_password
        )
        self.admin_user.first_name = "Admin"
        self.admin_user.last_name = "User"
        self.admin_user.save()


class LoginViewTest(AuthTestBase):
    """Tests for POST /api/auth/login"""

    def test_login_success_returns_tokens(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "student@test.ac.ke", "password": self.student_password},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn("access", response.data)
        self.assertIn("refresh", response.data)

    def test_login_returns_user_profile(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "student@test.ac.ke", "password": self.student_password},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn("user", response.data)
        self.assertEqual(response.data["user"]["role"], "STUDENT")

    def test_login_invalid_credentials(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "student@test.ac.ke", "password": "wrongpassword"},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_login_nonexistent_user(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "nobody@test.ac.ke", "password": "any"},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_admin_login_returns_admin_role(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "admin@test.ac.ke", "password": self.admin_password},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn("user", response.data)
        self.assertEqual(response.data["user"]["role"], "ADMIN")


class ProfileMeTest(AuthTestBase):
    """Tests for GET /api/profile/me"""

    def _login(self, email, password):
        response = self.client.post(
            "/api/auth/login",
            {"username": email, "password": password},
            format="json",
        )
        return response.data.get("access")

    def test_profile_authenticated(self):
        token = self._login("student@test.ac.ke", self.student_password)
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        response = self.client.get("/api/profile/me")
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn("email", response.data)

    def test_profile_unauthenticated(self):
        response = self.client.get("/api/profile/me")
        self.assertEqual(response.status_code, status.HTTP_401_UNAUTHORIZED)


class ImpersonateUserTest(AuthTestBase):
    """Tests for POST /api/auth/impersonate"""

    def _get_admin_token(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "admin@test.ac.ke", "password": self.admin_password},
            format="json",
        )
        return response.data.get("access")

    def _get_student_token(self):
        response = self.client.post(
            "/api/auth/login",
            {"username": "student@test.ac.ke", "password": self.student_password},
            format="json",
        )
        return response.data.get("access")

    def test_impersonate_as_admin(self):
        token = self._get_admin_token()
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        response = self.client.post(
            "/api/auth/impersonate",
            {"email": "student@test.ac.ke"},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_200_OK)
        self.assertIn("access", response.data)

    def test_impersonate_as_non_admin_denied(self):
        token = self._get_student_token()
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        response = self.client.post(
            "/api/auth/impersonate",
            {"email": "admin@test.ac.ke"},
            format="json",
        )
        self.assertEqual(response.status_code, status.HTTP_403_FORBIDDEN)
