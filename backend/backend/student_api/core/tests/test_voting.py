"""
Tests for Voting API endpoints.
Covers: elections list, vote casting, and results.
"""
from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from student_api.core.models import User


class VotingTestBase(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.user = User.objects.create_user(email="voter@test.ac.ke", password="pass123")

    def _login(self):
        resp = self.client.post("/api/auth/login", {"username": "voter@test.ac.ke", "password": "pass123"}, format="json")
        token = resp.data.get("access")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")


class ElectionsTest(VotingTestBase):
    def test_list_elections(self):
        self._login()
        resp = self.client.get("/api/voting/elections")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertIn("items", resp.data)

    def test_elections_unauthenticated(self):
        resp = self.client.get("/api/voting/elections")
        self.assertEqual(resp.status_code, status.HTTP_401_UNAUTHORIZED)

    def test_cast_vote(self):
        self._login()
        resp = self.client.post("/api/voting/elections/1/vote", {"candidate_id": 1}, format="json")
        # Endpoint returns a mock response
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
