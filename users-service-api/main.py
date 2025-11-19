import logging
from fastapi import FastAPI, HTTPException
import psycopg2, os

# Налаштування логування
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(message)s"
)

app = FastAPI()

DB_HOST = os.getenv("POSTGRES_HOST", "localhost")
DB_PORT = os.getenv("POSTGRES_PORT", "5433")   # бо ми ппрокинули порт 5433:5432 в БД "docker-compose"
DB_NAME = os.getenv("POSTGRES_DB", "users")
DB_USER = os.getenv("POSTGRES_USER", "root")
DB_PASS = os.getenv("POSTGRES_PASSWORD", "admin")

def get_connection():
    try:
        return psycopg2.connect(
            host=DB_HOST,
            port=DB_PORT,
            dbname=DB_NAME,
            user=DB_USER,
            password=DB_PASS,
            connect_timeout=5   # максимум 5 секунд на конекшн
        )
    except Exception as e:
        logging.error(f"Не вдалося підключитися до БД: {e}")
        raise HTTPException(status_code=500, detail="Database connection failed")

@app.get("/api/users/{id}")
def get_user(id: int):
    logging.info(f"Отримано запит на користувача id={id}")
    
    if id <= 0:
        logging.warning("Некоректний ID")
        raise HTTPException(status_code=400, detail="ID must be positive integer")
    
    try:
        conn = get_connection()
        cur = conn.cursor()
        cur.execute("""
            SELECT u.username, u.phone, u.address_living, u.address_registration, r.role
            FROM "User" u
            LEFT JOIN "Role" r ON u.id = r.user_id
            WHERE u.id = %s
        """, (id,))
        row = cur.fetchone()
        cur.close()
        conn.close()
    except Exception as e:
        logging.error(f"Помилка БД: {e}")
        raise HTTPException(status_code=500, detail=str(e))

    if not row:
        logging.info(f"Користувач id={id} не знайдений")
        raise HTTPException(status_code=404, detail="User not found")

    logging.info(f"Користувач id={id} успішно знайдений")
    return {
        "username": row[0],
        "phone": row[1],
        "address": {
            "living": row[2],
            "registration": row[3]
        },
        "role": row[4]
    }
