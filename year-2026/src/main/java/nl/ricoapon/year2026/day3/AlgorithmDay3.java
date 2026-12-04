package nl.ricoapon.year2026.day3;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import nl.ricoapon.Coordinate2D;
import nl.ricoapon.GridWithCoordinates;
import nl.ricoapon.framework.Algorithm;

public class AlgorithmDay3 implements Algorithm {
    private static enum Value {
        TREE,
        EMPTY;

        public static Value of(String s) {
            if ("#".equals(s)) {
                return TREE;
            }

            return EMPTY;
        }
    }

    @Override
    public Object part1(String input) {
        GridWithCoordinates<Value> grid = GridWithCoordinates.ofString(input, Value::of);
        Set<Coordinate2D> trees = grid.stream().filter(p -> p.getR() == Value.TREE).map(p -> p.getL()).collect(Collectors.toSet());

        Set<Square> squares = new HashSet<>();

        // Not really optimized, which isn't needed. I just rely on Set to avoid any duplicates.
        for (Coordinate2D tree1 : trees) {
            for (Coordinate2D tree2 : trees) {
                for (Square square : Square.generateAllSquares(tree1, tree2)) {
                    if (trees.containsAll(square.getTrees())) {
                        squares.add(square);
                    }
                }
            }
        }

        return squares.size();
    }

    @Override
    public Object part2(String input) {
        GridWithCoordinates<Value> grid = GridWithCoordinates.ofString(input, Value::of);
        Set<Coordinate2D> trees = grid.stream().filter(p -> p.getR() == Value.TREE).map(p -> p.getL()).collect(Collectors.toSet());

        Set<Square> squares = new HashSet<>();

        // Not really optimized, which isn't needed. I just rely on Set to avoid any duplicates.
        for (Coordinate2D tree1 : trees) {
            for (Coordinate2D tree2 : trees) {
                for (Square square : Square.generateAllSquaresPart2(tree1, tree2)) {
                    if (trees.containsAll(square.getTrees())) {
                        squares.add(square);
                    }
                }
            }
        }

        return squares.size();
    }
}
