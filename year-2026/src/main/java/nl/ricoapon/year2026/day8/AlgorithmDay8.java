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
        return "x";
    }
}
