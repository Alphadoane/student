from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAdminUser
from student_api.core.models import User
from student_api.academics.models import Faculty, Department, Program

@api_view(["GET"])
@permission_classes([IsAdminUser])
def admin_stats(request):
    return Response({
        "users": User.objects.count(),
        "students": 0
    })

@api_view(["POST"])
@permission_classes([IsAdminUser])
def admin_create_user(request):
    return Response({"status": "Created"})

@api_view(["GET"])
@permission_classes([IsAdminUser])
def admin_users_list(request):
    return Response({"users": []})

@api_view(["POST"])
@permission_classes([IsAdminUser])
def send_broadcast(request):
    return Response({"status": "Sent"})
