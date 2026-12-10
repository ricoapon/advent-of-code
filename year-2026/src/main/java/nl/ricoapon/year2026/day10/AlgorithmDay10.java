package nl.ricoapon.year2026.day10;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.framework.Algorithm;
import nl.ricoapon.graphs.DijkstraAlgorithm;
import nl.ricoapon.graphs.SimpleGraph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class AlgorithmDay10 implements Algorithm {
    record Puzzle(SimpleGraph<Coordinate2D> graph,
                  // Maps each robot coordinate to the endpoint it needs to reach.
                  Map<Coordinate2D, Coordinate2D> robotEndpoints) {
        public static Puzzle of(GridWithCoordinates<String> grid) {
            SimpleGraph<Coordinate2D> graph = new SimpleGraph<>();
            List<Coordinate2D> robotCoordinates = new ArrayList<>();
            List<Coordinate2D> endpointCoordinates = new ArrayList<>();
            grid.stream()
                    .filter(p -> !p.getR().equals("#"))
                    .forEach(p -> {
                        graph.addNode(p.getL());
                        for (Coordinate2D adjacent : grid.determineHorizontalAndVerticalAdjacentCoordinates(p.getL())) {
                            if (grid.getCell(adjacent).equals("#")) {
                                continue;
                            }
                            graph.addNode(adjacent);
                            graph.addEdge(p.getL(), adjacent);
                        }

                        if (p.getR().equals("@")) {
                            robotCoordinates.add(p.getL());
                        } else if (p.getR().equals("S")) {
                            endpointCoordinates.add(p.getL());
                        }
                    });

            // Endpoints are always on a single line, so they are read in the right order.
            Map<Coordinate2D, Coordinate2D> robotEndpoints = new HashMap<>();
            for (int i = 0; i < robotCoordinates.size(); i++) {
                robotEndpoints.put(robotCoordinates.get(i), endpointCoordinates.get(i));
            }

            return new Puzzle(graph, robotEndpoints);
        }

        private final static DijkstraAlgorithm<Coordinate2D> dijkstra = new DijkstraAlgorithm<>();

        public List<Long> shortestPaths() {
            return robotEndpoints.entrySet().stream()
                    .map(entry -> (long) dijkstra.determineShortestPath(graph, entry.getKey(), entry.getValue()))
                    .toList();
        }
    }

    private List<GridWithCoordinates<String>> of(String input) {
        return Stream.of(input.split("\\r?\\n\\r?\\n")).map(
                block -> GridWithCoordinates.ofString(block, s -> s)
        ).toList();
    }

    @Override
    public Object part1(String input) {
        return of(input).stream().map(Puzzle::of)
                .map(Puzzle::shortestPaths)
                .map(l -> l.stream().reduce(Long::sum).orElseThrow())
                .reduce((n, m) -> n * m).orElseThrow();
    }

    @Override
    public Object part2(String input) {
        return "x";
    }
}
