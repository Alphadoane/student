from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import IsAuthenticated, IsAdminUser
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
    
    # Real Exam Card Logic
    # 1. Check if fees cleared (Mocking finance check for now, ensuring balance <= 0)
    # finance_status = student.finance_status (Future)
    
    # Get courses the student is registered for
    registered_course_ids = CourseRegistration.objects.filter(
        student=student
    ).values_list('course_id', flat=True)
    
    exams = ExamSession.objects.filter(
        course_id__in=registered_course_ids
    ).select_related('course').distinct()
    
    serializer = ExamSessionSerializer(exams, many=True)
    return Response({"status": "Card Available", "exams": serializer.data}) # Use Serializer

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_result(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    results = Grade.objects.filter(registration__student=student).select_related('registration__course')
    serializer = ExamResultSerializer(results, many=True)
    return Response({"results": serializer.data}) # Use Serializer

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def get_timetable(request):
    user = request.user
    try:
        from student_api.academics.models import Lecturer
        lecturer = Lecturer.objects.get(user=user)
        lectures = Lecture.objects.filter(lecturer=lecturer).select_related('course')
    except: # Generic except to catch import error or DoesNotExist
         student = AuthService.get_student_profile(user)
         if student:
             registered_course_ids = CourseRegistration.objects.filter(
                 student=student
             ).values_list('course_id', flat=True)
             lectures = Lecture.objects.filter(
                 course_id__in=registered_course_ids
             ).select_related('course').distinct()
         else:
             return Response([])
         
    serializer = LectureSerializer(lectures, many=True)
    return Response(serializer.data)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_work(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)

    # Get coursework for registered courses
    registered_course_ids = CourseRegistration.objects.filter(
        student=student
    ).values_list('course_id', flat=True)
    
    assignments = CourseWork.objects.filter(
        course_id__in=registered_course_ids
    ).select_related('course', 'lecturer__user').order_by('-created_at')
    
    serializer = CourseWorkSerializer(assignments, many=True)
    return Response({"items": serializer.data})

@api_view(["POST"])
@permission_classes([IsAdminUser])
def admin_allocate_lecture(request):
    # Basic logic to save allocation
    # Validation needed (Check conflicts)
    serializer = LectureSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save()
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)

@api_view(["GET"])
@permission_classes([IsAdminUser])
def admin_allocation_options(request):
    # Provide data for dropdowns
    courses = CourseOptionSerializer(Course.objects.all(), many=True).data
    lecturers = LecturerOptionSerializer(Lecturer.objects.all(), many=True).data
    # Rooms hardcoded for now or model
    rooms = [{"id": "LAB1", "name": "Computer Lab 1"}, {"id": "LT1", "name": "Lecture Theatre 1"}]
    return Response({"courses": courses, "lecturers": lecturers, "rooms": rooms})

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def lecturer_course_work(request):
    try:
        from student_api.academics.models import Lecturer
        lecturer = Lecturer.objects.get(user=request.user)
    except Exception:
        return Response({"detail": "Access restricted"}, status=403)
        
    if request.method == "POST":
        serializer = CourseWorkSerializer(data=request.data)
        if serializer.is_valid():
            serializer.save(lecturer=lecturer) # Force lecturer
            return Response(serializer.data, status=201)
        return Response(serializer.errors, status=400)
    
    # GET
    works = CourseWork.objects.filter(lecturer=lecturer).order_by('-created_at')
    return Response({"assignments": CourseWorkSerializer(works, many=True).data})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def student_submit_work(request, work_id):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "Access restricted to students"}, status=403)
    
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
