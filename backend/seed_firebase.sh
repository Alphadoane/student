#!/bin/bash
# Firebase Firestore Data Seeding Script (Bash)
# This script runs the Python seed_firebase.py script

echo "============================================================"
echo "🔥 Firebase Firestore Data Seeding"
echo "============================================================"
echo ""

# Check if virtual environment exists
if [ -f ".venv/bin/activate" ]; then
    echo "✓ Activating virtual environment..."
    source .venv/bin/activate
else
    echo "⚠ Warning: Virtual environment not found at .venv/"
    echo "  Creating virtual environment..."
    python3 -m venv .venv
    source .venv/bin/activate
    echo "✓ Virtual environment created and activated"
fi

# Check if firebase-admin is installed
echo "✓ Checking dependencies..."
if ! pip show firebase-admin > /dev/null 2>&1; then
    echo "  Installing firebase-admin..."
    pip install firebase-admin
fi

# Check if credentials file exists
if [ ! -f "student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json" ]; then
    echo "❌ Error: Firebase credentials file not found!"
    echo "  Please ensure student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json exists in the backend directory"
    exit 1
fi

echo "✓ Credentials file found"
echo ""

# Run the seed script
echo "🚀 Running seed script..."
echo ""
python3 seed_firebase.py

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Seeding completed successfully!"
else
    echo ""
    echo "❌ Seeding failed. Check the error messages above."
    exit 1
fi

