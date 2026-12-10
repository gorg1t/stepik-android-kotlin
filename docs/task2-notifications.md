# Задание 2. Обработка нажатий на уведомление

Задание курса: [stepik.org/lesson/198294/step/7](https://stepik.org/lesson/198294/step/7), модуль [`notifications`](../notifications).

## Какую задачу решает

Приложение показывает системное уведомление и по нажатию на него открывает нужный экран. Так работают уведомления о новом сообщении, статусе заказа или напоминании: пользователь нажимает на уведомление и попадает сразу на нужный экран приложения.

Требования задания:

- `MainActivity` с кнопкой `send_notification`, по нажатию отправляется уведомление с заголовком `Title`;
- нажатие на уведомление открывает `FinishActivity` с `TextView` `result_text` и текстом `Success`.

## Как устроено

[`NotificationHelper.kt`](../notifications/src/main/java/com/example/mad/notifications/NotificationHelper.kt) собирает в одном месте всё, что относится к уведомлению:

- **Канал** (`createChannel`). С Android 8.0 уведомление без канала не показывается. Канал создаётся при старте `MainActivity`, повторное создание с тем же id безопасно. Используется `NotificationChannelCompat`, который на старых версиях ничего не делает.
- **Проверка возможности показа** (`canPostNotifications`). С Android 13 нужно runtime-разрешение `POST_NOTIFICATIONS`. Кроме того, пользователь мог отключить уведомления в настройках, это проверяет `areNotificationsEnabled()`.
- **Сборка** (`buildNotification`). `NotificationCompat.Builder` с иконкой, заголовком `Title`, текстом и `setAutoCancel(true)`, чтобы уведомление исчезало после нажатия. Действие по нажатию — `PendingIntent.getActivity(...)` с явным `Intent` на `FinishActivity`. `PendingIntent` нужен, потому что Intent выполнит система (шторка) позже, но от имени нашего приложения. Флаг `FLAG_IMMUTABLE` обязателен с Android 12: другие приложения не смогут подменить содержимое Intent.
- **Показ** (`show`). `NotificationManagerCompat.notify(id, notification)` с обработкой `SecurityException` на случай, если разрешение отозвали между проверкой и вызовом.

[`MainActivity.kt`](../notifications/src/main/java/com/example/mad/notifications/MainActivity.kt): по нажатию кнопки, если на Android 13+ разрешения ещё нет, оно запрашивается через Activity Result API (`registerForActivityResult(RequestPermission())`). После согласия уведомление отправляется, после отказа показывается Toast. Если разрешение уже есть или версия Android ниже 13, уведомление отправляется сразу.

[`FinishActivity.kt`](../notifications/src/main/java/com/example/mad/notifications/FinishActivity.kt) только показывает результат. В [манифесте](../notifications/src/main/AndroidManifest.xml) она объявлена с `exported="false"`: запустить её может только наше приложение (через свой `PendingIntent`), посторонние приложения — нет. `parentActivityName` задаёт возврат на `MainActivity`.

## Как проверен результат

1. **Stepik.** Решение задания принято ([скриншот](screenshots/task2-stepik.png)).
2. **Instrumented-тесты** — [`NotificationFlowTest.kt`](../notifications/src/androidTest/java/com/example/mad/notifications/NotificationFlowTest.kt), на эмуляторе (`./gradlew :notifications:connectedDebugAndroidTest`). Результат на эмуляторе Pixel 6, Android 14: 2 из 2 ([отчёт](screenshots/task2-ui-tests.png)). Перед тестом на Android 13+ разрешение `POST_NOTIFICATIONS` выдаётся программно, чтобы результат не зависел от системного диалога.
   - `buttonPostsNotificationWithTitle`: Espresso нажимает кнопку, тест через `NotificationManager.getActiveNotifications()` убеждается, что уведомление опубликовано, заголовок равен `Title` и задано действие по нажатию.
   - `clickOnNotificationOpensFinishActivity`: сценарий из чекера курса. UI Automator открывает системную шторку, находит уведомление по тексту `Title` и нажимает на него, затем Espresso проверяет, что открылся экран с `result_text` = `Success`. UI Automator нужен, потому что шторка — часть системного интерфейса, вне процесса приложения, и Espresso до неё не дотягивается.

Работа приложения: [уведомление в шторке](screenshots/task2-notification.png), [экран после нажатия](screenshots/task2-finish.png).
