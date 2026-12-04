package nl.ricoapon.year2026.day3;

import nl.ricoapon.Coordinate2D;

import java.util.HashSet;
import java.util.Set;

public record Vector(int x, int y) {

    public static Vector of(Coordinate2D a, Coordinate2D b) {
        return new Vector(a.x() - b.x(), a.y() - b.y());
    }

    public Coordinate2D plus(Coordinate2D c) {
        return new Coordinate2D(c.x() + x, c.y() + y);
    }

    public Coordinate2D minus(Coordinate2D c) {
        return new Coordinate2D(c.x() - x, c.y() - y);
    }

    @SuppressWarnings("SuspiciousNameCombination")
    public Vector rotate90degreesClockwise() {
        return new Vector(y, -x);
    }

    public Vector rotate90degreesCounterClockwise() {
        return this.rotate90degreesClockwise()
                .rotate90degreesClockwise()
                .rotate90degreesClockwise();
    }

    public Set<Coordinate2D> findAllFourPointsClockwise(Coordinate2D c) {
        Set<Coordinate2D> result = new HashSet<>();

        Coordinate2D point = c;
        Vector v = this;
        while (result.size() < 4) {
            result.add(point);
            point = v.plus(point);
            v = v.rotate90degreesClockwise();
        }

        return result;
    }

    public Set<Coordinate2D> findAllFourPointsCounterClockwise(Coordinate2D c) {
        Set<Coordinate2D> result = new HashSet<>();

        Coordinate2D point = c;
        Vector v = this;
        while (result.size() < 4) {
            result.add(point);
            point = v.plus(point);
            v = v.rotate90degreesCounterClockwise();
        }

        return result;
    }
}
