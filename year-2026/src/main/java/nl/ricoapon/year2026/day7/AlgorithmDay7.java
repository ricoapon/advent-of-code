package nl.ricoapon.year2026.day7;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.framework.Algorithm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AlgorithmDay7 implements Algorithm {
    @Override
    public Object part1(String input) {
        var operations = of(input);
        Map<String, Coordinate2D> determined = new HashMap<>();
        var shovel = determine("SHOVEL", operations, determined);

        return shovel.x() + "," + shovel.y();
    }

    private Coordinate2D determine(String node, Map<String, List<Operation>> operations, Map<String, Coordinate2D> determined) {
        if (determined.containsKey(node)) {
            return determined.get(node);
        }

        if (!operations.containsKey(node)) {
            throw new RuntimeException("Does not contain '" + node + "'");
        }

        // Modification for part 2 requires List<Operation>, but for part 1 we can always assume it is size 1.
        Operation operation = operations.get(node).getFirst();
        Coordinate2D coordinate = operation.determine((x) -> determine(x, operations, determined));
        determined.put(node, coordinate);
        return coordinate;
    }

    private Map<String, List<Operation>> of(String input) {
        Map<String, List<Operation>> result = new HashMap<>();

        for (String line : input.split("\\r?\\n")) {
            String node = line.substring(0, line.indexOf(" is "));
            Operation operation = Operation.of(line);

            if (result.containsKey(node)) {
                result.get(node).add(operation);
            } else {
                result.put(node, new ArrayList<>(List.of(operation)));
            }
        }

        return result;
    }

    @Override
    public Object part2(String input) {
        return "x";
    }
}
