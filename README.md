# Calc20

Плаваючий калькулятор для Android: вводить число й одразу показує 80% від нього.

## Вимоги
- Android Gradle Plugin 8.2.2
- Kotlin 1.9.22
- Gradle 8.5
- JDK 17
- compileSdk 34, minSdk 24, targetSdk 34

## Збірка
Відкрийте проєкт в Android Studio або виконайте:

```bash
./gradlew assembleDebug
```

Перший запуск завантажить Gradle 8.5. APK буде у:
`app/build/outputs/apk/debug/app-debug.apk`

## Дозвіл на плаваюче вікно
Після запуску застосунок запропонує відкрити системні налаштування спеціального дозволу «Показ поверх інших програм». Увімкніть його та поверніться до застосунку.

## GitHub Actions
Workflow `.github/workflows/build.yml` збирає APK на push, pull request або вручну через workflow_dispatch. Артефакт називається `app-debug`.

## XML namespace
У маніфесті використовується правильний Android namespace:
`xmlns:android="http://schemas.android.com/apk/res/android"`.
Значення `http://android.com` не є коректним namespace для Android XML.
