# Источники, версии и ссылки

Проверено 26 декабря 2026.

## Базовая линия

| Компонент | Версия / требование | Откуда взято |
|---|---|---|
| Minecraft | 1.21.1 | `gradle.properties` Create и `neoforge.mods.toml` |
| NeoForge | `21.1.219+` | `META-INF/neoforge.mods.toml` в `create-1.21.1-6.0.10.jar` |
| Create (релиз) | **6.0.10+mc1.21.1** (Modrinth, опубликован 21.04.2026) | Modrinth API |
| Create (dev-ветка) | 6.0.11 (ветка `mc1.21.1/dev`, коммит от 18.12.2026) | локальный клон `references/Create` |
| Java | 21 (Temurin 21.0.13.1+2 лежит в `tools/jdk-21`) | Adoptium API |
| Flywheel | `[1.0.0,2.0)` (в dev-ветке 1.0.7) | `neoforge.mods.toml` / `gradle.properties` |
| Ponder | `[1.0.82,)` (в dev-ветке 1.0.92) | `neoforge.mods.toml` / `gradle.properties` |
| Parchment | `2024.11.17` | `gradle.properties` dev-ветки |
| Registrate | `MC1.21-1.3.0+67` | `gradle.properties` dev-ветки |
| JEI (для интеграции) | `19.21.0.247` | `gradle.properties` dev-ветки |

Запасной (legacy) вариант: Minecraft 1.20.1 + Forge + Create `6.0.8` (Forge/NeoForge) + Java 17.
На Modrinth последний релиз для 1.21.1 — `6.0.10+mc1.21.1` (NeoForge); для 1.20.1 — `mc1.20.1-6.0.8` (Forge/NeoForge, 02.11.2025).

## Сборка и зависимости Create (по `mc1.21.1/dev` и `create-1.21.1-6.0.10.jar`)

- Gradle-плагин Create: `net.neoforged.moddev` `2.0.141`; Gradle wrapper `8.14.3`; Java toolchain 21.
- Create 6.0.10 в `neoforge.mods.toml` требует: NeoForge `[21.1.219,)`, Minecraft `[1.21.1]`,
  Flywheel `[1.0.0,2.0)`, Ponder `[1.0.82,)`; среди опциональных ограничений — Sodium `[0.6.9,)`,
  Lithium `[0.14.7,)` и др.
- Официальный Maven Create: `https://maven.createmod.net` (Ponder, Flywheel, сам Create).
  На момент проверки в `com/simibubi/create/create-1.21.1/` есть сборка `6.0.10-281` с классификаторами
  `slim`, `sources`, `javadoc` (а также dev-сборки `6.0.11-*`). POM `6.0.10-281` ссылается на
  `net.createmod.ponder:ponder-neoforge`, Flywheel, JEI `19.21.0.247` и др.
- В коде Create подтверждены: `CreateRegistrate.create(String modid)`;
  `BlockStressValues.IMPACTS/CAPACITIES/RPM`, `getImpact`, `getCapacity`, `setGeneratorSpeed(int)`
  и `setGeneratorSpeed(int, boolean)`; `IHaveGoggleInformation` в `api/equipment/goggles/`;
  `BasinRecipe` (`content/processing/basin/`), `MechanicalCraftingRecipe` (`content/kinetics/crafter/`),
  `SequencedAssemblyRecipe` (`content/processing/sequenced/`).
- Лицензия Create (`LICENSE.md`): код — MIT; ассеты в `src/main/resources/assets/` — All Rights Reserved.
- `opencode mcp list` в этой папке: `github connected`, `playwright connected`, `context7 disabled`.
- Портативный JDK 21: Temurin `21.0.13.1+2`, SHA-256 архива сверен с Adoptium API
  (`bbebea1469996b276683c9299c227b294f85c847039c82633218186a4ad4fbf2`).

## Ссылки

- Create (исходники): https://github.com/Creators-of-Create/Create (ветка `mc1.21.1/dev`)
- Create (Modrinth): https://modrinth.com/mod/create
- Create 6.0.10 на Modrinth: https://modrinth.com/mod/create/version/6.0.10+mc1.21.1
- Minecraft Wiki: https://minecraft.wiki/
- NeoForge docs: https://docs.neoforged.net/
- NeoForge 1.21.1 docs: https://docs.neoforged.net/docs/1.21.1/
- Parchment mappings: https://parchmentmc.org/
- Adoptium Temurin 21: https://adoptium.net/temurin/releases/?version=21
- OpenCode docs: https://opencode.ai/docs/
- MCP (Model Context Protocol): https://modelcontextprotocol.io/
- GitHub MCP Server: https://github.com/github/github-mcp-server (используется v2.4.2)
- Playwright MCP: https://github.com/microsoft/playwright-mcp (пакет `@playwright/mcp`)
- Набор скиллов: https://github.com/Jahrome907/minecraft-agent-skills (`v2.6.1`, MIT)

## Что именно проверено в исходниках Create (`mc1.21.1/dev`)

- `gradle.properties`: `mod_version = 6.0.11`, `minecraft_version = 1.21.1`, `neo_version = 21.1.219`, `parchment_version = 2024.11.17`, `registrate_version = MC1.21-1.3.0+67`, `ponder_version = 1.0.92`, `flywheel_version = 1.0.7`, `jei_version = 19.21.0.247`.
- В `create-1.21.1-6.0.10.jar` (`META-INF/neoforge.mods.toml`): версия мода `6.0.10`, зависимости `neoforge [21.1.219,)`, `minecraft [1.21.1]`, `flywheel [1.0.0,2.0)`, `ponder [1.0.82,)`.
- Наличие ключевых классов/пакетов:
  - `com/simibubi/create/foundation/data/CreateRegistrate.java`
  - `com/simibubi/create/api/stress/BlockStressValues.java`
  - `com/simibubi/create/content/kinetics/base/{IRotate,KineticBlock,KineticBlockEntity,KineticBlockEntityRenderer,GeneratingKineticBlockEntity,RotatedPillarKineticBlock,DirectionalKineticBlock,HorizontalKineticBlock}.java`
  - `com/simibubi/create/content/processing/recipe/{ProcessingRecipe,StandardProcessingRecipe,ProcessingRecipeBuilder,ProcessingRecipeParams,ProcessingOutput,HeatCondition,ProcessingInventory}.java`
  - `com/simibubi/create/AllRecipeTypes.java`
  - `com/simibubi/create/api/data/recipe/{ProcessingRecipeGen,StandardProcessingRecipeGen,DatagenMod}.java`
  - `com/simibubi/create/infrastructure/data/CreateDatagen.java`
  - `com/simibubi/create/infrastructure/gametest/{CreateGameTests,CreateGameTestHelper}.java`
  - `com/simibubi/create/content/contraptions/Contraption.java`
  - `com/simibubi/create/api/equipment/goggles/IHaveGoggleInformation.java`
  - `com/simibubi/create/foundation/ponder/CreatePonderPlugin.java`
  - `com/simibubi/create/infrastructure/ponder/{AllCreatePonderScenes,AllCreatePonderTags}.java`

## Важное замечание об апстриме Create

В клоне `references/Create` лежит `AGENTS.md` с политикой «no LLM contributions»: Create не принимает вклад от ИИ. Мы не редактируем клон и не отправляем изменения в Create — используем его только для чтения API. Свой аддон пишем в отдельном репозитории.
