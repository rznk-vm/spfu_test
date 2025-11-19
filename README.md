# Users Service Project

Комплексний навчальний проєкт складається з трьох частин: 
- PostgreSQL у Docker з українською локаллю та full‑text search, 
- Users Service API на FastAPI (Python), 
- Users Service API на Java/Spring Boot.

Структура проєкту:
.
├── db/                  # PostgreSQL у Docker з локаллю uk_UA.UTF-8 та FTS
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── init/
│       ├── setup_ukrainian_fts.sql
│       ├── 01_schema.sql
│       └── 02_data.sql
├── users-service-fastapi/   # Users Service API (Python, FastAPI)
│   ├── main.py
│   ├── requirements.txt
│   └── README.md
└── users-service-spring/    # Users Service API (Java, Spring Boot)
    ├── src/main/java/...
    ├── pom.xml
    └── README.md

Запуск PostgreSQL у Docker:
1. Очистити старі дані та образи: docker compose down -v && docker rmi users_db_uk
2. Зібрати та запустити контейнер: docker compose up -d --build
3. Перевірити логи: docker logs users_db (має бути рядок running /docker-entrypoint-initdb.d/setup_ukrainian_fts.sql)
Підключення: psql -h localhost -p 5433 -U root -d users
Перевірка FTS: SELECT to_tsvector('uk', 'Привіт світ'); → 'привіт':1 'світ':2

Запуск Users Service API (FastAPI, Python):
1. Створити та активувати Python середовище: python -m venv .venv && .venv\Scripts\activate (Windows) або source .venv/bin/activate (Linux/Mac)
2. Встановити залежності: pip install -r requirements.txt
3. Запустити сервер: uvicorn main:app --reload
API доступне на http://127.0.0.1:8000/api/users/{id}
Приклад відповіді: {"username":"Іван","phone":"+380991112233","address":{"living":"Київ, вул. Хрещатик, 1","registration":"Ірпінь, вул. Садова, 10"},"role":"admin"}
Коди помилок: 400 → некоректний ID, 404 → користувач не знайдений, 500 → внутрішня помилка сервера
Документація FastAPI: http://127.0.0.1:8000/docs

Запуск Users Service API (Java, Spring Boot):
Для запуску потрібно: Java 17+, Maven 3.x, PostgreSQL (порт 5433, база users, логін root, пароль admin)
Рекомендоване середовище розробки:
- VS Code з розширеннями:
  - Extension Pack for Java
  - Spring Boot Extension Pack
  - Lombok Support

Кроки: 
1. Клонувати репозиторій 
  - git clone https://github.com/rznk-vm/users-service-java.git
2. Переконатися, що application.properties містить: spring.datasource.url=jdbc:postgresql://localhost:5433/users, spring.datasource.username=root, spring.datasource.password=admin, spring.jpa.hibernate.ddl-auto=update 
3. Запустити: mvn spring-boot:run 
4. Перевірити: GET http://127.0.0.1:8080/api/users → [] (якщо база порожня)

API ендпоінти (Spring Boot):
POST /api/users — створення користувача
GET /api/users?page&size — список з пагінацією
GET /api/users?username=Іван — пошук за username
PUT /api/users/{id} — оновлення
DELETE /api/users/{id} — видалення
Приклад помилки: {"status":400,"errors":[{"field":"username","message":"must not be blank"}]}

Примітки:
- PostgreSQL контейнер створює локаль uk_UA.UTF-8 та словники для FTS лише при першій ініціалізації
- FastAPI версія — легка Python‑реалізація для швидких перевірок
- Spring Boot версія — повноцінний сервіс із CRUD, пагінацією, валідацією, логуванням та JavaDoc
- Логіка Spring Boot розділена на Controller → Service → Repository
