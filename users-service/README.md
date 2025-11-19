# PostgreSQL з українською локаллю та full-text search

Цей проєкт налаштовує PostgreSQL 15 у Docker з підтримкою локалі `uk_UA.UTF-8` та словників для повнотекстового пошуку українською мовою.

## 📂 Структура проєкту

.
├── Dockerfile
├── docker-compose.yml
└── db/
    └── init/
        ├── setup_ukrainian_fts.sql
        ├── 01_schema.sql
        └── 02_data.sql

## 🚀 Запуск

1. Очистити старі дані та образи:
   docker compose down -v
   docker rmi users_db_uk

2. Зібрати та запустити контейнер:
   docker compose up -d --build

3. Перевірити логи:
   docker logs users_db

   Має бути рядок:
   running /docker-entrypoint-initdb.d/setup_ukrainian_fts.sql

## ⚙️ Dockerfile

- Встановлює локаль `uk_UA.UTF-8`
- Ставить словники `hunspell-uk`
- Копіює `.aff/.dic` файли у правильну директорію `tsearch_data`
- Створює пустий файл стоп-слів `ukrainian.stop`

## 📄 setup_ukrainian_fts.sql

-- Словник ispell на базі hunspell файлів
CREATE TEXT SEARCH DICTIONARY uk_ispell (
    TEMPLATE = ispell,
    DictFile = uk_UA,
    AffFile  = uk_UA,
    StopWords = ukrainian
);

-- Конфігурація "uk" на основі simple
CREATE TEXT SEARCH CONFIGURATION uk ( COPY = simple );

-- Підключаємо словник до конфігурації
ALTER TEXT SEARCH CONFIGURATION uk
    ALTER MAPPING FOR word, asciiword, hword, hword_part WITH uk_ispell;

## 🔎 Перевірка

Підключитися до бази:
psql -h localhost -p 5433 -U root -d users

Усередині psql:
SELECT to_tsvector('uk', 'Привіт світ');

Очікуваний результат:
'привіт':1 'світ':2

## 🧩 Використання

Створення індексу:
CREATE INDEX idx_users_name_uk
ON users
USING gin(to_tsvector('uk', name));

Пошук:
SELECT *
FROM users
WHERE to_tsvector('uk', name) @@ to_tsquery('привіт & світ');

## 📌 Примітки

- Конфігурація `uk` створюється лише при першій ініціалізації БД
- Якщо том `pgdata` вже існує, треба видалити його (docker compose down -v)
- Файл `setup_ukrainian_fts.sql` має лежати в ./db/init/, бо він монтується у /docker-entrypoint-initdb.d/
