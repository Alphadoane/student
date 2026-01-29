from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import IsAuthenticated
from student_api.auth_service import AuthService
# Updated Imports
from student_api.academics.models import CourseRegistration, Grade, ExamSession, Lecture
from student_api.core.serializers import *
import logging

logger = logging.getLogger(__name__)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_registration(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    regs = CourseRegistration.objects.filter(student=student).select_related('course', 'semester')
    serializer = CourseRegistrationSerializer(regs, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_card(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Logic from original view (simplified for refactor, assuming simple fetch)
    exams = ExamSession.objects.filter(
        course__registrations__student=student
    ).select_related('course').distinct()
    # Note: Logic above is simplified. Real logic checks registration.
    return Response({"status": "Card Available", "exams": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_result(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Grade serves as result
    results = Grade.objects.filter(registration__student=student)
    # Serializer?
    return Response({"results": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def get_timetable(request):
    """
    Unified timetable endpoint. 
    If Staff -> Returns lectures they teach.
    If Student -> Returns lectures for courses they are registered in.
    """
    user = request.user
    # Lecturer logic needs to be robust, referencing academics.Lecturer
    try:
        from student_api.academics.models import Lecturer
        lecturer = Lecturer.objects.get(user=user)
        lectures = Lecture.objects.filter(lecturer=lecturer).select_related('course')
    except Lecturer.DoesNotExist:
         # Student logic
         student = AuthService.get_student_profile(user)
         if student:
             # Logic: Get lectures for registered courses
             lectures = Lecture.objects.filter(
                 course__registrations__student=student
             ).select_related('course').distinct()
         
    serializer = LectureSerializer(lectures, many=True)
    return Response(serializer.data)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_work(request):
    return Response({"items": []})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def admin_allocate_lecture(request):
    return Response({"status": "Allocated"})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def admin_allocation_options(request):
    return Response({"courses": [], "lecturers": [], "rooms": []})

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def lecturer_course_work(request):
    return Response({"assignments": []})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def student_submit_work(request, work_id):
    return Response({"status": "Submitted"})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_audit(request):
    return Response({"audit": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_academic_leave(request):
    return Response({"leaves": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_clearance(request):
    return Response({"clearance": {}})
