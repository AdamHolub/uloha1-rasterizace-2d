package rasterize;

import model.Point2D;
import raster.Raster;
/*
    Dědí algoritmus DDA
    Zarovnávání úseček pomocí klávesy "Shift"
 */
public class LineRasterizerAlign extends LineRasterizerTrivial{
    public LineRasterizerAlign(Raster raster) {super(raster);}

    // Vrací konec úsečky přichycený nejbližšímu ze tří směrů
    public Point2D align(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;

        int adx = Math.abs(dx);
        int ady = Math.abs(dy);

        double horizont = ady;
        double vertical = adx;
        double diagonal = Math.abs(adx - ady) / Math.sqrt(2);

        if (horizont <= vertical && horizont <= diagonal) {
            return new Point2D(x2, y1);
        }
        if (vertical <= diagonal) {
            return new Point2D(x1, y2);
        }
        int d = (adx + ady) / 2;
        return new Point2D(x1 + Integer.signum(dx) * d, y1 + Integer.signum(dy) * d);
    }

    // Vykreslení dané úsečky
    public void rasterize(int x1, int y1, int x2, int y2) {
        Point2D end = align(x1, y1, x2, y2);
        super.rasterize(x1, y1, end.getX(), end.getY());
    }
}
