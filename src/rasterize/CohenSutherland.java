package rasterize;

import model.Line;

public class CohenSutherland {
    private static final int LEFT = 1;
    private static final int RIGHT = 2;
    private static final int TOP = 4;
    private static final int BOTTOM = 8;

    private final int xMin, yMin, xMax, yMax;

    public CohenSutherland(int xMin, int yMin, int xMax, int yMax) {
        this.xMin = xMin;
        this.yMin = yMin;
        this.xMax = xMax;
        this.yMax = yMax;
    }

    public int getXMin() {return xMin;}
    public int getYMin() {return yMin;}
    public int getXMax() {return xMax;}
    public int getYMax() {return yMax;}

    // Spočítání kódu polohy bodu vůči oknu
    public int code(int x, int y) {
        int c = 0;
        if (x < xMin) c |= LEFT;
        if (x > xMax) c |= RIGHT;
        if (y < yMin) c |= TOP;
        if (y > yMax) c |= BOTTOM;
        return c;
    }

    // Ořízne úsečku oknem
    public Line clip(Line line) {
        int x1 = line.getX1();
        int y1 = line.getY1();
        int x2 = line.getX2();
        int y2 = line.getY2();

        int code1 = code(x1, y1);
        int code2 = code(x2, y2);

        // pojistka proti zacyklení
        for (int i = 0; i < 20; i++) {
            if ((code1 | code2) == 0) {
                return new Line(x1, y1, x2, y2);
            }
            if ((code1 & code2) != 0) {
                return null;
            }

            int out = (code1 != 0) ? code1 : code2;
            double x = 0;
            double y = 0;

            if ((out & TOP) != 0) {
                y = yMin;
                x = x1 + (double) (x2 - x1) * (yMin - y1) / (y2 - y1);
            } else if ((out & BOTTOM) != 0) {
                y = yMax;
                x = x1 + (double) (x2 - x1) * (yMax - y1) / (y2 - y1);
            } else if ((out & RIGHT) != 0) {
                x = xMax;
                y = y1 + (double) (y2 - y1) * (xMax - x1) / (x2 - x1);
            } else {
                x = xMin;
                y = y1 + (double) (y2 - y1) * (xMin - x1) / (x2 - x1);
            }

            if (out == code1) {
                x1 = (int) Math.round(x);
                y1 = (int) Math.round(y);
                code1 = code(x1, y1);
            } else {
                x2 = (int) Math.round(x);
                y2 = (int) Math.round(y);
                code2 = code(x2, y2);
            }
        }
        return null;
    }


}
