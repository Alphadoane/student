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
    reference = models.CharField(max_length=100, unique=True)
    paid_at = models.DateTimeField(auto_now_add=True)
    
    class Meta:
        db_table = 'payments'
