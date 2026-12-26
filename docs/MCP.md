# MCP-серверы в этом проекте

Конфигурация лежит в `opencode.json` (`mcp.servers`). Управление: команда `opencode mcp list` из папки проекта либо меню `/mcps` в OpenCode.

Текущий статус (проверено 26.12.2026): `✓ github connected`, `✓ playwright connected`, `○ context7 disabled`.

## 1. `github` — локальный GitHub MCP Server (read-only по умолчанию)

- Бинарник: `tools/github-mcp-server/github-mcp-server.exe` (v2.4.2, Windows x86_64, лежит в репозитории, MIT).
- Запуск: `node scripts/github-mcp.mjs` (обёртка).
- Авторизация: обёртка во время запуска вызывает `git credential fill` для `https://github.com` и передаёт токен серверу через переменную окружения `GITHUB_PERSONAL_ACCESS_TOKEN`. Токен **не хранится** в репозитории и не пишется в логи. Он уже сохранён в Git Credential Manager (Windows Credential Manager).
- Инструменты: `context,repos,issues,pull_requests,actions`.
- Безопасность: по умолчанию включён `--read-only`. Чтобы разрешить изменяющие инструменты (создание issue/PR и т.п.), запусти OpenCode с переменной `GITHUB_MCP_READ_ONLY=0`.
- Если токен в Credential Manager протух или отсутствует:
  1. Выполни `gh auth login` (или сохрани креды для `https://github.com` через Git Credential Manager).
  2. Либо задай переменную окружения `GITHUB_MCP_TOKEN` перед запуском OpenCode.
- Проверка: `opencode mcp list` должен показать `✓ github connected`.
- Проверка доступа отдельно: `node scripts\github-mcp.mjs --check` — берёт токен из Credential Manager и вызывает GitHub API `/user`, печатает логин, id и scopes токена (сам токен не выводится). Эту же проверку выполняет `scripts\check-env.ps1`.

## 2. `playwright` — браузерная автоматизация (локальный)

- Команда: `npx -y @playwright/mcp@latest` (пакет скачивается через npx при первом запуске, версия в кэше npm).
- Нужен для работы с сайтами, где мало статических страниц: Modrinth, CurseForge, вики, документация, скриншоты.
- Если браузер не стартует, установи его: `npx playwright install chromium` (или используй установленный Chrome).
- Первый запуск может занять больше времени (скачивание пакета); в `opencode mcp list` он может недолго висеть в `pending`.

## 3. `context7` — документация библиотек (отключён)

- URL: `https://mcp.context7.com/mcp`.
- С этой машины эндпоинт не отвечает (таймаут соединения), поэтому сервер помечен `"disabled": true`. Сайт `context7.com` при этом открывается.
- Когда сеть до `mcp.context7.com` заработает, убери `"disabled": true` из `opencode.json` и проверь `opencode mcp list`. API-ключ не обязателен; при необходимости передаётся заголовком `CONTEXT7_API_KEY={env:CONTEXT7_API_KEY}`.

## Чего здесь нет

- **Minecraft MCP** (управление живым клиентом/сервером): экспериментальные сторонние проекты, требуют мод в игре и открытый порт. Для разработки аддона на старте не нужны и не рекомендуются.
- **GitHub remote MCP** (`https://api.githubcopilot.com/mcp/`): заменён локальным сервером, чтобы не зависеть от OAuth-входа и работать с уже сохранённым токеном.

## Полезные команды

```powershell
# из папки C:\Users\AlikeOrk\Desktop\create-addon-test
opencode mcp list
opencode mcp add <name> --url <url>        # добавить remote-сервер в проект
opencode mcp add <name> -- <command...>    # добавить local-сервер
```

Изменения `opencode.json` применяются на лету (можно нажать `/reload` в TUI). Не запускай интерактивную авторизацию `opencode mcp auth` через скрытый shell — используй меню `/mcps` в OpenCode.
