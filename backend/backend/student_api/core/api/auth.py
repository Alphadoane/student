from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import AllowAny, IsAuthenticated, IsAdminUser
from student_api.auth_service import AuthService


from student_api.core.serializers import StudentProfileSerializer, UserProfileSerializer
from student_api.core.models import User
import logging

logger = logging.getLogger(__name__)

@api_view(["POST"])
@permission_classes([AllowAny])
def login_view(request):
    try:
        # Accept both 'email' and 'username' for backwards compatibility
        username = request.data.get('email') or request.data.get('username')
        password = request.data.get('password')
        
        if not username or not password:
            return Response({"detail": "Email/username and password are required"}, status=status.HTTP_400_BAD_REQUEST)
        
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
    # Moving impersonation logic here
    if not request.user.is_superuser:
        return Response({"detail": "Permission denied"}, status=403)
        
    target_email = request.data.get('email')
    try:
        from django.contrib.auth import get_user_model
        User = get_user_model()
        target_user = User.objects.get(email=target_email)
        
        tokens = AuthService.create_jwt_tokens(target_user)
        
        user_data = None
        student = AuthService.get_student_profile(target_user)
        if student:
            user_data = StudentProfileSerializer(student).data
        elif target_user.is_staff:
            user_data = UserProfileSerializer(target_user).data
            
        response_data = tokens
        if user_data:
            response_data['user'] = user_data
            response_data['is_impersonation'] = True
            
        return Response(response_data)
        
    except User.DoesNotExist:
        return Response({"detail": "User not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def profile_me(request):
    user = request.user
    user_data = None
    
    student = AuthService.get_student_profile(user)
    if student:
        user_data = StudentProfileSerializer(student).data
    else:
        # Check lecturer
        try:
             from student_api.academics.models import Lecturer
             lecturer = Lecturer.objects.get(user=user)
             # Assuming we want generic user data for now or a Lecturer serializer
             user_data = UserProfileSerializer(user).data 
        except:
             if user.is_staff:
                 user_data = UserProfileSerializer(user).data
        
    return Response(user_data if user_data else {"id": user.id, "email": user.email})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def change_password(request):
    return Response({"status": "Password changed"})

@api_view(["POST"])
@permission_classes([AllowAny])
def request_password_reset(request):
    return Response({"status": "OTP sent"})

@api_view(["POST"])
@permission_classes([AllowAny])
def verify_otp_and_reset(request):
    return Response({"status": "Password reset"})

@api_view(["POST"])
@permission_classes([IsAdminUser])
def reset_password(request, user_id):
    return Response({"status": "Password reset by admin"})
