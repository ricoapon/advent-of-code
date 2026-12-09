package nl.ricoapon.year2026.day8;

import nl.ricoapon.framework.testrunner.AlgorithmDayTestRunnerUtil;
import org.junit.jupiter.api.Test;

import static nl.ricoapon.year2026.day8.AlgorithmDay8.determineIterationForX;
import static nl.ricoapon.year2026.day8.AlgorithmDay8.determineLowerEqualIndexOfX;
import static nl.ricoapon.year2026.day8.AlgorithmDay8.determineReverseIndexOfXInIteration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AlgorithmDay8Test {
    private final AlgorithmDayTestRunnerUtil algorithmDayTestRunnerUtil = new AlgorithmDayTestRunnerUtil(2026, 8);

    @Test
    void testDetermineIterationForX() {
        assertEquals(0, determineIterationForX(5, 8));
        assertEquals(1, determineIterationForX(8, 8));
        assertEquals(3, determineIterationForX(13, 8));
    }

    @Test
    void testDetermineReverseIndexOfXInIteration() {
        assertThrows(RuntimeException.class, () -> determineReverseIndexOfXInIteration(1, 8));
        assertEquals(0, determineReverseIndexOfXInIteration(17, 8));
        assertEquals(1, determineReverseIndexOfXInIteration(16, 8));
        assertEquals(2, determineReverseIndexOfXInIteration(15, 8));
        assertEquals(3, determineReverseIndexOfXInIteration(14, 8));
        assertEquals(0, determineReverseIndexOfXInIteration(13, 8));
        assertEquals(1, determineReverseIndexOfXInIteration(12, 8));
        assertEquals(2, determineReverseIndexOfXInIteration(11, 8));
        assertEquals(0, determineReverseIndexOfXInIteration(10, 8));
        assertEquals(1, determineReverseIndexOfXInIteration(9, 8));
        assertEquals(0, determineReverseIndexOfXInIteration(8, 8));
    }

    @Test
    void testDetermineLowerEqualIndexOfX() {
        assertEquals(0, determineLowerEqualIndexOfX(8, 8));
        assertEquals(2, determineLowerEqualIndexOfX(9, 8));
        assertEquals(1, determineLowerEqualIndexOfX(10, 8));
        assertEquals(4, determineLowerEqualIndexOfX(11, 8));
        assertEquals(3, determineLowerEqualIndexOfX(12, 8));
        assertEquals(2, determineLowerEqualIndexOfX(13, 8));
        assertEquals(6, determineLowerEqualIndexOfX(14, 8));
        assertEquals(5, determineLowerEqualIndexOfX(15, 8));
        assertEquals(4, determineLowerEqualIndexOfX(16, 8));
        assertEquals(3, determineLowerEqualIndexOfX(17, 8));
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
