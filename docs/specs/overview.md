# ТЗ: зависимости пакетов: модуль, сборка и `ArchitectureTest`

Диаграмма: [`overview.puml`](../diagrams/src/overview.puml).

Требования: НФТ-7, НФТ-8 из [requirements.md](requirements.md).

Задание охватывает все пакеты: оно закрепляет правила зависимостей из [описания архитектуры](../README.md#пакеты-и-слои).

## Назначение

Закрепить разрешённые зависимости между пакетами: модуль JPMS, тестовая зависимость ArchUnit и тест, который проверяет правила при каждой сборке.

## Состав

| Класс или файл     | Вид          | Ответственность               |
| :----------------- | :----------- | :---------------------------- |
| `module-info.java` | модуль JPMS  | Зависимости модуля от JavaFX  |
| `pom.xml`          | сборка Maven | Тестовая зависимость ArchUnit |
| `ArchitectureTest` | тест JUnit   | Правила зависимостей пакетов  |

## `module-info.java`

Модуль `com.aston.carsorter`:

- `requires transitive javafx.graphics`;
- `requires javafx.controls`;
- `requires javafx.fxml`;
- `opens com.aston.carsorter.ui to javafx.fxml`;
- `exports com.aston.carsorter`.

Других модулей JDK, например `jdk.random`, приложение не требует.

## `pom.xml`

Тестовая зависимость `com.tngtech.archunit:archunit`, версия в свойстве `archunit.version` (1.5.1).

## `ArchitectureTest`

`class ArchitectureTest` в тестах, пакет `com.aston.carsorter`.

### Методы

Каждое правило - отдельный тест. Проверяются все классы приложения.

| Правило                                   | Формулировка ArchUnit                                                                                                            |
| :---------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------- |
| `collection` только от JDK                | `classes()…resideInAPackage("..collection..").should().onlyDependOnClassesThat().resideInAnyPackage("java..", "..collection..")` |
| `sorting` от JDK и `collection`           | то же с `java..`, `..collection..`, `..sorting..`                                                                                |
| `counting` от JDK и `collection`          | то же с `java..`, `..collection..`, `..counting..`                                                                               |
| `domain` только от JDK                    | то же с `java..`, `..domain..`                                                                                                   |
| Сущности не знают друг о друге            | `noClasses()` из `domain.car` не зависят от `domain.user`, и наоборот                                                            |
| Порты только от JDK                       | `application.port` - `java..` и сам пакет                                                                                        |
| `application` без `infrastructure` и `ui` | `noClasses()` из `application` не зависят от `infrastructure`, `ui`, `javafx..`                                                  |
| `infrastructure` без `ui`                 | `noClasses()` из `infrastructure` не зависят от `ui`, `javafx..`                                                                 |
| `ui` без `infrastructure`                 | `noClasses()` из `ui` не зависят от `infrastructure`                                                                             |

## Рекомендации по реализации

- **Импорт классов.** Один раз в `@BeforeAll` в статическое поле `JavaClasses classes`, из каталога, где лежит `App.class`: `new ClassFileImporter().importPath(Path.of(App.class.getProtectionDomain().getCodeSource().getLocation().toURI()))`. Поиск по пакету через загрузчик классов ненадёжен при запуске тестов на module path.
- **ArchUnit.** Модуль `archunit-junit5` не нужен: правила проверяются из обычного теста JUnit.

## Критерии приёмки

| Тест               | Проверка                                                              |
| :----------------- | :-------------------------------------------------------------------- |
| `ArchitectureTest` | `mvn verify` проходит, все правила выполняются на классах приложения. |

## Диаграмма

![overview](../diagrams/render/overview.png)
