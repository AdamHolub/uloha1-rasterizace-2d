package rasterize;

import model.Point2D;
import model.Polygon;
import raster.Raster;

import java.util.ArrayList;
import java.util.List;

public class ScanLine {
    private final Raster raster;

    public ScanLine(Raster raster){
        this.raster = raster;
    }

    // Vyplnění polygonu barvou
    public void fill(Polygon polygon, int color, int borderColor) {
        if (polygon.getSize() < 3) return;

        int yMin = getMinY(polygon);
        int yMax = getMaxY(polygon);

        for (int y = yMin; y <= yMax; y++) {
            double scanY = y + 0.5;

            List<Double> xs = intersections(polygon, scanY);

            for (int i = 0; i + 1 < xs.size(); i += 2){
                double xl = xs.get(i);
                double xr = xs.get(i + 1);
                int from = (int) Math.ceil(xl);
                int to = (int) Math.ceil(xr) - 1;

                for (int x = from; x <= to; x++){
                    raster.setPixel(x, y, color);
                }
            }
        }
        drawBorder(polygon, borderColor);
    }

    public void fillClipped(Polygon subject, Polygon clip, int color){
        if (subject.getSize() < 3 || clip.getSize() < 3) return;

        int yMin = Math.max(getMinY(subject), getMinY(clip));
        int yMax = Math.min(getMaxY(subject), getMaxY(clip));

        for (int y = yMin; y <= yMax; y++){
            double scanY = y + 0.5;

            List<Double> sx = intersections(subject, scanY);
            List<Double> cx = intersections(clip, scanY);
            if (cx.size() < 2) continue;

            int left = (int) Math.ceil(cx.get(0));
            int right = (int) Math.ceil(cx.get(cx.size()-1)) - 1;

            for (int i = 0; i + 1 < sx.size(); i += 2){
                int from = Math.max((int) Math.ceil(sx.get(i)), left);
                int to = Math.min((int) Math.ceil(sx.get(i + 1)) - 1, right);

                for (int x = from; x <= to; x++){
                    raster.setPixel(x, y, color);
                }

            }
        }
    }

    // Vrátí seřazené x souřadnice
    public List<Double> intersections(Polygon polygon, double scanY) {
        List<Double> xs = new ArrayList<>();
        int n = polygon.getSize();

        for (int i = 0; i < n; i++) {
            Point2D pointA = polygon.getPoint(i);
            Point2D pointB = polygon.getPoint((i + 1) % n);

            double y1 = pointA.getY();
            double y2 = pointB.getY();

            if (y1 == y2) continue;

            if ((y1 <= scanY && scanY < y2) || (y2 <= scanY && scanY < y1)){
                double t = (scanY - y1) / (y2 - y1);
                double x = pointA.getX() + t * (pointB.getX() - pointA.getX());
                xs.add(x);
            }
        }
        sort(xs);
        return xs;
    }

    // řadící algoritmus
    private void sort(List<Double> list) {
        for (int i = 1; i < list.size(); i++){
            double value = list.get(i);
            int j = i - 1;
            while (j >= 0 && list.get(j) > value) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, value);
        }
    }

    // Vykreslení obrysu polygonu
    private void drawBorder(Polygon polygon, int color) {
        LineRasterizer line = new LineRasterizerTrivial(raster);
        line.setColor(color);
        for (int i = 0; i < polygon.getSize(); i++){
            Point2D pointA = polygon.getPoint(i);
            Point2D pointB = polygon.getPoint((i + 1) % polygon.getSize());
            line.rasterize(pointA.getX(), pointA.getY(), pointB.getX(), pointB.getY());
        }
    }

    public int getMinY(Polygon polygon){
        int min = polygon.getPoint(0).getY();
        for (int i = 1; i < polygon.getSize(); i++){
            if (polygon.getPoint(i).getY() < min){
                min = polygon.getPoint(i).getY();
            }
        }
        return min;
    }

    public int getMaxY(Polygon polygon){
        int max = polygon.getPoint(0).getY();
        for (int i = 1; i < polygon.getSize(); i++){
            if (polygon.getPoint(i).getY() > max){
                max = polygon.getPoint(i).getY();
            }
        }
        return max;
    }
}
