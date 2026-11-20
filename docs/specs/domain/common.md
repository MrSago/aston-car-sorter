# ТЗ: общие контракты домена (`domain`, `domain.field`)

Диаграмма: [`domain/common.puml`](../../diagrams/src/domain/common.puml).
Требования: ФТ-2, ФТ-3, ФТ-8, ФТ-9 из [requirements.md](../requirements.md).
Зависимости: только `java.*`.

## Назначение

Общие для всех сущностей контракты: исключение валидации с именем поля и описание полей, по которым сортируются сущности. От них зависят `domain.car` и `domain.user`.

## Состав

| Класс                 | Пакет          | Вид           | Ответственность                           |
| :-------------------- | :------------- | :------------ | :---------------------------------------- |
| `ValidationException` | `domain`       | `final class` | Ошибка валидации с именем поля            |
| `SortField<T>`        | `domain.field` | `interface`   | Поле сортировки: компаратор               |
| `NumericField<T>`     | `domain.field` | `interface`   | Числовое поле: ключ для чётной сортировки |

## `ValidationException`

`public final class ValidationException extends RuntimeException`

### Конструктор

`ValidationException(String field, String message)`.

### Методы

| Метод                 | Поведение                                                                              |
| :-------------------- | :------------------------------------------------------------------------------------- |
| `String field()`      | Имя ошибочного поля: `model`, `power`, `year`, `name`, `email`, `password` или `line`. |
| `String getMessage()` | Готовый текст для пользователя на русском.                                             |

### Ограничения

Объявляет `serialVersionUID`: сборка идёт с `-Xlint:all`.

## `SortField<T>`

`public interface SortField<T>`

### Методы

| Метод                        | Поведение                              |
| :--------------------------- | :------------------------------------- |
| `Comparator<T> comparator()` | Порядок, в котором сортирует это поле. |

## `NumericField<T>`

`public interface NumericField<T> extends SortField<T>`

### Методы

| Метод                                | Поведение               |
| :----------------------------------- | :---------------------- |
| `ToIntFunction<T> key()`             | Числовое значение поля. |
| `default Comparator<T> comparator()` | Сравнение по `key()`.   |

### Ограничения

Чётная сортировка (Доп. 1) допустима только для полей с `NumericField`: ключ для `EvenOnlySorter` есть только у них.

## Рекомендации по реализации

`NumericField.comparator()` - `Comparator.comparingInt(key())`.

## Критерии приёмки

| Тест                        | Проверка                                                                                           |
| :-------------------------- | :------------------------------------------------------------------------------------------------- |
| `ValidationException`       | Имя поля и текст проверяются тестами ошибок в [domain/car.md](car.md) и [domain/user.md](user.md). |
| `NumericField.comparator()` | Сравнение по ключу по умолчанию проверяется на `CarNumericField` в [domain/car.md](car.md).        |

## Диаграмма

![domain/common](../../diagrams/render/domain/common.png)
