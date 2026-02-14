"""
Create the student_portal database in PostgreSQL
"""
import psycopg

# Connection parameters
conn_params = {
    "host": "localhost",
    "port": 5432,
    "user": "postgres",
    "password": "Doane40640666",
    "dbname": "postgres"  # Connect to default database first
}

try:
    # Connect to default postgres database
    conn = psycopg.connect(**conn_params, autocommit=True)
    cursor = conn.cursor()
    
    # Check if database exists
    cursor.execute("SELECT 1 FROM pg_database WHERE datname='student_portal'")
    exists = cursor.fetchone()
    
    if exists:
        print("Database 'student_portal' already exists!")
    else:
        # Create the database
        cursor.execute("CREATE DATABASE student_portal")
        print("[SUCCESS] Database 'student_portal' created successfully!")
    
    cursor.close()
    conn.close()
    
except Exception as e:
    print(f"Error: {e}")
