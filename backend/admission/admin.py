from django.contrib import admin
from .models import AdmissionApplication, AdmissionDocument

@admin.register(AdmissionApplication)
class AdmissionApplicationAdmin(admin.ModelAdmin):
    list_display = ('application_id', 'first_name', 'last_name', 'program_choice', 'current_phase', 'application_date')
    list_filter = ('current_phase', 'intake', 'program_choice')
    search_fields = ('application_id', 'national_id', 'email', 'first_name', 'last_name')
    ordering = ('-application_date',)

@admin.register(AdmissionDocument)
class AdmissionDocumentAdmin(admin.ModelAdmin):
    list_display = ('document_type', 'application', 'is_verified', 'uploaded_at')
    list_filter = ('document_type', 'is_verified')
    search_fields = ('application__application_id', 'document_type')
