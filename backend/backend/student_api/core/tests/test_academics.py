"""
Tests for Academics API endpoints.
Covers: course registration, exam cards, results, timetable, and coursework.
"""
from django.test import TestCase
from rest_framework.test import APIClient
from rest_framework import status
from student_api.core.models import User
from student_api.academics.models import (
    Faculty, Department, Program, Student, Course,
    CourseRegistration, Semester, ExamSession, Grade, Lecture, Lecturer,
    AcademicYear,
)
from datetime import date, time


class AcademicsTestBase(TestCase):
    """Shared setup for academics tests."""

    def setUp(self):
        self.client = APIClient()
        self.faculty = Faculty.objects.create(name="Computing")
        self.dept = Department.objects.create(faculty=self.faculty, name="CS")
        self.program = Program.objects.create(
            department=self.dept, code="CS101", name="BSc CS", duration_years=4
        )
        self.course = Course.objects.create(
            program=self.program, code="CS101", name="Intro to CS", credit_units=3
        )
        self.academic_year = AcademicYear.objects.create(year_label="2025/2026")
        self.semester = Semester.objects.create(academic_year=self.academic_year, name="Sept 2025", start_date=date(2025, 9, 1), end_date=date(2025, 12, 15))

        # Student
        self.student_user = User.objects.create_user(email="stud@test.ac.ke", password="pass123")
        self.student = Student.objects.create(
            user=self.student_user, admission_number="KCA/1111/2025", program=self.program,
            admission_date=date.today(), status="active",
        )
        self.reg = CourseRegistration.objects.create(student=self.student, course=self.course, semester=self.semester)

        # Lecturer
        self.lecturer_user = User.objects.create_user(email="lect@test.ac.ke", password="pass123")
        self.lecturer_user.is_staff = True
        self.lecturer_user.save()
        self.lecturer = Lecturer.objects.create(
            user=self.lecturer_user, department=self.dept, employee_id="EMP001"
        )

    def _login(self, email):
        resp = self.client.post("/api/auth/login", {"username": email, "password": "pass123"}, format="json")
        return resp.data.get("access")


class CourseRegistrationTest(AcademicsTestBase):
    def test_list_registrations(self):
        token = self._login("stud@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/course-registration")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertEqual(len(resp.data["items"]), 1)
        self.assertEqual(resp.data["items"][0]["course_code"], "CS101")


class ExamCardTest(AcademicsTestBase):
    def test_exam_card_available(self):
        ExamSession.objects.create(course=self.course, semester=self.semester, date=date(2025, 12, 10), start_time=time(9, 0), end_time=time(12, 0), venue="Hall A")
        token = self._login("stud@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/exam-card")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertIn("exams", resp.data)


class ExamResultTest(AcademicsTestBase):
    def test_result_list(self):
        Grade.objects.create(registration=self.reg, score=85.0, grade="A", approved=True)
        token = self._login("stud@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/result")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertEqual(len(resp.data["results"]), 1)


class TimetableTest(AcademicsTestBase):
    def test_timetable_student(self):
        Lecture.objects.create(course=self.course, lecturer=self.lecturer, day_of_week="Monday", start_time=time(8, 0), end_time=time(10, 0), venue="LT1")
        token = self._login("stud@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/timetable")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertTrue(len(resp.data) >= 1)

    def test_timetable_lecturer(self):
        Lecture.objects.create(course=self.course, lecturer=self.lecturer, day_of_week="Monday", start_time=time(8, 0), end_time=time(10, 0), venue="LT1")
        token = self._login("lect@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/timetable")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertTrue(len(resp.data) >= 1)


class CourseWorkTest(AcademicsTestBase):
    def test_coursework_list(self):
        from student_api.academics.models import CourseWork
        from django.utils import timezone
        CourseWork.objects.create(course=self.course, lecturer=self.lecturer, title="Assignment 1", max_marks=100, due_date=timezone.now())
        token = self._login("stud@test.ac.ke")
        self.client.credentials(HTTP_AUTHORIZATION=f"Bearer {token}")
        resp = self.client.get("/api/academics/course-work")
        self.assertEqual(resp.status_code, status.HTTP_200_OK)
        self.assertEqual(len(resp.data["items"]), 1)
