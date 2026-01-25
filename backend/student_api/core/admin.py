from django.contrib import admin
from .models import (
    User, Role, UserRole, Faculty, Department, Program, Course,
    AcademicYear, Semester, Student, Lecturer, CourseRegistration,
    Grade, ExamSession, Lecture, FeeAccount, Invoice, Payment,
    SupportTicket, TicketMessage, Election, Candidate, Vote,
    SystemSettings, Broadcast
)

# Identity & Access
@admin.register(User)
class UserAdmin(admin.ModelAdmin):
    list_display = ('email', 'first_name', 'last_name', 'is_staff', 'is_superuser', 'is_active')
    search_fields = ('email', 'first_name', 'last_name')
    list_filter = ('is_staff', 'is_superuser', 'is_active')

admin.site.register(Role)
@admin.register(UserRole)
class UserRoleAdmin(admin.ModelAdmin):
    list_display = ('user', 'role')

# Organization & Academic
admin.site.register(Faculty)
@admin.register(Department)
class DepartmentAdmin(admin.ModelAdmin):
    list_display = ('name', 'faculty')

@admin.register(Program)
class ProgramAdmin(admin.ModelAdmin):
    list_display = ('code', 'name', 'department', 'category')
    search_fields = ('code', 'name')

@admin.register(Course)
class CourseAdmin(admin.ModelAdmin):
    list_display = ('code', 'name', 'program', 'credit_units')
    search_fields = ('code', 'name')

admin.site.register(AcademicYear)
@admin.register(Semester)
class SemesterAdmin(admin.ModelAdmin):
    list_display = ('name', 'academic_year', 'start_date', 'end_date')

# Profiles
@admin.register(Student)
class StudentAdmin(admin.ModelAdmin):
    list_display = ('admission_number', 'user', 'program', 'status')
    search_fields = ('admission_number', 'user__email')
    list_filter = ('status', 'program')

@admin.register(Lecturer)
class LecturerAdmin(admin.ModelAdmin):
    list_display = ('employee_id', 'user', 'department', 'employment_type')

# Course Work & Exams
@admin.register(CourseRegistration)
class CourseRegistrationAdmin(admin.ModelAdmin):
    list_display = ('student', 'course', 'semester', 'registered_at')

admin.site.register(Grade)
admin.site.register(ExamSession)
admin.site.register(Lecture)

# Finance
admin.site.register(FeeAccount)
admin.site.register(Invoice)
admin.site.register(Payment)

# Support
@admin.register(SupportTicket)
class SupportTicketAdmin(admin.ModelAdmin):
    list_display = ('title', 'user', 'status', 'priority', 'created_at')
    list_filter = ('status', 'priority')

admin.site.register(TicketMessage)

# Voting
admin.site.register(Election)
admin.site.register(Candidate)
admin.site.register(Vote)

# System
admin.site.register(SystemSettings)
admin.site.register(Broadcast)
