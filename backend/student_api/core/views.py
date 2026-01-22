from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import AllowAny, IsAuthenticated
from student_api.auth_service import AuthService
from student_api.core.models import *
from .serializers import *
import logging
from django.shortcuts import get_object_or_404

logger = logging.getLogger(__name__)

@api_view(["POST"])
@permission_classes([AllowAny])
def login_view(request):
    try:
        username = request.data.get('username')
        password = request.data.get('password')
        
        user = AuthService.authenticate_user(username, password)
        if not user:
            return Response({"detail": "Invalid credentials"}, status=status.HTTP_401_UNAUTHORIZED)
        
        tokens = AuthService.create_jwt_tokens(user)
        
        # Optimize: Return user profile with login
        user_data = None
        student = AuthService.get_student_profile(user)
        if student:
            user_data = StudentProfileSerializer(student).data
        elif user.is_staff or user.is_superuser:
            user_data = UserProfileSerializer(user).data
            
        response_data = tokens
        if user_data:
            response_data['user'] = user_data
            
        return Response(response_data)
    except Exception as e:
        logger.exception("Login Error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def impersonate_user(request):
    if not request.user.is_superuser:
        return Response({"detail": "Permission denied"}, status=403)
        
    target_email = request.data.get('email')
    if not target_email:
        return Response({"detail": "Target email required"}, status=400)
        
    try:
        target_user = User.objects.get(email=target_email)
        tokens = AuthService.create_jwt_tokens(target_user)
        
        # Return same structure as login
        user_data = None
        student = AuthService.get_student_profile(target_user)
        if student:
            user_data = StudentProfileSerializer(student).data
        elif target_user.is_staff or target_user.is_superuser:
            user_data = UserProfileSerializer(target_user).data
            
        response_data = tokens
        if user_data:
            response_data['user'] = user_data
            
        return Response(response_data)
    except User.DoesNotExist:
        return Response({"detail": "User not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def profile_me(request):
    user = request.user
    student = AuthService.get_student_profile(user)
    
    if student:
        serializer = StudentProfileSerializer(student)
        return Response(serializer.data)
    elif user.is_staff or user.is_superuser:
        serializer = UserProfileSerializer(user)
        return Response(serializer.data)
    else:
        return Response({"detail": "Profile not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_registration(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    regs = CourseRegistration.objects.filter(student=student)
    serializer = CourseRegistrationSerializer(regs, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_work(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    grades = Grade.objects.filter(registration__student=student)
    serializer = CourseWorkSerializer(grades, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_view_balance(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    try:
        acc = FeeAccount.objects.get(student=student)
        return Response({"balance": float(acc.balance)})
    except FeeAccount.DoesNotExist:
        return Response({"balance": 0.0})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_receipts(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    payments = Payment.objects.filter(student=student)
    serializer = PaymentSerializer(payments, many=True)
    return Response({"receipts": serializer.data})

# --- Implemented Endpoints ---

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_card(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Cross-Feature Logic: Check Finance First
    try:
        fee_account = FeeAccount.objects.get(student=student)
        if fee_account.balance > 5000: # Threshold for blocking
            return Response({
                "detail": "Exam Card blocked due to outstanding fee balance.",
                "balance": float(fee_account.balance),
                "items": [] # Return empty list explicitly 
            }, status=403)
    except FeeAccount.DoesNotExist:
        pass # Treat as 0 balance or handle accordingly

    # Logic: Get courses registered by student, then find ExamSessions for those courses
    regs = CourseRegistration.objects.filter(student=student)
    course_ids = regs.values_list('course_id', flat=True)
    
    sessions = ExamSession.objects.filter(course_id__in=course_ids)
    serializer = ExamSessionSerializer(sessions, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_result(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Cross-Feature Logic: Check Finance First
    try:
        fee_account = FeeAccount.objects.get(student=student)
        if fee_account.balance > 5000:
            return Response({
                "detail": "Results withheld due to outstanding fee balance.",
                "balance": float(fee_account.balance),
                "items": []
            }, status=403)
    except FeeAccount.DoesNotExist:
        pass

    # Logic: Get grades that are approved (results published)
    grades = Grade.objects.filter(registration__student=student, approved=True)
    serializer = ExamResultSerializer(grades, many=True)
    return Response({"items": serializer.data})

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_tickets(request):
    if request.method == "GET":
        tickets = SupportTicket.objects.filter(user=request.user).order_by('-created_at')
        serializer = SupportTicketSerializer(tickets, many=True)
        return Response({"items": serializer.data})
    
    elif request.method == "POST":
        serializer = SupportTicketSerializer(data=request.data)
        if serializer.is_valid():
            serializer.save(user=request.user)
            return Response(serializer.data, status=201)
        return Response(serializer.errors, status=400)

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_ticket_detail(request, ticket_id):
    ticket = get_object_or_404(SupportTicket, id=ticket_id, user=request.user)
    
    if request.method == "GET":
        # Return details + messages
        serializer = SupportTicketSerializer(ticket)
        messages = ticket.messages.all().order_by('created_at')
        msg_serializer = TicketMessageSerializer(messages, many=True)
        return Response({
            "ticket": serializer.data,
            "messages": msg_serializer.data
        })
        
    elif request.method == "POST":
        # Add message
        msg_text = request.data.get('message')
        if not msg_text:
            return Response({"detail": "Message required"}, status=400)
            
        msg = TicketMessage.objects.create(
            ticket=ticket,
            sender=request.user,
            message=msg_text
        )
        return Response(TicketMessageSerializer(msg).data, status=201)

# Stubs
@api_view(["GET"])
@permission_classes([IsAuthenticated])
def vc_zoom_rooms(request): 
    return Response({"rooms": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_audit(request):
    """Exam audit trail - returns audit records for student's exams"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # Stub implementation - return empty list for now
    # TODO: Implement exam audit tracking when model is added
    return Response({"items": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_academic_leave(request):
    """Academic leave applications - returns leave requests for student"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # Stub implementation - return empty list for now
    # TODO: Implement academic leave when model is added
    return Response({"items": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_clearance(request):
    """Department clearance status - returns clearance status for student"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # Stub implementation - return empty list for now
    # TODO: Implement clearance tracking when model is added
    return Response({"items": []})
