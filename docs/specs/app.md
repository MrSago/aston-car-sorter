# ТЗ: точка сборки `App`

Диаграмма: [`app.puml`](../diagrams/src/app.puml).
Требования: ФТ-1, ФТ-10, НФТ-1, НФТ-5 из [requirements.md](requirements.md).
Зависимости: все пакеты проекта, по правилам из [overview.md](overview.md).

## Назначение

Создать объекты для каждой сущности, связать слои и запустить окно.

## Состав

| Класс или файл | Вид                              | Ответственность            |
| :------------- | :------------------------------- | :------------------------- |
| `App`          | `class`, наследник `Application` | Точка сборки и запуск окна |

## `App`

`public class App extends Application`, пакет `com.aston.carsorter`.

### Методы

| Метод                             | Поведение                                              |
| :-------------------------------- | :----------------------------------------------------- |
| `void start(Stage stage)`         | Собирает обе вкладки и показывает окно, см. поведение. |
| `void stop()`                     | Останавливает фоновую работу.                          |
| `static void main(String[] args)` | Запускает приложение JavaFX.                           |

### Поведение

- Окно 1100×780 с заголовком "Aston Car Sorter", вкладки в порядке: автомобили, пользователи.
- Все фоновые операции обеих вкладок выполняются по очереди в одном фоновом потоке. Он не мешает завершению процесса после закрытия окна.
- Подсчёт вхождений обеих вкладок использует один `ParallelCounter` с числом потоков, равным числу ядер процессора.
- Файлы результатов лежат в `<домашний каталог>/aston-car-sorter`: `cars.txt` и `users.txt`.

Состав вкладок:

| Сущность | Сборка                                                                                                                                                                                                                                                                                          |
| :------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `Car`    | `CarLineCodec` - и парсер файла, и парсер ввода, и форматтер. Генератор `RandomCarGenerator`. Приёмник `FileItemSink` в `cars.txt`. Поля: `CarSortField` и `CarNumericField`, по умолчанию `ALL`. Представление `Presentations.cars()`.                                                         |
| `User`   | Хеширование `Rot13PasswordHasher`, одно на парсер ввода и генератор. Парсер файла и форматтер - `UserStorageCodec`, парсер ввода - `UserInputParser`, генератор `RandomUserGenerator`. Приёмник в `users.txt`. Поля `UserSortField`, по умолчанию `ALL`. Представление `Presentations.users()`. |

## Рекомендации по реализации

- **Поля.** `private static final Path DATA_DIRECTORY = Path.of(System.getProperty("user.home"), "aston-car-sorter")`, `counter = new ParallelCounter(Runtime.getRuntime().availableProcessors())`, `ExecutorService background`, который создаётся в `start`.
- **`start`.**
  1. Фоновый исполнитель: `Executors.newSingleThreadExecutor(Thread.ofPlatform().name("background").daemon().factory())`.
  2. Исполнитель интерфейса: `Platform::runLater`.
  3. Вкладки собирают приватные методы `carTab(Executor ui)` и `userTab(Executor ui)`.
  4. `FXMLLoader` для `ui/main-view.fxml` с фабрикой контроллеров `type -> new MainController(tabs)`.
- **`stop`** - `background.shutdownNow()`.
- **Случайные числа.** Генераторам передаётся `new SplittableRandom()`. `RandomGenerator.getDefault()` использовать нельзя: ему нужен модуль `jdk.random`, которого нет в `module-info.java`, и приложение падает при запуске.
- **Поля сортировки.** Для `Car` - `CarSortField` и `CarNumericField`, собранные в `CustomList` через `Collections.addAll`; для `User` - `List.<SortField<User>>of(UserSortField.values())`.
- **Фоновый поток и счётчик.** Почему - см. строку "Потоки" в [поведении во время работы](../README.md#поведение-во-время-работы). Почему у счётчика свой пул - см. строку "Подсчёт вхождений" в [ключевых решениях](../README.md#ключевые-решения).

## Критерии приёмки

Ручная проверка через `mvn javafx:run`. Шаги сценариев - в [ui/load-flow.md](ui/load-flow.md), [ui/sort-flow.md](ui/sort-flow.md) и [ui/count-flow.md](ui/count-flow.md).

| Шаг                  | Ожидаемый результат                                                                                       |
| :------------------- | :-------------------------------------------------------------------------------------------------------- |
| Запустить приложение | Окно с вкладками "Автомобили" и "Пользователи", статус "Готово", под флажком чётной сортировки подсказка. |
| Закрыть окно         | Процесс завершается сам.                                                                                  |

## Диаграмма

![app](../diagrams/render/app.png)
