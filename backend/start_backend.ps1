$ErrorActionPreference = "Stop"

$Path = "C:\Users\Administrator\Desktop\android\backend\.venv\Scripts\python.exe"

if (Test-Path $Path) {
    Write-Host "Using Python: $Path"
    & $Path manage.py runserver 0.0.0.0:8000
} else {
    Write-Host "Python not found at $Path"
    # Fallback to system python
    python manage.py runserver 0.0.0.0:8000
}
