from django.contrib import admin
from .models import (
    Faculty, Department, Program, Course, AcademicYear, Semester, 
    Student, Lecturer, CourseRegistration, Grade, ExamSession, Lecture
)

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
