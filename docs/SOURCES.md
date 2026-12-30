# Источники, версии и ссылки

Проверено 26 декабря 2026; дополнено 28 декабря 2026 (Curios, Accessories, зависимости 6.0.10).

## Базовая линия

| Компонент | Версия / требование | Откуда взято |
|---|---|---|
| Minecraft | 1.21.1 | `gradle.properties` Create и `neoforge.mods.toml` |
| NeoForge | `21.1.219+` | `META-INF/neoforge.mods.toml` в `create-1.21.1-6.0.10.jar` |
| Create (релиз) | **6.0.10+mc1.21.1** (Modrinth, опубликован 21.04.2026) | Modrinth API |
| Create (dev-ветка) | 6.0.11 (ветка `mc1.21.1/dev`, коммит от 18.12.2026) | сабмодуль `references/Create` |
| Java | 21 (Temurin 21.0.13.1+2 лежит в `tools/jdk-21`) | Adoptium API |
| Flywheel | `[1.0.0,2.0)` (в dev-ветке 1.0.7) | `neoforge.mods.toml` / `gradle.properties` |
| Ponder | `[1.0.82,)` (в dev-ветке 1.0.92) | `neoforge.mods.toml` / `gradle.properties` |
| Parchment | `2024.11.17` | `gradle.properties` dev-ветки |
| Registrate | `MC1.21-1.3.0+67` | `gradle.properties` dev-ветки |
| JEI (для интеграции) | `19.21.0.247` | `gradle.properties` dev-ветки |

Запасной (legacy) вариант: Minecraft 1.20.1 + Forge + Create `6.0.8` (Forge/NeoForge) + Java 17 —
**не поддерживается** (см. `CONCEPT.md` и `PLAN.md`). На Modrinth последний релиз для 1.21.1 —
`6.0.10+mc1.21.1` (NeoForge); для 1.20.1 — `mc1.20.1-6.0.8` (Forge/NeoForge, 02.11.2025).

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
- **Сеть и зеркала (28.12.2026):** `maven.neoforged.net` в этой сети отдаёт заголовки, но зависает
  на теле файлов, а `maven.theillusivec4.top` периодически не отвечает. В `build.gradle` оставлены
  официальные репозитории; для локальной проверки сборки использовано зеркало CreeperHost
  (`https://maven.creeperhost.net/`, проксирует `releases` NeoForged и Curios, но не `mojang-meta`).
  Метаданные `net.neoforged:minecraft-dependencies:1.21.1` сгенерированы официальным
  `NeoForged/GradleMinecraftDependencies` (Gradle 8.7, `-PminecraftVersion=1.21.1
  makeModuleMetadata`) и положены в локальный `~/.m2/repository`; на машинах с нормальным доступом
  к `maven.neoforged.net` ничего этого не требуется.

## Зависимости аддона (проверено 28.12.2026)

| Компонент | Версия / требование | Откуда взято |
|---|---|---|
| Create (аддон-зависимость) | `com.simibubi.create:create-1.21.1:6.0.10-281:slim`, репозиторий `https://maven.createmod.net` | Maven-каталог CreateMaven; `slim` — jar без встроенных библиотек |
| Библиотеки внутри Create 6.0.10 | Registrate `MC1.21-1.3.0+67`, Flywheel `1.0.6`, Ponder `1.0.82+mc1.21.1` | `META-INF/jarjar/metadata.json` в `create-1.21.1-6.0.10-281.jar` |
| Репозиторий Registrate | `https://maven.ithundxr.dev/snapshots` | `references/Create/build.gradle`; версия `MC1.21-1.3.0+67` есть в `maven-metadata.xml` |
| Curios API | `top.theillusivec4.curios:curios-neoforge:9.5.1+1.21.1`, репозиторий `https://maven.theillusivec4.top/` | POM/jar на Maven; Modrinth `curios` |
| Curios 9.5.1: требования | Minecraft `[1.21, 1.22)`, NeoForge `[21.1.60,)` | `META-INF/neoforge.mods.toml` в `curios-neoforge-9.5.1+1.21.1.jar` |
| Curios 9.6.1: требования | NeoForge `[21.1.265,)` — не подходит под базу 21.1.219 | `META-INF/neoforge.mods.toml` в `curios-neoforge-9.6.1+1.21.1.jar` |
| Curios: лицензия | LGPL-3.0-or-later | Modrinth / `gradle.properties` ветки `1.21.1` |
| Curios: исходники для справки | ветка `1.21.1`, коммит `6b122c8a7e2b514fd94197459ade11f19a0bfb09` (9.5.1) | `references/Curios` (read-only) |
| Curios: слоты | `data/<namespace>/curios/slots/<slot>.json`, `data/<namespace>/curios/entities/<file>.json`, теги предметов `data/curios/tags/item/<slot>.json` | Исходники Curios 1.21.1 (`neoforge/src/test/resources/...`) |
| Sable (Create Aeronautics), опционально | `modpack/sable-neoforge-1.21.1-2.0.7.jar` + вложенный `sable-companion-common-1.21.1-1.6.0.jar`, только `compileOnly`; в игре — `sable` `[2.0.0,)` | `META-INF/neoforge.mods.toml` и классы Sable 2.0.7: `ActiveSableCompanion.getContaining/projectOutOfSubLevel`, `SubLevelContainer.getContainer/getSubLevel(UUID)`, `SubLevel.logicalPose/isRemoved`, `Pose3dc.transformPosition/transformNormal`; `Level#clip` Sable патчит миксином `BlockGetterMixin` и возвращает локальные координаты под-уровня |
| CuriosDataProvider | `top.theillusivec4.curios.api.CuriosDataProvider` (артефакт `:api` или полный jar) | Исходники Curios 1.21.1 |
| Accessories (альтернатива) | `1.1.0-beta.54+1.21.1` NeoForge, требует `owo-lib` (`ccKDOlHs`), лицензия MIT | Modrinth API; не выбран |
| Create: пресс железного листа | `minecraft:iron_ingot` → `create:iron_sheet` (тип `create:pressing`) | `CreatePressingRecipeGen.java` в `references/Create` |

## Ссылки

- Create (исходники): https://github.com/Creators-of-Create/Create (ветка `mc1.21.1/dev`)
- Create (Modrinth): https://modrinth.com/mod/create
- Create 6.0.10 на Modrinth: https://modrinth.com/mod/create/version/6.0.10+mc1.21.1
- Minecraft Wiki: https://minecraft.wiki/
- NeoForge docs: https://docs.neoforged.net/
- NeoForge 1.21.1 docs: https://docs.neoforged.net/docs/1.21.1/
- Parchment mappings: https://parchmentmc.org/
- Adoptium Temurin 21: https://adoptium.net/temurin/releases/?version=21
- Curios API (исходники 1.21.1): https://github.com/TheIllusiveC4/Curios/tree/1.21.1
- Curios API (Modrinth): https://modrinth.com/mod/curios
- Curios API (Maven): https://maven.theillusivec4.top/
- Accessories (Modrinth): https://modrinth.com/mod/accessories
- owo-lib (Modrinth): https://modrinth.com/mod/owo-lib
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
