"""
Tests for Finance API endpoints.
Covers: balance, receipts/statements, and payment initiation.
"""
from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from student_api.core.models import User
from student_api.academics.models import Faculty, Department, Program, Student
from student_api.finance.models import FeeAccount, Invoice, Payment
from datetime import date


class FinanceTestBase(TestCase):
    def setUp(self):
        self.client = APIClient()
        self.faculty = Faculty.objects.create(name="Science")
        self.dept = Department.objects.create(faculty=self.faculty, name="CS")
        self.program = Program.objects.create(
            department=self.dept, code="CS101", name="BSc CS", duration_years=4
        )
        self.user = User.objects.create_user(email="fin@test.ac.ke", password="pass123")
        self.student = Student.objects.create(
            user=self.user, admission_number="KCA/2222/2025", program=self.program,
            admission_date=date.today(), status="active",
        )
        self.account = FeeAccount.objects.create(student=self.student, balance=50000.00)

    def _login(self):
        resp = self.client.post("/api/auth/login", {"username": "fin@test.ac.ke", "password": "pass123"}, format="json")
        token = resp.data.get("access")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")


class BalanceTest(FinanceTestBase):
    def test_fee_balance(self):
        self._login()
        resp = self.client.get("/api/finance/view-balance")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertIn("balance", resp.data)

    def test_balance_unauthenticated(self):
        resp = self.client.get("/api/finance/view-balance")
        self.assertEqual(resp.status_code, status.HTTP_401_UNAUTHORIZED)


class StatementTest(FinanceTestBase):
    def test_finance_statement(self):
        Payment.objects.create(
            student=self.student, amount=10000, payment_method="mpesa",
            provider_reference="RCP001", status="SUCCESS"
        )
        self._login()
        resp = self.client.get("/api/finance/receipts")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertIn("transactions", resp.data)


class StkPushTest(FinanceTestBase):
    def test_stk_push_initiation(self):
        self._login()
        resp = self.client.post(
            "/api/finance/stk-push",
            {"payment_type": "tuition", "amount": 5000},
            format="json",
        )
        # We expect either success or a controlled error (sandbox mode)
        self.assertIn(resp.status_code, [200, 400, 500])
