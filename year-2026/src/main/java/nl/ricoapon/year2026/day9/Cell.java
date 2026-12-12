package nl.ricoapon.year2026.day9;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import static nl.ricoapon.year2026.day9.Direction.BOTTOM;
import static nl.ricoapon.year2026.day9.Direction.LEFT;
import static nl.ricoapon.year2026.day9.Direction.RIGHT;
import static nl.ricoapon.year2026.day9.Direction.TOP;

enum Cell {
    OBSTRUCTION("#", 0, (d) -> false),
    DAMAGED_TRACE(".", 0, (d) -> true),
    VERTICAL_TRACE("|", 2, (d) -> List.of(TOP, BOTTOM).contains(d)),
    HORIZONTAL_TRACE("-", 3, (d) -> List.of(LEFT, RIGHT).contains(d)),
    CORNER_F("F", 5, (d) -> List.of(BOTTOM, RIGHT).contains(d)),
    CORNER_7("7", 7, (d) -> List.of(BOTTOM, LEFT).contains(d)),
    CORNER_L("L", 11, (d) -> List.of(TOP, RIGHT).contains(d)),
    CORNER_J("J", 13, (d) -> List.of(TOP, LEFT).contains(d));

    private final String character;
    private final int score;
    private final Predicate<Direction> connectsTo;

    Cell(String character, int score, Predicate<Direction> isConnectedFrom) {
        this.character = character;
        this.score = score;
        this.connectsTo = isConnectedFrom;
    }

    public static Cell of(String character) {
        return Arrays.stream(Cell.values()).filter(c -> c.character.equals(character)).findFirst().orElseThrow();
    }

    public int getScore() {
        return score;
    }

    public boolean connectsTo(Direction direction) {
        return connectsTo.test(direction);
    }

    public boolean canConnectFrom(Direction direction) {
        return connectsTo.test(direction.opposite());
    }
}
