# Firebase Setup Instructions

## 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project"
3. Enter project name (e.g., "Student Portal")
4. Enable Google Analytics (optional)
5. Create project

## 2. Add Android App to Firebase

1. In Firebase Console, click the Android icon
2. Register app:
   - **Package name**: `com.example.android` (from `app/build.gradle.kts`)
   - **App nickname**: Student Portal (optional)
   - **Debug signing certificate SHA-1**: (optional for now)
3. Download `google-services.json`
4. Place it in `app/` directory (replace the placeholder file)

## 3. Enable Firebase Services

### Authentication
1. Go to **Authentication** > **Sign-in method**
2. Enable **Email/Password** provider
3. Save

### Firestore Database
1. Go to **Firestore Database**
2. Click **Create database**
3. Start in **test mode** (for development)
4. Choose a location
5. Enable

## 4. Firestore Security Rules (Development)

For development, use these rules in **Firestore** > **Rules**:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read/write if authenticated
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

**⚠️ Important**: Update these rules for production to restrict access appropriately.

## 5. Initialize Firebase in Android App

The app is already configured with Firebase dependencies. After adding `google-services.json`, rebuild the app.

## 6. Test Authentication

1. Run the app
2. Click "Sign Up" to create an account
3. Use email/password to sign up
4. Sign in with the same credentials

## 7. Seed Sample Data

### **Using the Automated Seed Script**

The easiest way to populate Firestore with sample data is using the provided seed script:

#### **Option 1: PowerShell Script (Windows)**

```powershell
cd backend
.\seed_firebase.ps1
```

#### **Option 2: Python Script (All Platforms)**

```bash
cd backend

# Activate virtual environment
# Windows:
.venv\Scripts\activate
# macOS/Linux:
source .venv/bin/activate

# Install dependencies (if not already installed)
pip install -r requirements.txt

# Run seed script
python seed_firebase.py
```

### **What Gets Created**

The seed script automatically creates:
- **3 Firebase Auth users** (student1, student2, admin)
- **User profiles** with admission numbers and course information
- **Course registrations** (5 courses)
- **Course work assignments** (3 assignments)
- **Exam cards** (3 exam schedules)
- **Exam audits** (2 audit records)
- **Exam results** (3 results)
- **Academic leave requests** (2 requests)
- **Clearance records** (3 departments)
- **Finance data** (balance, payments, receipts)
- **Voting system** (2 elections, 5 candidates)
- **Zoom rooms** (3 virtual classrooms)

### **Sample Login Credentials**

After seeding, you can use these credentials:

| Email | Password | Admission No |
|-------|----------|--------------|
| student1@kca.ac.ke | password123 | 22/04168 |
| student2@kca.ac.ke | password123 | 22/04169 |
| admin@kca.ac.ke | admin123 | ADMIN001 |

### **Verifying Seeded Data**

1. Go to Firebase Console > Firestore Database
2. Browse collections to see the created data
3. Check that all collections have documents

For detailed information, see [FIREBASE_SEED_README.md](backend/FIREBASE_SEED_README.md)

## 8. Data Migration (Optional)

If you have existing MySQL data, you can:
1. Export data from MySQL
2. Use Firebase Admin SDK or Firebase Console to import into Firestore
3. Structure data according to the FirestoreRepository collections
4. Or modify `seed_firebase.py` to import your existing data

## Collections Structure

The following Firestore collections are used:

- `users` - User profiles (document ID = Firebase Auth UID)
- `zoom_rooms` - Virtual campus rooms
- `course_registration` - Course registrations
- `course_work` - Assignments and coursework
- `exam_card` - Exam schedules
- `exam_audit` - Exam audit records
- `exam_result` - Exam results
- `academic_leave` - Leave requests
- `clearance` - Clearance records
- `finance_records` - Account balances
- `fee_payment` - Payment transactions
- `receipts` - Payment receipts
- `elections` - Voting elections
- `candidates` - Election candidates
- `votes` - User votes

**Note**: The seed script (`seed_firebase.py`) automatically creates sample data for all these collections.

