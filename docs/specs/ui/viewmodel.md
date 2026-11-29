# ТЗ: ViewModel вкладки (`ui`)

Диаграмма: [`ui/viewmodel.puml`](../../diagrams/src/ui/viewmodel.puml).
Требования: ФТ-4, ФТ-5, ФТ-6, ФТ-8, ФТ-9, ФТ-10, ФТ-12, ФТ-13, НФТ-1, НФТ-4 из [requirements.md](../requirements.md).
Зависимости: `application`, `application.port`, `domain`, `sorting`, `collection`, из JavaFX - только `javafx.beans` и `javafx.collections`.
Сценарии команд: [load-flow.md](load-flow.md), [sort-flow.md](sort-flow.md), [count-flow.md](count-flow.md).

## Назначение

Состояние вкладки и её команды: загрузка, сортировка, сохранение и подсчёт вхождений (Доп. 4). ViewModel не знает о View и тестируется без запуска JavaFX.

## Состав

| Класс                | Вид           | Ответственность             |
| :------------------- | :------------ | :-------------------------- |
| `EntityViewModel<T>` | `final class` | Состояние вкладки и команды |
| `InputKind`          | `enum`        | Источник данных             |

## `EntityViewModel<T>`

`public final class EntityViewModel<T>`

### Конструктор

`EntityViewModel(ItemService<T> service, SortOptions<T> options, Executor background, Executor ui)`: сервис сущности, её поля, исполнитель фоновой работы и исполнитель FX-потока. Все аргументы обязательны.

### Методы

Свойства. View привязывается к ним, начальные значения обязательны.

| Метод                  | Тип                                    | Начальное значение       |
| :--------------------- | :------------------------------------- | :----------------------- |
| `options()`            | `SortOptions<T>`                       | Из конструктора          |
| `items()`              | `ObservableList<T>`, только для чтения | Пустой список            |
| `inputKindProperty()`  | `ObjectProperty<InputKind>`            | `GENERATED`              |
| `countProperty()`      | `IntegerProperty`                      | 20                       |
| `fileProperty()`       | `ObjectProperty<Path>`                 | `null`                   |
| `manualTextProperty()` | `StringProperty`                       | пустая строка            |
| `sortFieldProperty()`  | `ObjectProperty<SortField<T>>`         | `options.defaultField()` |
| `directionProperty()`  | `ObjectProperty<SortDirection>`        | `ASCENDING`              |
| `algorithmProperty()`  | `ObjectProperty<SortAlgorithm>`        | `MERGE`                  |
| `evenOnlyProperty()`   | `BooleanProperty`                      | `false`                  |
| `targetProperty()`     | `ObjectProperty<T>`, элемент N         | `null`                   |
| `matchFieldProperty()` | `ObjectProperty<SortField<T>>`         | `options.defaultField()` |
| `sortedProperty()`     | `ReadOnlyBooleanProperty`              | `false`                  |
| `statusProperty()`     | `ReadOnlyStringProperty`               | "Готово"                 |
| `busyProperty()`       | `ReadOnlyBooleanProperty`              | `false`                  |

Доступность команд:

| Метод                                | Истинно, когда                                                                                  |
| :----------------------------------- | :---------------------------------------------------------------------------------------------- |
| `BooleanBinding evenOnlyAvailable()` | `sortField` - `NumericField<T>`. Когда становится ложным, `evenOnly` сбрасывается в `false`.    |
| `BooleanBinding canLoad()`           | не `busy` и ввод готов: `FILE` - файл выбран, `GENERATED` - всегда, `MANUAL` - текст не пустой. |
| `BooleanBinding canSort()`           | не `busy`, `items` не пуст, поле, направление и алгоритм выбраны.                               |
| `BooleanBinding canSave()`           | `sorted` и не `busy`.                                                                           |
| `BooleanBinding canCount()`          | не `busy`, `target` и `matchField` выбраны.                                                     |

Команды. Каждая ничего не делает, если соответствующее `can…()` ложно.

| Метод                     | Поведение при успехе                                                                                                                                                                                  |
| :------------------------ | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `void load()`             | Загружает элементы из источника `inputKind`: `items` заменяется результатом, `sorted = false`, статус загрузки.                                                                                       |
| `void sort()`             | Сортирует `items` выбранными полем, направлением и алгоритмом, чётная сортировка - только если флажок включён и доступен. `items` заменяется результатом, `sorted = true`, статус "Отсортировано: N". |
| `void countOccurrences()` | Считает элементы, совпадающие с `target` по `matchField`. Статус "Найдено вхождений: K из N", где N - число элементов. `items` не меняется.                                                           |
| `void save()`             | Дописывает текущие `items` в файл результатов. Статус "Дописано в файл: N".                                                                                                                           |

### Поведение

- Работа сервиса выполняется через `background`, результат применяется через `ui`. Команды читают `items` и настройки в момент вызова, поэтому изменения во время работы на результат не влияют.
- На время работы: `busy = true`, статус "Выполняется…". После результата или ошибки `busy = false`.
- Статус загрузки без ошибок - "Загружено: 20". С ошибками - "Загружено 997, пропущено 3: строки 4, 17, 90. Строка 4: <текст ошибки>". Для одной ошибки - "строка 4". Перечисляются не больше 10 номеров, дальше ", …".

### Ошибки

| Ситуация                                                 | Поведение                                                                                               |
| :------------------------------------------------------- | :------------------------------------------------------------------------------------------------------ |
| `IllegalArgumentException` при создании `LoadRequest`    | Текст показывается в статусе, фоновая работа не запускается.                                            |
| `RuntimeException` из сервиса                            | Статус - текст исключения, а если его нет - "Ошибка: <ИмяКласса>". `items` не меняется, `busy = false`. |
| `background.execute` бросил `RejectedExecutionException` | Статус "Фоновые операции остановлены", `busy = false`.                                                  |

### Ограничения

- Из JavaFX импортирует только `javafx.beans` и `javafx.collections`: тестируется без запуска JavaFX, оба исполнителя в тестах - `Runnable::run`.
- Методы вызываются из FX-потока.

## `InputKind`

`public enum InputKind`

### Константы

| Константа   | Запрос                  |
| :---------- | :---------------------- |
| `FILE`      | `LoadRequest.FromFile`  |
| `GENERATED` | `LoadRequest.Generated` |
| `MANUAL`    | `LoadRequest.Manual`    |

## Рекомендации по реализации

- **Поля.** `service`, `options`, `background`, `ui`. Константы `READY = "Готово"` и `DEFAULT_COUNT = 20` - с видимостью пакета, чтобы тесты могли на них ссылаться; `LISTED_ERROR_LINES = 10` - приватная.
- **`items`.** `FXCollections.observableList(new CustomList<>())`, наружу - `FXCollections.unmodifiableObservableList`.
- **Снимки.** `sort`, `countOccurrences` и `save` копируют `items` в новый `CustomList` в FX-потоке до отправки работы в фон.
- **Общий механизм.** Один приватный метод `run(task, onSuccess)`: ставит `busy`, отправляет задачу в `background`, результат или ошибку применяет через `ui`, `busy = false` - в `finally`.
- **Имя метода подсчёта.** `countOccurrences`, а не `count()`, чтобы не путаться с `countProperty()` генератора.
- **Исполнители в приложении.** `background` - однопоточный исполнитель `App`, `ui` - `Platform::runLater`. Почему - см. строку "Потоки" в [поведении во время работы](../../README.md#поведение-во-время-работы).

## Критерии приёмки

ViewModel тестируется с исполнителем `Runnable::run` и заглушками портов.

| Тест                      | Проверка                                                                                                                                                                        |
| :------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Начальное состояние       | Поле `ALL`, поле подсчёта `ALL`, ввод `GENERATED`, статус "Готово"; загрузка доступна, сортировка, сохранение и подсчёт - нет; чётная недоступна.                               |
| Загрузка                  | `Generated(3)` уходит в источник, `items` заполнен, статус "Загружено: 3", `busy` снят, сортировка доступна.                                                                    |
| Сортировка и сохранение   | `POWER` по убыванию даёт ожидаемый порядок, `sorted` и `canSave` истинны; сохранение отдаёт список приёмнику, статус "Дописано в файл: 3"; новая загрузка выключает сохранение. |
| Чётная                    | Доступна для `POWER`; переход на `MODEL` делает её недоступной и снимает флажок.                                                                                                |
| Подсчёт                   | Сервис с `ParallelCounter(2)`. Загружены `[A, C, другая Kia, C]`, `target = C`: по `ALL` статус "Найдено вхождений: 2 из 4", по `MODEL` - "3 из 4"; `items` не изменился.       |
| Подсчёт недоступен        | Без `target` вызов ничего не отправляет в исполнитель; во время загрузки `canCount` ложно.                                                                                      |
| Пропущенные строки        | Статус "Загружено 1, пропущено 2: строки 2, 5. Строка 2: плохо".                                                                                                                |
| Ошибка загрузки           | `DataLoadException` оставляет `items` прежним и показывает текст исключения.                                                                                                    |
| Готовность ввода          | `FILE` без файла и `MANUAL` с пробелами не дают загрузить; с файлом и текстом - дают, в источник уходит `Manual` с этим текстом.                                                |
| Фоновая работа            | При исполнителе-очереди `busy` истинно до выполнения задачи и снимается после.                                                                                                  |
| Остановленный исполнитель | `RejectedExecutionException` - статус "Фоновые операции остановлены", `busy` снят.                                                                                              |

## Диаграмма

![ui/viewmodel](../../diagrams/render/ui/viewmodel.png)
