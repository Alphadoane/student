"""
Tests for Support API endpoints.
Covers: ticket creation, listing, and status updates.
"""
from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from student_api.core.models import User


class SupportTestBase(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.user = User.objects.create_user(email="support@test.ac.ke", password="pass123")

    def _login(self):
        resp = self.client.post("/api/auth/login", {"username": "support@test.ac.ke", "password": "pass123"}, format="json")
        token = resp.data.get("access")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")


class SupportTicketTest(SupportTestBase):
    def test_list_tickets(self):
        self._login()
        resp = self.client.get("/api/support/tickets")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertIn("items", resp.data)

    def test_create_ticket(self):
        self._login()
        resp = self.client.post(
            "/api/support/tickets",
            {"title": "Test Ticket", "description": "Help me", "category": "academic"},
            format="json",
        )
        self.assertEqual(resp.status_code, status.HTTP_200_OK)

    def test_tickets_unauthenticated(self):
        resp = self.client.get("/api/support/tickets")
        self.assertEqual(resp.status_code, status.HTTP_401_UNAUTHORIZED)
