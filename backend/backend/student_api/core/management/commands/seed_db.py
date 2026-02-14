from django.core.management.base import BaseCommand
from student_api.core.models import User, Role, UserRole, SystemSettings
from student_api.academics.models import Faculty, Department, Program, Course, AcademicYear, Semester, Student, CourseRegistration
from student_api.finance.models import FeeAccount, Invoice
from django.utils import timezone
import datetime

class Command(BaseCommand):
    help = 'Seeds the database with production-grade data'

    def handle(self, *args, **kwargs):
        self.stdout.write('[SEEDING] V2 Schema...')
        
        # 1. Roles
        r_admin, _ = Role.objects.get_or_create(name='Admin')
        r_staff, _ = Role.objects.get_or_create(name='Lecturer')
        r_student, _ = Role.objects.get_or_create(name='Student')
        
        # 2. Org
        fac_comp, _ = Faculty.objects.get_or_create(name='Faculty of Computing and Information Management')
        dept_cs, _ = Department.objects.get_or_create(faculty=fac_comp, name='Computer Science')
        dept_it, _ = Department.objects.get_or_create(faculty=fac_comp, name='Information Technology')
        
        # 3. Programs
        prog_bcs, _ = Program.objects.get_or_create(department=dept_cs, code='BCS', defaults={'name': 'Bachelor of Science in Computer Science', 'duration_years': 4})
        prog_bit, _ = Program.objects.get_or_create(department=dept_it, code='BIT', defaults={'name':'Bachelor of Science in Information Technology', 'duration_years': 4})
        
        # 4. Academic Calendar
        ay_23_24, _ = AcademicYear.objects.get_or_create(year_label='2023/2024')
        sem_1, _ = Semester.objects.get_or_create(academic_year=ay_23_24, name='Semester 1', defaults={'start_date': '2023-09-01', 'end_date': '2023-12-15'})
        
        # 5. Courses
        c_algo, _ = Course.objects.get_or_create(program=prog_bcs, code='CSC 301', defaults={'name': 'Design and Analysis of Algorithms', 'credit_units': 3})
        c_db, _ = Course.objects.get_or_create(program=prog_bcs, code='CSC 302', defaults={'name': 'Database Systems', 'credit_units': 3})
        c_net, _ = Course.objects.get_or_create(program=prog_bit, code='CIT 303', defaults={'name': 'Network Programming', 'credit_units': 3})
        
        # 6. Users - Admin
        if not User.objects.filter(email='admin@kcau.ac.ke').exists():
            u_admin = User.objects.create_superuser(
                email='admin@kcau.ac.ke', 
                password='password123',
                first_name='System',
                last_name='Admin'
            )
            UserRole.objects.get_or_create(user=u_admin, role=r_admin)
        
        # 7. Users - Student
        if not User.objects.filter(email='student1@kca.ac.ke').exists():
            u_student = User.objects.create_user(
                email='student1@kca.ac.ke', 
                password='password123',
                first_name='John',
                last_name='Doe'
            )
            UserRole.objects.get_or_create(user=u_student, role=r_student)
            
            # 8. Profiles
            s_profile = Student.objects.create(
                user=u_student,
                admission_number='22/04168',
                program=prog_bcs,
                admission_date='2022-09-01',
                status='active'
            )
            
            # 9. Registration
            CourseRegistration.objects.get_or_create(student=s_profile, course=c_algo, defaults={'semester': sem_1})
            CourseRegistration.objects.get_or_create(student=s_profile, course=c_db, defaults={'semester': sem_1})
            
            # 10. Finance
            FeeAccount.objects.get_or_create(student=s_profile, defaults={'balance': 15000.00})
            Invoice.objects.get_or_create(student=s_profile, semester=sem_1, defaults={'amount': 45000.00})

        self.stdout.write(self.style.SUCCESS('[SUCCESS] Seeding Complete!'))

