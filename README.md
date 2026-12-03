# Командный итоговый проект "Aston Car Sorter"

Проект реализован в виде десктопного приложения с помощью JavaFX и собран через Maven.

## Установка зависимостей

Для быстрой и простой установки необходимых зависимостей используется [mise](https://mise.jdx.dev/).

Все зависимости зафиксированы в `mise.toml`:

- Temurin 25
- Maven 3.10

```bash
mise install
```

При переходе в директорию проекта, mise автоматически активирует указанные версии и устанавливает `JAVA_HOME`. Если mise не установлен, можете установить зависимости вручную.

После установки может потребоваться настройка среды разработки, например, указать путь до Java SDK. Узнать полный путь можно следующей командой:

```bash
mise where java@temurin-25
```

JavaFX загружается через Maven, отдельная установка SDK не требуется.

## Сборка проекта

```bash
mvn clean package
```

## Запуск

```bash
mvn javafx:run
```

## Тесты

```bash
mvn test
```

Запуск точечного теста для класса:

```bash
mvn test -Dtest=ClassNameTest
```

## Форматирование кода

Java-код форматируется [Palantir Java Format](https://github.com/palantir/palantir-java-format) через плагин Spotless. Перед коммитом выполните:

```bash
mvn spotless:apply
```

Проверка форматирования запускается автоматически с командой полной проверки сборки:

```bash
mvn verify
```

Неотформатированный код ломает сборку. Отдельно проверить можно командой:

```bash
mvn spotless:check
```

Базовые настройки редактора (кодировка, отступы, переводы строк) заданы в `.editorconfig`. В VS Code для этого нужно расширение EditorConfig for VS Code, в IntelliJ IDEA поддержка встроена.

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`) запускает `mvn verify` (сборка, тесты и проверка форматирования) на каждый pull request и push в `main`.

Результаты тестов выводятся таблицей в Summary запуска, упавшие тесты отмечаются аннотациями в коде прямо в pull request. Если сборка упала, полные отчёты Surefire можно скачать из артефакта `surefire-reports` на странице запуска (хранится 7 дней).

## Релизы

Версионирование и релизы автоматизированы через [release-please](https://github.com/googleapis/release-please) (`.github/workflows/release-please.yml`).

### Как это работает

1. Коммиты в `main` по [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:`, `perf:`, `refactor:`) накапливаются.
2. Release Please автоматически открывает pull request с обновлённой версией в `pom.xml` и сгенерированным `CHANGELOG.md`.
3. После мержа этого PR создаётся тег и GitHub Release, а в него загружаются:
    - `aston-car-sorter-<версия>.jar` — модульный JAR
    - `aston-car-sorter-<версия>-linux-x64.tar.gz` — самодостаточный runtime-образ (JRE + JavaFX + приложение, сборка через `jlink`)

## Обновление зависимостей и плагинов

Dependabot (`.github/dependabot.yml`) раз в неделю проверяет Maven-зависимости, плагины и версии GitHub Actions и открывает pull request с обновлениями. Минорные и патч-обновления объединяются в один PR, мажорные приходят отдельно.

Проверить обновления можно вручную (pre-release версии вроде `-beta`, `-M1`, `-ea` игнорируются).

Вывести обновления `<properties>`:

```bash
mvn versions:display-property-updates
```

Вывести обновления `<dependencies>`:

```bash
mvn versions:display-dependency-updates
```

Вывести обновления `<plugins>`:

```bash
mvn versions:display-plugin-updates
```

Версии, вынесенные в `<properties>` (JavaFX, JUnit, Palantir), обновляются командой:

```bash
mvn versions:update-properties
```

Версии зависимостей и плагинов обновляются вручную в `pom.xml`. После любого обновления выполните `mvn clean verify`.

## Дебаг режим в VS Code

Для запуска необходимо расширение Oracle Java («Java+» debugger). Запуск дебаг режима клавишей `F5`. Файл `nbactions.xml` обеспечивает запуск через `javafx:run`, благодаря чему JavaFX корректно подключается через module path.
