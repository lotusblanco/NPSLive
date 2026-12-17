# NPC Life (Minecraft 1.21.1 · Fabric · Java 21)

Автономная социальная и экономическая симуляция общества из 9 взрослых NPC (Элизабет и 8 мастеров-мужчин) в Верхнем мире Minecraft 1.21.1 без Незера, Энда и враждебных мобов.

## Основные модули

- `com.npclife.core` — роли, 8 профессий, типы операций (`OP-01..OP-06`), 3 уровня качества, профили 9 NPC.
- `com.npclife.economy` — пулы рецептов, 8-этапный жизненный цикл заказов `ProductionOrder`, склад `WH-001..009`, блокировка станций.
- `com.npclife.wardrobe` — 8 основных слотов + 5 групп аксессуаров, строгий валидатор последовательности слоёв, `TemporaryOutfitState`.
- `com.npclife.social` — пространственный чат (`/say` 16 блоков, `/whisper` 3 блока), 8-польная структура секретов.
- `com.npclife.config` & `com.npclife.llm` — асинхронный облачный шлюз OpenAI-compatible API (**Groq**, **OpenRouter**, кастомные провайдеры) с обработкой `429`, таймаутами, очередью, rate limiting, кэшем и безопасным отключением.

## Настройка LLM (без вшитых ключей)

1. Скопируйте `config/npclife-llm.example.json` в пользовательскую папку конфигурации Minecraft: `<minecraft>/config/npclife-llm.json` (файл исключён из Git через `.gitignore`).
2. Установите `"enabled": true`, выберите `"provider"` (`"groq"` или `"openrouter"`), проверьте `"base_url"`, `"model"` и вставьте ваш `"api_key"` (или задайте переменную окружения `NPCLIFE_LLM_API_KEY`).
3. При `"enabled": false` или временной недоступности провайдера все игровые системы и NPC продолжают работать в штатном режиме с локальным fallback.

## Сборка

Требуется **JDK 21** и доступ к Maven/Fabric репозиториям:

```powershell
gradle build
gradle test
```
