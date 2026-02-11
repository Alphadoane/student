package com.school.studentportal.shared.ui

object Routes {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val ACADEMICS = "academics"
    const val FINANCE = "finance"
    const val VIRTUAL_CAMPUS = "virtual_campus"
    const val LIBRARY = "library"
    const val CHAT = "chat"
    const val VOTING = "voting"
    const val COMPLAINTS = "complaints"
    
    // Health / Essentials
    const val HEALTH = "health"

    // Academics subroutes
    const val ACADEMICS_COURSE_REG = "academics_course_registration"
    const val ACADEMICS_COURSE_WORK = "academics_course_work"
    const val ACADEMICS_EXAM_CARD = "academics_exam_card"
    const val ACADEMICS_EXAM_AUDIT = "academics_exam_audit"
    const val ACADEMICS_EXAM_RESULT = "academics_exam_result"
    const val ACADEMICS_ACADEMIC_LEAVE = "academics_academic_leave"
    const val ACADEMICS_CLEARANCE = "academics_clearance"
    const val ACADEMICS_INSIGHTS = "academics_insights"

    // Finance subroutes
    const val FINANCE_FEE_PAYMENT = "finance_fee_payment"
    const val FINANCE_VIEW_BALANCE = "finance_view_balance"
    const val FINANCE_RECEIPTS = "finance_receipts"

    // Virtual Campus subroutes
    const val VC_DASHBOARD = "vc_dashboard"
    const val VC_MY_COURSES = "vc_my_courses"
    const val VC_LECTURES = "vc_lectures"
    const val VC_ZOOM_ROOMS = "vc_zoom_rooms"
    const val VC_UNIT_CONTENT = "vc_unit_content/{courseId}"
    const val VC_MEETING_ROOM = "vc_meeting_room/{roomId}"
    
    // Student 360
    const val STUDENT_TIMETABLE = "student_timetable"
    const val STUDENT_CAMPUS_LIFE = "student_campus_life"

    // Admin Routes
    const val ADMIN_USER_MGMT = "admin_user_mgmt"
    const val ADMIN_ELECTION = "admin_election"
}
