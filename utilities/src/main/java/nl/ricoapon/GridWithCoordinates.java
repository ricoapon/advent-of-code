package nl.ricoapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;

public class GridWithCoordinates<C> {
    private final List<List<Pair<Coordinate2D, C>>> grid;
    private final int sizeX;
    private final int sizeY;

    public static <C> GridWithCoordinates<C> ofString(String input, Function<String, C> convert) {
        List<List<C>> grid = Arrays.stream(input.split("\n"))
                .map(s -> Arrays.asList(s.split("")))
                .map(l -> l.stream().map(convert).toList())
                .toList();
        return new GridWithCoordinates<>(grid);
    }

    public static <C> GridWithCoordinates<C> ofCharacters(String input, Function<Character, C> convert) {
        List<List<C>> grid = Arrays.stream(input.split("\n"))
                .map(s -> Arrays.asList(s.split("")))
                .map(l -> l.stream().map(c -> convert.apply(c.toCharArray()[0])).toList())
                .toList();
        return new GridWithCoordinates<>(grid);
    }

    public GridWithCoordinates(List<List<C>> gridWithoutCoordinates) {
        this.sizeX = gridWithoutCoordinates.size();
        this.sizeY = gridWithoutCoordinates.get(0).size();

        grid = new ArrayList<>();
        for (int x = 0; x < sizeX; x++) {
            List<Pair<Coordinate2D, C>> row = new ArrayList<>();
            grid.add(row);
            for (int y = 0; y < sizeY; y++) {
                row.add(new Pair<>(new Coordinate2D(x, y), gridWithoutCoordinates.get(x).get(y)));
            }
        }
    }

    // Create a new grid where cells are modified using the method.
    public GridWithCoordinates<C> creatNewGrid(Function<Coordinate2D, C> transform) {
        List<List<C>> newGrid = new ArrayList<>();
        for (int x = 0; x < sizeX; x++) {
            List<C> row = new ArrayList<>();
            newGrid.add(row);
            for (int y = 0; y < sizeY; y++) {
                row.add(transform.apply(new Coordinate2D(x, y)));
            }
        }
        return new GridWithCoordinates<>(newGrid);
    }

    /**
     * @return The cell at the given coordinate.
     */
    public C getCell(Coordinate2D coordinate) {
        return grid.get(coordinate.x()).get(coordinate.y()).r();
    }

    /**
     * @return The cell at the given coordinate. If it doesn't exist, it returns {@code null}.
     */
    public C getCellOrNull(Coordinate2D coordinate) {
        if (!this.containsCoordindate2D(coordinate)) {
            return null;
        }
        return grid.get(coordinate.x()).get(coordinate.y()).r();
    }

    /**
     * @return {@link Stream} of all elements in the grid.
     */
    public Stream<Pair<Coordinate2D, C>> stream() {
        return grid.stream().flatMap(Collection::stream);
    }

    /**
     * @param coordinate The given coordinate.
     * @return {@link Set} of all coordinates that are either horizontally or vertically adjacent to the given coordinate.
     */
    public Set<Coordinate2D> determineHorizontalAndVerticalAdjacentCoordinates(Coordinate2D coordinate) {
        Set<Coordinate2D> adjacentCoordinates = new HashSet<>();
        int x = coordinate.x();
        int y = coordinate.y();

        // Top.
        if (y > 0) {
            adjacentCoordinates.add(new Coordinate2D(x, y - 1));
        }
        // Bottom
        if (y < sizeY - 1) {
            adjacentCoordinates.add(new Coordinate2D(x, y + 1));
        }
        // Left.
        if (x > 0) {
            adjacentCoordinates.add(new Coordinate2D(x - 1, y));
        }
        // Right
        if (x < sizeX - 1) {
            adjacentCoordinates.add(new Coordinate2D(x + 1, y));
        }

        return adjacentCoordinates;
    }

    /**
     * @param coordinate The given coordinate.
     * @return {@link Set} of all coordinates that are diagonally adjacent to the given coordinates.
     */
    public Set<Coordinate2D> determineDiagonallyAdjacentCoordinates(Coordinate2D coordinate) {
        Set<Coordinate2D> adjacentCoordinates = new HashSet<>();
        int x = coordinate.x();
        int y = coordinate.y();

        // Top left.
        if (x > 0 && y > 0) {
            adjacentCoordinates.add(new Coordinate2D(x - 1, y - 1));
        }
        // Top right.
        if (x > 0 && y < sizeY - 1) {
            adjacentCoordinates.add(new Coordinate2D(x - 1, y + 1));
        }
        // Bottom left.
        if (x < sizeX - 1 && y > 0) {
            adjacentCoordinates.add(new Coordinate2D(x + 1, y - 1));
        }
        // Bottom right.
        if (x < sizeX - 1 && y < sizeY - 1) {
            adjacentCoordinates.add(new Coordinate2D(x + 1, y + 1));
        }

        return adjacentCoordinates;
    }

    /**
     * @param coordinate The given coordinate.
     * @return {@link Set} of all coordinates that are adjacent (horizontally, vertically or diagonally) to the given coordinate.
     */
    public Set<Coordinate2D> determineAllAdjacentCoordinates(Coordinate2D coordinate) {
        Set<Coordinate2D> adjacentCoordinates = new HashSet<>();
        adjacentCoordinates.addAll(determineHorizontalAndVerticalAdjacentCoordinates(coordinate));
        adjacentCoordinates.addAll(determineDiagonallyAdjacentCoordinates(coordinate));
        return adjacentCoordinates;
    }

    public boolean containsCoordindate2D(Coordinate2D c) {
        return (0 <= c.x() && c.x() < sizeX) && (0 <= c.y() && c.y() < sizeY);
    }

    public int getSizeX() {
        return sizeX;
    }

    public int getSizeY() {
        return sizeY;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GridWithCoordinates<?> that = (GridWithCoordinates<?>) o;
        return sizeX == that.sizeX && sizeY == that.sizeY && Objects.equals(grid, that.grid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(grid, sizeX, sizeY);
    }
}
