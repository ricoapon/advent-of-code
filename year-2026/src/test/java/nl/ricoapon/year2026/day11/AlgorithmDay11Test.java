package nl.ricoapon.year2026.day11;

import nl.ricoapon.framework.testrunner.AlgorithmDayTestRunnerUtil;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static nl.ricoapon.year2026.day11.AlgorithmDay11.consolidate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgorithmDay11Test {
    private final AlgorithmDayTestRunnerUtil algorithmDayTestRunnerUtil = new AlgorithmDayTestRunnerUtil(2026, 11);

    private AlgorithmDay11.Range range(int minAndMax) {
        return range(minAndMax, minAndMax);
    }

    private AlgorithmDay11.Range range(int min, int max) {
        return new AlgorithmDay11.Range(min, max);
    }

    @Test
    void testIntersection() {
        assertEquals(range(3,5), range(0, 5).intersection(range(3, 7)).orElseThrow());
        assertEquals(range(3,5), range(3, 7).intersection(range(0, 5)).orElseThrow());
        assertEquals(range(5), range(5, 7).intersection(range(0, 5)).orElseThrow());
        assertEquals(range(5), range(0, 5).intersection(range(5, 7)).orElseThrow());
        assertTrue(range(0, 5).intersection(range(6, 9)).isEmpty());
        assertTrue(range(6, 9).intersection(range(0, 5)).isEmpty());
    }

    @Test
    void testReverseWithoutIf() {
        AlgorithmDay11.Instruction instruction = AlgorithmDay11.Instruction.of("acc = acc + 100");
        assertEquals(List.of(range(100)), instruction.reverseApply(range(200)));
        assertEquals(List.of(range(100, 200)), instruction.reverseApply(range(200, 300)));

        instruction = AlgorithmDay11.Instruction.of("acc = 100 - acc");
        assertEquals(List.of(range(50)), instruction.reverseApply(range(50)));
        assertEquals(List.of(range(30, 50)), instruction.reverseApply(range(50, 70)));
    }


    @Test
    void testReverseApplyFullyOutsideBoundary() {
        AlgorithmDay11.Instruction instruction = AlgorithmDay11.Instruction.of("acc = acc + 100 if acc < 0");
        assertEquals(List.of(range(250, 300)), instruction.reverseApply(range(250, 300)));
    }

    @Test
    void testReverseApplyFullyInsideBoundary() {
        AlgorithmDay11.Instruction instruction = AlgorithmDay11.Instruction.of("acc = acc + 100 if acc < 50000");
        assertEquals(List.of(range(150, 200)), instruction.reverseApply(range(250, 300)));
    }

    @Test
    void testReverseApplyEdgeCases() {
        // Note: we consolidate the result for more readable results.
        AlgorithmDay11.Instruction instruction = AlgorithmDay11.Instruction.of("acc = 101 - acc if acc < 51");
        assertEquals(List.of(range(50, 51)), consolidate(instruction.reverseApply(range(51))));
        assertEquals(List.of(range(41, 60)), consolidate(instruction.reverseApply(range(40, 60))));

        instruction = AlgorithmDay11.Instruction.of("acc = acc + 10 if acc < 50");
        assertEquals(List.of(range(41), range(51)), consolidate(instruction.reverseApply(range(51))));
        assertEquals(List.of(range(30, 80)), consolidate(instruction.reverseApply(range(40, 80))));
    }

    @Test
    void testConsolidate() {
        List<AlgorithmDay11.Range> ranges = new ArrayList<>(List.of(
                new AlgorithmDay11.Range(0, 10),
                new AlgorithmDay11.Range(0, 10),
                new AlgorithmDay11.Range(15, 20),
                new AlgorithmDay11.Range(15, 16),
                new AlgorithmDay11.Range(19, 21),
                new AlgorithmDay11.Range(21, 25),
                new AlgorithmDay11.Range(26, 30)
        ));

        assertEquals(List.of(new AlgorithmDay11.Range(0, 10), new AlgorithmDay11.Range(15, 30)), consolidate(ranges));
    }

    @Test
    void part1_example() {
        algorithmDayTestRunnerUtil.testAllExamples(1);
    }

    @Test
    void part1() {
        algorithmDayTestRunnerUtil.testInput(1);
    }

    @Test
    void part2_example() {
        algorithmDayTestRunnerUtil.testAllExamples(2);
    }

    @Test
    void part2() {
        algorithmDayTestRunnerUtil.testInput(2);
    }
}
