package nl.ricoapon.year2026.day3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import nl.ricoapon.Coordinate2D;

public record Square(Set<Coordinate2D> trees) {

    public Square(Coordinate2D tree1, Coordinate2D tree2, Coordinate2D tree3, Coordinate2D tree4) {
        this(Set.of(tree1, tree2, tree3, tree4));
    }

    public static List<Square> generateAllSquares(Coordinate2D tree1, Coordinate2D tree2) {
        if (tree1 == tree2) {
            return List.of();
        }

        // In this case, we have the exact two corners. So there is a unique square.
        if (tree1.x() != tree2.x() && tree1.y() != tree2.y()) {
            // Note that we sometimes get a rectangle instead of square.
            if (Math.abs(tree1.x() - tree2.x()) != Math.abs(tree1.y() - tree2.y())) {
                return List.of();
            }

            return List.of(new Square(tree1, tree2,
                    new Coordinate2D(tree1.x(), tree2.y()),
                    new Coordinate2D(tree2.x(), tree1.y())
            ));
        }

        Vector v = Vector.of(tree1, tree2);
        Square square1 = new Square(v.findAllFourPointsClockwise(tree1));
        Square square2 = new Square(v.findAllFourPointsCounterClockwise(tree1));
        return List.of(square1, square2);
    }

    public static List<Square> generateAllSquaresPart2(Coordinate2D tree1, Coordinate2D tree2) {
        if (tree1 == tree2) {
            return List.of();
        }

        // In this case, we either have the exact corners or we need to find a rotated square.
        if (tree1.x() != tree2.x() && tree1.y() != tree2.y()) {
            Vector v = Vector.of(tree1, tree2);
            // I don't understand exactly why, but for some reason I have to put tree2 here as input instead of v1.
            Square rotatedSquare1 = new Square(v.findAllFourPointsClockwise(tree2));
            Square rotatedSquare2 = new Square(v.findAllFourPointsCounterClockwise(tree2));

            var squares = new ArrayList<>(List.of(rotatedSquare1, rotatedSquare2));
            squares.addAll(generateAllSquares(tree1, tree2));
            return squares;
        }

        // Otherwise, we have an edge. This is the same as part 1.
        return generateAllSquares(tree1, tree2);
    }
}
