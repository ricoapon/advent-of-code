package nl.ricoapon.year2026.day7;

import nl.ricoapon.Coordinate2D;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface Operation {
    String node();
    Coordinate2D determine(Function<String, Coordinate2D> determineOthers);

    List<String> getRelated();

    Pattern AT = Pattern.compile("(.*) is at (\\d+),(\\d+)");
    Pattern FROM = Pattern.compile("(.*) is (\\+?-?\\d+),(\\+?-?\\d+) from (.*)");
    Pattern BETWEEN = Pattern.compile("(.*) is between (.*) and (.*)");

    static Operation of(String line) {
        Matcher at = AT.matcher(line);
        if (at.find()) {
            return new At(at.group(1), Integer.parseInt(at.group(2)), Integer.parseInt(at.group(3)));
        }

        Matcher from = FROM.matcher(line);
        if (from.find()) {
            return new From(from.group(1), Integer.parseInt(from.group(2)), Integer.parseInt(from.group(3)), from.group(4));
        }

        Matcher between = BETWEEN.matcher(line);
        if (between.find()) {
            return new Between(between.group(1), between.group(2), between.group(3));
        }

        throw new RuntimeException("Line should always match one of the three");
    }

    record At(String node, int x, int y) implements Operation {
        @Override
        public Coordinate2D determine(Function<String, Coordinate2D> determineOthers) {
            return new Coordinate2D(x, y);
        }

        @Override
        public List<String> getRelated() {
            return List.of();
        }
    }

    record From(String node, int x, int y, String from) implements Operation {
        @Override
        public Coordinate2D determine(Function<String, Coordinate2D> determineOthers) {
            return determineOthers.apply(from).sum(new Coordinate2D(x, y));
        }

        @Override
        public List<String> getRelated() {
            return List.of(from);
        }
    }

    record Between(String node, String a, String b) implements Operation {
        @Override
        public Coordinate2D determine(Function<String, Coordinate2D> determineOthers) {
            Coordinate2D coordinateA = determineOthers.apply(a);
            Coordinate2D coordinateB = determineOthers.apply(b);
            return new Coordinate2D((coordinateA.x() + coordinateB.x()) / 2, (coordinateA.y() + coordinateB.y()) / 2);
        }

        @Override
        public List<String> getRelated() {
            return List.of(a, b);
        }
    }
}
