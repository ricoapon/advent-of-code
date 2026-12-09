package nl.ricoapon.year2026.day8;

import nl.ricoapon.framework.Algorithm;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AlgorithmDay8 implements Algorithm {

    record Data(String seed, int start, int length) {
        public static Data of(String input) {
            Pattern pattern = Pattern.compile("""
                    Seed: (.*)
                    Password start: (\\d+)
                    Password length: (\\d+).*""");
            Matcher matcher = pattern.matcher(input);

            if (!matcher.find()) {
                throw new RuntimeException("Invalid input format");
            }

            return new Data(
                    matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3))
            );
        }
    }

    @Override
    public Object part1(String input) {
        Data data = Data.of(input);

        StringBuilder phrase = new StringBuilder(data.seed);
        int i = 0;
        while (phrase.length() < data.start + data.length) {
            phrase.append(new StringBuilder(phrase.substring(i, (i + 1) + i)).reverse());
            i++;
        }

        return phrase.substring(data.start - 1, data.start - 1 + data.length);
    }

    @Override
    public Object part2(String input) {
        // Idea that I don't have time to work out right now: I want to determine the final string character by character.
        // You can work out a specific index by working backwards. You can determine in which iteration it sits, because
        // index x is between `seed.length + n(n+1)/2` and `seed.length + (n+1)(n+2)/2`. Then you can determine the index
        // of x inside this range, which you need to reverse (so if you have a range from 11 to 14, and you have 12, then
        // it is index 1 in that range, reverse it to 2). You know that block n is always created from integers n to 2n.
        // So we get n + (reversed index of x in range) is the lower index that is the same character.
        // Now we can iteratively continue this until we find a value that is part of the seed. This is a relatively quick
        // process, so we can probably just do this 8 times (doing it for a range sounds very difficult and tedious).
        Data data = Data.of(input);
        StringBuilder result = new StringBuilder();
        for (long i = 0; i < data.length; i++) {
            long actualIndex = i + data.start - 1 + 100000000000000L;
            result.append(determineCharacterAtIndex(actualIndex, data.seed));
        }

        return result.toString();
    }

    // I keep the methods below separated, so I can test each of the functions separately.
    static String determineCharacterAtIndex(long x, String seed) {
        while (x >= seed.length()) {
            x = determineLowerEqualIndexOfX(x, seed.length());
        }

        return seed.substring((int) x, (int) x + 1);
    }

    static long determineLowerEqualIndexOfX(long x, int seedLength) {
        long iteration = determineIterationForX(x, seedLength);
        long reverseIndex = determineReverseIndexOfXInIteration(x, seedLength);

        return iteration - 1 + reverseIndex;
    }

    static long determineReverseIndexOfXInIteration(long x, int seedLength) {
        long iteration = determineIterationForX(x, seedLength);

        if (iteration == 0) {
            // The value should already be determined from the seed. Throw to indicate a programming error.
            throw new RuntimeException("Can only calculate for non-zero iteration");
        }

        // The iteration starting index is (n-1)n/2 + seedLength. The length of the iteration equals the iteration.
        // So the last index is the sum of that, but we need to take 0-index into account so minus 1.
        // If we subtract x, then we get the index counted from the end. This is the reverse index in the iteration range.
        return (iteration - 1) * iteration / 2 + seedLength + iteration - 1 - x;
    }

    // Note: we assume that x is 0-indexed. But seedLength is not an index.
    static long determineIterationForX(long x, int seedLength) {
        if (x < seedLength) {
            return 0;
        }

        // Solve `n(n+1) + seedLength = x` using abc-formula.
        double a = 0.5;
        double b = 0.5;
        double c = seedLength - 1 - x;
        double discriminant = b * b - 4 * a * c;
        // We have one negative and one positive solution. We can ignore the negative solution.
        double n = (-b + Math.sqrt(discriminant)) / (2 * a);

        return (long) Math.ceil(n);
    }
}
