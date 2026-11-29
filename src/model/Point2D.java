package model;

public class Point2D {
    private final int x, y;
    // Vytvoření bodu na souřadnicích x a y
    public Point2D(int x, int y) {
        this.x = x;
        this.y = y;
    }
    // gettry pro hodnoty x a y
    public int getX() {
        return x;
    }
    public int getY() {
        return y;
    }
}
