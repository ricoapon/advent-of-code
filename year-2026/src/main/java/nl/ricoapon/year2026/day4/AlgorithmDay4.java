package nl.ricoapon.year2026.day4;

import nl.ricoapon.framework.Algorithm;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class AlgorithmDay4 implements Algorithm {
    @Override
    public Object part1(String input) {
        List<String> lines = Stream.of(input.split("\\r?\\n")).toList();
        return lines.stream().mapToInt(this::lowestLengthPossible).sum();
    }

    private int lowestLengthPossible(String line) {
        int lowestPossible = 1;
        // This will always finish at some point, since using a length equal to the size of the line will always work.
        while (!verifyLengthIsPossible(lowestPossible, line)) {
            lowestPossible++;
        }

        return lowestPossible;
    }

    private boolean verifyLengthIsPossible(int n, String line) {
        // Faster than list with index.
        Map<Integer, Character> solution = new HashMap<>();

        int index = 0;
        for (Character c : line.toCharArray()) {
            if (c != '?') {
                if (solution.containsKey(index) && solution.get(index) != c) {
                    return false;
                } else {
                    solution.put(index, c);
                }
            }

            index = (index + 1) % n;
        }

        return true;
    }

    @Override
    public Object part2(String input) {
        String line = input.replaceAll("\\r?\\n", "");
        return lowestLengthPossible(line);
    }
}
