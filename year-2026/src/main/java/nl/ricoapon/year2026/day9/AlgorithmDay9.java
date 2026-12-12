package nl.ricoapon.year2026.day9;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.Pair;
import nl.ricoapon.framework.Algorithm;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static nl.ricoapon.year2026.day9.Cell.DAMAGED_TRACE;
import static nl.ricoapon.year2026.day9.Cell.OBSTRUCTION;

public class AlgorithmDay9 implements Algorithm {

    private GridWithCoordinates<Cell> of(String input) {
        return GridWithCoordinates.ofString(input, Cell::of);
    }

    private long score(GridWithCoordinates<Cell> grid) {
        return grid.stream().mapToLong(p ->
                p.getR().getScore() * (1 + p.getL().x() + p.getL().y() * 1000L)
        ).sum();
    }

    @Override
    public Object part1(String input) {
        return score(deduceAllPossibleSteps(of(input)));
    }

    private Stream<Coordinate2D> determineNeighbors(MutatableGrid grid, Coordinate2D coordinate) {
        return Arrays.stream(Direction.values()).map(d -> d.apply(coordinate)).filter(grid::contains);
    }

    private GridWithCoordinates<Cell> deduceAllPossibleSteps(GridWithCoordinates<Cell> grid) {
        var deduction = new MutatableGrid(grid);
        deduceAllPossibleSteps(deduction);
        return deduction.hasChanges() ? grid.creatNewGrid(deduction::getCell) : grid;
    }

    // Make it faster by only checking neighbors of changed cells on every iteration.
    private void deduceAllPossibleSteps(MutatableGrid grid) {
        Set<Coordinate2D> coordinatesToCheck = grid.stream()
                .filter(p -> p.getR() == DAMAGED_TRACE)
                .map(Pair::getL)
                .collect(Collectors.toSet());

        while (!coordinatesToCheck.isEmpty()) {
            Map<Coordinate2D, Cell> batch = new HashMap<>();
            for (Coordinate2D coordinate : coordinatesToCheck) {
                Cell newValue = determineNewCell(grid, coordinate);
                if (newValue != DAMAGED_TRACE) {
                    batch.put(coordinate, newValue);
                }
            }

            grid.putAll(batch);
            coordinatesToCheck = batch.keySet().stream()
                    .flatMap(c -> determineNeighbors(grid, c))
                    .filter(c -> grid.getCell(c) == DAMAGED_TRACE)
                    .collect(Collectors.toSet());
        }
    }

    // We assume that the given cell can still be determined (e.g. equals DAMAGED_TRACE).
    private Set<Cell> possibleCellsAt(MutatableGrid grid, Coordinate2D coordinate) {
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
            if (!(grid.contains(c) && grid.getCell(c).canConnectFrom(direction))) {
                possibleCellValues.removeIf(cell -> cell.connectsTo(direction));
            }
            // If cell has a connection to this cell, then it must connect.
            if (grid.contains(c) && grid.getCell(c).canConnectFrom(direction) && grid.getCell(c) != DAMAGED_TRACE) {
                possibleCellValues.removeIf(cell -> !cell.connectsTo(direction));
            }
        }

        return possibleCellValues;
    }

    private Cell determineNewCell(MutatableGrid grid, Coordinate2D coordinate) {
        var currentCell = grid.getCell(coordinate);
        if (currentCell != DAMAGED_TRACE) {
            return currentCell;
        }

        Set<Cell> possibleCellValues = possibleCellsAt(grid, coordinate);

        return possibleCellValues.size() == 1 ? possibleCellValues.iterator().next() : currentCell;
    }

    @Override
    public Object part2(String input) {
        var grid = deduceAllPossibleSteps(of(input));
        int maxCycleLength = (grid.getSizeX() * grid.getSizeY()) - grid.stream().filter(p -> p.getR() == OBSTRUCTION).toList().size();

        while (true) {
            final var finalGrid = grid;
            var newGrid = grid.creatNewGrid(c -> determineNewCellPart2(finalGrid, c, maxCycleLength));
            if (newGrid.equals(grid)) {
                break;
            }
            grid = newGrid;
        }

        return score(grid);
    }

    private Cell determineNewCellPart2(GridWithCoordinates<Cell> grid, Coordinate2D coordinate, int maxCycleLength) {
        var currentCell = grid.getCell(coordinate);
        if (currentCell != DAMAGED_TRACE) {
            return currentCell;
        }

        Set<Cell> possibleCellValues = possibleCellsAt(new MutatableGrid(grid), coordinate);

        if (possibleCellValues.size() == 1) {
            return possibleCellValues.iterator().next();
        }

        // If we have 3 or more options, we would calculate too much. Only go with cycle determination if we have 2 options.
        if (possibleCellValues.size() != 2) {
            return currentCell;
        }

        // We have two options. Let's see if adding one of the two options add a cycle.
        List<Cell> possibleOptions = possibleCellValues.stream()
                .filter(possibleCell -> isOptionPossible(grid, coordinate, possibleCell, maxCycleLength)).toList();

        if (possibleOptions.size() != 1) {
            return currentCell;
        }
        return possibleOptions.getFirst();
    }

    private boolean isOptionPossible(GridWithCoordinates<Cell> grid, Coordinate2D coordinate, Cell cell, int maxCycleLength) {
        var trial = new MutatableGrid(grid);
        trial.put(coordinate, cell);
        deduceAllPossibleSteps(trial);
        return !doesGridContainClosedCycle(trial, coordinate, maxCycleLength);
    }

    private Stream<Coordinate2D> getWalkableAdjacentNodes(MutatableGrid grid, Coordinate2D coordinate) {
        var currentCell = grid.getCell(coordinate);
        return Arrays.stream(Direction.values())
                .filter(currentCell::connectsTo)
                .map(d -> d.apply(coordinate))
                .filter(grid::contains)
                .filter(c -> grid.getCell(c) != DAMAGED_TRACE);
    }

    private static class Edge extends HashSet<Coordinate2D> {
        public Edge(Collection<? extends Coordinate2D> c) {
            super(c);
        }

        public Coordinate2D getOtherEdge(Coordinate2D c) {
            return this.stream().filter(x -> !x.equals(c)).findFirst().orElseThrow();
        }
    }

    private boolean doesGridContainClosedCycle(MutatableGrid grid, Coordinate2D start, int maxCycleSize) {
        // We know that from any point, we only have two directions to go to. Just follow a single direction, and we
        // should return to the start if a cycle is available. Note that we cannot just store nodes as a path, because
        // we have an undirected graph
        Set<Edge> path = new HashSet<>();
        Coordinate2D headOfPath = start;

        while (true) {
            final var finalHeadOfPath = headOfPath;
            Set<Edge> edgesToWalk = getWalkableAdjacentNodes(grid, headOfPath)
                    .map(c -> new Edge(List.of(c, finalHeadOfPath)))
                    .filter(e -> !path.contains(e))
                    .collect(Collectors.toSet());

            if (edgesToWalk.isEmpty()) {
                return false;
            }

            // Just pick a direction and continue it.
            Edge nextEdge = edgesToWalk.iterator().next();
            path.add(nextEdge);
            headOfPath = nextEdge.getOtherEdge(headOfPath);

            // The first edge we choose always contains the start node, so ignore this. If we ever find the start again,
            // then we found a cycle.
            if (nextEdge.contains(start) && path.size() > 1) {
                return path.size() < maxCycleSize;
            }
        }
    }
}
