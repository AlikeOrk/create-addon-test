# create-addon-test — аддон ODM Gear (УПМ) для Create

Аддон к **Create** (Minecraft 1.21.1, NeoForge 21.1.219+, Create 6.0.10, Curios 9.5.1, Java 21),
который добавляет снаряжение УПМ из «Атаки титанов»: кожаные ремни, УПМ с коробами для лезвий,
рукоятки, баллон с газом, ручной насос и лезвия с прочностью.

**Статус:** этап 0 завершён (концепция зафиксирована в [`docs/CONCEPT.md`](docs/CONCEPT.md)),
этап 1 завершён — каркас проекта на NeoForge ModDevGradle с Create и Curios собран и проверен.
Этапы 2–4 реализованы: предметы, слоты Curios, рецепты и насос; ядро УПМ (крюки, полёт, газ, клинки,
серверный конфиг, сеть, keybinds); свои текстуры и модели 9 предметов, иконки слотов, графический HUD,
клиентский рендер тросов и наконечников, звуки и частицы, поза при удержании клинков. Этап 5 начат:
юнит-тесты (27) и 3 GameTest (регистрация, рецепты, компонент газа) проходят, сборка и датаген
успешны. Осталась ручная матрица проверок в игре (включая обновлённые тросы, звук, размотку и
клинки на скорости).

> `create-addon-test` — временное имя репозитория. Позже можно переименовать и репозиторий
> (GitHub сохранит редирект со старого адреса), и папку.

## С чего начать

1. [`docs/CONCEPT.md`](docs/CONCEPT.md) — идея, предметы, рецепты, управление, числа и критерии MVP.
2. [`docs/PLAN.md`](docs/PLAN.md) — план разработки (этапы 0–6), архитектура, Definition of Done, риски.
3. [`docs/SOURCES.md`](docs/SOURCES.md) — версии, ссылки и что именно проверено по исходникам Create и Curios.
4. [`docs/MCP.md`](docs/MCP.md) — какие MCP-серверы подключены, как они устроены и как их чинить.
5. [`CONTRIBUTING.md`](CONTRIBUTING.md) — как разрабатывать проект вместе через Git: доступ, прямой push в `main`, коммиты, конфликты, Git LFS и сабмодули.
6. [`AGENTS.md`](AGENTS.md) — правила для ИИ-агента в этой папке.

## Целевая база

| Компонент | Версия |
|---|---|
| Minecraft | **1.21.1** |
| Загрузчик | **NeoForge 21.1.219+** |
| Create | **6.0.10** (`6.0.10+mc1.21.1` на Modrinth) |
| Curios API | **9.5.1+1.21.1** (обязательная зависимость) |
| Java | **21** |

Запасной вариант 1.20.1/Forge не поддерживается (см. `docs/CONCEPT.md` и `docs/PLAN.md`).

Справочник Create (`references/Create`, git-сабмодуль) — ветка `mc1.21.1/dev` с версией `6.0.11`;
это справочник по API, а целевой релиз для аддона — **6.0.10**. Подробности в `docs/SOURCES.md`.

## Что лежит в папке

| Путь | Назначение |
|---|---|
| `docs/CONCEPT.md` | Концепция аддона ODM Gear: предметы, слоты, рецепты, управление, MVP |
| `src/`, `build.gradle`, `settings.gradle`, `gradle.properties`, `gradle/`, `gradlew*` | Каркас аддона (NeoForge ModDevGradle, Create + Curios), датаген и запуски |
| `LICENSE` | Лицензия кода аддона (MIT) |
| `.agents/skills/create-addon/` | Проектный скилл по разработке аддонов к Create (API, рецепты, кинетика, Ponder, подводные камни) |
| `.agents/skills/minecraft-*/` | 8 скиллов из [`Jahrome907/minecraft-agent-skills`](https://github.com/Jahrome907/minecraft-agent-skills) `v2.6.1` (MIT): modding, testing, datapack, resource-pack, world-generation, commands-scripting, ci-release, imagegen |
| `opencode.json` | Конфигурация OpenCode: MCP-серверы `github`, `playwright`, `context7` (отключён) |
| `scripts/github-mcp.mjs` | Обёртка запуска локального GitHub MCP Server с токеном из Git Credential Manager |
| `scripts/check-env.ps1` | Проверка окружения: Java 21, Node, Git, GitHub-доступ, MCP, наличие файлов набора |
| `scripts/build-mod.ps1` | Сборка jar аддона через `tools\jdk-21` и установка его в папку `mods` по параметру `-ModsDir` |
| `docs/PLAN.md` | Поэтапный план разработки и архитектурные правила |
| `docs/SOURCES.md` | Источники, версии и результаты проверки API Create |
| `docs/MCP.md` | Описание MCP-серверов и их диагностика |
| `AGENTS.md` | Инструкции для ИИ-агента (на русском) |
| `CONTRIBUTING.md` | Регламент командной работы: доступ, прямой push в `main`, коммиты, конфликты, LFS и сабмодуль |
| `.github/` | Шаблон PR, шаблоны Issue («Идея или фича», «Баг») и `CODEOWNERS` |
| `references/Create/` | Сабмодуль: публичный репозиторий Create, ветка `mc1.21.1/dev`, **только для чтения** |
| `references/Curios/` | Сабмодуль: исходники Curios API (ветка `1.21.1`, версия 9.5.1), **только для чтения** |
| `tools/jdk-21/` | Портативный Temurin JDK 21.0.13.1+2 (хранится в Git LFS) |
| `tools/github-mcp-server/` | GitHub MCP Server v2.4.2, Windows x86_64, MIT (обычные файлы в репозитории) |

## Быстрые команды

Из папки `C:\Users\AlikeOrk\Desktop\create-addon-test`:

```powershell
# Проверить окружение
powershell -ExecutionPolicy Bypass -File scripts\check-env.ps1

# Проверить MCP-серверы
opencode mcp list
# Ожидаемо: ✓ github connected, ✓ playwright connected, ○ context7 disabled

# Временно добавить JDK 21 в текущую сессию PowerShell
$env:JAVA_HOME = "$PWD\tools\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version

# Сборка аддона и датаген (из корня репозитория, с JAVA_HOME на tools\jdk-21)
.\gradlew.bat build
.\gradlew.bat runData
.\gradlew.bat runServer
.\gradlew.bat runClient
```

На этой машине в системе установлен JDK 25, поэтому для сборки мода на 1.21.1 нужен именно
JDK 21 (`JAVA_HOME` выше; Gradle использует toolchain 21). `build/`, `.gradle/`, `run/`, `logs/` —
рабочие каталоги, в git они не коммитятся (`.gitignore` в репозитории нет намеренно).

## Сборка и установка в игру

Готовый аддон — это один файл `build/libs/odm-<версия>.jar` (версия берётся из `mod_version`
в `gradle.properties`). Внутри уже все классы, рецепты, модели, текстуры и звуки аддона — в папку
`mods` кладётся только он. Create 6.0.10+ и Curios 9.5.1+1.21.1 должны быть установлены в игру
отдельно как обычные моды.

Сборка и установка одной командой (скрипт сам подставляет `JAVA_HOME` на `tools\jdk-21` и
запускает `gradlew.bat build` вместе с юнит-тестами):

```powershell
# только собрать jar -> build\libs\odm-0.1.0.jar
powershell -ExecutionPolicy Bypass -File scripts\build-mod.ps1

# собрать и заменить старый odm-*.jar в папке mods
powershell -ExecutionPolicy Bypass -File scripts\build-mod.ps1 -ModsDir "$env:APPDATA\.minecraft\versions\<название версии>\mods"
```

- `-SkipTests` — собрать без юнит-тестов (быстрее, например для черновой проверки в игре).
- После правок исходников достаточно снова запустить скрипт: прежний `odm-*.jar` в `mods`
  удаляется, новый копируется на его место; затем перезапустите Minecraft.
- Если менялись рецепты, модели, слоты, теги или переводы, сначала перегенерируйте данные:
  `.\gradlew.bat runData` (с `JAVA_HOME` на `tools\jdk-21`), затем соберите jar скриптом.
- Требования в игре: Minecraft 1.21.1, NeoForge 21.1.219+, Create 6.0.10+, Curios 9.5.1+1.21.1.

## MCP-серверы (кратко)

- `github` — локальный `github-mcp-server.exe` v2.4.2, запускается через `node scripts/github-mcp.mjs`.
  Токен берётся из Windows Credential Manager (`git credential fill`), в файлы не пишется.
  По умолчанию включён режим `--read-only`; для изменяющих инструментов запусти OpenCode с
  `GITHUB_MCP_READ_ONLY=0`.
- `playwright` — локальный `npx -y @playwright/mcp@latest` для браузерной автоматизации
  (Modrinth, вики, документация, скриншоты).
- `context7` — remote `https://mcp.context7.com/mcp`, **отключён**: с этой машины эндпоинт
  не отвечает (таймаут). Когда заработает — убрать `"disabled": true` в `opencode.json`.

Подробнее — в [`docs/MCP.md`](docs/MCP.md).

## Инструменты в репозитории и клонирование

`.gitignore` намеренно удалён: в репозитории лежит всё, что нужно для работы.

- **GitHub MCP Server** (`tools/github-mcp-server/`) — обычные файлы в git (MIT); работает сразу после клонирования.
- **JDK 21** (`tools/jdk-21/`) — Temurin 21.0.13.1+2, хранится в **Git LFS**: JDK занимает ~328 МБ,
  а файл `lib/modules` (134,6 МБ) превышает жёсткий лимит GitHub в 100 МБ на файл.
  После клонирования нужен установленный Git LFS: `git lfs install`, затем `git lfs pull`.
- **Create** (`references/Create/`) — **git-сабмодуль** на публичный апстрим
  `https://github.com/Creators-of-Create/Create.git` (ветка `mc1.21.1/dev`, коммит зафиксирован).
  Так репозиторий не перепубликует чужие ассеты Create (All Rights Reserved), а все могут открыть
  исходники по ссылке сабмодуля. Инициализация: `git submodule update --init --depth 1`.

Клонирование целиком:

```powershell
git lfs install
git clone --recurse-submodules https://github.com/AlikeOrk/create-addon-test.git
cd create-addon-test
git lfs pull
```

Если JDK 21 не нужен, можно клонировать без LFS (`GIT_LFS_SKIP_SMUDGE=1 git clone ...`).
Токены и секреты в репозиторий не добавляются, несмотря на отсутствие `.gitignore`.

## Скиллы и лицензии

- Скиллы `minecraft-*` — из `Jahrome907/minecraft-agent-skills` `v2.6.1`, лицензия MIT
  (`.agents/skills/LICENSE-minecraft-agent-skills.txt`).
- Скилл `create-addon` — локальный, написан под этот проект.
- Исходники Create: код — MIT, ассеты (`src/main/resources/assets/`) — All Rights Reserved.
  Код можно использовать с соблюдением MIT; ассеты Create копировать в аддон нельзя.
- Лицензия аддона — MIT (`LICENSE`), зафиксирована на этапе 0. В апстрим Create изменения не
  отправляются: у Create действует политика «no LLM contributions», а `references/Create`
  используется только для чтения.

## Командная работа

- Основная модель — **прямые коммиты и push в `main`**: Pull Request, ревью и одобрения
  не обязательны. Для крупных или рискованных изменений можно по желанию завести ветку и PR.
- Друзья добавляются владельцем в Settings → Collaborators → Add people с ролью **Write**
  и пушат в `main` напрямую. Внешние участники могут форкнуть публичный репозиторий и открыть
  PR из форка.
- На `main` осталась только минимальная защита: запрещены force-push и удаление ветки.
  Полные правила и команды — в [`CONTRIBUTING.md`](CONTRIBUTING.md); шаблоны PR и Issue лежат
  в `.github/` (нужны, только если вы решили открыть PR или Issue).

## Предметы, слоты и рецепты

Полный комплект УПМ: 3 ремня (`chest_harness`, `waist_belt`, `leg_straps`) и `gear` в слотах Curios
(`odm_belt_chest`, `odm_belt_waist`, `odm_belt_legs`, `odm_gear`), баллон `gas_canister` в слоте
`odm_gas`, левая рукоятка `left_handle` в левой (offhand) руке и правая `right_handle` в основной руке.

| Предмет | Рецепт |
|---|---|
| Грудной ремень (`chest_harness`) | `L L` / `NGN` / `L L` (`L` — кожа, `N` — нить, `G` — железный слиток) |
| Поясной ремень (`waist_belt`) | `LGL` / ` N ` |
| Ножные ремни (`leg_straps`) | `L L` / `NUN` / ` L ` (`U` — железный самородок) |
| Правая рукоятка (`right_handle`) | `L ` / `HU` (`H` — вал Create) |
| Левая рукоятка (`left_handle`) | ` L` / `UH` |
| УПМ (`gear`) | `IAI` / `HCH` / `L L` (`I` — железный лист Create, `A` — андезитовый сплав, `C` — шестерня Create) |
| Баллон (`gas_canister`) | `ILI` / ` A ` (`I` — железный лист Create, `A` — андезитовый сплав) |
| Ручной насос (`hand_pump`) | ` G ` / `GHG` / ` L ` (`G` — железный слиток, `H` — вал Create) |
| Лезвие (`blade`) | Пресс Create: 1 `create:iron_sheet` → 4 `odm:blade` (JEI показывает штатно через Create) |

Лезвия стакаются до 4, прочность 10 использований, урон 12, чинятся `create:iron_sheet`.
Клинки наносят урон только в полёте при скорости не ниже `blades.minAttackSpeed` (по умолчанию
0.6 бл/тик). При скорости не ниже `blades.blockBreakSpeed` (1.5 бл/тик) они ломают блоки на своём
пути с твёрдостью не выше `blades.breakMaxHardness` (10), расходуя по 1 прочности за блок
(не более 8 блоков за тик).

## Управление и HUD

| Действие | По умолчанию |
|---|---|
| Левый / правый крюк (переключение) | ЛКМ / ПКМ при полном комплекте |
| Импульс вперёд / влево / вправо (удержание) | `Shift` / `Z` / `C` |
| Подмотка к крюкам (удержание) | `Space` |
| Размотка троса (удержание, без газа) | `Ё` (физическая клавиша `` ` ``/`~`) |
| Клинки (удержание) | `R` |
| Отпустить все крюки | `V` |

Все клавиши, кроме ЛКМ/ПКМ, переназначаются в настройках. Удержание ПКМ с насосом в руке, когда
баллон не полон, заправляет баллон вместо выстрела правым крюком.

При двух зацепах тросы укорачиваются пропорционально и делят общую скорость подмотки; тяга
направлена к середине между крюками независимо от их порядка и длины. Подмотка останавливается,
когда игрок доходит до середины (или до минимальной длины троса для одного крюка).

Графический HUD в правом нижнем углу показывает: иконку баллона и полосу газа, счётчик лезвий,
лампы крюков `L`/`R` (подсвечены при зацепе) и иконку УПМ (затемнена, если комплект неполный).

Размотка (`Ё`) медленно удлиняет тросы (до `hookBreakDistance`), газ не тратит; при одновременном
удержании подмотки и размотки действует подмотка (если хватает газа).

Тросы выходят из боковых краёв таза игрока (левый крюк — из левого, правый — из правого),
рисуются яркой лентой, повёрнутой к камере, а наконечники крюков выступают из поверхности
объёмными штырями с перекладинами. Надетые ремни, портупея и ножные ремни отображаются на модели
игрока плоским слоем по UV скина поверх всех слоёв (включая внешний слой), а УПМ (скруглённый
блок с баком на спине) и деревянные короба для лезвий — объёмной 3D-моделью на поясе и бёдрах;
короба толще и наклонены назад в боковой плоскости. При удержании `R` персонаж поднимает руки с
извлечёнными клинками. Звуки: выстрел крюком, газовый импульс (3 длинных разных варианта по 2.6 с, приглушённая
громкость), активация подмотки тросов, извлечение клинков, насос; звуки игрока воспроизводятся из
точки перед ним, чтобы не уходили в один канал.
Частицы: облако при выстреле/импульсе, искры при попадании крюка, след клинков.

## Конфиг

Серверный конфиг: `run/config/odm-server.toml` в dev-запуске (`runServer`/`runClient`) или
`config/odm-server.toml` в каталоге установленной игры/сервера. Все значения читаются на сервере;
клиент получает ёмкость баллона, объём заправки и состояние УПМ по сети. После правки файла
перезапустите мир/сервер.

| Секция | Ключи (по умолчанию) |
|---|---|
| `hooks` | `hookRange` 28.0, `hookBreakDistance` 40.0, `hookShotCost` 15 |
| `movement` | `forwardAcceleration` 0.16, `sideAcceleration` 0.12, `reelAcceleration` 0.22, `reelRetractSpeed` 0.3, `ropeStiffness` 0.15, `ropeMaxPull` 0.35, `maxSpeed` 2.5, `minRopeLength` 1.5, `payoutSpeed` 0.06 |
| `gas` | `capacity` 1000, `pumpPerUse` 250, `forwardGasPerTick` 2, `sideGasPerTick` 2, `reelGasPerTick` 1 |
| корень | `fallGraceTicks` 40, `creativeConsumesResources` false |
| `blades` | `bladeDamage` 12.0, `bladeReach` 3.0, `minAttackSpeed` 0.6, `blockBreakSpeed` 1.5, `breakMaxHardness` 10.0, `hitMargin` 0.25, `searchMargin` 1.5, `bladeCooldownTicks` 10, `pvpEnabled` true |

`hooks.hookRange` — максимальная длина заброса якоря; `movement.forwardAcceleration` и
`movement.sideAcceleration` — сила импульса вперёд и вбок. `minRopeLength` — минимальная длина
троса при выстреле и подмотке; `payoutSpeed` — скорость размотки в блоках за тик. `capacity` ограничена сверху 10000 (формат data component); `pumpPerUse`
ограничивается ёмкостью. `minAttackSpeed`/`blockBreakSpeed` — пороги скорости в блоках за тик для
урона и разрушения блоков клинками (скорость считается по фактическому перемещению игрока на
сервере; телепорты игнорируются); `breakMaxHardness` — максимальная твёрдость разрушаемых блоков.
`hitMargin` — запас хитбокса цели, `searchMargin` — дополнительный радиус поиска целей клинками.

## Следующий шаг

Этап 5 начат: 27 юнит-тестов и 3 GameTest проходят. Осталась ручная матрица этапа 5 из
`docs/PLAN.md` (новый/существующий мир, перезаход, чанки с якорем, `/reload`, два клиента, смерть,
портал, снятие снаряжения, PvP, creative/survival) и проверка обновлений: размотка `Ё`, тросы и
выступающие крюки, длинный звук импульса, урон/разрушение блоков клинками на скорости.
