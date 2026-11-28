<div align="center">
  <img src="assets/logo.png" alt="Логотип Open Piggy Bank" width="180" />
  <h1>Open Копилка</h1>
  <p>Простое и красивое Android-приложение-копилка на Kotlin, Jetpack Compose и Material 3 / Material You.</p>

  <p>
    <a href="README.md">English</a> · <a href="#возможности">Возможности</a> · <a href="#сборка">Сборка</a> · <a href="#структура-проекта">Структура</a>
  </p>
</div>

## Возможности

- **Учёт накоплений** — задавай текущую сумму в копилке и цель накопления.
- **Быстрое пополнение** — кнопки `+100 / +500 / +1000` или ввод произвольной суммы.
- **Прогресс к цели** — анимированный круг прогресса, процент, цель и оставшаяся сумма.
- **Напоминания** — ежедневное уведомление проверить копилку, время можно настроить.
- **Уведомления о пополнении** — после внесения суммы приходит уведомление с прогрессом к цели.
- **Переключение языка в приложении** — можно переключать **русский** и **английский** прямо в интерфейсе.
- **Material 3 / Material You** — современный Compose-интерфейс, динамические цвета на Android 12+ и поддержка тёмной темы.
- **Локальное хранение** — данные сохраняются локально через DataStore Preferences.

## Скриншоты

> После запуска приложения можно добавить скриншоты в папку `assets/` и вставить их сюда.

## Стек

- Kotlin
- Jetpack Compose
- Material 3 / Material You (Dynamic Color)
- DataStore Preferences
- WorkManager
- Android Notification API

## Сборка

### Требования

- Android Studio (желательно последняя стабильная версия)
- JDK 17
- Android SDK 35

### Локальный запуск

1. Открой проект `piggy-bank` в Android Studio.
2. Дождись завершения Gradle Sync.
3. Запусти конфигурацию `app` на устройстве или эмуляторе (Android 8.0+, `minSdk 26`).

### Сборка debug APK

```bash
./gradlew :app:assembleDebug
```

В Windows:

```powershell
.\gradlew :app:assembleDebug
```

APK будет здесь:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## GitHub Actions

В репозитории есть workflow `.github/workflows/build.yml`, который собирает debug APK и загружает его как artifact.

## Структура проекта

```text
app/src/main/java/com/example/piggybank/
├── MainActivity.kt                 # Точка входа, тема, разрешение уведомлений
├── data/
│   ├── PiggyBankRepository.kt      # Хранение в DataStore
│   └── PiggyBankState.kt           # Модель состояния
├── notifications/
│   ├── NotificationHelper.kt       # Каналы и тексты уведомлений
│   ├── ReminderScheduler.kt        # Планирование WorkManager
│   └── ReminderWorker.kt           # Ежедневное напоминание
└── ui/
    ├── AppStrings.kt               # Строки EN/RU внутри приложения
    ├── PiggyBankScreen.kt          # Основной Compose-экран
    ├── PiggyBankViewModel.kt       # Логика экрана
    └── theme/                      # Тема Material 3
```

## Разрешения

- `POST_NOTIFICATIONS` — для уведомлений о пополнении и ежедневных напоминаний на Android 13+.

## Лицензия

Проект предоставляется как есть. Добавь файл лицензии, если планируешь публичное распространение.
