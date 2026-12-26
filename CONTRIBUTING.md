# Как работать над проектом вместе

Репозиторий: <https://github.com/AlikeOrk/create-addon-test>

Модель простая: **одна защищённая ветка `main` + короткие ветки под задачи + Pull Request (PR) с ревью**.
Долгоживущую `develop` не заводим: `main` всегда должна собираться и быть готовой к запуску.

## 1. Доступ

- Основные участники добавляются в репозиторий как **Collaborators** с ролью **Write**:
  Settings → Collaborators → Add people (нужен логин GitHub). После принятия приглашения можно
  пушить ветки в этот же репозиторий.
- Внешние участники могут **форкнуть** публичный репозиторий, сделать ветку в форке и открыть PR
  в `main` этого репозитория.
- Права администратора только у владельца. Напрямую пушить в `main` участники не могут:
  ветка защищена. У владельца остаётся аварийный обход на случай поломки.
- Токены и пароли не пересылаем даже своим: у каждого свой вход в GitHub.

## 2. Первый запуск

Что установить:

- **Git for Windows** — вместе с ним ставятся Git Credential Manager и обычно Git LFS
  (проверка: `git lfs version`);
- **Node.js LTS** — нужен для OpenCode и MCP;
- **OpenCode**;
- при желании **GitHub CLI** (`gh`).

Настроить своё имя и email в коммитах (один раз на компьютере):

```powershell
git config --global user.name "Ваше Имя"
git config --global user.email "ваш-github-email@example.com"
```

Лучше указать email из GitHub-аккаунта; приватный noreply-адрес есть в GitHub → Settings → Emails.

Клонировать репозиторий:

```powershell
git lfs install
git clone --recurse-submodules --shallow-submodules https://github.com/AlikeOrk/create-addon-test.git
cd create-addon-test
git lfs pull
```

- `--recurse-submodules` подтягивает справочник Create (`references/Create`).
- `--shallow-submodules` делает клон сабмодуля неглубоким.
- Если сабмодуль не скачался: `git submodule update --init --depth 1`.
- JDK 21 лежит в `tools/jdk-21` и хранится в **Git LFS** (~328 МБ). Без установленного Git LFS
  вместо файлов JDK будут маленькие текстовые указатели. Проверка:

```powershell
.\tools\jdk-21\bin\java.exe -version   # должно быть 21.x
git submodule status                   # строка references/Create без минуса в начале
```

Бесплатный лимит GitHub для LFS — 10 GiB storage и 10 GiB bandwidth в месяц на аккаунт владельца.
Один полный клон расходует ~328 МБ bandwidth, так что для небольшой команды запас большой.
Если JDK пока не нужен, можно клонировать без скачивания LFS:

```powershell
$env:GIT_LFS_SKIP_SMUDGE = '1'
git clone --recurse-submodules --shallow-submodules https://github.com/AlikeOrk/create-addon-test.git
Remove-Item Env:GIT_LFS_SKIP_SMUDGE
# позже, когда JDK понадобится:
git lfs pull
```

### Java и проверка окружения

Системная Java может быть другой версии, поэтому для сборки задаём `JAVA_HOME` на JDK из репозитория:

```powershell
$env:JAVA_HOME = "$PWD\tools\jdk-21"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
powershell -ExecutionPolicy Bypass -File scripts\check-env.ps1
```

В выводе `check-env.ps1` допустимы предупреждения про системную Java и `JAVA_HOME`, если локальный
JDK 21 и остальные пункты — `[ OK ]`.

### Вход в GitHub и OpenCode

- При первом `git push` Git Credential Manager сам откроет браузер и попросит войти в GitHub.
  После этого токен хранится в Windows Credential Manager — в файлы репозитория он не попадает.
- Альтернатива: `gh auth login`.
- OpenCode подхватывает скиллы из `.agents/skills/` автоматически, если запущен из корня проекта.
- `opencode.json` общий. MCP `github` берёт **ваш собственный** токен из Git Credential Manager;
  если он не видит токен — см. `docs/MCP.md`. `context7` в общем конфиге отключён; если у вас он
  работает, можно включить локально, но не коммитьте это изменение без договорённости.

## 3. Ежедневный цикл

### Начать задачу

```powershell
git switch main
git pull --ff-only
git submodule update --init --recursive
git switch -c feat/short-name
```

Ветка живёт 1–3 дня. Одна ветка = одна задача. Не смешивайте в ней две разные фичи.

### Поработать и закоммитить

```powershell
git status
git diff
```

Добавляйте только нужные файлы — **точечно**, без `git add -A` и `git add .`:

```powershell
git add path/to/file1 path/to/file2
git diff --cached --stat
git commit -m "feat(kinetics): add stress valve"
```

Перед push по возможности проверьте сборку/тесты (когда появится мод — `.\gradlew build` и т.п.),
а для изменений окружения — `scripts\check-env.ps1`.

### Отправить и открыть PR

```powershell
git push -u origin feat/short-name
```

Дальше на GitHub нажмите **Compare & pull request**: база — `main`, сравнение — ваша ветка.
Заполните шаблон PR, привяжите Issue (`Closes #12`) и запросите ревью (владелец запрашивается
автоматически через `CODEOWNERS`).

Если у вас нет прав Write (или вы внешний участник): сделайте **Fork** репозитория, работайте
в ветке форка и откройте PR из форка в `main` основного репозитория.

### Ревью и слияние

- Нужно **минимум одно одобрение** другого участника; разговоры в PR должны быть закрыты.
- Мерж — только **Squash** или **Rebase** (merge-коммиты отключены, история `main` линейная).
- После мержа ветка удаляется; задача закрывается автоматически, если в PR был `Closes #N`.

### После мержа

```powershell
git switch main
git pull --ff-only
git branch -d feat/short-name
```

Если `git push` в `main` отклонён — это защита ветки. Создайте ветку и отправьте изменения через PR.

### Имена веток

| Префикс | Для чего | Пример |
|---|---|---|
| `feat/` | новая функциональность | `feat/stress-valve` |
| `fix/` | исправление бага | `fix/recipe-crash` |
| `docs/` | документация | `docs/team-workflow` |
| `test/` | тесты и GameTests | `test/kinetic-block` |
| `refactor/` | рефакторинг без смены поведения | `refactor/recipe-types` |
| `chore/` | окружение, зависимости, конфиги | `chore/update-create-pin` |

Имя — короткое, латиницей, через дефис.

### Коммиты — Conventional Commits

Формат: `тип(область): краткое описание` (область необязательна).

- Типы: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`, `ci`.
- Описание можно писать по-русски; тип и область — по-английски.
- Примеры: `feat(kinetics): добавить стресс-клапан`, `fix(datagen): исправить генерацию рецептов`,
  `docs: описать командный процесс`.
- PR называется так же: при Squash-мерже его заголовок становится сообщением коммита в `main`.

### Правила PR

- 1 задача = 1 PR; старайтесь держать PR небольшим (удобно ревьюить за 15–30 минут).
- В описании: что и зачем, как проверено, `Closes #N`, скриншоты/видео для визуальных изменений.
- Не смешивайте переформатирование всего файла с изменением логики.
- Автор не мержит свой PR без одобрения другого участника; аварийный обход владельцем — только
  для срочного исправления `main`.
- Когда появится CI, зелёные проверки станут обязательными.

## 4. Что нельзя коммитить

`.gitignore` в репозитории нет намеренно: всё содержимое видят все. Поэтому перед каждым коммитом
проверяйте `git status` и `git diff --cached --stat` и добавляйте файлы только явными путями.

**Никогда не коммитим:**

- токены, пароли, `.env`, ключи (`*.pem`, `*.p12`, `*.jks`), `credentials.json` и любые локальные
  конфиги с секретами;
- логи и дампы;
- сборочный мусор: `.gradle/`, `build/`, `out/`, `run/`, `runs/`, `logs/`, `node_modules/`,
  `*.log`;
- файлы IDE и ОС: `.idea/`, `*.iml`, `.vscode/`, `Thumbs.db`, `desktop.ini`;
- временные и экспериментальные файлы, которые не должны попасть в историю.

**Не меняем без договорённости:**

- `tools/jdk-21/` — JDK в Git LFS, обновление тянет за собой сотни LFS-файлов;
- `tools/github-mcp-server/` — зафиксированная версия MCP-сервера;
- `references/Create/` — **только чтение**. Не редактируйте исходники Create и не обновляйте
  пин сабмодуля в обычных задачах; в апстрим Create изменения не отправляем.
  Если `git status` показывает `modified: references/Create (new commits)`, верните пин:
  `git submodule update --init --recursive`.

Если случайно добавили лишнее в индекс: `git restore --staged <путь>` (файл на диске останется).
Если секрет уже попал в коммит и был отправлен в GitHub — сразу отзовите токен
(GitHub → Settings → Developer settings → Personal access tokens) и сообщите команде; историю
чистим отдельно.

## 5. Git LFS и сабмодуль

- **LFS:** после клонирования проверьте `git lfs status` и размер `tools/jdk-21/lib/modules`
  (~134 МБ). Если вместо него маленький текстовый файл `version https://git-lfs.github.com/spec/v1`,
  выполните `git lfs install` и `git lfs pull`.
- Новые большие бинарники (больше ~50 МБ) добавляйте только после согласования с владельцем:
  LFS-квота общая на его аккаунт. Обычные jar-зависимости в репозиторий не кладём — их тянет Gradle.
- **Сабмодуль:** `references/Create` закреплён на конкретном коммите. После `git pull` полезно
  выполнить `git submodule update --init --recursive`, чтобы папка соответствовала пину.

## 6. Конфликты при слиянии

Если GitHub пишет, что PR конфликтует с `main`:

```powershell
git switch feat/my-branch
git fetch origin
git merge origin/main
```

Разрешите конфликты в файлах, затем:

```powershell
git add path/to/resolved-file
git commit
git push
```

Можно и через rebase (чуть чище история, но требует аккуратности):

```powershell
git fetch origin
git rebase origin/main
# разрешить конфликты, затем:
git add path/to/resolved-file
git rebase --continue
git push --force-with-lease
```

`--force-with-lease` допустим **только для своей feature-ветки**, никогда для `main`.
Если сомневаетесь — не форсируйте, позовите второго участника.

## 7. Задачи и релизы

- Задачу больше «поправить опечатку» сначала заводим **Issue** (шаблоны: «Идея или фича», «Баг»):
  что и зачем, критерии готовности. Назначьте себя исполнителем.
- Крупные этапы из `docs/PLAN.md` разбивайте на Issues в рамках этапа 2+; в PR указывайте
  `Closes #N`.
- Планировать удобно через GitHub Projects (доска Todo / In Progress / Review / Done) — по желанию.
- Ветка `main` всегда рабочая. Релизы позже: тег `v0.1.0`, `v0.2.0`, … и GitHub Release с jar и
  списком изменений; версия аддона — в `gradle.properties` после появления каркаса.

## 8. Что уже настроено в GitHub

- Публичный репозиторий, ветка по умолчанию `main`.
- `main` защищена: изменения только через PR, нужно 1 одобрение, разговоры закрыты, линейная
  история, force-push и удаление ветки запрещены. Владелец может обойти защиту в аварийной ситуации.
- Merge-коммиты отключены, разрешены Squash и Rebase; ветка после мержа удаляется автоматически.
- Шаблон PR, шаблоны Issues и `CODEOWNERS` (автозапрос ревью у `@AlikeOrk`).
- Участники с правом Write добавляются владельцем вручную по GitHub-логинам.
