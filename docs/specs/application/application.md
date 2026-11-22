# ТЗ: пакеты `application` и `application.port`

Диаграмма: [`application/application.puml`](../../diagrams/src/application/application.puml).
Требования: ФТ-4, ФТ-5, ФТ-6, ФТ-8, ФТ-9, ФТ-10, ФТ-12, НФТ-2 из [requirements.md](../requirements.md).
Зависимости: `application.port` - только `java.*`; `application` - `application.port`, `domain`, `sorting`, `counting`, `collection`. Ни один из пакетов не знает об `infrastructure`, `ui` и JavaFX.

## Назначение

Один обобщённый сервис на каждую сущность: загрузить данные, отсортировать по запросу, дописать в файл, посчитать вхождения элемента (Доп. 4). Сервис работает через порты и не знает, откуда берутся данные и как они хранятся.

## Состав

| Класс                                    | Пакет              | Вид                    | Ответственность                                  |
| :--------------------------------------- | :----------------- | :--------------------- | :----------------------------------------------- |
| `ItemSource<T>`                          | `application.port` | `@FunctionalInterface` | Порт загрузки                                    |
| `ItemSink<T>`                            | `application.port` | `@FunctionalInterface` | Порт записи в файл                               |
| `LoadRequest`                            | `application.port` | `sealed interface`     | Запрос загрузки: файл, генерация или ручной ввод |
| `LoadResult<T>`                          | `application.port` | `record`               | Загруженные элементы и ошибки строк              |
| `LineError`                              | `application.port` | `record`               | Ошибка одной строки                              |
| `DataLoadException`, `DataSaveException` | `application.port` | `final class`          | Источник или приёмник недоступен целиком         |
| `SortDirection`                          | `application`      | `enum`                 | Направление сортировки                           |
| `SortRequest<T>`                         | `application`      | `record`               | Параметры одной сортировки                       |
| `SortOptions<T>`                         | `application`      | `record`               | Поля сущности и поле по умолчанию                |
| `ItemService<T>`                         | `application`      | `final class`          | Сценарии загрузки, сортировки, подсчёта и записи |

## `ItemSource<T>`

`@FunctionalInterface public interface ItemSource<T>`

### Методы

| Метод                                     | Поведение                                                                               |
| :---------------------------------------- | :-------------------------------------------------------------------------------------- |
| `LoadResult<T> load(LoadRequest request)` | Загружает элементы по запросу. Ошибки отдельных строк попадают в `LoadResult.errors()`. |

### Ошибки

| Ситуация                                                  | Поведение           |
| :-------------------------------------------------------- | :------------------ |
| Источник недоступен целиком: файла нет или он не читается | `DataLoadException` |

## `ItemSink<T>`

`@FunctionalInterface public interface ItemSink<T>`

### Методы

| Метод                        | Поведение                                                |
| :--------------------------- | :------------------------------------------------------- |
| `void append(List<T> items)` | Дописывает элементы в конец хранилища сущности (Доп. 2). |

### Ошибки

| Ситуация      | Поведение           |
| :------------ | :------------------ |
| Ошибка записи | `DataSaveException` |

## `LoadRequest`

`public sealed interface LoadRequest` с тремя вложенными записями и без других реализаций.

### Компоненты

| Запись                 | Проверка в компактном конструкторе |
| :--------------------- | :--------------------------------- |
| `FromFile(Path path)`  | `path` не `null`.                  |
| `Generated(int count)` | `count >= 1`. Верхней границы нет. |
| `Manual(String text)`  | `text` не `null`.                  |

### Ошибки

| Ситуация                         | Поведение                                                        |
| :------------------------------- | :--------------------------------------------------------------- |
| `Generated` с `count < 1`        | `IllegalArgumentException` "Количество должно быть больше 0: N". |
| `null` в `FromFile` или `Manual` | `NullPointerException` с именем компонента.                      |

## `LoadResult<T>`

`public record LoadResult<T>(List<T> items, List<LineError> errors)`

### Компоненты

| Компонент | Тип               | Правило                              |
| :-------- | :---------------- | :----------------------------------- |
| `items`   | `List<T>`         | Загруженные элементы                 |
| `errors`  | `List<LineError>` | Ошибки строк, которые были пропущены |

### Ограничения

Оба списка неизменяемые: изменить результат после создания нельзя.

## `LineError`

`public record LineError(int line, String message)`

### Компоненты

| Компонент | Тип      | Правило                                           |
| :-------- | :------- | :------------------------------------------------ |
| `line`    | `int`    | Номер строки с 1. Пустые строки тоже учитываются. |
| `message` | `String` | Текст ошибки для пользователя                     |

## Исключения

| Класс               | Объявление                                                      | Конструкторы                                            |
| :------------------ | :-------------------------------------------------------------- | :------------------------------------------------------ |
| `DataLoadException` | `public final class DataLoadException extends RuntimeException` | `(String message)`, `(String message, Throwable cause)` |
| `DataSaveException` | `public final class DataSaveException extends RuntimeException` | `(String message, Throwable cause)`                     |

Оба объявляют `serialVersionUID`.

## `SortDirection`

`public enum SortDirection`

### Константы

| Константа    | Порядок        |
| :----------- | :------------- |
| `ASCENDING`  | По возрастанию |
| `DESCENDING` | По убыванию    |

### Методы

| Метод                                                 | Поведение                                                                 |
| :---------------------------------------------------- | :------------------------------------------------------------------------ |
| `public <T> Comparator<T> apply(Comparator<T> order)` | `order` без изменений для `ASCENDING`, обратный порядок для `DESCENDING`. |

## `SortRequest<T>`

`public record SortRequest<T>(SortField<T> field, SortDirection direction, SortAlgorithm algorithm, boolean evenOnly)`

### Компоненты

| Компонент   | Тип             | Правило                                                        |
| :---------- | :-------------- | :------------------------------------------------------------- |
| `field`     | `SortField<T>`  | Обязателен                                                     |
| `direction` | `SortDirection` | Обязателен                                                     |
| `algorithm` | `SortAlgorithm` | Обязателен                                                     |
| `evenOnly`  | `boolean`       | `true` допустимо только для `field instanceof NumericField<T>` |

### Ошибки

| Ситуация                        | Поведение                                                                                  |
| :------------------------------ | :----------------------------------------------------------------------------------------- |
| `null` в ссылочном компоненте   | `NullPointerException` с именем компонента.                                                |
| `evenOnly` для нечислового поля | `IllegalArgumentException` "Чётная сортировка доступна только для числового поля: <поле>". |

## `SortOptions<T>`

`public record SortOptions<T>(List<SortField<T>> fields, SortField<T> defaultField)`

### Компоненты

| Компонент      | Тип                  | Правило                                                                                |
| :------------- | :------------------- | :------------------------------------------------------------------------------------- |
| `fields`       | `List<SortField<T>>` | Неизменяемая копия, порядок сохраняется: в этом порядке поля показываются в интерфейсе |
| `defaultField` | `SortField<T>`       | Обязателен и должен входить в `fields`                                                 |

### Ошибки

| Ситуация                      | Поведение                                                                    |
| :---------------------------- | :--------------------------------------------------------------------------- |
| `defaultField == null`        | `NullPointerException` "defaultField".                                       |
| `defaultField` нет в `fields` | `IllegalArgumentException` "Поле по умолчанию отсутствует в списке: <поле>". |

## `ItemService<T>`

`public final class ItemService<T>`

### Конструктор

`ItemService(ItemSource<T> source, ItemSink<T> sink, ParallelCounter counter)`. Все аргументы обязательны.

### Методы

| Метод                                                     | Поведение                                                                                                                                                                                                  |
| :-------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `LoadResult<T> load(LoadRequest request)`                 | Результат источника как есть. Количество элементов не ограничивается.                                                                                                                                      |
| `List<T> sort(List<T> items, SortRequest<T> request)`     | Новый список с элементами `items`, отсортированными алгоритмом из запроса по полю и направлению запроса. При `evenOnly` упорядочиваются только элементы с чётным ключом поля, нечётные остаются на местах. |
| `int count(List<T> items, T element, SortField<T> field)` | Число элементов, для которых `field.comparator()` даёт 0 при сравнении с `element`. Считается через `ParallelCounter`. `element` обязателен.                                                               |
| `void save(List<T> items)`                                | Передаёт список приёмнику без изменений.                                                                                                                                                                   |

### Ограничения

- `sort` и `count` не меняют входной список.
- Для поля `ALL` подсчёт ищет полное совпадение по естественному порядку, для остальных полей - совпадение значения одного поля.

## Рекомендации по реализации

- **`LoadRequest`.** `permits` не пишется: записи объявлены в том же файле. `switch` по запросу пишется без ветки `default`. Почему - см. строку "Запрос загрузки" в [ключевых решениях](../../README.md#ключевые-решения).
- **`LoadResult<T>`.** Компактный конструктор оборачивает оба списка в `Collections.unmodifiableList`.
- **`SortDirection.apply`** - `order` или `order.reversed()`.
- **`SortOptions<T>`.** `fields` копируется через `List.copyOf`.
- **`ItemService<T>`.**
  - Поля `source`, `sink`, `counter`.
  - `sort`: копия `new CustomList<>(items)`; алгоритм `request.algorithm().sorter()`, при `evenOnly` обёрнутый в `EvenOnlySorter` с `NumericField.key()`; компаратор `request.direction().apply(request.field().comparator())`. Направление действует и на чётную сортировку.
  - `count`: `counter.countMatching(items, item -> field.comparator().compare(item, element) == 0)`.
  - Почему - см. строку "Один сервис на сущность" в [ключевых решениях](../../README.md#ключевые-решения).

## Критерии приёмки

Тесты используют `Car` и заглушки портов в виде лямбд.

| Тест                  | Проверка                                                                                                                                             |
| :-------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------- |
| Поле и направление    | Для каждого `SortAlgorithm` сортировка по `POWER` по убыванию даёт ожидаемый порядок, а неизменяемый входной `List.of(...)` остаётся прежним.        |
| Все поля              | `ALL` упорядочивает по естественному порядку.                                                                                                        |
| Чётная сортировка     | Мощности `[200, 151, 100]` при `evenOnly` дают `[100, 151, 200]`: нечётная 151 осталась на месте.                                                    |
| Загрузка              | Результат источника возвращается как есть.                                                                                                           |
| `Generated`           | `Generated(0)` и `Generated(-1)` - `IllegalArgumentException`; `Generated(100_000)` создаётся.                                                       |
| Подсчёт по всем полям | Сервис с `ParallelCounter(3)`. Список `[A, B, копия A, C, A]` и копия `A` с полем `ALL` - 3; элемент, которого нет, - 0.                             |
| Подсчёт по полю       | `[Audi 151 2010, BMW 300 2020, Audi 300 2001, Kia 120 2015]`: по `MODEL` для первой Audi - 2, по `POWER` для BMW - 2, по `YEAR` для первой Audi - 1. |
| Сохранение            | Приёмник получает тот же экземпляр списка.                                                                                                           |
| `SortRequest`         | `evenOnly` с `POWER` создаётся, с `MODEL` - `IllegalArgumentException`.                                                                              |

## Диаграмма

![application/application](../../diagrams/render/application/application.png)
