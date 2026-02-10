from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import IsAuthenticated, AllowAny
from django.db import transaction
from student_api.academics.models import Student
from student_api.finance.models import FeeAccount, Invoice, Payment
from student_api.finance.paystack import PaystackClient
from student_api.finance.mpesa import MpesaClient
import logging
import json
import uuid

logger = logging.getLogger(__name__)

def process_settlement(payment, gateway_ref, metadata=None):
    """
    Helper function to process a successful payment settlement.
    Ensures idempotency by checking payment status before updating.
    """
    if payment.status == 'SUCCESS':
        logger.info(f"Payment {payment.id} already settled.")
        return True

    try:
        with transaction.atomic():
            payment.status = 'SUCCESS'
            payment.metadata = payment.metadata or {}
            if metadata:
                payment.metadata.update(metadata)
            payment.metadata['gateway_settlement_ref'] = gateway_ref
            payment.save()

            # Update Student Balance
            account, created = FeeAccount.objects.get_or_create(student=payment.student)
            account.balance -= payment.amount
            account.save()

            logger.info(f"Payment SUCCESS for {payment.student.admission_number}. Amount: {payment.amount}. Rail: {payment.payment_rail}")
            return True
    except Exception as e:
        logger.error(f"Error processing settlement for payment {payment.id}: {str(e)}")
        return False

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_balance(request):
    try:
        student = Student.objects.get(user=request.user)
        account, created = FeeAccount.objects.get_or_create(student=student)
        return Response({
            "balance": float(account.balance),
            "currency": "KES",
            "student_id": student.admission_number
        })
    except Student.DoesNotExist:
        return Response({"detail": "Student profile not found"}, status=404)
    except Exception as e:
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def finance_stk_push(request):
    try:
        student = Student.objects.get(user=request.user)
        payment_type = request.data.get('payment_type', 'FULL') # FULL or PARTIAL
        amount_val = request.data.get('amount')
        
        account, created = FeeAccount.objects.get_or_create(student=student)
        
        if payment_type == 'FULL':
            amount = account.balance
        else:
            if not amount_val:
                return Response({"detail": "Amount is required for partial payment"}, status=400)
            amount = float(amount_val)
            if amount <= 0 or amount > account.balance:
                return Response({"detail": "Invalid amount"}, status=400)

        # Ensure we have a valid phone number
        phone = student.mpesa_phone
        if not phone:
            return Response({"detail": "M-Pesa phone number not found in profile"}, status=400)
        
        # Clean phone number (assuming 254XXXXXXXXX)
        if phone.startswith('0'):
            phone = '254' + phone[1:]
        elif phone.startswith('+'):
            phone = phone[1:]
        
        client = MpesaClient()
        response = client.stk_push(
            phone=phone,
            amount=amount,
            account_reference=student.admission_number,
            transaction_desc=f"Fee Payment - {student.admission_number}"
        )
        
        if response and response.get('ResponseCode') == '0':
            # Create pending payment
            Payment.objects.create(
                student=student,
                amount=amount,
                payment_method="M-Pesa",
                payment_rail="MPESA",
                provider_reference=response.get('CheckoutRequestID'),
                status='PENDING',
                metadata={"merchant_request_id": response.get('MerchantRequestID')}
            )
            return Response(response)
        else:
            return Response({"detail": "Failed to initiate STK Push", "mpesa_error": response}, status=400)
            
    except Student.DoesNotExist:
        return Response({"detail": "Student profile not found"}, status=404)
    except Exception as e:
        logger.exception("STK Push error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def finance_paystack_initialize(request):
    """
    Initialize a Paystack transaction for Bank Transfer (PesaLink).
    """
    try:
        student = Student.objects.get(user=request.user)
        payment_type = request.data.get('payment_type', 'FULL')
        amount_val = request.data.get('amount')
        
        account, created = FeeAccount.objects.get_or_create(student=student)
        amount = account.balance if payment_type == 'FULL' else float(amount_val or 0)
        
        if amount <= 0:
            return Response({"detail": "Invalid amount"}, status=400)

        reference = f"PAY_{uuid.uuid4().hex[:10]}"
        client = PaystackClient()
        init_data = client.initialize_transaction(
            email=request.user.email,
            amount=amount,
            reference=reference
        )
        
        if init_data:
            Payment.objects.create(
                student=student,
                amount=amount,
                payment_method="Bank Transfer",
                payment_rail="BANK_PESALINK",
                provider_reference=reference,
                status='PENDING'
            )
            return Response(init_data)
        else:
            return Response({"detail": "Failed to initialize bank payment"}, status=400)
            
    except Exception as e:
        logger.exception("Paystack init error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([AllowAny])
def finance_paystack_webhook(request):
    """
    Handle Paystack webhook for real-time settlement.
    """
    try:
        client = PaystackClient()
        signature = request.headers.get('x-paystack-signature')
        if not signature:
            return Response({"status": "error", "message": "Missing signature"}, status=401)
        
        # Use raw data for signature verification
        if not client.verify_webhook_signature(request.body, signature):
            return Response({"status": "error", "message": "Invalid signature"}, status=401)

        payload = request.data
        event = payload.get('event')
        data = payload.get('data', {})
        
        if event == 'charge.success':
            reference = data.get('reference')
            try:
                payment = Payment.objects.get(provider_reference=reference)
                process_settlement(payment, data.get('id'), {"source": "paystack_webhook"})
            except Payment.DoesNotExist:
                logger.error(f"Payment intent not found for ref: {reference}")
                
        return Response({"status": "received"})
    except Exception as e:
        logger.exception("Paystack webhook error")
        return Response({"status": "error", "message": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([AllowAny]) # Safaricom callback
def finance_mpesa_callback(request):
    try:
        data = request.data
        stk_callback = data.get('Body', {}).get('stkCallback', {})
        result_code = stk_callback.get('ResultCode')
        checkout_request_id = stk_callback.get('CheckoutRequestID')
        
        try:
            payment = Payment.objects.get(provider_reference=checkout_request_id)
        except Payment.DoesNotExist:
            logger.error(f"Payment not found for checkout_request_id: {checkout_request_id}")
            return Response({"status": "error", "message": "Payment not found"}, status=400)
            
        if result_code == 0:
            # Success
            metadata_list = stk_callback.get('CallbackMetadata', {}).get('Item', [])
            receipt = ""
            for item in metadata_list:
                if item.get('Name') == 'MpesaReceiptNumber':
                    receipt = item.get('Value')
                    break
            
            process_settlement(payment, receipt, {"source": "mpesa_callback"})
        else:
            # Failed or Cancelled
            if payment.status == 'PENDING':
                payment.status = 'FAILED'
                payment.save()
            logger.warning(f"Payment FAILED for {payment.student.admission_number}. ResultCode: {result_code}")
            
        return Response({"ResultCode": 0, "ResultDesc": "Success"})
    except Exception as e:
        logger.exception("Callback processing error")
        return Response({"status": "error", "message": str(e)}, status=500)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_statement(request):
    try:
        student = Student.objects.get(user=request.user)
        payments = Payment.objects.filter(student=student, status='SUCCESS').order_by('-paid_at')
        transactions = []
        for p in payments:
            transactions.append({
                "id": p.id,
                "amount": float(p.amount),
                "date": p.paid_at.strftime('%Y-%m-%d %H:%M:%S'),
                "description": f"Fee Payment - {p.provider_reference}",
                "method": p.payment_method
            })
        return Response({"transactions": transactions})
    except Student.DoesNotExist:
        return Response({"detail": "Student profile not found"}, status=404)
    except Exception as e:
        return Response({"detail": str(e)}, status=500)
