from django.urls import path
from . import views

urlpatterns = [
    path("auth/login", views.login_view),
    path("auth/impersonate", views.impersonate_user),
    path("profile/me", views.profile_me),
    
    # Academics
    path("academics/course-registration", views.academics_course_registration),
    path("academics/course-work", views.academics_course_work),
    path("academics/exam-card", views.academics_exam_card),
    path("academics/result", views.academics_exam_result),
    
    # Finance
    path("finance/view-balance", views.finance_view_balance),
    path("finance/receipts", views.finance_receipts),
    
    # Support
    path("support/tickets", views.support_tickets),
    path("support/tickets/<int:ticket_id>", views.support_ticket_detail),
    
    # VC - Fixed endpoint to match frontend expectation
    path("virtual/zoom-rooms", views.vc_zoom_rooms),
    
    # Missing academic endpoints
    path("academics/exam-audit", views.academics_exam_audit),
    path("academics/academic-leave", views.academics_academic_leave),
    path("academics/clearance", views.academics_clearance),
]
