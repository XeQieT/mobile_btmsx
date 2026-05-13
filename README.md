# btmsx-mobile (Android / Kotlin)

Нативное Android-приложение на Kotlin (Jetpack Compose), повторяющее ключевую функциональность проекта `btmsx` (курсы, авторизация, заявки, личный кабинет, базовая админка) и работающее с теми же FastAPI эндпоинтами.

## Что уже реализовано

- Авторизация/регистрация: `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`
- Экран «Курсы»: `GET /api/courses/` + фильтры категорий, подача/отмена заявки, отмена записи
- Экран «Кабинет»: мои курсы (`GET /api/courses/my`), мои заявки (`GET /api/courses/my/applications`), загрузка чека (`PATCH /api/courses/applications/{id}/receipt`)
- Экран «Админ»: заявки (просмотр + approve/reject), записанные пользователи, список курсов + удаление

## Важно про URL API

В `app/build.gradle` задано:

- **Эмулятор Android**: `http://10.0.2.2:8000/`
- **Реальное устройство**: укажите IP вашего ПК в сети, например `http://192.168.1.10:8000/`

Значение хранится в `BuildConfig.API_BASE_URL`.

## Запуск

1) Поднимите бэкенд `btmsx` (FastAPI) на ПК:

```bash
cd /home/zshxc/HDD/Sources/php/btmsx/backend
python run.py
```

2) Соберите приложение:

```bash
cd /home/zshxc/HDD/Sources/Java/mobile
./gradlew :app:assembleDebug
```

## Примечание про Java/Gradle

Если у вас JDK 25, для запуска Gradle нужен Gradle **9.1+** (в wrapper уже выставлено `gradle-9.1-bin`).

