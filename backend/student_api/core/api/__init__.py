from .auth import (
    login_view, impersonate_user, profile_me,
    change_password, request_password_reset, verify_otp_and_reset, reset_password
)
from .admin import (
    admin_create_user as create_user, 
    admin_stats, 
    send_broadcast
)
from .academics import (
    academics_course_registration, 
    academics_exam_card, 
    academics_exam_result,
    get_timetable,
    academics_course_work,
    admin_allocate_lecture,
    admin_allocation_options,
    lecturer_course_work,
    student_submit_work,
    academics_exam_audit,
    academics_academic_leave,
    academics_clearance
)
from .finance import (
    finance_balance, 
    finance_statement,
    finance_stk_push,
    finance_mpesa_callback,
    finance_paystack_initialize,
    finance_paystack_webhook
)
from .support import support_tickets, support_ticket_detail, update_ticket_status
from .voting import (
    voting_elections as elections_list, 
    add_candidate, 
    voting_cast_vote as cast_vote, 
    election_results
)
from .virtual_campus import vc_zoom_rooms
