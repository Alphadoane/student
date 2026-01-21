$ErrorActionPreference = "Stop"
Push-Location $PSScriptRoot

$PythonExe = "python"
if (Test-Path ".venv\Scripts\python.exe") {
    Write-Host "Using natural python from .venv..."
    $PythonExe = ".\.venv\Scripts\python.exe"
}

Write-Host "Starting Django Server on 0.0.0.0:8000..."
& $PythonExe manage.py runserver 0.0.0.0:8000
Pop-Location
