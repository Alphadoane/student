from django.db import models
from student_api.academics.models import Semester, Student

# 6. Finance
class FeeAccount(models.Model):
    student = models.OneToOneField(Student, on_delete=models.CASCADE, primary_key=True)
    balance = models.DecimalField(max_digits=12, decimal_places=2, default=0.00)
    
    class Meta:
        db_table = 'fee_accounts'

class Invoice(models.Model):
    student = models.ForeignKey(Student, on_delete=models.CASCADE)
    semester = models.ForeignKey(Semester, on_delete=models.CASCADE)
    amount = models.DecimalField(max_digits=12, decimal_places=2)
    issued_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'invoices'

class Payment(models.Model):
    student = models.ForeignKey(Student, on_delete=models.CASCADE)
    amount = models.DecimalField(max_digits=12, decimal_places=2)
    payment_method = models.CharField(max_length=50)
    PAYMENT_RAIL_CHOICES = [
        ('MPESA', 'M-Pesa'),
        ('BANK_PESALINK', 'PesaLink (Bank Transfer)'),
        ('OTHER', 'Other'),
    ]
    payment_rail = models.CharField(max_length=20, choices=PAYMENT_RAIL_CHOICES, default='MPESA')
    provider_reference = models.CharField(max_length=100, unique=True, null=True, blank=True) # Gateway transaction ID
    metadata = models.JSONField(null=True, blank=True) # For additional data like bank name, logs, etc.
    
    PAYMENT_STATUS = [
        ('PENDING', 'Pending'),
        ('PROCESSING', 'Processing'),
        ('SUCCESS', 'Success'),
        ('FAILED', 'Failed'),
    ]
    status = models.CharField(max_length=20, choices=PAYMENT_STATUS, default='PENDING')
    paid_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'payments'


class MpesaConfig(models.Model):
    """Singleton: stores M-Pesa Daraja API credentials and settings.
    Managed via Django Admin — nothing is hardcoded."""
    business_shortcode = models.CharField(max_length=20, help_text="Paybill / Till number")
    passkey = models.CharField(max_length=200, help_text="Lipa Na M-Pesa Online passkey")
    consumer_key = models.CharField(max_length=200)
    consumer_secret = models.CharField(max_length=200)
    callback_url = models.URLField(help_text="Public URL M-Pesa will POST results to")
    ENVIRONMENT_CHOICES = [('sandbox', 'Sandbox'), ('production', 'Production')]
    environment = models.CharField(max_length=20, choices=ENVIRONMENT_CHOICES, default='sandbox')

    class Meta:
        db_table = 'mpesa_config'
        verbose_name = 'M-Pesa Configuration'
        verbose_name_plural = 'M-Pesa Configuration'

    def save(self, *args, **kwargs):
        # Enforce singleton — always use id=1
        self.pk = 1
        super().save(*args, **kwargs)

    @classmethod
    def load(cls):
        obj, _ = cls.objects.get_or_create(pk=1, defaults={
            'business_shortcode': '300078',
            'passkey': '',
            'consumer_key': '',
            'consumer_secret': '',
            'callback_url': 'https://example.com/api/finance/mpesa/callback',
        })
        return obj

    def __str__(self):
        return f"M-Pesa Config (Shortcode: {self.business_shortcode})"


class MpesaTransaction(models.Model):
    """Tracks every STK Push request and its result."""
    STATUS_CHOICES = [
        ('PENDING', 'Pending'),
        ('COMPLETED', 'Completed'),
        ('FAILED', 'Failed'),
    ]
    student = models.ForeignKey(Student, on_delete=models.CASCADE, related_name='mpesa_transactions')
    phone_number = models.CharField(max_length=15)
    amount = models.DecimalField(max_digits=12, decimal_places=2)
    account_reference = models.CharField(max_length=50, help_text="Student reg number")
    merchant_request_id = models.CharField(max_length=100, blank=True)
    checkout_request_id = models.CharField(max_length=100, blank=True, db_index=True)
    result_code = models.IntegerField(null=True, blank=True)
    result_desc = models.CharField(max_length=255, blank=True)
    mpesa_receipt_number = models.CharField(max_length=50, blank=True)
    status = models.CharField(max_length=20, choices=STATUS_CHOICES, default='PENDING')
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    class Meta:
        db_table = 'mpesa_transactions'
        ordering = ['-created_at']

    def __str__(self):
        return f"{self.phone_number} - KES {self.amount} ({self.status})"
