package nl.ricoapon.year2026.day11;

import nl.ricoapon.framework.Algorithm;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class AlgorithmDay11 implements Algorithm {
    private final static Pattern ADD = Pattern.compile("acc = acc \\+ (-?\\d+) ?.*");
    private final static Pattern SUBTRACT = Pattern.compile("acc = (-?\\d+) - acc ?.*");
    private final static Pattern IF = Pattern.compile(".* if acc ([<>]) (-?\\d+)");

    interface Instruction {
        long apply(long acc);

        List<Long> reverseApply(long target);

        static Instruction of(String line) {
            Instruction instruction = null;
            Matcher add = ADD.matcher(line);
            if (add.find()) {
                instruction = new Add(Long.parseLong(add.group(1)));
            }
            Matcher subtract = SUBTRACT.matcher(line);
            if (subtract.find()) {
                instruction = new Subtract(Long.parseLong(subtract.group(1)));
            }

            Matcher ifMatcher = IF.matcher(line);
            if (ifMatcher.find()) {
                instruction = new InstructionWithIf(instruction, new MyPredicate(">".equals(ifMatcher.group(1)), Long.parseLong(ifMatcher.group(2))));
            }

            return instruction;
        }


        record MyPredicate(boolean greaterThan, long boundary) {
            boolean test(long value) {
                if (greaterThan && value > boundary) {
                    return true;
                } else if (!greaterThan && value < boundary) {
                    return true;
                }
                return false;
            }
        }

        record Add(long value) implements Instruction {
            @Override
            public long apply(long acc) {
                return value + acc;
            }

            @Override
            public List<Long> reverseApply(long target) {
                return List.of(target - value);
            }
        }

        record Subtract(long value) implements Instruction {
            @Override
            public long apply(long acc) {
                return value - acc;
            }

            @Override
            public List<Long> reverseApply(long target) {
                return List.of(value - target);
            }
        }

        record InstructionWithIf(Instruction instruction, MyPredicate predicate) implements Instruction {
            @Override
            public long apply(long acc) {
                return predicate.test(acc) ? instruction.apply(acc) : acc;
            }

            @Override
            public List<Long> reverseApply(long target) {
                List<Long> result = new ArrayList<>();
                // If the target is outside the range to apply the instruction, then the target itself is a valid value.
                if (!predicate.test(target)) {
                    result.add(target);
                }

                // When reverse applying, we need to make sure that it is actually possible to get to that value.
                // Note that the instructions we wrap always have a single result.
                long possible = instruction.reverseApply(target).getFirst();
                if (predicate.test(possible)) {
                    result.add(possible);
                }

                return result;
            }
        }
    }

    @Override
    public Object part1(String input) {
        List<Instruction> instructions = Stream.of(input.split("\\r?\\n")).map(Instruction::of).toList();
        long acc = 2026L;
        for (Instruction instruction : instructions) {
            acc = instruction.apply(acc);
        }
        return acc;
    }

    @Override
    public Object part2(String input) {
        return "x";
    }
}
