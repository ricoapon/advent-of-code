package nl.ricoapon.year2026.day9;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.framework.Algorithm;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.CORNER_7;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.CORNER_F;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.CORNER_J;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.CORNER_L;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.DAMAGED_TRACE;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.HORIZONTAL_TRACE;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.OBSTRUCTION;
import static nl.ricoapon.year2026.day9.AlgorithmDay9.Cell.VERTICAL_TRACE;

public class AlgorithmDay9 implements Algorithm {
    enum Cell {
        OBSTRUCTION("#", 0),
        DAMAGED_TRACE(".", 0),
        VERTICAL_TRACE("|", 2),
        HORIZONTAL_TRACE("-", 3),
        CORNER_F("F", 5),
        CORNER_7("7", 7),
        CORNER_L("L", 11),
        CORNER_J("J", 13);

        private final String character;
        private final int score;

        Cell(String character, int score) {
            this.character = character;
            this.score = score;
        }

        public static Cell of(String character) {
            return Arrays.stream(Cell.values()).filter(c -> c.character.equals(character)).findFirst().orElseThrow();
        }

        public int getScore() {
            return score;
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

    @SuppressWarnings("DuplicatedCode")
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
        int x = coordinate.x();
        int y = coordinate.y();

        // x and y are reversed in our grid and mirrored. So moving up is decreasing x.

        // Top.
        {
            var c = new Coordinate2D(x - 1, y);
            // If cell cannot connect to the cell above it, then remove those options.
            if (!(grid.containsCoordindate2D(c) &&
                    List.of(DAMAGED_TRACE, VERTICAL_TRACE, CORNER_F, CORNER_7).contains(grid.getCell(c)))) {
                List.of(VERTICAL_TRACE, CORNER_L, CORNER_J).forEach(possibleCellValues::remove);
            }
            // If cell has a connection to this cell, then it must connect.
            if (grid.containsCoordindate2D(c) &&
                    List.of(VERTICAL_TRACE, CORNER_F, CORNER_7).contains(grid.getCell(c))) {
                possibleCellValues.retainAll(List.of(VERTICAL_TRACE, CORNER_L, CORNER_J));
            }
        }
        // Bottom
        {
            var c = new Coordinate2D(x + 1, y);
            if (!(grid.containsCoordindate2D(c) &&
                    List.of(DAMAGED_TRACE, VERTICAL_TRACE, CORNER_L, CORNER_J).contains(grid.getCell(c)))) {
                List.of(VERTICAL_TRACE, CORNER_F, CORNER_7).forEach(possibleCellValues::remove);
            }
            if (grid.containsCoordindate2D(c) &&
                    List.of(VERTICAL_TRACE, CORNER_L, CORNER_J).contains(grid.getCell(c))) {
                possibleCellValues.retainAll(List.of(VERTICAL_TRACE, CORNER_F, CORNER_7));
            }
        }
        // Left.
        {
            var c = new Coordinate2D(x, y - 1);
            if (!(grid.containsCoordindate2D(c) &&
                    List.of(DAMAGED_TRACE, HORIZONTAL_TRACE, CORNER_F, CORNER_L).contains(grid.getCell(c)))) {
                List.of(HORIZONTAL_TRACE, CORNER_7, CORNER_J).forEach(possibleCellValues::remove);
            }
            if (grid.containsCoordindate2D(c) &&
                    List.of(HORIZONTAL_TRACE, CORNER_F, CORNER_L).contains(grid.getCell(c))) {
                possibleCellValues.retainAll(List.of(HORIZONTAL_TRACE, CORNER_7, CORNER_J));
            }
        }
        // Right
        {
            var c = new Coordinate2D(x, y + 1);
            if (!(grid.containsCoordindate2D(c) &&
                    List.of(DAMAGED_TRACE, HORIZONTAL_TRACE, CORNER_7, CORNER_J).contains(grid.getCell(c)))) {
                List.of(HORIZONTAL_TRACE, CORNER_F, CORNER_L).forEach(possibleCellValues::remove);
            }
            if (grid.containsCoordindate2D(c) &&
                    List.of(HORIZONTAL_TRACE, CORNER_7, CORNER_J).contains(grid.getCell(c))) {
                possibleCellValues.retainAll(List.of(HORIZONTAL_TRACE, CORNER_F, CORNER_L));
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
