# stils client (Minecraft 1.21.11 / Fabric)

## Сборка `.jar` через Gradle Wrapper
1. Убедись, что установлен **JDK 21**.
2. Выполни команду в корне проекта:
   - Linux / macOS: `./gradlew build`
   - Windows: `gradlew.bat build`
3. Готовый мод появится в `build/libs/stils-client-1.0.0.jar`. Помести его в `.minecraft/mods/` вместе с **Fabric API** для `1.21.11`.

## Управление
- **Right Shift** — открыть/закрыть **Liquid Glass ClickGUI** (настройки сохраняются автоматически при закрытии в `config/stils-config.json`).
