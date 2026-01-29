from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from student_api.support.models import SupportTicket
from student_api.core.serializers import SupportTicketSerializer

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_tickets(request):
    if request.method == "POST":
        return Response({"status": "Created"})
    return Response({"items": []})

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_ticket_detail(request, ticket_id):
    return Response({"messages": []})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def update_ticket_status(request, ticket_id):
    return Response({"status": "Updated"})
