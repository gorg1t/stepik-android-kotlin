# Разработка Android-приложений на Kotlin — два практических задания курса

| | |
|---|---|
| Курс | [Разработка Android-приложений на Kotlin](https://stepik.org/course/4792) |
| Платформа | Stepik |
| Сертификат | [docs/stepik-certificate-4792.pdf](docs/stepik-certificate-4792.pdf), результат 100 %, «с отличием», 10.12.2026 |
| Прогресс | [docs/screenshots/progress.png](docs/screenshots/progress.png) |

## Что в репозитории

Один Gradle-проект с двумя независимыми приложениями (модулями):

| Модуль | Задание курса | Пояснение |
|---|---|---|
| [`tictactoe`](tictactoe) | [«Анализатор партий в крестики-нолики»](https://stepik.org/lesson/92261/step/8), раздел «Задачи для закрепления» | [docs/task1-tictactoe.md](docs/task1-tictactoe.md) |
| [`notifications`](notifications) | [«Обработка нажатий на уведомление»](https://stepik.org/lesson/198294/step/7), раздел «Android advanced» | [docs/task2-notifications.md](docs/task2-notifications.md) |

## Темы MAD, отработанные в курсе

- Kotlin для Android: функции, классы, коллекции, исключения, null-safety.
- Особенности мобильных платформ и архитектура Android: уровни системы, компоненты приложения, манифест, `minSdk`/`targetSdk`/`compileSdk`, сборка APK.
- Инструменты разработчика: Android Studio, эмулятор, Logcat, отладка.
- Пользовательский интерфейс: макеты (Linear, Relative, Constraint, Table, Grid), атрибуты View, единицы dp/sp, ресурсы и локализация, принципы мобильного UI/UX (зоны досягаемости, число действий пользователя).
- Элементы управления и события: кнопки, поля ввода, `TextWatcher`, диалоги, ProgressBar, жесты.
- Activity: жизненный цикл, Intent, переходы между экранами, передача данных.
- AdapterView: ListView, GridView, Spinner, адаптеры.
- Разрешения: обычные и опасные, запрос во время выполнения.
- Файловая система: чтение и запись во внешнее хранилище.
- Уведомления, PendingIntent, AlarmManager.
- Автоматическая проверка UI: Espresso-тесты.
- Публикация: release-сборка, цифровая подпись, Google Play Console.

## Задание 1. Анализатор партий в крестики-нолики

Поле 3×3 из девяти Spinner (`spinner11`…`spinner33` внутри `TableLayout`). В каждой клетке пользователь выбирает пусто, `0` или `X`, приложение сразу показывает статус позиции: `X won`, `0 won`, `Draw`, `Invalid` или пустую строку, если партия не закончена. Логика анализа вынесена в отдельный класс без зависимостей от Android и покрыта unit-тестами. Подробно: [docs/task1-tictactoe.md](docs/task1-tictactoe.md).

## Задание 2. Обработка нажатий на уведомление

По кнопке `send_notification` приложение публикует уведомление с заголовком `Title`. Нажатие на уведомление в системной шторке открывает `FinishActivity` с текстом `Success`. Реализованы канал уведомлений (Android 8+), запрос разрешения `POST_NOTIFICATIONS` (Android 13+) и неизменяемый `PendingIntent` (Android 12+). Подробно: [docs/task2-notifications.md](docs/task2-notifications.md).

## Как запустить

Нужно: Android Studio (Ladybug 2024.2 или новее), JDK 17+ (встроенный в Android Studio подходит), эмулятор или устройство с Android 7.0+ (API 24+). Для тестов рекомендуется эмулятор с API 34.

1. `File → Open…` → папка репозитория. Android Studio сама скачает Gradle 8.9 и зависимости.
2. Запустить приложение: выбрать конфигурацию `tictactoe` или `notifications` → Run.
3. Запустить тесты из терминала в корне проекта:

```bash
# unit-тесты логики крестиков-ноликов (JVM, без эмулятора)
./gradlew :tictactoe:testDebugUnitTest

# instrumented-тесты (нужен запущенный эмулятор или подключённое устройство)
./gradlew :tictactoe:connectedDebugAndroidTest
./gradlew :notifications:connectedDebugAndroidTest
```

HTML-отчёты появляются в `<модуль>/build/reports/tests/` (unit) и `<модуль>/build/reports/androidTests/connected/` (instrumented).

## Как подтверждён результат

1. Оба задания приняты на Stepik: [скриншот задания 1](docs/screenshots/task1-stepik.png), [скриншот задания 2](docs/screenshots/task2-stepik.png).
2. Проверки курсового чекера (Espresso-тесты из шаблона) перенесены в `androidTest` каждого модуля, для логики анализатора добавлены unit-тесты. Тесты прогнаны 11.12.2026 на эмуляторе Pixel 6, Android 14 (API 34), все прошли:

| Модуль | Тесты | Результат | Отчёт |
|---|---|---|---|
| `tictactoe` | unit, `GameAnalyzerTest` | 16 из 16 | [task1-unit-tests.png](docs/screenshots/task1-unit-tests.png) |
| `tictactoe` | instrumented, `MainActivityTest` | 7 из 7 | [task1-ui-tests.png](docs/screenshots/task1-ui-tests.png) |
| `notifications` | instrumented, `NotificationFlowTest` | 2 из 2 | [task2-ui-tests.png](docs/screenshots/task2-ui-tests.png) |

3. Скриншоты работы приложений на том же эмуляторе: [анализатор, позиция «X won»](docs/screenshots/task1-app.png), [уведомление в шторке](docs/screenshots/task2-notification.png), [экран после нажатия на уведомление](docs/screenshots/task2-finish.png).

## Отличия от шаблонов курса

Шаблоны курса 2018–2019 годов (Gradle 4.10, Android Gradle Plugin 3.x, Support Library, плагин `kotlin-android-extensions`) не собираются в актуальной Android Studio. Поэтому решения перенесены на современный стек: Gradle 8.9, AGP 8.7, Kotlin 2.0, AndroidX, ViewBinding, `targetSdk 35`. Идентификаторы элементов и тексты, которые проверяет курс, сохранены без изменений.
