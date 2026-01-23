from django.db import models
from django.utils import timezone
import uuid
from student_api.core.models import Program, Faculty, Department

class AdmissionApplication(models.Model):
    # Phase Status Constants
    PHASE_APPLIED = 'APPLIED'
    PHASE_VERIFIED = 'VERIFIED'
    PHASE_SELECTED = 'SELECTED'
    PHASE_OFFERED = 'OFFERED'
    PHASE_ENROLLED = 'ENROLLED'
    PHASE_REJECTED = 'REJECTED'
    
    PHASE_CHOICES = [
        (PHASE_APPLIED, 'Applied'),
        (PHASE_VERIFIED, 'Verified'),
        (PHASE_SELECTED, 'Selected'),
        (PHASE_OFFERED, 'Offered'),
        (PHASE_ENROLLED, 'Enrolled'),
        (PHASE_REJECTED, 'Rejected'),
    ]

    # Application Status
    STATUS_PENDING = 'PENDING'
    STATUS_APPROVED = 'APPROVED' # Generic approval, specific phase tracks progress
    STATUS_DENIED = 'DENIED'
    
    id = models.UUIDField(primary_key=True, default=uuid.uuid4, editable=False)
    application_date = models.DateTimeField(default=timezone.now)
    application_id = models.CharField(max_length=20, unique=True, blank=True) # e.g., APP/2026/0001
    application_id = models.CharField(max_length=20, unique=True, blank=True) # e.g., APP/2026/0001
    current_phase = models.CharField(max_length=20, choices=PHASE_CHOICES, default=PHASE_APPLIED)
    rejection_reason = models.TextField(blank=True, null=True)
    
    # 1. Personal Identity (The "Seed" of Identity)
    first_name = models.CharField(max_length=50)
    last_name = models.CharField(max_length=50)
    middle_name = models.CharField(max_length=50, blank=True)
    
    national_id = models.CharField(max_length=20, unique=True) # Critical unique identifier
    dob = models.DateField()
    gender = models.CharField(max_length=10, choices=[('M', 'Male'), ('F', 'Female'), ('O', 'Other')])
    nationality = models.CharField(max_length=50, default='Kenyan')
    
    email = models.EmailField(unique=True) # User will be created with this
    phone = models.CharField(max_length=20)
    address = models.TextField()
    
    # 2. Academic History
    previous_institution = models.CharField(max_length=100)
    index_number = models.CharField(max_length=20) # KCSE Index
    mean_grade = models.CharField(max_length=5) # e.g., B+
    
    # 3. Programme Selection
    program_choice = models.ForeignKey(Program, on_delete=models.PROTECT) # Don't delete program if apps exist
    intake = models.CharField(max_length=20) # e.g., SEPT-2026
    mode_of_study = models.CharField(max_length=20, choices=[('FULL_TIME', 'Full Time'), ('PART_TIME', 'Part Time')])
    
    # 4. Financial / Admin
    sponsor_type = models.CharField(max_length=20, choices=[('SELF', 'Self Sponsored'), ('GOVT', 'Government'), ('HELB', 'HELB')], default='SELF')
    
    def save(self, *args, **kwargs):
        if not self.application_id:
            # Simple auto-generation logic
            count = AdmissionApplication.objects.count() + 1
            self.application_id = f"APP/2026/{count:04d}"
        super().save(*args, **kwargs)

    def __str__(self):
        return f"{self.application_id} - {self.first_name} {self.last_name}"
        
    class Meta:
        db_table = 'admission_applications'
        ordering = ['-application_date']


class AdmissionDocument(models.Model):
    DOC_TYPE_ID = 'NATIONAL_ID'
    DOC_TYPE_RESULT_SLIP = 'RESULT_SLIP'
    DOC_TYPE_PHOTO = 'PASSPORT_PHOTO'
    DOC_TYPE_CERT = 'CERTIFICATE'
    
    DOC_CHOICES = [
        (DOC_TYPE_ID, 'National ID / Passport'),
        (DOC_TYPE_RESULT_SLIP, 'KCSE Result Slip'),
        (DOC_TYPE_PHOTO, 'Passport Photo'),
        (DOC_TYPE_CERT, 'Leaving Certificate'),
    ]
    
    application = models.ForeignKey(AdmissionApplication, related_name='documents', on_delete=models.CASCADE)
    document_type = models.CharField(max_length=20, choices=DOC_CHOICES)
    file = models.FileField(upload_to='admission_docs/%Y/%m/')
    uploaded_at = models.DateTimeField(auto_now_add=True)
    is_verified = models.BooleanField(default=False)
    verified_by = models.CharField(max_length=100, blank=True, null=True) # Store Admin email/ID
    rejection_reason = models.TextField(blank=True)
    
    class Meta:
        db_table = 'admission_documents'
