from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated
from student_api.finance.models import FeeAccount, Invoice, Payment

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_balance(request):
    return Response({"balance": 0.00})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_statement(request):
    return Response({"transactions": []})
