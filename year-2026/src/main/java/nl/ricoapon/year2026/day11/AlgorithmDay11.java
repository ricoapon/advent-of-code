package nl.ricoapon.year2026.day11;

import nl.ricoapon.framework.Algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AlgorithmDay11 implements Algorithm {
    private final static Pattern ADD = Pattern.compile("acc = acc \\+ (-?\\d+) ?.*");
    private final static Pattern SUBTRACT = Pattern.compile("acc = (-?\\d+) - acc ?.*");
    private final static Pattern IF = Pattern.compile(".* if acc ([<>]) (-?\\d+)");

    // Range is inclusive.
    public record Range(long min, long max) {
        public Range {
            if (min > max) {
                throw new RuntimeException("Incorrect range creation");
            }
        }

        public long size() {
            return max - min + 1;
        }

        // Return the intersection of the two ranges. This could be empty.
        public Optional<Range> intersection(Range other) {
            if (max < other.min || other.max < min) {
                return Optional.empty();
            }

            return Optional.of(new Range(Math.max(min, other.min), Math.min(max, other.max)));
        }
    }

    interface Instruction {
        long apply(long acc);

        List<Range> reverseApply(Range range);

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

            public Range allValuesThatSatisfy() {
                if (greaterThan) {
                    return new Range(boundary + 1, Long.MAX_VALUE);
                } else {
                    return new Range(Long.MIN_VALUE, boundary - 1);
                }
            }

            public Range allValuesThatDoNotSatisfy() {
                if (greaterThan) {
                    return new Range(Long.MIN_VALUE, boundary);
                } else {
                    return new Range(boundary, Long.MAX_VALUE);
                }
            }
        }

        record Add(long value) implements Instruction {
            @Override
            public long apply(long acc) {
                return value + acc;
            }

            @Override
            public List<Range> reverseApply(Range range) {
                return List.of(new Range(range.min - value, range.max - value));
            }
        }

        record Subtract(long value) implements Instruction {
            @Override
            public long apply(long acc) {
                return value - acc;
            }

            @Override
            public List<Range> reverseApply(Range range) {
                return List.of(new Range(value - range.max, value - range.min));
            }
        }

        record InstructionWithIf(Instruction instruction, MyPredicate predicate) implements Instruction {
            @Override
            public long apply(long acc) {
                return predicate.test(acc) ? instruction.apply(acc) : acc;
            }

            @Override
            public List<Range> reverseApply(Range range) {
                List<Range> result = new ArrayList<>();

                // All the items that don't satisfy the predicate are mapped to themselves, so they work anyhow.
                range.intersection(predicate.allValuesThatDoNotSatisfy()).ifPresent(result::add);

                // Now there are elements that could also map to the range, as long as they satisfy the predicate.
                instruction.reverseApply(range).getFirst()
                        .intersection(predicate.allValuesThatSatisfy()).ifPresent(result::add);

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
        List<Instruction> instructions = Stream.of(input.split("\\r?\\n")).map(Instruction::of).toList().reversed();
        List<Range> ranges = new ArrayList<>(List.of(new Range(2026L, 2026L)));
        for (Instruction instruction : instructions) {
            ranges = ranges.stream().flatMap(range -> instruction.reverseApply(range).stream()).collect(Collectors.toCollection(ArrayList::new));
            ranges = consolidate(ranges);
        }
        return ranges.stream().mapToLong(Range::size).sum();
    }

    @SuppressWarnings("ConstantValue")
    static List<Range> consolidate(List<Range> ranges) {
        ranges.sort(Comparator.comparingLong(Range::min).thenComparingLong(Range::max));

        List<Range> result = new ArrayList<>();
        while (!ranges.isEmpty()) {
            Range range = ranges.getFirst();

            // Check if we need to merge it with the previous range.
            if (!result.isEmpty()) {
                Range previousRange = result.getLast();
                if (previousRange.max >= range.min - 1 && previousRange.max < range.max) {
                    result.remove(previousRange);
                    result.add(new Range(previousRange.min, range.max));
                    continue;
                } else if (previousRange.max >= range.min - 1 && previousRange.max >= range.max) {
                    // The previous range overlaps the current range, so we do nothing.
                    ranges.removeFirst();
                    continue;
                }

                // If we don't overlap with the previous range, we continue with the rest of the code.
            }

            result.add(range);
            ranges.removeFirst();
        }
        return result;
    }
}
