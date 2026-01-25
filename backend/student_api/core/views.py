from rest_framework.decorators import api_view, permission_classes
from rest_framework.response import Response
from rest_framework import status
from rest_framework.permissions import AllowAny, IsAuthenticated
from student_api.auth_service import AuthService
from student_api.core.models import *
from .serializers import *
from .serializers_voting import *
import logging
from django.shortcuts import get_object_or_404
from django.db.models import Count

logger = logging.getLogger(__name__)

@api_view(["POST"])
@permission_classes([AllowAny])
def login_view(request):
    try:
        username = request.data.get('username')
        password = request.data.get('password')
        
        user = AuthService.authenticate_user(username, password)
        if not user:
            return Response({"detail": "Invalid credentials"}, status=status.HTTP_401_UNAUTHORIZED)
        
        tokens = AuthService.create_jwt_tokens(user)
        
        # Optimize: Return user profile with login
        user_data = None
        student = AuthService.get_student_profile(user)
        if student:
            user_data = StudentProfileSerializer(student).data
        elif user.is_staff or user.is_superuser:
            user_data = UserProfileSerializer(user).data
            
        response_data = tokens
        if user_data:
            response_data['user'] = user_data
            
        return Response(response_data)
    except Exception as e:
        logger.exception("Login Error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def create_user(request):
    """
    Admin endpoint to create users (Student/Staff/Admin).
    """
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    data = request.data
    full_name = data.get('full_name')
    initial_email = data.get('email') # Optional now
    password = data.get('password', 'password123') # Default password
    role_name = data.get('role', 'student').lower()
    reg_number = data.get('reg_number')
    
    if not full_name:
        return Response({"detail": "Full Name is required"}, status=400)

    # Auto-generate Email if not provided
    if not initial_email:
        names = full_name.lower().split()
        if len(names) >= 2:
            base_email = f"{names[0]}.{names[1]}"
        else:
             base_email = names[0]
        
        domain = SystemSettings.get_domain()
        email = f"{base_email}@{domain}"
        
        # Simple collision handling (append number)
        counter = 1
        while User.objects.filter(email=email).exists():
            email = f"{base_email}{counter}@{domain}"
            counter += 1
    else:
        email = initial_email
        if User.objects.filter(email=email).exists():
            return Response({"detail": "User with this email already exists"}, status=400)
        
    try:
        # 1. Create User
        user = User.objects.create_user(email=email, password=password)
        # Split name (heuristic)
        names = full_name.split(' ', 1)
        user.first_name = names[0]
        user.last_name = names[1] if len(names) > 1 else ''
        
        # 2. Assign Role and Permissions
        if role_name == 'admin':
            user.is_staff = True
            user.is_superuser = True
        elif role_name == 'staff':
            user.is_staff = True
            user.save()
            
            # Create Lecturer Profile
            dept_name = data.get('department', 'General')
            emp_id = reg_number if reg_number else f"EMP-{user.id.hex[:6]}"
            
            # Find or create department (Simplified)
            # Assuming ONE faculty for now or pass faculty too.
            faculty, _ = Faculty.objects.get_or_create(name="FOCIM")
            department, _ = Department.objects.get_or_create(name=dept_name, defaults={'faculty': faculty})
            
            Lecturer.objects.create(
                user=user,
                department=department,
                employee_id=emp_id,
                employment_type="Full Time"
            )
        
        user.save()
        
        # Create Role entry if it doesn't exist (optional based on your schema, but good for consistency)
        role_obj, _ = Role.objects.get_or_create(name=role_name)
        UserRole.objects.create(user=user, role=role_obj)
        
        # 3. Create Profile
        if role_name == 'student':
            if not reg_number:
                # Generate dummy if not provided
                import random
                reg_number = f"KCA/{random.randint(1000,9999)}/2026"
                
            # Assign default program if not specified (for simplicity in this iteration)
            program = Program.objects.first()
            if not program:
                 # Create a dummy program if none exists
                 faculty, _ = Faculty.objects.get_or_create(name="FOCIM")
                 dept, _ = Department.objects.get_or_create(name="Software Engineering", faculty=faculty)
                 program = Program.objects.create(
                     department=dept, 
                     code="BSc.SE", 
                     name="Bachelor of Science in Software Engineering",
                     duration_years=4
                 )
            
            Student.objects.create(
                user=user,
                admission_number=reg_number,
                program=program,
                admission_date=timezone.now().date(),
                status='active'
            )
            
        return Response({
            "id": user.id,
            "email": user.email,
            "full_name": full_name,
            "role": role_name,
            "reg_number": reg_number if role_name == 'student' else None
        }, status=201)
        
    except Exception as e:
        logger.exception("Create User Error")
        # Cleanup if possible (transaction atomic ideal, but keeping simple)
        if 'user' in locals():
            user.delete()
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def impersonate_user(request):
    if not request.user.is_superuser:
        return Response({"detail": "Permission denied"}, status=403)
        
    target_email = request.data.get('email')
    if not target_email:
        return Response({"detail": "Target email required"}, status=400)
        
    try:
        target_user = User.objects.get(email=target_email)
        tokens = AuthService.create_jwt_tokens(target_user)
        
        # Return same structure as login
        user_data = None
        student = AuthService.get_student_profile(target_user)
        if student:
            user_data = StudentProfileSerializer(student).data
        elif target_user.is_staff or target_user.is_superuser:
            user_data = UserProfileSerializer(target_user).data
            
        response_data = tokens
        if user_data:
            response_data['user'] = user_data
            
        return Response(response_data)
    except User.DoesNotExist:
        return Response({"detail": "User not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def profile_me(request):
    user = request.user
    student = AuthService.get_student_profile(user)
    
    if student:
        serializer = StudentProfileSerializer(student)
        return Response(serializer.data)
    elif user.is_staff or user.is_superuser:
        serializer = UserProfileSerializer(user)
        return Response(serializer.data)
    else:
        return Response({"detail": "Profile not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_registration(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    regs = CourseRegistration.objects.filter(student=student)
    serializer = CourseRegistrationSerializer(regs, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_course_work(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    grades = Grade.objects.filter(registration__student=student)
    serializer = StudentGradeSerializer(grades, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_view_balance(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    try:
        acc = FeeAccount.objects.get(student=student)
        return Response({"balance": float(acc.balance)})
    except FeeAccount.DoesNotExist:
        return Response({"balance": 0.0})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def finance_receipts(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    payments = Payment.objects.filter(student=student)
    serializer = PaymentSerializer(payments, many=True)
    return Response({"receipts": serializer.data})

# --- Implemented Endpoints ---

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_card(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Cross-Feature Logic: Check Finance First
    try:
        fee_account = FeeAccount.objects.get(student=student)
        if fee_account.balance > 5000: # Threshold for blocking
            return Response({
                "detail": "Exam Card blocked due to outstanding fee balance.",
                "balance": float(fee_account.balance),
                "items": [] # Return empty list explicitly 
            }, status=403)
    except FeeAccount.DoesNotExist:
        pass # Treat as 0 balance or handle accordingly

    # Logic: Get courses registered by student, then find ExamSessions for those courses
    regs = CourseRegistration.objects.filter(student=student)
    course_ids = regs.values_list('course_id', flat=True)
    
    sessions = ExamSession.objects.filter(course_id__in=course_ids)
    serializer = ExamSessionSerializer(sessions, many=True)
    return Response({"items": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_result(request):
    student = AuthService.get_student_profile(request.user)
    if not student: return Response({"detail": "No profile"}, status=404)
    
    # Cross-Feature Logic: Check Finance First
    try:
        fee_account = FeeAccount.objects.get(student=student)
        if fee_account.balance > 5000:
            return Response({
                "detail": "Results withheld due to outstanding fee balance.",
                "balance": float(fee_account.balance),
                "items": []
            }, status=403)
    except FeeAccount.DoesNotExist:
        pass

    # Logic: Get grades that are approved (results published)
    grades = Grade.objects.filter(registration__student=student, approved=True)
    serializer = ExamResultSerializer(grades, many=True)
    return Response({"items": serializer.data})

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_tickets(request):
    if request.method == "GET":
        # Admin sees all, Student sees own
        if request.user.is_staff or request.user.is_superuser:
            tickets = SupportTicket.objects.all().order_by('-created_at')
        else:
            tickets = SupportTicket.objects.filter(user=request.user).order_by('-created_at')
        
        serializer = SupportTicketSerializer(tickets, many=True)
        return Response({"items": serializer.data})
    
    elif request.method == "POST":
        serializer = SupportTicketSerializer(data=request.data)
        if serializer.is_valid():
            serializer.save(user=request.user)
            return Response(serializer.data, status=201)
        return Response(serializer.errors, status=400)

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def support_ticket_detail(request, ticket_id):
    # Admin can view any ticket
    if request.user.is_staff or request.user.is_superuser:
        ticket = get_object_or_404(SupportTicket, id=ticket_id)
    else:
        ticket = get_object_or_404(SupportTicket, id=ticket_id, user=request.user)
    
    if request.method == "GET":
        # Return details + messages
        serializer = SupportTicketSerializer(ticket)
        messages = ticket.messages.all().order_by('created_at')
        msg_serializer = TicketMessageSerializer(messages, many=True)
        return Response({
            "ticket": serializer.data,
            "messages": msg_serializer.data
        })
        
    elif request.method == "POST":
        # Add message
        msg_text = request.data.get('message')
        if not msg_text:
            return Response({"detail": "Message required"}, status=400)
            
        msg = TicketMessage.objects.create(
            ticket=ticket,
            sender=request.user,
            message=msg_text
        )
        return Response(TicketMessageSerializer(msg).data, status=201)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def update_ticket_status(request, ticket_id):
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    ticket = get_object_or_404(SupportTicket, id=ticket_id)
    new_status = request.data.get('status')
    
    if not new_status:
        return Response({"detail": "Status required"}, status=400)
        
    ticket.status = new_status
    ticket.save()
    
    return Response(SupportTicketSerializer(ticket).data)

# Stubs
@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def vc_zoom_rooms(request):
    if request.method == "GET":
        # Return all rooms for now or filter by user?
        # Mocking list
        return Response({"rooms": [
            {
                "id": "room1",
                "course_code": "SE312",
                "course_title": "Clean Code Architecture",
                "start_time": "10:00 AM",
                "join_url": "https://meet.google.com/abc-defg-hij"
            }
        ]})
    
    elif request.method == "POST":
        if not (request.user.is_staff or request.user.is_superuser):
            return Response({"detail": "Permission denied"}, status=403)
            
        course_code = request.data.get('course_code')
        title = request.data.get('title')
        start_time = request.data.get('start_time')
        
        if not all([course_code, title]):
            return Response({"detail": "Missing fields"}, status=400)
            
        # Logic: Create room (Mocking return)
        import uuid
        room_id = str(uuid.uuid4())[:8]
        return Response({
            "id": room_id,
            "join_url": f"https://meet.google.com/{room_id}-mock"
        }, status=201)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_exam_audit(request):
    """Exam audit trail - returns audit records for student's exams"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # Stub implementation - return empty list for now
    # TODO: Implement exam audit tracking when model is added
    return Response({"items": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_academic_leave(request):
    """Academic leave applications - returns leave requests for student"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # Stub implementation - return empty list for now
    # TODO: Implement academic leave when model is added
    return Response({"items": []})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def academics_clearance(request):
    """Department clearance status - returns clearance status for student"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "No profile"}, status=404)
    
    # stub implementation - return empty list for now
    # TODO: Implement clearance tracking when model is added
    return Response({"items": []})

# --- Voting System APIs ---

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def get_timetable(request):
    """
    Unified timetable endpoint. 
    If Staff -> Returns lectures they teach.
    If Student -> Returns lectures for courses they are registered in.
    """
    try:
        if request.user.is_staff and not request.user.is_superuser:
             # Staff Timetable
             if not hasattr(request.user, 'lecturer'):
                 return Response({"items": []})
             
             lectures = Lecture.objects.filter(lecturer=request.user.lecturer)
             return Response({"items": LectureSerializer(lectures, many=True).data})
             
        elif not request.user.is_staff:
             # Student Timetable
             student = AuthService.get_student_profile(request.user)
             if not student: return Response({"items": []})
             
             # Get registered courses
             regs = CourseRegistration.objects.filter(student=student)
             course_ids = regs.values_list('course_id', flat=True)
             
             lectures = Lecture.objects.filter(course_id__in=course_ids)
             # Also filter by semester? For now return all.
             return Response({"items": LectureSerializer(lectures, many=True).data})
             
        return Response({"items": []})
    except Exception as e:
        logger.exception("Timetable Error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def admin_allocate_lecture(request):
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    serializer = LectureSerializer(data=request.data)
    # Note: Serializer expects course_code but model needs IDs? 
    # Let's simplify and accept IDs in query or handle manually.
    
    # Better approach for admin API:
    course_code = request.data.get('course_code')
    emp_id = request.data.get('employee_id')
    day = request.data.get('day')
    start = request.data.get('start_time')
    end = request.data.get('end_time')
    venue = request.data.get('venue')
    
    if not all([course_code, emp_id, day, start, end, venue]):
        return Response({"detail": "Missing fields"}, status=400)
        
    try:
        course = Course.objects.get(code=course_code)
        lecturer = Lecturer.objects.get(employee_id=emp_id)
        
        Lecture.objects.create(
            course=course,
            lecturer=lecturer,
            day_of_week=day,
            start_time=start,
            end_time=end,
            venue=venue
        )
        return Response({"detail": "Allocated successfully"}, status=201)
    except Course.DoesNotExist:
        return Response({"detail": "Course not found"}, status=404)
    except Lecturer.DoesNotExist:
        return Response({"detail": "Lecturer not found"}, status=404)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def admin_allocation_options(request):
    """Returns options for creating allocations"""
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    courses = Course.objects.all()
    lecturers = Lecturer.objects.all()
    
    return Response({
        "courses": CourseOptionSerializer(courses, many=True).data,
        "lecturers": LecturerOptionSerializer(lecturers, many=True).data
    })

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def lecturer_course_work(request):
    """Lecturer: Create/List Assignments"""
    user = request.user
    if not (user.is_staff and hasattr(user, 'lecturer')):
        return Response({"detail": "Only lecturers can access this"}, status=403)
        
    if request.method == "GET":
        # Return work created by this lecturer
        work = CourseWork.objects.filter(lecturer=user.lecturer).order_by('-created_at')
        return Response(CourseWorkSerializer(work, many=True).data)
        
    elif request.method == "POST":
        serializer = CourseWorkSerializer(data=request.data)
        if serializer.is_valid():
            # Auto-assign lecturer
            serializer.save(lecturer=user.lecturer)
            return Response(serializer.data, status=201)
        return Response(serializer.errors, status=400)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def student_submit_work(request, work_id):
    """Student: Submit Assignment"""
    student = AuthService.get_student_profile(request.user)
    if not student: 
        return Response({"detail": "Students only"}, status=403)
        
    work = get_object_or_404(CourseWork, id=work_id)
    
    # Check if duplicate
    if Submission.objects.filter(student=student, course_work=work).exists():
        return Response({"detail": "Already submitted"}, status=400)
        
    serializer = SubmissionSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save(student=student, course_work=work)
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)

# --- Voting System APIs ---

@api_view(["GET", "POST"])
@permission_classes([IsAuthenticated])
def elections_list(request):
    if request.method == "GET":
        # Return all active elections for students, all for admins
        if request.user.is_staff or request.user.is_superuser:
            elections = Election.objects.all().order_by('-start_date')
        else:
            elections = Election.objects.filter(is_active=True).order_by('-start_date')
        
        serializer = ElectionSerializer(elections, many=True, context={'request': request})
        # Check has_voted manually for efficiency if needed, but serializer method handles it
        return Response({"items": serializer.data})
    
    elif request.method == "POST":
        if not (request.user.is_staff or request.user.is_superuser):
            return Response({"detail": "Permission denied"}, status=403)
        
        serializer = ElectionSerializer(data=request.data)
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data, status=201)
        return Response(serializer.errors, status=400)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def add_candidate(request, election_id):
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    election = get_object_or_404(Election, id=election_id)
    serializer = CandidateSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save(election=election)
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def cast_vote(request, election_id):
    student = AuthService.get_student_profile(request.user)
    if not student:
        return Response({"detail": "Only students can vote"}, status=403)
        
    election = get_object_or_404(Election, id=election_id)
    if not election.is_active:
         return Response({"detail": "Election is closed"}, status=400)
         
    candidate_id = request.data.get('candidate_id')
    candidate = get_object_or_404(Candidate, id=candidate_id, election=election)
    
    # Check if already voted
    if Vote.objects.filter(election=election, student=student).exists():
        return Response({"detail": "You have already voted in this election"}, status=400)
        
    Vote.objects.create(election=election, candidate=candidate, student=student)
    return Response({"detail": "Vote cast successfully"}, status=201)

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def election_results(request, election_id):
    election = get_object_or_404(Election, id=election_id)
    candidates = election.candidates.all()
    
    # Annotate with vote count
    candidates = candidates.annotate(vote_count=Count('votes')).order_by('-vote_count')
    
    serializer = CandidateSerializer(candidates, many=True)
    return Response({"results": serializer.data})

@api_view(["GET"])
@permission_classes([IsAuthenticated])
def admin_stats(request):
    """
    Returns system overview statistics for the admin dashboard.
    """
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    try:
        total_users = User.objects.count()
        students = Student.objects.count()
        staff = User.objects.filter(is_staff=True).count()
        active_elections = Election.objects.filter(is_active=True).count()
        pending_tickets = SupportTicket.objects.filter(status='open').count()
        # Count APPLIED and VERIFIED as "Pending"
        from admission.models import AdmissionApplication
        pending_admissions = AdmissionApplication.objects.filter(
            current_phase__in=[AdmissionApplication.PHASE_APPLIED, AdmissionApplication.PHASE_VERIFIED]
        ).count()
        
        return Response({
            "total_users": total_users,
            "students": students,
            "staff": staff,
            "active_elections": active_elections,
            "pending_tickets": pending_tickets,
            "db_status": "Healthy"
        })
    except Exception as e:
        logger.exception("Stats Error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def send_broadcast(request):
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    title = request.data.get('title')
    message = request.data.get('message')
    target_audience = request.data.get('target_audience', 'ALL')
    
    if not title or not message:
        return Response({"detail": "Title and Message are required"}, status=400)
        
    try:
        Broadcast.objects.create(
            sender=request.user,
            title=title,
            message=message,
            target_audience=target_audience
        )
        return Response({"detail": "Broadcast sent successfully"}, status=201)
    except Exception as e:
        logger.exception("Broadcast Error")
        return Response({"detail": str(e)}, status=500)

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def change_password(request):
    old_password = request.data.get('old_password')
    new_password = request.data.get('new_password')
    
    if not old_password or not new_password:
        return Response({"detail": "Old and New passwords are required"}, status=400)
        
    user = request.user
    if not user.check_password(old_password):
        return Response({"detail": "Incorrect old password"}, status=400)
        
    user.set_password(new_password)
    user.save()
    return Response({"detail": "Password changed successfully"})

@api_view(["POST"])
@permission_classes([IsAuthenticated])
def reset_password(request, user_id):
    if not (request.user.is_staff or request.user.is_superuser):
        return Response({"detail": "Permission denied"}, status=403)
        
    try:
        user = User.objects.get(id=user_id)
        user.set_password('password123') # Default reset password
        user.save()
        return Response({"detail": f"Password reset to default for {user.email}"})
    except User.DoesNotExist:
        return Response({"detail": "User not found"}, status=404)

@api_view(["POST"])
@permission_classes([AllowAny])
def request_password_reset(request):
    """
    Public endpoint. Generates OTP and logs it.
    """
    serializer = PasswordResetRequestSerializer(data=request.data)
    if not serializer.is_valid():
        return Response(serializer.errors, status=400)
    
    email = serializer.validated_data['email']
    try:
        user = User.objects.get(email=email)
        
        # Generate 6-digit OTP
        import random
        otp_code = f"{random.randint(100000, 999999)}"
        
        # Invalidate old OTPs
        PasswordResetOTP.objects.filter(user=user, is_used=False).update(is_used=True)
        
        # Create new OTP
        PasswordResetOTP.objects.create(user=user, otp_code=otp_code)
        
        # MOCK EMAIL SENDER (Log to console)
        logger.info(f"============================================")
        logger.info(f" PASSWORD RESET REQUEST FOR: {email}")
        logger.info(f" OTP CODE: {otp_code}")
        logger.info(f"============================================")
        
        return Response({"detail": "If an account exists, a reset code has been sent."})
        
    except User.DoesNotExist:
        # Security: Don't reveal user existence
        return Response({"detail": "If an account exists, a reset code has been sent."})

@api_view(["POST"])
@permission_classes([AllowAny])
def verify_otp_and_reset(request):
    """
    Public endpoint. Verifies OTP and resets password.
    """
    serializer = PasswordResetVerifySerializer(data=request.data)
    if not serializer.is_valid():
        return Response(serializer.errors, status=400)
        
    email = serializer.validated_data['email']
    otp_code = serializer.validated_data['otp_code']
    new_password = serializer.validated_data['new_password']
    
    try:
        user = User.objects.get(email=email)
        
        # Check for valid OTP
        otp_record = PasswordResetOTP.objects.filter(
            user=user, 
            otp_code=otp_code, 
            is_used=False
        ).order_by('-created_at').first()
        
        if not otp_record or not otp_record.is_valid():
            return Response({"detail": "Invalid or expired OTP"}, status=400)
            
        # Reset Password
        user.set_password(new_password)
        user.save()
        
        # Mark OTP as used
        otp_record.is_used = True
        otp_record.save()
        
        return Response({"detail": "Password reset successfully. Please login."})
        
    except User.DoesNotExist:
        return Response({"detail": "Invalid request"}, status=400)
