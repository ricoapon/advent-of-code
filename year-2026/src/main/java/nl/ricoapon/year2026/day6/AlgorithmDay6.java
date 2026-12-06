package nl.ricoapon.year2026.day6;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.framework.Algorithm;
import nl.ricoapon.graphs.DijkstraAlgorithm;
import nl.ricoapon.graphs.SimpleGraph;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AlgorithmDay6 implements Algorithm {
    private final DijkstraAlgorithm<String> dijkstra = new DijkstraAlgorithm<>();

    @Override
    public Object part1(String input) {
        var graph = of(input);

        // First, find the corners. These are the only nodes with only 2 edges. The exercise specifies that every node
        // is connected to all the surrounding nodes.
        List<String> corners = graph.getAllNodes().stream().filter(n -> graph.getAdjacentNodes(n).size() == 2).toList();

        // By determining the shortest paths between these corners, we know exactly the size of the square.
        String corner1 = corners.get(0);
        String corner2 = corners.get(1);
        String corner3 = corners.get(2);
        // We could be unfortunate to select two opposite corners. This ensures we always get one of the "adjacent" corners.
        int squareSize = Math.min(dijkstra.determineShortestPath(graph, corner1, corner2),
                dijkstra.determineShortestPath(graph, corner1, corner3));

        // The middle node is the only node that is exactly the same distance from each corner. The distance should equal
        // the size of the square.
        Set<String> result = corners.stream()
                .map(corner -> findNodesWithDistance(graph, corner, squareSize))
                .reduce((s1, s2) -> {
                    var mutableList = new HashSet<>(s1);
                    mutableList.retainAll(s2);
                    return mutableList;
                }).get();

        if (result.size() != 1) {
            throw new RuntimeException("Something went wrong with the algorithm");
        }

        return result.iterator().next();
    }

    private Set<String> findNodesWithDistance(SimpleGraph<String> graph, String source, int distance) {
        Set<String> nodesWithCurrentDistance = new HashSet<>(List.of(source));
        Set<String> visitedNodes = new HashSet<>();

        // We will walk through all unvisited nodes and increase distance by one every time. Because the graph is simple,
        // this kind of algorithm will work.
        int currentDistance = 0;
        while (currentDistance < distance) {
            visitedNodes.addAll(nodesWithCurrentDistance);
            nodesWithCurrentDistance = nodesWithCurrentDistance.stream()
                    .flatMap(n -> graph.getAdjacentNodes(n).stream())
                    .filter(n -> !visitedNodes.contains(n))
                    .collect(Collectors.toSet());
            currentDistance++;
        }

        return nodesWithCurrentDistance;
    }

    private SimpleGraph<String> of(String input) {
        SimpleGraph<String> graph = new SimpleGraph<>();

        for (String line : input.split("\\r?\\n")) {
            String from = line.substring(0, line.indexOf("-"));
            graph.addNode(from);
            List<String> tos = Stream.of(line.substring(line.indexOf("-") + 1).split(",")).toList();

            for (String to : tos) {
                graph.addNode(to);
                graph.addEdge(from, to);
            }
        }

        return graph;
    }

    @Override
    public Object part2(String input) {
        var graph = of(input);

        // First, find the corners. These are the only nodes with only 2 edges. The exercise specifies that every node
        // is connected to all the surrounding nodes.
        List<String> corners = graph.getAllNodes().stream().filter(n -> graph.getAdjacentNodes(n).size() == 2).toList();

        // We just pick a random node to be the top left.
        String cornerTopLeft = corners.get(0);
        // Pick another random node to be the top right. This node could be the opposite corner, which we don't want.
        // We use distances to verify it is correct.
        String cornerTopRight = corners.get(1);
        int distanceTopLeftToTopRight = dijkstra.determineShortestPath(graph, cornerTopLeft, cornerTopRight);
        int verificationDistance = dijkstra.determineShortestPath(graph, cornerTopLeft, corners.get(2));
        if (verificationDistance < distanceTopLeftToTopRight) {
            distanceTopLeftToTopRight = verificationDistance;
            cornerTopRight = corners.get(2);
        }

        // Determine the coordinates of nodes 1, 2 and 3.
        Coordinate2D c1 = determineCoordinateForNode(graph, cornerTopLeft, cornerTopRight, distanceTopLeftToTopRight, "1");
        Coordinate2D c2 = determineCoordinateForNode(graph, cornerTopLeft, cornerTopRight, distanceTopLeftToTopRight, "2");
        Coordinate2D c3 = determineCoordinateForNode(graph, cornerTopLeft, cornerTopRight, distanceTopLeftToTopRight, "3");

        // Now we need some math to unique determine the transformation to end up with the given coordinates from the puzzle.
        // We can either flip or rotate the grid. However, we also need a translation, because I assumed that the top left
        // corner is (0,0). First I will figure out the flip/rotate, and then translate is easy.
        // The coordinates 1,2,3 form a triangle. There are only 6 ways to change the grid. For whatever change, we can
        // check the properties of the triangle. If they hold, we found the right orientation.

        //noinspection Convert2MethodRef
        List<UnaryOperator<Coordinate2D>> changes = List.of(
                c -> rotate90(c),
                c -> rotate90(rotate90(c)),
                c -> rotate90(rotate90(rotate90(c))),
                c -> flip(rotate90(c)),
                c -> flip(rotate90(rotate90(c))), // This is actually the identity method
                c -> flip(rotate90(rotate90(rotate90(c)))));

        UnaryOperator<Coordinate2D> change = changes.stream()
                .filter(f -> isCorrectTriangleOrientation(f.apply(c1), f.apply(c2), f.apply(c3)))
                .findFirst().orElseThrow();

        // Now we need to find the translation.
        Coordinate2D translation = new Coordinate2D(47 - change.apply(c1).x(), 30 - change.apply(c1).y());

        // So now we can determine 2026!
        Coordinate2D c2026Before = determineCoordinateForNode(graph, cornerTopLeft, cornerTopRight, distanceTopLeftToTopRight, "2026");
        Coordinate2D c2026After = change.apply(c2026Before).sum(translation);

        return c2026After.x() + "," + c2026After.y();
    }

    private static Coordinate2D flip(Coordinate2D c) {
        return new Coordinate2D(-c.x(), c.y());
    }

    private static Coordinate2D rotate90(Coordinate2D c) {
        return new Coordinate2D(-c.y(), c.x());
    }

    private boolean isCorrectTriangleOrientation(Coordinate2D c1, Coordinate2D c2, Coordinate2D c3) {
        // c2 should have minimal x and maximal y.
        if (min(c1.x(), c2.x(), c3.x()) != c2.x() || max(c1.y(), c2.y(), c3.y()) != c2.y()) {
            return false;
        }

        // c1 should have middle x and maximal y.
        if (middle(c1.x(), c2.x(), c3.x()) != c1.x() || min(c1.y(), c2.y(), c3.y()) != c1.y()) {
            return false;
        }

        // c3 should have maximal x and middle y.
        if (max(c1.x(), c2.x(), c3.x()) != c3.x() || middle(c1.y(), c2.y(), c3.y()) != c3.y()) {
            return false;
        }

        return true;
    }

    private static int min(int a, int b, int c) {
        return Math.min(a, Math.min(b, c));
    }

    private static int middle(int a, int b, int c) {
        return Stream.of(a, b, c).filter(x -> x < max(a, b, c)).filter(x -> x > min(a, b, c)).findFirst().orElseThrow();
    }

    private static int max(int a, int b, int c) {
        return Math.max(a, Math.max(b, c));
    }

    // If we choose a single corner to be (0,0) and also choose (1,0), then the entire grid is determined.
    private Coordinate2D determineCoordinateForNode(SimpleGraph<String> graph, String cornerTopLeft, String cornerTopRight, int a, String node) {
        // If we check the distance from a corner to the node, we know that the node must be on the diagonal line of nodes
        // that are that distance from the corner. If we use two corners, those diagonals intersect on a single point.
        int distanceTopLeft = dijkstra.determineShortestPath(graph, cornerTopLeft, node);
        int distanceTopRight = dijkstra.determineShortestPath(graph, cornerTopRight, node);

        // All nodes that are distance d1 from the top left corner are nodes (x,y) with x+y=d1.
        // All nodes that are distance d2 from the top right corner (a,0) are nodes (x,y) with x-y=a-d2.
        // Using this math, we can uniquely determine the coordinate to the given node.
        int y = (distanceTopLeft + distanceTopRight - a) / 2;
        int x = distanceTopLeft - y;

        return new Coordinate2D(x, y);
    }
}
