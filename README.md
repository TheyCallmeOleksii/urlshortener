# URL Shortener REST API

Сервіс створює короткі посилання, перенаправляє за ними та рахує переходи.

## Технології

Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Spring Security (JWT),
OpenAPI, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions.

## Запуск у Docker

```
docker compose up -d --build
```

## Запуск з IntelliJ IDEA

1. Запустити базу: `docker compose up -d postgres`
2. Запустити клас `AppLauncher`.

## Документація API

http://localhost:8080/swagger-ui.html

## Змінні оточення

| Змінна | Призначення | Значення за замовчуванням |
|---|---|---|
| DB_URL | Адреса бази (запуск з IDE) | jdbc:postgresql://localhost:5432/urlshortener |
| DB_NAME | Назва бази (docker compose) | urlshortener |
| DB_USERNAME | Користувач бази | postgres |
| DB_PASSWORD | Пароль бази | postgres |
| JWT_SECRET | Ключ підпису токенів, мінімум 32 байти | навчальний ключ з application.properties |
| JWT_EXPIRATION_MS | Термін дії токена (запуск з IDE) | 86400000 |
| APP_BASE_URL | Початок коротких посилань (запуск з IDE) | http://localhost:8080 |

Значення за замовчуванням призначені лише для локального запуску.

## Тести

Потрібен запущений Docker.

```
./gradlew check
```

Звіт про покриття: `build/reports/jacoco/test/html/index.html`
## Безпека

CVE-2026-142242 (jjwt): розпакування стиснених токенів вимкнено в `JwtService`.