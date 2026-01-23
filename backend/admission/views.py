from rest_framework.decorators import api_view, permission_classes, parser_classes
from rest_framework.response import Response
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.parsers import MultiPartParser, FormParser
from rest_framework import status
from django.shortcuts import get_object_or_404
from .models import AdmissionApplication, AdmissionDocument
from .serializers import AdmissionApplicationSerializer, AdmissionDocumentSerializer, ApplicationStatusSerializer, ProgramSerializer
from student_api.core.models import Program
from django.utils import timezone
import logging

logger = logging.getLogger(__name__)

# --- Phase 1: Public Application ---

@api_view(["GET"])
@permission_classes([AllowAny])
def get_programs(request):
    """
    Public endpoint to list available programs.
    """
    programs = Program.objects.all()
    return Response(ProgramSerializer(programs, many=True).data)

@api_view(["POST"])
@permission_classes([AllowAny])
def apply_admission(request):
    """
    Public endpoint for new students to apply.
    """
    serializer = AdmissionApplicationSerializer(data=request.data)
    if serializer.is_valid():
        app = serializer.save()
        return Response({
            "message": "Application submitted successfully",
            "application_id": app.application_id,
            "tracking_id": app.id # For document uploads
        }, status=201)
    return Response(serializer.errors, status=400)

@api_view(["POST"])
@permission_classes([AllowAny])
@parser_classes([MultiPartParser, FormParser])
def upload_document(request, application_id):
    """
    Upload documents for a specific application UUID.
    """
    app = get_object_or_404(AdmissionApplication, id=application_id)
    
    # Check if files are attached
    if 'file' not in request.FILES:
        return Response({"detail": "No file provided"}, status=400)
    
    doc_type = request.data.get('document_type')
    if not doc_type:
        return Response({"detail": "Document type required"}, status=400)
        
    try:
        doc = AdmissionDocument.objects.create(
            application=app,
            document_type=doc_type,
            file=request.FILES['file']
        )
        return Response(AdmissionDocumentSerializer(doc).data, status=201)
    except Exception as e:
        logger.error(f"Upload failed: {e}")
        return Response({"detail": str(e)}, status=500)

@api_view(["GET"])
@permission_classes([AllowAny])
def check_status(request):
    """
    Check status by National ID or Application ID.
    """
    query = request.query_params.get('q')
    if not query:
        return Response({"detail": "Query parameter 'q' required"}, status=400)
        
    app = AdmissionApplication.objects.filter(national_id=query).first() or \
          AdmissionApplication.objects.filter(application_id=query).first()
          
    if app:
        return Response(ApplicationStatusSerializer(app).data)
    return Response({"detail": "Application not found"}, status=404)

# --- Phase 2-5: Admin Management ---

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def get_applications(request):
    if not request.user.is_staff: return Response(status=403)
    
    # Filter by phase if needed
    phase = request.query_params.get('phase')
    if phase:
        apps = AdmissionApplication.objects.filter(current_phase=phase)
    else:
        apps = AdmissionApplication.objects.all()
        
    return Response(AdmissionApplicationSerializer(apps, many=True).data)

# --- Admin Program Management ---

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def admin_create_program(request):
    if not request.user.is_staff: return Response(status=403)
    serializer = ProgramSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save()
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)

@api_view(["PUT", "DELETE"])
@permission_classes([IsAuthenticated])
def admin_manage_program(request, program_id):
    if not request.user.is_staff: return Response(status=403)
    program = get_object_or_404(Program, id=program_id)
    
    if request.method == "PUT":
        serializer = ProgramSerializer(program, data=request.data, partial=True)
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data)
        return Response(serializer.errors, status=400)
        
    elif request.method == "DELETE":
        program.delete()
        return Response(status=204)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def verify_document(request, doc_id):
    if not request.user.is_staff: return Response(status=403)
    
    doc = get_object_or_404(AdmissionDocument, id=doc_id)
    doc.is_verified = True
    doc.verified_by = request.user.email
    doc.save()
    
    # Auto-update phase if all verified? (Optional)
    return Response(AdmissionDocumentSerializer(doc).data)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def update_phase(request, application_id):
    if not request.user.is_staff: return Response(status=403)
    
    app = get_object_or_404(AdmissionApplication, application_id=application_id)
    new_phase = request.data.get('phase')
    reason = request.data.get('reason')
    
    if new_phase not in dict(AdmissionApplication.PHASE_CHOICES):
        return Response({"detail": "Invalid phase"}, status=400)
        
    app.current_phase = new_phase
    if new_phase == AdmissionApplication.PHASE_REJECTED and reason:
        app.rejection_reason = reason
        
    app.save()
    return Response(ApplicationStatusSerializer(app).data)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def enroll_student(request, application_id):
    """
    Phase 5: Enrollment. identity Factory Conversion.
    """
    if not (request.user.is_staff or request.user.is_superuser): 
        return Response(status=403)
        
    app = get_object_or_404(AdmissionApplication, application_id=application_id)
    
    if app.current_phase != AdmissionApplication.PHASE_OFFERED:
         return Response({"detail": "Applicant must be in OFFERED phase to enroll"}, status=400)

    # 1. Create or Get User Identity
    from django.contrib.auth import get_user_model
    User = get_user_model()
    
    try:
        user = User.objects.filter(email=app.email).first()
        temp_password = app.national_id

        if not user:
            # Create new user
            user = User.objects.create_user(email=app.email, password=temp_password)
            user.first_name = app.first_name
            user.last_name = app.last_name
            user.save()
        else:
            # User exists, check if already student
            if hasattr(user, 'student_profile'):
                 return Response({"detail": "User is already enrolled as a student"}, status=400)
            # Proceed to link
            
        # 2. Generate Registration Number
        import random
        reg_number = f"{app.program_choice.code}/{random.randint(1000,9999)}/{app.intake.split('-')[-1]}"
        
        # 3. Create Institutional Profile (Student)
        from student_api.core.models import Student
        
        Student.objects.create(
            user=user,
            admission_number=reg_number,
            program=app.program_choice,
            admission_date=timezone.now().date(),
            status='active'
        )
        
        # 4. Finalize Application
        app.current_phase = AdmissionApplication.PHASE_ENROLLED
        app.save()
        
        return Response({
            "message": "Student Enrolled Successfully",
            "reg_number": reg_number,
            "email": app.email,
            "temp_password": temp_password
        })
        
    except Exception as e:
        logger.exception("Enrollment Failed")
        return Response({"detail": str(e)}, status=500)
