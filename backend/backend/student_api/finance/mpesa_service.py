"""
M-Pesa Daraja API Service
Handles OAuth token generation and STK Push (Lipa Na M-Pesa Online).
All configuration is read from MpesaConfig in the database.
"""
import base64
import logging
import requests
from datetime import datetime
from decimal import Decimal

from .models import MpesaConfig, MpesaTransaction

logger = logging.getLogger(__name__)

SANDBOX_BASE = "https://sandbox.safaricom.co.ke"
PRODUCTION_BASE = "https://api.safaricom.co.ke"


class MpesaService:

    @staticmethod
    def _get_config():
        """Load M-Pesa configuration from DB."""
        config = MpesaConfig.load()
        if not config.consumer_key or not config.consumer_secret:
            raise ValueError("M-Pesa API credentials not configured. Update via Django Admin.")
        return config

    @staticmethod
    def _get_base_url(config):
        if config.environment == 'production':
            return PRODUCTION_BASE
        return SANDBOX_BASE

    @staticmethod
    def _get_access_token(config):
        """Generate OAuth access token from Daraja API."""
        base_url = MpesaService._get_base_url(config)
        url = f"{base_url}/oauth/v1/generate?grant_type=client_credentials"

        credentials = f"{config.consumer_key}:{config.consumer_secret}"
        encoded = base64.b64encode(credentials.encode()).decode('utf-8')

        headers = {"Authorization": f"Basic {encoded}"}

        try:
            response = requests.get(url, headers=headers, timeout=30)
            response.raise_for_status()
            data = response.json()
            token = data.get("access_token")
            if not token:
                raise ValueError(f"No access_token in response: {data}")
            return token
        except requests.RequestException as e:
            logger.exception("Failed to get M-Pesa access token")
            raise ValueError(f"M-Pesa OAuth failed: {e}")

    @staticmethod
    def _generate_password(shortcode, passkey, timestamp):
        """Generate the Lipa Na M-Pesa password (base64 of shortcode+passkey+timestamp)."""
        raw = f"{shortcode}{passkey}{timestamp}"
        return base64.b64encode(raw.encode()).decode('utf-8')

    @staticmethod
    def initiate_stk_push(student, phone_number, amount):
        """
        Send an STK Push prompt to the student's phone.
        
        Args:
            student: Student model instance
            phone_number: Phone number in format 254XXXXXXXXX
            amount: Payment amount (int, will be rounded)
        
        Returns:
            MpesaTransaction instance
        """
        config = MpesaService._get_config()
        base_url = MpesaService._get_base_url(config)
        access_token = MpesaService._get_access_token(config)

        timestamp = datetime.now().strftime('%Y%m%d%H%M%S')
        password = MpesaService._generate_password(
            config.business_shortcode, config.passkey, timestamp
        )

        # Account reference is the student's registration number (from DB)
        account_reference = student.admission_number

        # Round amount to integer (M-Pesa doesn't accept decimals)
        int_amount = int(Decimal(str(amount)).quantize(Decimal('1')))

        payload = {
            "BusinessShortCode": config.business_shortcode,
            "Password": password,
            "Timestamp": timestamp,
            "TransactionType": "CustomerPayBillOnline",
            "Amount": int_amount,
            "PartyA": phone_number,
            "PartyB": config.business_shortcode,
            "PhoneNumber": phone_number,
            "CallBackURL": config.callback_url,
            "AccountReference": account_reference,
            "TransactionDesc": f"Fee payment for {account_reference}",
        }

        headers = {
            "Authorization": f"Bearer {access_token}",
            "Content-Type": "application/json",
        }

        url = f"{base_url}/mpesa/stkpush/v1/processrequest"
        logger.info("Initiating STK Push for %s, amount %s, ref %s",
                     phone_number, int_amount, account_reference)

        # Create transaction record first
        transaction = MpesaTransaction.objects.create(
            student=student,
            phone_number=phone_number,
            amount=int_amount,
            account_reference=account_reference,
            status='PENDING',
        )

        try:
            response = requests.post(url, json=payload, headers=headers, timeout=30)
            data = response.json()
            logger.info("STK Push response: %s", data)

            response_code = data.get("ResponseCode")
            if response_code == "0":
                transaction.merchant_request_id = data.get("MerchantRequestID", "")
                transaction.checkout_request_id = data.get("CheckoutRequestID", "")
                transaction.save()
                return transaction
            else:
                transaction.status = 'FAILED'
                transaction.result_desc = data.get("ResponseDescription", "Unknown error")
                transaction.save()
                raise ValueError(data.get("ResponseDescription", "STK Push request failed"))

        except requests.RequestException as e:
            logger.exception("STK Push HTTP error")
            transaction.status = 'FAILED'
            transaction.result_desc = str(e)
            transaction.save()
            raise ValueError(f"Failed to send STK Push: {e}")

    @staticmethod
    def process_callback(callback_data):
        """
        Process the M-Pesa callback after payment attempt.
        Updates the MpesaTransaction and creates a Payment record on success.
        
        Args:
            callback_data: The Body.stkCallback dict from M-Pesa
        
        Returns:
            MpesaTransaction instance or None
        """
        from .models import Payment

        stk_callback = callback_data.get("Body", {}).get("stkCallback", {})
        checkout_request_id = stk_callback.get("CheckoutRequestID")
        result_code = stk_callback.get("ResultCode")
        result_desc = stk_callback.get("ResultDesc", "")

        if not checkout_request_id:
            logger.warning("Callback missing CheckoutRequestID: %s", callback_data)
            return None

        try:
            transaction = MpesaTransaction.objects.get(checkout_request_id=checkout_request_id)
        except MpesaTransaction.DoesNotExist:
            logger.warning("No transaction found for CheckoutRequestID: %s", checkout_request_id)
            return None

        transaction.result_code = result_code
        transaction.result_desc = result_desc

        if result_code == 0:
            # Payment successful — extract metadata
            metadata_items = stk_callback.get("CallbackMetadata", {}).get("Item", [])
            metadata = {}
            for item in metadata_items:
                metadata[item.get("Name")] = item.get("Value")

            receipt_number = str(metadata.get("MpesaReceiptNumber", ""))
            transaction.mpesa_receipt_number = receipt_number
            transaction.status = 'COMPLETED'
            transaction.save()

            # Create a Payment record
            Payment.objects.create(
                student=transaction.student,
                amount=transaction.amount,
                payment_method='M-Pesa',
                reference=receipt_number or f"MPESA-{transaction.id}",
            )

            logger.info("Payment completed: %s, receipt: %s",
                         transaction.phone_number, receipt_number)
        else:
            transaction.status = 'FAILED'
            transaction.save()
            logger.info("Payment failed: %s, reason: %s",
                         transaction.phone_number, result_desc)

        return transaction
