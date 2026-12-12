package nl.ricoapon.year2026.day9;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.framework.Algorithm;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.DAMAGED_TRACE;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.OBSTRUCTION;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Direction.BOTTOM;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Direction.LEFT;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Direction.RIGHT;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Direction.TOP;


public class AlgorithmDay9 implements Algorithm {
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

    private GridWithCoordinates<Cell> of(String input) {
        return GridWithCoordinates.ofString(input, Cell::of);
    }

    @Override
    public Object part1(String input) {
        var grid = of(input);

        while (true) {
            final var finalGrid = grid;
            var newGrid = grid.creatNewGrid(c -> determineNewCell(finalGrid, c));
            if (newGrid.equals(grid)) {
                break;
            }
            grid = newGrid;
        }

        return score(grid);
    }

    private Cell determineNewCell(GridWithCoordinates<Cell> grid, Coordinate2D coordinate) {
        var currentCell = grid.getCell(coordinate);
        if (currentCell != DAMAGED_TRACE) {
            return currentCell;
        }

        // We look at each direction, but also want to know whether that given cell is allowed to connect to the current
        // cell. For example, if we have "F" to the left, it can, but to the right it cannot. I think the easiest
        // solution is to just write out all the cases. Not that much work.
        // Instead of checking what can connect, we reverse the algorithm: start with all possible values and remove any
        // possible cell values based on the cells next to it. If we end up with a single value, we have the answer.
        Set<Cell> possibleCellValues = new HashSet<>(List.of(Cell.values()));
        possibleCellValues.remove(DAMAGED_TRACE);
        possibleCellValues.remove(OBSTRUCTION);

        for (Direction direction : Direction.values()) {
            var c = direction.apply(coordinate);
            // If cell cannot connect to the cell above it, then remove those options.
            if (!(grid.containsCoordindate2D(c) && grid.getCell(c).canConnectFrom(direction))) {
                possibleCellValues.removeIf(cell -> cell.connectsTo(direction));
            }
            // If cell has a connection to this cell, then it must connect.
            if (grid.containsCoordindate2D(c) && grid.getCell(c).canConnectFrom(direction) && grid.getCell(c) != DAMAGED_TRACE) {
                possibleCellValues.removeIf(cell -> !cell.connectsTo(direction));
            }
        }

        return possibleCellValues.size() == 1 ? possibleCellValues.iterator().next() : currentCell;
    }

    private long score(GridWithCoordinates<Cell> grid) {
        return grid.stream().mapToLong(p ->
                p.getR().getScore() * (1 + p.getL().x() + p.getL().y() * 1000L)
        ).sum();
    }

    @Override
    public Object part2(String input) {
        return "x";
    }
}
