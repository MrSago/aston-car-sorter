package com.aston.carsorter.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.garage.GarageNumericField;
import com.aston.carsorter.domain.garage.GarageSortField;
import com.aston.carsorter.domain.user.UserSortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PresentationsTest {

    @Test
    void labelsEveryCarField() {
        Map<?, String> labels = Presentations.cars().fieldLabels();

        for (CarSortField field : CarSortField.values()) {
            assertTrue(labels.containsKey(field), field.name());
        }
        for (CarNumericField field : CarNumericField.values()) {
            assertTrue(labels.containsKey(field), field.name());
        }
    }

    @Test
    void labelsEveryUserField() {
        Map<?, String> labels = Presentations.users().fieldLabels();

        for (UserSortField field : UserSortField.values()) {
            assertTrue(labels.containsKey(field), field.name());
        }
    }

    @Test
    void labelsEveryGarageField() {
        Map<?, String> labels = Presentations.garages().fieldLabels();

        for (GarageSortField field : GarageSortField.values()) {
            assertTrue(labels.containsKey(field), field.name());
        }
        for (GarageNumericField field : GarageNumericField.values()) {
            assertTrue(labels.containsKey(field), field.name());
        }
    }

    @Test
    void labelsEveryAlgorithmAndDirection() {
        assertEquals(
                Set.of(SortAlgorithm.values()), Presentations.algorithmLabels().keySet());
        assertEquals(
                Set.of(SortDirection.values()), Presentations.directionLabels().keySet());
    }

    @Test
    void showsPasswordHashColumn() {
        List<String> titles =
                Presentations.users().columns().stream().map(Column::title).toList();

        assertEquals(List.of("Имя", "Почта", "Хеш пароля"), titles);
    }

    @Test
    void convertsLabelsBothWays() {
        LabelConverter<SortAlgorithm> converter = new LabelConverter<>(Presentations.algorithmLabels());

        assertEquals(SortAlgorithm.INSERTION, converter.fromString(converter.toString(SortAlgorithm.INSERTION)));
        assertEquals("", converter.toString(null));
    }
}
