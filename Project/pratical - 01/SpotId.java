package waypoint.model;

import java.util.Objects;

public record SpotId(String value) {
    public SpotId { Objects.requireNonNull(value, "spot id"); value = value.trim(); if (value.isEmpty()) throw new IllegalArgumentException("spot id must not be blank"); }
}
