# Users Service API

REST API для отримання інформації про користувачів з PostgreSQL.

## 📂 Структура проєкту
users-service-api/
├── main.py              # Код FastAPI
├── requirements.txt     # Залежності (згенеровані через `pip freeze`)
└── README.md            # Інструкції запуску

## 📦 Залежності
Встановлюються з `requirements.txt`, його згенеровано через pip freeze, він містить усі потрібні пакети (FastAPI, Uvicorn, psycopg2 тощо)

## 🚀 Запуск локально

### 1) Створити та активувати Python середовище (env)
Windows:
    python -m venv .venv
    .venv\Scripts\activate
Linux/Mac:
    python3 -m venv .venv
    source .venv/bin/activate

### 2) Встановити залежності
    pip install -r requirements.txt

### 3) Запустити сервер
    uvicorn main:app --reload

API доступне на:
    http://127.0.0.1:8000/api/users/{id}


## 🔎 Перевірка

Успішний запит:
    GET /api/users/1
Очікувана відповідь:
{
  "username": "Іван",
  "phone": "+380991112233",
  "address": {
    "living": "Київ, вул. Хрещатик, 1",
    "registration": "Ірпінь, вул. Садова, 10"
  },
  "role": "admin"
}

Коди помилок:
- 400 → некоректний ID (наприклад, `abc`)
- 404 → користувач не знайдений
- 500 → внутрішня помилка сервера

## 📌 Примітки
- Логування виводиться у консоль під час запуску (`uvicorn`).
- Документація FastAPI:
    http://127.0.0.1:8000/docs
