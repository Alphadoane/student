@echo off
echo Starting Docker environment...
docker-compose up -d --build
echo Waiting for database...
timeout /t 5
echo Applying migrations...
docker-compose exec -T backend python manage.py migrate
echo.
echo Application started!
echo Backend: http://localhost:8000/api/
echo.
pause
