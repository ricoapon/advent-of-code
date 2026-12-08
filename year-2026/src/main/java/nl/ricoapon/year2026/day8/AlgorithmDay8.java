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
        return "x";
    }
}
