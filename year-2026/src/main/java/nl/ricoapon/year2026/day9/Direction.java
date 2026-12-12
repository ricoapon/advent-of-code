package nl.ricoapon.year2026.day9;

import nl.ricoapon.Coordinate2D;

import java.util.function.UnaryOperator;

enum Direction {
    // x and y are reversed in our grid and mirrored. So moving up is decreasing x.
    TOP((c) -> new Coordinate2D(c.x() - 1, c.y())),
    BOTTOM((c) -> new Coordinate2D(c.x() + 1, c.y())),
    LEFT((c) -> new Coordinate2D(c.x(), c.y() - 1)),
    RIGHT((c) -> new Coordinate2D(c.x(), c.y() + 1));

    private final UnaryOperator<Coordinate2D> apply;

    Direction(UnaryOperator<Coordinate2D> apply) {
        this.apply = apply;
    }

    public Coordinate2D apply(Coordinate2D c) {
        return apply.apply(c);
    }

    public Direction opposite() {
        return switch (this) {
            case TOP -> BOTTOM;
            case BOTTOM -> TOP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
