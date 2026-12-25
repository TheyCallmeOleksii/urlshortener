# URL Shortener REST API

Сервіс створює короткі посилання, перенаправляє за ними та рахує переходи.

## Технології

Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Spring Security (JWT),
OpenAPI, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions.

## Запуск у Docker

1. Створити в корені файл `.env` з рядком `JWT_SECRET=...` (мінімум 32 символи).
2. Виконати `docker compose up -d --build`.

## Запуск з IntelliJ IDEA

1. Запустити базу: `docker compose up -d postgres`
2. У конфігурації запуску `AppLauncher` додати змінну `SPRING_PROFILES_ACTIVE=local`.
3. Запустити `AppLauncher`.

## Документація API

http://localhost:8080/swagger-ui.html

## Змінні оточення

| Змінна | Призначення | Значення за замовчуванням |
|---|---|---|
| DB_URL | Адреса бази (запуск з IDE) | jdbc:postgresql://localhost:5432/urlshortener |
| DB_NAME | Назва бази (docker compose) | urlshortener |
| DB_USERNAME | Користувач бази | postgres |
| DB_PASSWORD | Пароль бази | postgres |
| JWT_SECRET | Ключ підпису токенів, мінімум 32 байти | обов'язкова (крім профілю local) |
| JWT_EXPIRATION_MS | Термін дії токена | 86400000 |
| APP_BASE_URL | Початок коротких посилань | http://localhost:8080 |

## Тести

Потрібен запущений Docker.

```
./gradlew check
```

Звіт про покриття: `build/reports/jacoco/test/html/index.html`

## Безпека

CVE-2026-142242 (jjwt): розпакування стиснених токенів вимкнено в `JwtService`.