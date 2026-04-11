# AN SDK Android Demo

Минимальное приложение, демонстрирующее работу [an-sdk-android](https://github.com/AntiNude/an-sdk-android) v0.1 (mock).

## Что показывает

- Подключение SDK через JitPack (`com.github.AntiNude:an-sdk-android:0.1.0`).
- Одна Compose-Activity: поле ввода, переключатель `stream`/`once`, кнопка Send и поле ответа.
- Два режима вызова: `ANClient.send(prompt)` (suspend) и `ANClient.stream(prompt)` (Flow).

## Запуск

1. Открыть проект в Android Studio (Hedgehog или новее).
2. Дождаться синхронизации Gradle — JitPack подтянет SDK.
3. Запустить на эмуляторе или устройстве (minSdk 24).

## Структура

- `app/` — приложение
- `app/src/main/java/com/antinude/demo/MainActivity.kt` — весь UI
