from django.urls import path
from . import views

urlpatterns = [
    path("auth/login", views.login_view),
    path("auth/register", views.create_user), # Admin Only
    path("auth/impersonate", views.impersonate_user),
    path("profile/me", views.profile_me),
    
    # Academics
    path("academics/course-registration", views.academics_course_registration),
    path("academics/course-work", views.academics_course_work),
    path("academics/exam-card", views.academics_exam_card),
    path("academics/result", views.academics_exam_result),
    
    # Finance
<<<<<<< HEAD:backend/backend/student_api/core/urls.py
    path("finance/view-balance", views.finance_balance),
    path("finance/receipts", views.finance_statement),
    path("finance/stk-push", views.finance_stk_push),
    path("finance/mpesa-callback", views.finance_mpesa_callback),
    path("finance/paystack-initialize", views.finance_paystack_initialize),
    path("finance/paystack-webhook", views.finance_paystack_webhook),
=======
    path("finance/view-balance", views.finance_view_balance),
    path("finance/receipts", views.finance_receipts),
    path("finance/mpesa/pay", views.mpesa_initiate_payment),
    path("finance/mpesa/callback", views.mpesa_callback),
>>>>>>> 052ce54 (Implement M-Pesa Payment Gateway, fix Finance Screen UI, and resolve Auth token issues):backend/student_api/core/urls.py
    
    # Support
    path("support/tickets", views.support_tickets),
    path("support/tickets/<int:ticket_id>", views.support_ticket_detail),
    path("support/tickets/<int:ticket_id>/status", views.update_ticket_status),
    
    # VC - Fixed endpoint to match frontend expectation
    path("virtual/zoom-rooms", views.vc_zoom_rooms),
    path("academics/timetable", views.get_timetable),
    path("admin/academics/allocate", views.admin_allocate_lecture),
    path("admin/academics/allocate/options", views.admin_allocation_options),
    
    # CourseWork & Submissions
    path("academics/assignments", views.lecturer_course_work),
    path("academics/assignments/<int:work_id>/submit", views.student_submit_work),
    
    # Missing academic endpoints
    path("academics/exam-audit", views.academics_exam_audit),
    path("academics/academic-leave", views.academics_academic_leave),
    path("academics/clearance", views.academics_clearance),
    
    # Voting
    path("voting/elections", views.elections_list),
    path("voting/elections/<int:election_id>/candidates", views.add_candidate),
    path("voting/elections/<int:election_id>/vote", views.cast_vote),
    path("voting/elections/<int:election_id>/results", views.election_results),
    
    # Admin Stats
    path("admin/stats", views.admin_stats),
    
    
    # Broadcasts
    path("admin/broadcast/send", views.send_broadcast),

    # Password Management
    path("auth/password/change", views.change_password),
    path("auth/password/reset-request", views.request_password_reset),
    path("auth/password/reset-confirm", views.verify_otp_and_reset),
    path("admin/users/<uuid:user_id>/reset-password", views.reset_password),
]
