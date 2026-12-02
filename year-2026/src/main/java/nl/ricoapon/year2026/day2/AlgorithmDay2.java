package nl.ricoapon.year2026.day2;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import nl.ricoapon.framework.Algorithm;

public class AlgorithmDay2 implements Algorithm {
    private static enum Waypoint {
        r,
        o,
        y,
        g,
        b,
        v;

        public int distanceTo(Waypoint other) {
            int i = this.ordinal();
            int j = other.ordinal();

            if (i < j) {
                return j - i;
            }

            return j - i + Waypoint.values().length;
        }
    }

    @Override
    public Object part1(String input) {
        return determineDistanceForProgram(Stream.of(input.split("")).map(Waypoint::valueOf).toList());
    }

    private int determineDistanceForProgram(List<Waypoint> program) {
        Waypoint current = Waypoint.r;
        int totalDistance = 0;
        for (Waypoint nextWaypoint : program) {
            totalDistance += current.distanceTo(nextWaypoint);
            current = nextWaypoint;
        }

        return totalDistance;
    }

    @Override
    public Object part2(String input) {
        // The new program will always be repeating the same waypoint and never repeats
        // again after it.
        // So if we can determine the optimal order, we can then repeat the number of
        // waypoints.

        Set<Waypoint> existingWaypoints = Stream.of(input.split("")).map(Waypoint::valueOf).collect(Collectors.toSet());
        int total = existingWaypoints.size();
        List<Waypoint> bestOrder = new ArrayList<>();
        Waypoint currentWaypoint = Waypoint.r;
        while (bestOrder.size() < total) {
            Waypoint nextBest = existingWaypoints.stream().sorted(Comparator.comparing(currentWaypoint::distanceTo).reversed())
                    .findFirst().get();
            existingWaypoints.remove(nextBest);
            bestOrder.add(nextBest);
        }

        // Alternatively, we could create a counting set and duplicate strings, but I found this easier to implement.
        List<Waypoint> bestProgram = Stream.of(input.split("")).map(Waypoint::valueOf)
                .sorted(Comparator.comparing(w -> bestOrder.indexOf(w)))
                .toList();

        return determineDistanceForProgram(bestProgram);
    }
}
