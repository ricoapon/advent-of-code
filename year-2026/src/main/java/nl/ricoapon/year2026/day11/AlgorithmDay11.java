package nl.ricoapon.year2026.day11;

import nl.ricoapon.framework.Algorithm;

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
        }

        record Subtract(long value) implements Instruction {
            @Override
            public long apply(long acc) {
                return value - acc;
            }
        }

        record InstructionWithIf(Instruction instruction, MyPredicate predicate) implements Instruction {
            @Override
            public long apply(long acc) {
                return predicate.test(acc) ? instruction.apply(acc) : acc;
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
