package model;

import java.util.ArrayList;
import java.util.List;

public class Polygon {
    private List<Point2D> points;

    // Prázdný polygon
    public Polygon() {
        points = new ArrayList<>();
    }

    // Přidá bod na konec Pole.
    public void addPoint(Point2D point) {
        points.add(point);
    }

    // Vraci bod na indexu i
    public Point2D getPoint(int i) {
        return points.get(i);
    }

    // Vraci délku pole.
    public int getSize() {
        return points.size();
    }

    // Obrátí pořadí vrcholů
    public void reverse() { java.util.Collections.reverse(points); }

    // Odstraní všechny vrcholy
    public void clear() {points.clear();}
}
