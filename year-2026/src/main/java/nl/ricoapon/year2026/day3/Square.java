package nl.ricoapon.year2026.day3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import nl.ricoapon.Coordinate2D;

public class Square {
    private final Set<Coordinate2D> trees;

    public Square(Coordinate2D tree1, Coordinate2D tree2, Coordinate2D tree3, Coordinate2D tree4) {
        this.trees = Set.of(tree1, tree2, tree3, tree4);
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

        // Otherwise, we have an edge. So we can generate a square to either side.
        if (tree1.x() == tree2.x()) {
            int side = Math.abs(tree1.y() - tree2.y());
            Square square1 = new Square(tree1, tree2,
                new Coordinate2D(tree1.x() + side, tree1.y()),
                new Coordinate2D(tree2.x() + side, tree2.y())
            );
             Square square2 = new Square(tree1, tree2,
                new Coordinate2D(tree1.x() - side, tree1.y()),
                new Coordinate2D(tree2.x() - side, tree2.y())
            );

            return List.of(square1, square2);
        }

        // Same situation, but now y's are equal.
        int side = Math.abs(tree1.x() - tree2.x());
        Square square1 = new Square(tree1, tree2,
            new Coordinate2D(tree1.x(), tree1.y() + side),
            new Coordinate2D(tree2.x(), tree2.y() + side)
        );
            Square square2 = new Square(tree1, tree2,
            new Coordinate2D(tree1.x(), tree1.y() - side),
            new Coordinate2D(tree2.x(), tree2.y() - side)
        );

        return List.of(square1, square2);
    }

    public static List<Square> generateAllSquaresPart2(Coordinate2D tree1, Coordinate2D tree2) {
        if (tree1 == tree2) {
            return List.of();
        }

        // In this case, we either have the exact corners or we need to find a rotated square.
        if (tree1.x() != tree2.x() && tree1.y() != tree2.y()) {
            int diffX = Math.abs(tree1.x() - tree2.x());
            int diffY = Math.abs(tree1.y() - tree2.y());
            Square rotatedSquare1 = new Square(
                tree1, tree2,
                new Coordinate2D(tree1.x() - diffY, tree1.y() - diffX),
                new Coordinate2D(tree2.x() - diffY, tree2.y() - diffX)
            );
            Square rotatedSquare2 = new Square(
                tree1, tree2,
                new Coordinate2D(tree1.x() + diffY, tree1.y() + diffX),
                new Coordinate2D(tree2.x() + diffY, tree2.y() + diffX)
            );

            var squares = new ArrayList<>(List.of(rotatedSquare1, rotatedSquare2));
            squares.addAll(generateAllSquares(tree1, tree2));
            return squares;
        }

        // Otherwise, we have an edge. This is the same as part 1.
        return generateAllSquares(tree1, tree2);
    }

    
    public Set<Coordinate2D> getTrees() {
        return this.trees;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((trees == null) ? 0 : trees.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Square other = (Square) obj;
        if (trees == null) {
            if (other.trees != null)
                return false;
        } else if (!trees.equals(other.trees))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return "Square [trees=" + trees + "]";
    }
}
