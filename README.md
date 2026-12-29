# create-addon-test — аддон ODM Gear (УПМ) для Create

Аддон к **Create** (Minecraft 1.21.1, NeoForge 21.1.219+, Create 6.0.10, Curios 9.5.1, Java 21),
который добавляет снаряжение УПМ из «Атаки титанов»: кожаные ремни, УПМ с коробами для лезвий,
рукоятки, баллон с газом, ручной насос и лезвия с прочностью.

**Статус:** этап 0 завершён (концепция зафиксирована в [`docs/CONCEPT.md`](docs/CONCEPT.md)),
этап 1 завершён — каркас проекта на NeoForge ModDevGradle с Create и Curios собран и проверен.
Этап 2 реализован (предметы, слоты Curios, рецепты, насос). Этап 3 (ядро УПМ: крюки, полёт, газ,
клинки, серверный конфиг, сеть, keybinds) также реализован: сборка, датаген, юнит-тесты (17),
запуск сервера и старт клиента проверены. Осталась ручная проверка этапов 2–3 в игре; следующий
шаг — она и затем этап 4 (полировка и ассеты).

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

## Управление и конфиг (этап 3)

| Действие | По умолчанию |
|---|---|
| Левый / правый крюк (переключение) | ЛКМ / ПКМ при полном комплекте |
| Импульс вперёд / влево / вправо (удержание) | `Space` / `Z` / `C` |
| Подмотка к крюкам (удержание) | `Shift` |
| Клинки (удержание) | `R` |
| Отпустить все крюки | `V` |

Числа (дальность крюка 28, порог обрыва 40, стоимость выстрела 15 газа, ускорения, расход газа,
лимит скорости 2.5 бл/тик, урон/дальность/кулдаун лезвий, PvP, расход в creative) задаются в
серверном конфиге `config/odm-server.toml`.

## Следующий шаг

Этапы 2–3 из `docs/PLAN.md` реализованы. Осталась ручная проверка в клиенте (и по возможности на
выделенном сервере): крюки, полёт и подмотка, льгота от падения, клинки и расход прочности, HUD,
синхронизация газа, выходы из состояния. После неё — этап 4 (текстуры/модели, рендер тросов,
звуки, анимации, баланс).
