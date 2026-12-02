package nl.ricoapon.year2026.day1;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import nl.ricoapon.framework.Algorithm;

public class AlgorithmDay1 implements Algorithm {
    @Override
    public Object part1(String input) {
        return Stream.of(input.split("\\r?\\n"))
                .map(Long::parseLong)
                .collect(Collectors.groupingBy(x -> x, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(3)
                .mapToLong(x -> x.getKey())
                .reduce(1L, (x, y) -> x * y);
    }

    @Override
    public Object part2(String input) {
        return Stream.of(input.split("\\r?\\n"))
                .map(Long::parseLong)
                .collect(Collectors.groupingBy(x -> x, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue())
                .limit(3)
                .mapToLong(x -> x.getKey())
                .reduce(1L, (x, y) -> x * y);
    }
}
