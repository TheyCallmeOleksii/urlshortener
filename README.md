# URL Shortener REST API

Сервіс створює короткі посилання, перенаправляє за ними та рахує переходи.

## Технології

Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Flyway, Spring Security (JWT),
OpenAPI, JUnit 5, Mockito, Testcontainers, Docker, GitHub Actions.

## Запуск у Docker

1. Створити в корені файл `.env` зі змінними `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.
2. Виконати `docker compose up -d --build`.

## Запуск з IntelliJ IDEA

1. Створити файл `.env` (див. вище) та запустити базу: `docker compose up -d postgres`
2. У конфігурації запуску `AppLauncher` задати `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.
3. Запустити `AppLauncher`.

## Документація API

http://localhost:8080/swagger-ui.html

## Змінні оточення

| Змінна | Призначення | Обов'язкова / за замовчуванням |
|---|---|---|
| DB_USERNAME | Користувач бази | обов'язкова |
| DB_PASSWORD | Пароль бази | обов'язкова |
| JWT_SECRET | Ключ підпису токенів, мінімум 32 байти | обов'язкова |
| DB_URL | Адреса бази (запуск з IDE) | jdbc:postgresql://localhost:5432/urlshortener |
| DB_NAME | Назва бази (docker compose) | urlshortener |
| JWT_EXPIRATION_MS | Термін дії токена | 86400000 |
| APP_BASE_URL | Початок коротких посилань | http://localhost:8080 |
| LEGACY_TIME_ZONE | Часовий пояс старих дат для міграції V4 | UTC |

## Міграція дат (V4)

Перед оновленням бази з наявними даними задайте в `LEGACY_TIME_ZONE` пояс, у якому
працював застосунок, наприклад `Europe/Kyiv`. Якщо дані записувались у різних поясах,
їх потрібно перевірити вручну. Базу, на якій виконувалась попередня версія V4,
треба створити заново.

## Тести

Потрібен запущений Docker.

```
./gradlew check
```

Звіт про покриття: `build/reports/jacoco/test/html/index.html`

## Безпека

CVE-2026-142242 (jjwt): розпакування стиснених токенів вимкнено в `JwtService`.