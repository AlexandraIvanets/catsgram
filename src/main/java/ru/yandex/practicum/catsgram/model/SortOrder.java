package ru.yandex.practicum.catsgram.model;

import java.util.Locale;
import java.util.Optional;

public enum SortOrder {
    ASCENDING, DESCENDING;

    public static Optional<SortOrder> from(String order) {
        if (order == null) {
            return Optional.empty();
        }

        return switch (order.trim().toLowerCase(Locale.ROOT)) {
            case "asc", "ascending" -> Optional.of(ASCENDING);
            case "desc", "descending" -> Optional.of(DESCENDING);
            default -> Optional.empty();
        };
    }
}
