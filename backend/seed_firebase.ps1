# Firebase Firestore Data Seeding Script (PowerShell)
# This script runs the Python seed_firebase.py script

Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "🔥 Firebase Firestore Data Seeding" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

# Check if virtual environment exists
if (Test-Path ".venv\Scripts\Activate.ps1") {
    Write-Host "✓ Activating virtual environment..." -ForegroundColor Green
    & .venv\Scripts\Activate.ps1
} else {
    Write-Host "⚠ Warning: Virtual environment not found at .venv\" -ForegroundColor Yellow
    Write-Host "  Creating virtual environment..." -ForegroundColor Yellow
    python -m venv .venv
    & .venv\Scripts\Activate.ps1
    Write-Host "✓ Virtual environment created and activated" -ForegroundColor Green
}

# Check if firebase-admin is installed
Write-Host "✓ Checking dependencies..." -ForegroundColor Green
$firebaseInstalled = pip show firebase-admin 2>$null
if (-not $firebaseInstalled) {
    Write-Host "  Installing firebase-admin..." -ForegroundColor Yellow
    pip install firebase-admin
}

# Check if credentials file exists
if (-not (Test-Path "student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json")) {
    Write-Host "❌ Error: Firebase credentials file not found!" -ForegroundColor Red
    Write-Host "  Please ensure student-app-d801b-firebase-adminsdk-fbsvc-5f19fcfc86.json exists in the backend directory" -ForegroundColor Red
    exit 1
}

Write-Host "✓ Credentials file found" -ForegroundColor Green
Write-Host ""

# Run the seed script
Write-Host "🚀 Running seed script..." -ForegroundColor Cyan
Write-Host ""
python seed_firebase.py

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "✅ Seeding completed successfully!" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "❌ Seeding failed. Check the error messages above." -ForegroundColor Red
    exit 1
}

