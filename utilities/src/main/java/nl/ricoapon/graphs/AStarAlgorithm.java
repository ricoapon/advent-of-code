package nl.ricoapon.graphs;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.function.Function;

public class AStarAlgorithm {
    private record QueueEntry<N>(N node, int distance, double priority) {
    }

    /**
     * Finds the shortest path using a lower-bound estimate of the remaining distance.
     * The estimate must be zero at the target.
     */
    public static <N> int determineShortestPath(SimpleGraph<N> graph, N source, N target, Function<N, Double> score) {
        Map<N, Integer> distance = new HashMap<>();
        distance.put(source, 0);

        PriorityQueue<QueueEntry<N>> queue = new PriorityQueue<>(Comparator.comparingDouble(QueueEntry::priority));
        queue.add(new QueueEntry<>(source, 0, score.apply(source)));

        while (!queue.isEmpty()) {
            QueueEntry<N> current = queue.poll();
            if (current.distance() != distance.get(current.node())) {
                continue;
            }
            if (Objects.equals(current.node(), target)) {
                return current.distance();
            }

            int nextDistance = current.distance() + 1;
            for (N adjacent : graph.getAdjacentNodes(current.node())) {
                if (nextDistance < distance.getOrDefault(adjacent, Integer.MAX_VALUE)) {
                    distance.put(adjacent, nextDistance);
                    queue.add(new QueueEntry<>(adjacent, nextDistance, nextDistance + score.apply(adjacent)));
                }
            }
        }

        return Integer.MAX_VALUE;
    }
}
