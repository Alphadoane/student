import logging
from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework.permissions import IsAuthenticated, AllowAny
from rest_framework import status

from student_api.finance.models import FeeAccount, Invoice, Payment, MpesaTransaction
from student_api.academics.models import Student

logger = logging.getLogger(__name__)


@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_balance(request):
    """Get authenticated student's fee balance."""
    try:
        student = Student.objects.get(user=request.user)
        account, _ = FeeAccount.objects.get_or_create(student=student)
        
        total_billed = sum(
            inv.amount for inv in Invoice.objects.filter(student=student)
        )
        total_paid = sum(
            pay.amount for pay in Payment.objects.filter(student=student)
        )
        balance = total_billed - total_paid

        return Response({
            "balance": float(balance),
            "billed": float(total_billed),
            "paid": float(total_paid),
            "currency": "KES",
        })
    except Student.DoesNotExist:
        return Response({"balance": 0.0, "billed": 0.0, "paid": 0.0, "currency": "KES"})


@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_statement(request):
    """Get authenticated student's payment history / receipts."""
    try:
        student = Student.objects.get(user=request.user)
        payments = Payment.objects.filter(student=student).order_by('-paid_at')
        
        transactions = [
            {
                "id": p.id,
                "amount": float(p.amount),
                "method": p.payment_method,
                "reference": p.reference,
                "date": p.paid_at.isoformat(),
            }
            for p in payments
        ]
        return Response({"transactions": transactions})
    except Student.DoesNotExist:
        return Response({"transactions": []})


@api_view(["POST"])
@permission_classes([IsAuthenticated])
def mpesa_initiate_payment(request):
    """
    Initiate an M-Pesa STK Push payment.
    Body: { "phone_number": "254...", "amount": 1000 }
    Account reference (reg number) and business shortcode are auto-fetched from DB.
    """
    from student_api.finance.mpesa_service import MpesaService

    phone_number = request.data.get('phone_number', '').strip()
    amount = request.data.get('amount')

    if not phone_number:
        return Response(
            {"detail": "Phone number is required."},
            status=status.HTTP_400_BAD_REQUEST
        )
    if not amount or float(amount) <= 0:
        return Response(
            {"detail": "A valid amount is required."},
            status=status.HTTP_400_BAD_REQUEST
        )

    # Normalize phone number to 254... format
    phone_number = phone_number.replace('+', '').replace(' ', '')
    if phone_number.startswith('0'):
        phone_number = '254' + phone_number[1:]
    elif not phone_number.startswith('254'):
        phone_number = '254' + phone_number

    try:
        student = Student.objects.get(user=request.user)
    except Student.DoesNotExist:
        return Response(
            {"detail": "Student profile not found."},
            status=status.HTTP_404_NOT_FOUND
        )

    try:
        transaction = MpesaService.initiate_stk_push(
            student=student,
            phone_number=phone_number,
            amount=float(amount),
        )
        return Response({
            "checkout_request_id": transaction.checkout_request_id,
            "message": "STK Push sent. Check your phone to complete payment.",
        })
    except ValueError as e:
        logger.exception("STK Push initiation failed")
        return Response(
            {"detail": str(e)},
            status=status.HTTP_502_BAD_GATEWAY
        )
    except Exception as e:
        logger.exception("Unexpected error during STK Push")
        return Response(
            {"detail": "Payment service error. Please try again."},
            status=status.HTTP_500_INTERNAL_SERVER_ERROR
        )


@api_view(["POST"])
@permission_classes([AllowAny])  # M-Pesa callback — no auth
def mpesa_callback(request):
    """
    Callback endpoint that M-Pesa POSTs to after STK Push completes.
    Updates transaction status and creates Payment record on success.
    """
    from student_api.finance.mpesa_service import MpesaService

    logger.info("M-Pesa callback received: %s", request.data)

    try:
        MpesaService.process_callback(request.data)
    except Exception as e:
        logger.exception("Error processing M-Pesa callback")

    # Always return 200 to M-Pesa regardless of processing outcome
    return Response({"ResultCode": 0, "ResultDesc": "Accepted"})
