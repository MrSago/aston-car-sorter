
package com.aston.carsorter.state;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Хранит исходные данные и результаты операций в пределах одной рабочей сессии.
 *
 * <p>Коллекции сохраняются и выдаются в отдельных экземплярах, чтобы вызывающий код
 * не мог изменить внутреннее состояние через переданную или полученную коллекцию.
 * Копирование поверхностное: элементы {@link Car} не копируются, поскольку они неизменяемы.
 *
 * <p>Класс не синхронизирован. При обращении из разных потоков необходима внешняя
 * синхронизация.
 */
public final class AppState {
    // null означает отсутствие загрузки; пустая коллекция означает успешную загрузку без элементов.
    private CustomList<Car> loadedCars;

    // null означает, что результат соответствующей операции для текущей загрузки не сохранён.
    private CustomList<Car> sortedCars;
    private Integer matchCount;

    /**
     * Возвращает исходный набор данных, не раскрывая внутреннюю коллекцию.
     *
     * @return копия загруженной коллекции либо пустой Optional до первой загрузки
     */
    public Optional<CustomList<Car>> getLoadedCars() {
        return Optional.ofNullable(loadedCars).map(CustomList::copy);
    }

    /**
     * Возвращает последний сохранённый результат сортировки.
     * Изменение возвращённой коллекции не влияет на результат внутри AppState.
     *
     * @return копия результата либо пустой Optional, если результат отсутствует
     */
    public Optional<CustomList<Car>> getSortedCars() {
        return Optional.ofNullable(sortedCars).map(CustomList::copy);
    }

    /**
     * Возвращает результат последнего подсчёта совпадений.
     * Нулевое количество совпадений отличается от отсутствующего результата.
     *
     * @return сохранённое количество либо пустой OptionalInt до выполнения подсчёта
     */
    public OptionalInt getMatchCount() {
        return matchCount == null ? OptionalInt.empty() : OptionalInt.of(matchCount);
    }

    /**
     * Начинает работу с новым набором данных.
     * Сохраняет копию переданной коллекции и сбрасывает результаты сортировки и подсчёта,
     * относящиеся к предыдущему набору. Пустая коллекция допустима.
     *
     * @param cars новый исходный набор автомобилей
     * @throws NullPointerException если cars равен null
     */
    public void loadCars(CustomList<Car> cars) {
        loadedCars = Objects.requireNonNull(cars, "cars").copy();
        sortedCars = null;
        matchCount = null;
    }

    /**
     * Сохраняет результат сортировки отдельно от исходной коллекции.
     * Порядок элементов и соответствие результата исходным данным здесь не проверяются:
     * AppState отвечает за хранение, а не за правильность выполненной сортировки.
     *
     * @param cars отсортированная коллекция
     * @throws IllegalStateException если исходные данные ещё не загружены
     * @throws NullPointerException если cars равен null
     */
    public void setSortedCars(CustomList<Car> cars) {
        requireLoadedCars();
        sortedCars = Objects.requireNonNull(cars, "cars").copy();
    }

    /**
     * Сохраняет количество совпадений для текущего набора данных.
     * Значение не вычисляется и не сверяется с размером коллекции.
     *
     * @param count количество совпадений, неотрицательное целое число
     * @throws IllegalStateException если исходные данные ещё не загружены
     * @throws IllegalArgumentException если count отрицателен
     */
    public void setMatchCount(int count) {
        requireLoadedCars();
        if (count < 0) {
            throw new IllegalArgumentException("Количество совпадений не может быть отрицательным");
        }
        matchCount = count;
    }

    /**
     * Запрещает сохранять результаты до загрузки исходных данных.
     * Пустая загруженная коллекция считается корректным текущим набором.
     */
    private void requireLoadedCars() {
        if (loadedCars == null) {
            throw new IllegalStateException("Коллекция автомобилей не загружена");
        }
    }
}

