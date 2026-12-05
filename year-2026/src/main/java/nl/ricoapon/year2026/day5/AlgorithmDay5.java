package nl.ricoapon.year2026.day5;

import nl.ricoapon.framework.Algorithm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Stream;

public class AlgorithmDay5 implements Algorithm {
    private List<Operation> parseOperations(String input) {
        return Stream.of(input.split(" ")).map(Operation::of).toList();
    }

    @Override
    public Object part1(String input) {
        List<Operation> operations = new ArrayList<>(parseOperations(input));
        operations.add(new Operation.DoNothing());

        Set<Long> allReachedValues = new HashSet<>();

        for (Operation operation1 : operations) {
            for (Operation operation2 : operations) {
                for (Operation operation3 : operations) {
                    long newReachedValue = operation3.apply(operation2.apply(operation1.apply(0L)));
                    allReachedValues.add(newReachedValue);
                }
            }
        }

        return allReachedValues.stream().mapToLong(x -> x).sum();
    }

    @Override
    public Object part2(String input) {
        List<Operation> operations = new ArrayList<>(parseOperations(input));

        Set<Long> allReachedValues = new HashSet<>(List.of(0L));
        Map<Operation, Queue<Long>> valuesToTest = new HashMap<>();

        for (Operation operation : operations) {
            valuesToTest.put(operation, new LinkedList<>(List.of(0L)));
        }

        boolean addedNewReachedValue = true;
        while (addedNewReachedValue) {
            addedNewReachedValue = false;

            for (Map.Entry<Operation, Queue<Long>> entry : valuesToTest.entrySet()) {
                while(!entry.getValue().isEmpty()) {
                    long newReachedValue = entry.getKey().applyPart2(entry.getValue().poll());
                    if (allReachedValues.contains(newReachedValue)) {
                        continue;
                    }

                    allReachedValues.add(newReachedValue);
                    for (Operation operation : operations) {
                        valuesToTest.get(operation).add(newReachedValue);
                    }
                    addedNewReachedValue = true;
                }
            }
        }

        return allReachedValues.stream().mapToLong(x -> x).sum();
    }
}
