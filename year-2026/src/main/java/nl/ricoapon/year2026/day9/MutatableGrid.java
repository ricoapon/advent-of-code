package nl.ricoapon.year2026.day9;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.Pair;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

// GridWithCoordinates is immutable with a method to create a new grid based on given mutations. However, that is
// very slow for this exercise with the amount of mutations we need to make. We also apply and revert specific
// changes. So we create a mutatable layer around an existing grid. This speeds up the entire algorithm by x5.
class MutatableGrid {
    private final GridWithCoordinates<Cell> base;
    private final Map<Coordinate2D, Cell> changes = new HashMap<>();

    MutatableGrid(GridWithCoordinates<Cell> base) {
        this.base = base;
    }

    Cell getCell(Coordinate2D coordinate) {
        Cell changed = changes.get(coordinate);
        return changed == null ? base.getCell(coordinate) : changed;
    }

    boolean contains(Coordinate2D coordinate) {
        return base.containsCoordindate2D(coordinate);
    }

    boolean hasChanges() {
        return !changes.isEmpty();
    }

    public void put(Coordinate2D coordinate, Cell cell) {
        changes.put(coordinate, cell);
    }

    public void putAll(Map<Coordinate2D, Cell> batch) {
        changes.putAll(batch);
    }

    public Stream<Pair<Coordinate2D, Cell>> stream() {
        return base.stream().map(p -> changes.containsKey(p.getL()) ? new Pair<>(p.getL(), changes.get(p.getL())) : p);
    }
}
