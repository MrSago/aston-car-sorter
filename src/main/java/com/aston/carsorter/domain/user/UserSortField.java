package com.aston.carsorter.domain.user;

import com.aston.carsorter.domain.field.SortField;
import java.util.Comparator;

public enum UserSortField implements SortField<User> {
    ALL(Comparator.naturalOrder()),
    NAME(Comparator.comparing(User::name)),
    EMAIL(Comparator.comparing(u -> u.email().value())),
    PASSWORD(Comparator.comparing(u -> u.password().value()));

    private final Comparator<User> comparator;

    UserSortField(Comparator<User> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Comparator<User> comparator() {
        return comparator;
    }
}
