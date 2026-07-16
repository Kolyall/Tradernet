# Tradernet

Android-приложение с экраном котировок, обновляющихся в реальном времени по WebSocket
(`wss://wss.tradernet.com/`).

<img src="docs/screenshots/quotes_screen.png" alt="Экран котировок" width="320" />

## Стек

- Kotlin, Jetpack Compose, Material 3
- Koin — DI
- OkHttp — WebSocket-соединение
- Gson — парсинг сообщений
- kotlinx-coroutines, kotlinx-collections-immutable
- Coil — загрузка изображений
- Timber — логирование
- LeakCanary — поиск утечек памяти (debug)
- ktlint — линтинг Kotlin-кода

## Требования

- Android Studio с поддержкой AGP 9.3
- JDK 21
- compileSdk 37, targetSdk 36, minSdk 24

## Сборка и запуск

```bash
./gradlew assembleDebug
./gradlew installDebug
```

Линтинг:

```bash
./gradlew ktlintCheck
```

## Архитектура

Проект разбит на вертикальные слайсы модулей по слоям (Clean Architecture):

```
app                          — точка входа, склейка модулей
core/design                  — тема, цвета, типографика
core/network                 — общая DI-настройка сетевого стека
feature/quotes/domain        — доменные модели, use case, интерфейс репозитория
feature/quotes/data          — реализация репозитория котировок
feature/quotes/remote        — WebSocket-сессия, парсинг фреймов, DTO и мапперы
feature/quotes/presentation  — экран котировок на Compose, ViewModel, UI-модели
```

Зависимости между модулями идут сверху вниз: `presentation` → `domain` ← `data` → `remote`,
`app` собирает все фичи вместе через Koin-модули каждого слоя.

## Тестовое задание

Условие находится в [`docs/Тестовое_задание_версия_9_Серебро.pdf`](docs/Тестовое_задание_версия_9_Серебро.pdf).
