package rasterize;

import model.Point2D;
import model.Polygon;

public class PolygonRasterizer {
    private LineRasterizer lineRasterizer;

    // Uložení rasterizeru pro kreslení hran.
    public PolygonRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    // Vykreslí hrany polygonu
    public void rasterize(Polygon polygon) {
        if(polygon.getSize() < 2) return;

        for (int i = 0; i < polygon.getSize() - 1; i++) {
            Point2D pointA = polygon.getPoint(i);
            Point2D pointB = polygon.getPoint(i + 1);

            lineRasterizer.rasterize(pointA.getX(), pointA.getY(), pointB.getX(), pointB.getY());
        }
        Point2D pointA = polygon.getPoint(0);
        Point2D pointB = polygon.getPoint(polygon.getSize() - 1);

        lineRasterizer.rasterize(pointA.getX(), pointA.getY(), pointB.getX(), pointB.getY());
    }
}
