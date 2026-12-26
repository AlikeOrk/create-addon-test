# create-addon-test — стартовый набор для аддона к Create

Рабочая папка-«стартер» для будущего крупного аддона к **Create** (Minecraft Java Edition).
Каркас самого мода здесь намеренно ещё не создан: сначала собраны окружение, скиллы, MCP-серверы,
исходники для справки и план. Проект появится на этапе 1 после выбора концепции.

> `create-addon-test` — временное тестовое имя. Позже можно переименовать и репозиторий
> (GitHub сохранит редирект со старого адреса), и папку.

## С чего начать

1. [`docs/PLAN.md`](docs/PLAN.md) — план разработки (этапы 0–6), архитектура, Definition of Done, риски.
2. [`docs/SOURCES.md`](docs/SOURCES.md) — версии, ссылки и что именно проверено по исходникам Create.
3. [`docs/MCP.md`](docs/MCP.md) — какие MCP-серверы подключены, как они устроены и как их чинить.
4. [`CONTRIBUTING.md`](CONTRIBUTING.md) — как разрабатывать проект вместе через Git: доступ, прямой push в `main`, коммиты, конфликты, Git LFS и сабмодуль.
5. [`AGENTS.md`](AGENTS.md) — правила для ИИ-агента в этой папке.

## Целевая база

| Компонент | Основной вариант | Запасной |
|---|---|---|
| Minecraft | **1.21.1** | 1.20.1 |
| Загрузчик | **NeoForge 21.1.219+** | Forge |
| Create | **6.0.10** (`6.0.10+mc1.21.1` на Modrinth) | 6.0.8 |
| Java | **21** | 17 |

Справочник Create (`references/Create`, git-сабмодуль) — ветка `mc1.21.1/dev` с версией `6.0.11`;
это справочник по API, а целевой релиз для аддона — **6.0.10**. Подробности в `docs/SOURCES.md`.

## Что лежит в папке

| Путь | Назначение |
|---|---|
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
```

На этой машине в системе установлен JDK 25, поэтому для сборки мода на 1.21.1 нужен именно
JDK 21 (`JAVA_HOME` выше или `org.gradle.java.home` в `gradle.properties` проекта).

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
- Лицензию самого аддона выбрать на этапе 0. В апстрим Create изменения не отправляются:
  у Create действует политика «no LLM contributions», а `references/Create` используется только для чтения.

## Командная работа

- Основная модель — **прямые коммиты и push в `main`**: Pull Request, ревью и одобрения
  не обязательны. Для крупных или рискованных изменений можно по желанию завести ветку и PR.
- Друзья добавляются владельцем в Settings → Collaborators → Add people с ролью **Write**
  и пушат в `main` напрямую. Внешние участники могут форкнуть публичный репозиторий и открыть
  PR из форка.
- На `main` осталась только минимальная защита: запрещены force-push и удаление ветки.
  Полные правила и команды — в [`CONTRIBUTING.md`](CONTRIBUTING.md); шаблоны PR и Issue лежат
  в `.github/` (нужны, только если вы решили открыть PR или Issue).

## Следующий шаг

Описать идею аддона (что игрок делает, какой основной цикл, что входит в MVP). После этого
выполняется этап 0 из `docs/PLAN.md`, и только затем создаётся каркас мода.
