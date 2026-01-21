#!/usr/bin/env python3
"""
Firebase Firestore Data Seeding Script
======================================

This script creates sample data in Firestore for all components of the Student Portal.
It replaces the MySQL database seeding and creates data for:

- Users (Firebase Auth users + Firestore profiles)
- Course Registration
- Course Work
- Exam Card
- Exam Audit
- Exam Result
- Academic Leave
- Clearance
- Finance Records (Balance, Fee Payments, Receipts)
- Voting System (Elections, Candidates)
- Virtual Campus (Zoom Rooms, Attendance)

Usage:
    python seed_firebase.py

Prerequisites:
    1. Firebase Admin SDK credentials file: student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json
    2. Firebase project configured with Firestore enabled
    3. Firebase Auth enabled with Email/Password provider
"""

import firebase_admin
from firebase_admin import credentials, firestore, auth
from datetime import datetime, date, timedelta
import json
import sys
import os

# Initialize Firebase Admin SDK
def initialize_firebase():
    """Initialize Firebase Admin SDK"""
    cred_path = os.path.join(os.path.dirname(__file__), 'android-328ce-firebase-adminsdk-fbsvc-b58cc8938f.json')
    
    if not os.path.exists(cred_path):
        print(f"❌ Error: Firebase credentials file not found at {cred_path}")
        print("Please ensure the Firebase Admin SDK JSON file is in the backend directory.")
        sys.exit(1)
    
    try:
        cred = credentials.Certificate(cred_path)
        firebase_admin.initialize_app(cred)
        print("✅ Firebase Admin SDK initialized successfully")
        return firestore.client()
    except Exception as e:
        print(f"❌ Error initializing Firebase: {e}")
        sys.exit(1)


def create_firebase_users(db):
    """Create Firebase Auth users and Firestore profiles"""
    print("\n📝 Creating Firebase Auth users and profiles...")
    
    users_data = [
        {
            "email": "student1@kca.ac.ke",
            "password": "password123",
            "display_name": "John Doe",
            "admission_no": "22/04168",
            "full_name": "John Doe",
            "phone": "+254712345678",
            "course": "Bachelor of Computer Science",
            "year_of_study": 3,
            "semester": "Semester 1",
            "campus": "Main Campus",
            "role": "STUDENT"
        },
        {
            "email": "student2@kca.ac.ke",
            "password": "password123",
            "display_name": "Jane Smith",
            "admission_no": "22/04169",
            "full_name": "Jane Smith",
            "phone": "+254712345679",
            "course": "Bachelor of Information Technology",
            "year_of_study": 2,
            "semester": "Semester 2",
            "campus": "Main Campus",
            "role": "STUDENT"
        },
        {
            "email": "admin@kca.ac.ke",
            "password": "admin123",
            "display_name": "Admin User",
            "admission_no": "ADMIN001",
            "full_name": "Admin User",
            "phone": "+254712345680",
            "course": "Administration",
            "year_of_study": None,
            "semester": None,
            "campus": "Main Campus",
            "role": "ADMIN"
        }
    ]
    
    user_ids = {}
    
    for user_data in users_data:
        try:
            # Check if user already exists
            try:
                user = auth.get_user_by_email(user_data["email"])
                user_id = user.uid
                print(f"  ✓ User {user_data['email']} already exists (UID: {user_id})")
            except auth.UserNotFoundError:
                # Create new user
                user = auth.create_user(
                    email=user_data["email"],
                    password=user_data["password"],
                    display_name=user_data["display_name"]
                )
                user_id = user.uid
                print(f"  ✓ Created user {user_data['email']} (UID: {user_id})")
            
            # Create/update Firestore profile
            profile_data = {
                "admission_no": user_data["admission_no"],
                "full_name": user_data["full_name"],
                "email": user_data["email"],
                "phone": user_data["phone"],
                "course": user_data["course"],
                "year_of_study": user_data["year_of_study"],
                "semester": user_data["semester"],
                "campus": user_data["campus"],
                "role": user_data.get("role", "STUDENT"), 
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
            
            db.collection("users").document(user_id).set(profile_data, merge=True)
            print(f"  ✓ Created/updated profile for {user_data['email']}")
            
            user_ids[user_data["admission_no"]] = user_id
            
        except Exception as e:
            print(f"  ❌ Error creating user {user_data['email']}: {e}")
    
    return user_ids


def create_course_registration(db, user_ids):
    """Create course registration data"""
    print("\n📚 Creating course registration data...")
    
    student1_id = user_ids.get("22/04168")
    student2_id = user_ids.get("22/04169")
    
    if student1_id:
        courses = [
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "course_name": "Data Structures and Algorithms",
                "credits": 3,
                "semester": "Semester 1",
                "status": "Registered",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS302",
                "course_name": "Database Systems",
                "credits": 3,
                "semester": "Semester 1",
                "status": "Registered",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS303",
                "course_name": "Software Engineering",
                "credits": 3,
                "semester": "Semester 1",
                "status": "Registered",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for course in courses:
            doc_id = f"{student1_id}_{course['course_code']}_{course['semester']}"
            db.collection("course_registration").document(doc_id).set(course, merge=True)
            print(f"  ✓ Created course registration: {course['course_code']} - {course['course_name']}")
    
    if student2_id:
        courses = [
            {
                "user_id": student2_id,
                "course_code": "IT201",
                "course_name": "Information Systems",
                "credits": 3,
                "semester": "Semester 2",
                "status": "Registered",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student2_id,
                "course_code": "IT202",
                "course_name": "Network Administration",
                "credits": 3,
                "semester": "Semester 2",
                "status": "Registered",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for course in courses:
            doc_id = f"{student2_id}_{course['course_code']}_{course['semester']}"
            db.collection("course_registration").document(doc_id).set(course, merge=True)
            print(f"  ✓ Created course registration: {course['course_code']} - {course['course_name']}")


def create_course_work(db, user_ids):
    """Create course work/assignment data"""
    print("\n📝 Creating course work data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        assignments = [
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "assignment": "Assignment 1: Array Operations",
                "marks": 85,
                "max_marks": 100,
                "due_date": datetime(2024, 1, 15),
                "status": "Submitted",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS302",
                "assignment": "Assignment 1: Database Design",
                "marks": 90,
                "max_marks": 100,
                "due_date": datetime(2024, 1, 20),
                "status": "Submitted",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS303",
                "assignment": "Project Proposal",
                "marks": 0,
                "max_marks": 100,
                "due_date": datetime(2024, 2, 1),
                "status": "Pending",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for assignment in assignments:
            doc_id = f"{student1_id}_{assignment['course_code']}_{assignment['assignment'].replace(' ', '_')}"
            db.collection("course_work").document(doc_id).set(assignment, merge=True)
            print(f"  ✓ Created assignment: {assignment['course_code']} - {assignment['assignment']}")


def create_exam_card(db, user_ids):
    """Create exam card data"""
    print("\n📋 Creating exam card data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        exam_cards = [
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "course_name": "Data Structures and Algorithms",
                "exam_date": datetime(2024, 3, 15, 9, 0),
                "venue": "Hall A",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS302",
                "course_name": "Database Systems",
                "exam_date": datetime(2024, 3, 18, 9, 0),
                "venue": "Hall B",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS303",
                "course_name": "Software Engineering",
                "exam_date": datetime(2024, 3, 20, 9, 0),
                "venue": "Hall C",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for exam_card in exam_cards:
            doc_id = f"{student1_id}_{exam_card['course_code']}"
            db.collection("exam_card").document(doc_id).set(exam_card, merge=True)
            print(f"  ✓ Created exam card: {exam_card['course_code']} - {exam_card['course_name']}")


def create_exam_audit(db, user_ids):
    """Create exam audit data"""
    print("\n🔍 Creating exam audit data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        audits = [
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "audit_note": "Syllabus coverage verified. All topics covered as per curriculum.",
                "status": "Approved",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS302",
                "audit_note": "Pending review of practical sessions.",
                "status": "Pending",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for audit in audits:
            doc_id = f"{student1_id}_{audit['course_code']}"
            db.collection("exam_audit").document(doc_id).set(audit, merge=True)
            print(f"  ✓ Created exam audit: {audit['course_code']} - {audit['status']}")


def create_exam_result(db, user_ids):
    """Create exam result data"""
    print("\n📊 Creating exam result data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        results = [
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "exam_type": "Midterm",
                "marks": 78,
                "max_marks": 100,
                "grade": "B+",
                "semester": "Semester 1",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS302",
                "exam_type": "Midterm",
                "marks": 85,
                "max_marks": 100,
                "grade": "A",
                "semester": "Semester 1",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "course_code": "CS301",
                "exam_type": "Final",
                "marks": 82,
                "max_marks": 100,
                "grade": "A-",
                "semester": "Semester 1",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for result in results:
            doc_id = f"{student1_id}_{result['course_code']}_{result['exam_type']}"
            db.collection("exam_result").document(doc_id).set(result, merge=True)
            print(f"  ✓ Created exam result: {result['course_code']} - {result['exam_type']} - {result['grade']}")


def create_academic_leave(db, user_ids):
    """Create academic leave data"""
    print("\n🏖️ Creating academic leave data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        leaves = [
            {
                "user_id": student1_id,
                "request_id": "LEAVE001",
                "start_date": datetime(2024, 4, 1),
                "end_date": datetime(2024, 4, 5),
                "status": "Approved",
                "reason": "Family emergency",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "request_id": "LEAVE002",
                "start_date": datetime(2024, 5, 10),
                "end_date": datetime(2024, 5, 12),
                "status": "Pending",
                "reason": "Medical appointment",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for leave in leaves:
            doc_id = leave["request_id"]
            db.collection("academic_leave").document(doc_id).set(leave, merge=True)
            print(f"  ✓ Created academic leave: {leave['request_id']} - {leave['status']}")


def create_clearance(db, user_ids):
    """Create clearance data"""
    print("\n✅ Creating clearance data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        clearances = [
            {
                "user_id": student1_id,
                "department": "Library",
                "status": "Cleared",
                "remark": "All books returned",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "department": "Finance",
                "status": "Cleared",
                "remark": "All fees paid",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "department": "IT Department",
                "status": "Pending",
                "remark": "Pending equipment return",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for clearance in clearances:
            doc_id = f"{student1_id}_{clearance['department'].replace(' ', '_')}"
            db.collection("clearance").document(doc_id).set(clearance, merge=True)
            print(f"  ✓ Created clearance: {clearance['department']} - {clearance['status']}")


def create_finance_data(db, user_ids):
    """Create finance data (balance, payments, receipts)"""
    print("\n💰 Creating finance data...")
    
    student1_id = user_ids.get("22/04168")
    
    if student1_id:
        # Finance Record (Balance)
        finance_record = {
            "user_id": student1_id,
            "balance": 15000.00,
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        }
        db.collection("finance_records").document(student1_id).set(finance_record, merge=True)
        print(f"  ✓ Created finance record: Balance = KES {finance_record['balance']}")
        
        # Fee Payments
        payments = [
            {
                "user_id": student1_id,
                "payment_id": "PAY001",
                "amount": 50000.00,
                "payment_method": "M-Pesa",
                "date": datetime(2024, 1, 10),
                "status": "Completed",
                "description": "Semester 1 Fees",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "payment_id": "PAY002",
                "amount": 25000.00,
                "payment_method": "Bank Transfer",
                "date": datetime(2024, 2, 15),
                "status": "Completed",
                "description": "Partial Payment",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for payment in payments:
            db.collection("fee_payment").document(payment["payment_id"]).set(payment, merge=True)
            print(f"  ✓ Created fee payment: {payment['payment_id']} - KES {payment['amount']}")
        
        # Receipts
        receipts = [
            {
                "user_id": student1_id,
                "receipt_no": "RCP001",
                "amount": 50000.00,
                "date": datetime(2024, 1, 10),
                "description": "Semester 1 Fees Payment",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            },
            {
                "user_id": student1_id,
                "receipt_no": "RCP002",
                "amount": 25000.00,
                "date": datetime(2024, 2, 15),
                "description": "Partial Payment Receipt",
                "created_at": firestore.SERVER_TIMESTAMP,
                "updated_at": firestore.SERVER_TIMESTAMP
            }
        ]
        
        for receipt in receipts:
            db.collection("receipts").document(receipt["receipt_no"]).set(receipt, merge=True)
            print(f"  ✓ Created receipt: {receipt['receipt_no']} - KES {receipt['amount']}")


def create_voting_data(db):
    """Create voting system data (elections, candidates)"""
    print("\n🗳️ Creating voting system data...")
    
    # Create Elections
    elections = [
        {
            "title": "Student Council 2024",
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        },
        {
            "title": "Class Representative 2024",
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        }
    ]
    
    election_ids = []
    for election in elections:
        doc_ref = db.collection("elections").document()
        doc_ref.set(election)
        election_id = doc_ref.id
        election_ids.append(election_id)
        print(f"  ✓ Created election: {election['title']} (ID: {election_id})")
    
    # Create Candidates
    if election_ids:
        # Candidates for first election
        candidates_election1 = [
            {"election_id": election_ids[0], "name": "Alice Johnson"},
            {"election_id": election_ids[0], "name": "Bob Smith"},
            {"election_id": election_ids[0], "name": "Carol Davis"}
        ]
        
        for candidate in candidates_election1:
            doc_ref = db.collection("candidates").document()
            doc_ref.set(candidate)
            print(f"  ✓ Created candidate: {candidate['name']} for election {election_ids[0]}")
        
        # Candidates for second election
        candidates_election2 = [
            {"election_id": election_ids[1], "name": "David Wilson"},
            {"election_id": election_ids[1], "name": "Eva Brown"}
        ]
        
        for candidate in candidates_election2:
            doc_ref = db.collection("candidates").document()
            doc_ref.set(candidate)
            print(f"  ✓ Created candidate: {candidate['name']} for election {election_ids[1]}")


def create_virtual_campus_data(db):
    """Create virtual campus data (zoom rooms)"""
    print("\n🎥 Creating virtual campus data...")
    
    zoom_rooms = [
        {
            "room_id": "csc101-1",
            "course_code": "CSC101",
            "course_title": "Introduction to Computing",
            "start_time": datetime(2024, 9, 15, 9, 0, 0),
            "join_url": "https://meet.google.com/abc-defg-hij",
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        },
        {
            "room_id": "mat201-1",
            "course_code": "MAT201",
            "course_title": "Discrete Mathematics",
            "start_time": datetime(2024, 9, 15, 11, 0, 0),
            "join_url": "https://meet.google.com/xyz-uvwx-rst",
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        },
        {
            "room_id": "cs301-1",
            "course_code": "CS301",
            "course_title": "Data Structures and Algorithms",
            "start_time": datetime(2024, 9, 16, 9, 0, 0),
            "join_url": "https://meet.google.com/mno-pqrs-tuv",
            "created_at": firestore.SERVER_TIMESTAMP,
            "updated_at": firestore.SERVER_TIMESTAMP
        }
    ]
    
    for room in zoom_rooms:
        db.collection("zoom_rooms").document(room["room_id"]).set(room, merge=True)
        print(f"  ✓ Created zoom room: {room['course_code']} - {room['course_title']}")


def main():
    """Main function to seed all data"""
    print("=" * 60)
    print("🔥 Firebase Firestore Data Seeding Script")
    print("=" * 60)
    
    # Initialize Firebase
    db = initialize_firebase()
    
    try:
        # Create all data
        user_ids = create_firebase_users(db)
        create_course_registration(db, user_ids)
        create_course_work(db, user_ids)
        create_exam_card(db, user_ids)
        create_exam_audit(db, user_ids)
        create_exam_result(db, user_ids)
        create_academic_leave(db, user_ids)
        create_clearance(db, user_ids)
        create_finance_data(db, user_ids)
        create_voting_data(db)
        create_virtual_campus_data(db)
        
        print("\n" + "=" * 60)
        print("✅ All data seeded successfully!")
        print("=" * 60)
        print("\n📋 Summary:")
        print("  • Firebase Auth users: 3")
        print("  • User profiles: 3")
        print("  • Course registrations: 5")
        print("  • Course work assignments: 3")
        print("  • Exam cards: 3")
        print("  • Exam audits: 2")
        print("  • Exam results: 3")
        print("  • Academic leave requests: 2")
        print("  • Clearance records: 3")
        print("  • Finance records: 1")
        print("  • Fee payments: 2")
        print("  • Receipts: 2")
        print("  • Elections: 2")
        print("  • Candidates: 5")
        print("  • Zoom rooms: 3")
        print("\n🎉 Firebase seeding completed!")
        
    except Exception as e:
        print(f"\n❌ Error during seeding: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)


if __name__ == "__main__":
    main()

