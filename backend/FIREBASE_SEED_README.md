# 🔥 Firebase Firestore Data Seeding Guide

This guide explains how to seed Firebase Firestore with sample data for the Student Portal application.

## 📋 Overview

The `seed_firebase.py` script creates comprehensive sample data in Firestore for all components of the Student Portal, replacing the MySQL database seeding approach.

## 🎯 What Gets Created

The script creates data for the following collections:

### **Authentication & Profiles**
- **Firebase Auth Users**: 3 users (student1, student2, admin)
- **User Profiles** (`users` collection): Student profiles with admission numbers, courses, etc.

### **Academic Data**
- **Course Registration** (`course_registration`): Enrolled courses
- **Course Work** (`course_work`): Assignments and grades
- **Exam Card** (`exam_card`): Exam schedules
- **Exam Audit** (`exam_audit`): Exam audit records
- **Exam Result** (`exam_result`): Exam results and grades
- **Academic Leave** (`academic_leave`): Leave requests
- **Clearance** (`clearance`): Department clearance records

### **Finance Data**
- **Finance Records** (`finance_records`): Account balances
- **Fee Payments** (`fee_payment`): Payment transactions
- **Receipts** (`receipts`): Payment receipts

### **Voting System**
- **Elections** (`elections`): Voting elections
- **Candidates** (`candidates`): Election candidates

### **Virtual Campus**
- **Zoom Rooms** (`zoom_rooms`): Virtual classroom rooms

## 🚀 Prerequisites

1. **Firebase Project Setup**
   - Firebase project created in [Firebase Console](https://console.firebase.google.com/)
   - Firestore Database enabled
   - Firebase Authentication enabled with Email/Password provider

2. **Firebase Admin SDK Credentials**
   - Download service account JSON file from Firebase Console
   - Place it in the `backend/` directory as `student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json`
   - Or update the path in `seed_firebase.py` if using a different file

3. **Python Environment**
   - Python 3.10+
   - Virtual environment activated

## 📦 Installation

```bash
# Navigate to backend directory
cd backend

# Activate virtual environment
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate

# Install dependencies (including firebase-admin)
pip install -r requirements.txt
```

## 🎬 Usage

### **Basic Usage**

```bash
python seed_firebase.py
```

### **What Happens**

1. Script initializes Firebase Admin SDK
2. Creates Firebase Auth users (if they don't exist)
3. Creates Firestore documents for all collections
4. Prints progress and summary

### **Sample Output**

```
============================================================
🔥 Firebase Firestore Data Seeding Script
============================================================
✅ Firebase Admin SDK initialized successfully

📝 Creating Firebase Auth users and profiles...
  ✓ Created user student1@kca.ac.ke (UID: abc123...)
  ✓ Created/updated profile for student1@kca.ac.ke
  ...

📚 Creating course registration data...
  ✓ Created course registration: CS301 - Data Structures and Algorithms
  ...

✅ All data seeded successfully!
============================================================
```

## 👥 Sample Users Created

| Email | Password | Role | Admission No |
|-------|----------|------|--------------|
| student1@kca.ac.ke | password123 | Student | 22/04168 |
| student2@kca.ac.ke | password123 | Student | 22/04169 |
| admin@kca.ac.ke | admin123 | Admin | ADMIN001 |

## 📊 Data Summary

After running the script, you'll have:

- **3** Firebase Auth users
- **3** User profiles
- **5** Course registrations
- **3** Course work assignments
- **3** Exam cards
- **2** Exam audits
- **3** Exam results
- **2** Academic leave requests
- **3** Clearance records
- **1** Finance record (balance)
- **2** Fee payments
- **2** Receipts
- **2** Elections
- **5** Candidates
- **3** Zoom rooms

## 🔄 Re-running the Script

The script is **idempotent** - you can run it multiple times safely:

- **Existing users**: Will not be recreated, but profiles will be updated
- **Existing documents**: Will be merged/updated (using `merge=True`)
- **New data**: Will be added

## 🛠️ Customization

### **Modify Sample Data**

Edit the data dictionaries in `seed_firebase.py`:

```python
# Example: Add more courses
courses = [
    {
        "user_id": student1_id,
        "course_code": "CS304",
        "course_name": "New Course",
        # ... other fields
    }
]
```

### **Change Firebase Credentials Path**

Update the path in `initialize_firebase()`:

```python
cred_path = os.path.join(os.path.dirname(__file__), 'your-credentials.json')
```

## 🔍 Verifying Data

### **Using Firebase Console**

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Navigate to **Firestore Database**
4. Browse collections to verify data

### **Using Firebase CLI**

```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# View data
firebase firestore:get --project your-project-id
```

## 🐛 Troubleshooting

### **Error: Firebase credentials file not found**

- Ensure the JSON file is in the `backend/` directory
- Check the filename matches what's in the script
- Verify file permissions

### **Error: Permission denied**

- Ensure the service account has Firestore Admin permissions
- Check Firebase project permissions in Console

### **Error: User already exists**

- This is normal - existing users won't be recreated
- Profiles will be updated with latest data

### **Error: Collection not found**

- Ensure Firestore is enabled in Firebase Console
- Check that the database is created (not just initialized)

## 📝 Firestore Security Rules

For development, use these rules (update for production):

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow authenticated users to read their own data
    match /users/{userId} {
      allow read: if request.auth != null && request.auth.uid == userId;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Allow authenticated users to read academic data
    match /{collection}/{document} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

## 🔗 Related Files

- `seed_firebase.py` - Main seeding script
- `FIREBASE_SETUP.md` - Firebase setup instructions
- `student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json` - Service account credentials

## 📚 Next Steps

1. **Run the seed script**: `python seed_firebase.py`
2. **Verify data** in Firebase Console
3. **Test Android app** with seeded data
4. **Update Firestore security rules** for production

## 🆘 Support

If you encounter issues:

1. Check Firebase Console for errors
2. Verify service account permissions
3. Review script output for specific errors
4. Check Firestore quotas and limits

---

**Happy Seeding! 🚀**

