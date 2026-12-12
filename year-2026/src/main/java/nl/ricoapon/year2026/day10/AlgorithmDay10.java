package nl.ricoapon.year2026.day10;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.Pair;
import nl.ricoapon.framework.Algorithm;
import nl.ricoapon.graphs.AStarAlgorithm;
import nl.ricoapon.graphs.DijkstraAlgorithm;
import nl.ricoapon.graphs.SimpleGraph;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class AlgorithmDay10 implements Algorithm {
    record Puzzle(SimpleGraph<Coordinate2D> graph,
                  // Each index of robot matches each index of endpoints.
                  List<Coordinate2D> robots,
                  List<Coordinate2D> endpoints) {
        public static Puzzle of(GridWithCoordinates<String> grid) {
            SimpleGraph<Coordinate2D> graph = new SimpleGraph<>();
            List<Coordinate2D> robots = new ArrayList<>();
            List<Coordinate2D> endpoints = new ArrayList<>();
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
                            robots.add(p.getL());
                        } else if (p.getR().equals("S")) {
                            endpoints.add(p.getL());
                        }
                    });

            return new Puzzle(graph, robots, endpoints);
        }

        public List<Pair<Coordinate2D, Coordinate2D>> robotEndpoints() {
            var result = new ArrayList<Pair<Coordinate2D, Coordinate2D>>();
            for (int i = 0; i < robots.size(); i++) {
                result.add(new Pair<>(robots.get(i), endpoints.get(i)));
            }
            return result;
        }

        public List<Long> shortestPaths() {
            return robotEndpoints().stream()
                    .map(entry -> (long) DijkstraAlgorithm.determineShortestPath(graph, entry.getL(), entry.getR()))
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
        return of(input).stream().map(Puzzle::of)
                .map(GraphView::new)
                .map(g -> AStarAlgorithm.determineShortestPath(g, g.getRobot(), g.getEndpoint(), g::heuristic))
                .reduce((n, m) -> n * m).orElseThrow();
    }

    // We use a lot of collections. To avoid confusion, we give this collection a name.
    static class Node extends ArrayList<Coordinate2D> {
        Node() {
        }

        Node(Collection<? extends Coordinate2D> coordinates) {
            super(coordinates);
        }
    }

    static class GraphView extends SimpleGraph<Node> {
        private final Puzzle puzzle;
        // Using manhattan distance finishes the algorithm as well, but it takes 30 seconds. If we use a heuristic where
        // we use the distance to the endpoint (which is very easy to calculate beforehand), we find it almost instantly.
        private final List<Map<Coordinate2D, Integer>> heuristicMap;

        public GraphView(Puzzle puzzle) {
            this.puzzle = puzzle;
            this.heuristicMap = puzzle.endpoints.stream().map(endpoint -> createDistanceMap(puzzle.graph, endpoint)).toList();
        }

        @Override
        public boolean containsNode(Node node) {
            return node.stream().allMatch(puzzle.graph::containsNode);
        }

        private final Map<Node, Set<Node>> cachedAdjacentNodes = new HashMap<>();

        @Override
        public Set<Node> getAdjacentNodes(Node node) {
            if (cachedAdjacentNodes.containsKey(node)) {
                return cachedAdjacentNodes.get(node);
            }

            // A node should be a direction (down, left, right, up) applied to all the robots. If a robot cannot move,
            // it just stands still.
            Set<Node> result = new HashSet<>();
            for (UnaryOperator<Coordinate2D> direction : List.<UnaryOperator<Coordinate2D>>of(
                    (c) -> new Coordinate2D(c.x(), c.y() - 1),
                    (c) -> new Coordinate2D(c.x(), c.y() + 1),
                    (c) -> new Coordinate2D(c.x() - 1, c.y()),
                    (c) -> new Coordinate2D(c.x() + 1, c.y())
            )) {
                Node newNode = new Node();
                for (Coordinate2D robot : node) {
                    Coordinate2D newCoordinate = direction.apply(robot);
                    newNode.add(puzzle.graph.containsNode(newCoordinate) ? newCoordinate : robot);
                }
                result.add(newNode);
            }

            // We want to avoid self-loops.
            result.remove(node);

            cachedAdjacentNodes.put(node, result);

            return result;
        }

        public double heuristic(Node node) {
            return IntStream.range(0, node.size()).map(i -> heuristicMap.get(i).get(node.get(i)))
                    .max().orElse(0);
        }

        @Override
        public Set<Node> getAllNodes() {
            throw new RuntimeException("Not implemented");
        }

        public Node getRobot() {
            return new Node(puzzle.robots);
        }

        public Node getEndpoint() {
            return new Node(puzzle.endpoints);
        }
    }

    // Reverse BFS to create the distance from each reachable coordinate to the target. Copied the Dijkstra code.
    @SuppressWarnings("DuplicatedCode")
    private static Map<Coordinate2D, Integer> createDistanceMap(SimpleGraph<Coordinate2D> graph, Coordinate2D target) {
        Map<Coordinate2D, Integer> distance = new HashMap<>();
        distance.put(target, 0);

        PriorityQueue<Coordinate2D> queue = new PriorityQueue<>(Comparator.comparingInt(distance::get));
        queue.add(target);
        Set<Coordinate2D> seen = new HashSet<>();
        seen.add(target);

        while (!queue.isEmpty()) {
            Coordinate2D top = queue.poll();

            for (Coordinate2D adjacent : graph.getAdjacentNodes(top)) {
                int currentDistance = 1 + distance.getOrDefault(top, Integer.MAX_VALUE);

                if (currentDistance < distance.getOrDefault(adjacent, Integer.MAX_VALUE)) {
                    distance.put(adjacent, currentDistance);
                }

                if (!seen.contains(adjacent)) {
                    queue.add(adjacent);
                    seen.add(adjacent);
                }
            }
        }

        return distance;
    }
}
