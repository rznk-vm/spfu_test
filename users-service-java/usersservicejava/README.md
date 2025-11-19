# Users Service API

REST API для керування користувачами в базі PostgreSQL (Java 17 + Spring Boot). Проєкт реалізовано на Java 17 з використанням Spring Boot 3.x, Maven та PostgreSQL, який розгорнуто в Docker.

Для запуску потрібно:
- Java 17+
- Maven 3.x
- PostgreSQL (порт 5433, база users, логін root, пароль admin)

Рекомендоване середовище розробки:
- VS Code з розширеннями:
  - Extension Pack for Java
  - Spring Boot Extension Pack
  - Lombok Support

Щоб запустити:
1. Клонувати репозиторій 
  - git clone https://github.com/rznk-vm/users-service-java.git
2. У файлі `application.properties` вже налаштовано підключення до PostgreSQL:
   - порт: 5433
   - база: users
   - логін: root
   - пароль: admin
3. Запустити через `mvn spring-boot:run` або кнопкою Run у VS Code
4. Перевірити: GET http://127.0.0.1:8080/api/users → [] (якщо база порожня)

API підтримує створення, перегляд, оновлення та видалення користувачів, а також пагінацію.

POST /api/users — створення користувача  
Тіло запиту:
{
  "username": "Іван",
  "phone": "+380991112233",
  "address": {
    "living": "Київ, вул. Хрещатик, 1",
    "registration": "Ірпінь, вул. Садова, 10"
  },
  "role": "admin"
}

GET /api/users?page=0&size=2 — отримання списку користувачів з пагінацією  
Відповідь:
{
  "users": [...],
  "page": 0,
  "totalPages": 7
}

GET /api/users?username=Іван — пошук користувача за username  
PUT /api/users/{id} — оновлення користувача  
DELETE /api/users/{id} — видалення користувача

Обробка помилок:
- 400 — помилка валідації або користувача не знайдено
- 404 — ресурс не існує
- 500 — внутрішня помилка сервера

Приклад відповіді при помилці:
{
  "status": 400,
  "errors": [
    {
      "field": "username",
      "message": "must not be blank"
    }
  ]
}

Логування:
- INFO — основні дії (створення, оновлення, видалення)
- DEBUG — деталі (адреса, роль)
- Hibernate SQL — запити до бази

Повний цикл перевірки:
1. Створити користувача (POST /api/users)
2. Переглянути список (GET /api/users?page=0&size=2)
3. Оновити користувача (PUT /api/users/{id})
4. Видалити користувача (DELETE /api/users/{id})
5. Перевірити обробку помилок (видалити неіснуючого користувача)

Проєкт містить JavaDoc-коментарі для всіх методів, DTO та винятків — це дозволяє бачити підказки в IDE при наведенні курсора. 
Вся логіка розділена на Controller → Service → Repository. База PostgreSQL має бути запущена перед стартом аплікації.
