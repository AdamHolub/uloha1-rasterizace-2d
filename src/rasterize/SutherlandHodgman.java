package rasterize;

import model.Point2D;
import model.Polygon;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SutherlandHodgman {

    // Ořízne polygon subject, polygonem clipper a vrátí nový polygon
    public Polygon clip(Polygon subject, Polygon clipper) {
        int orientation = getOrientation(clipper);

        List<Point2D> out = new ArrayList<>();
        for (int i = 0; i < subject.getSize(); i++) {
            out.add(subject.getPoint(i));
        }

        for (int i = 0; i < clipper.getSize(); i++) {
            Point2D pointA = clipper.getPoint(i);
            Point2D pointB = clipper.getPoint((i + 1) % clipper.getSize());

            List<Point2D> input = out;
            out = new ArrayList<>();

            if (input.isEmpty()) break;

            Point2D prev = input.get(input.size() - 1);
            for (Point2D cur : input) {
                boolean currIn = isInside(pointA, pointB, cur, orientation);
                boolean prevIn = isInside(pointA, pointB, prev, orientation);

                if (currIn) {
                    if (!prevIn) {
                        out.add(intersection(pointA, pointB, prev, cur));
                    }
                    out.add(cur);
                } else if (prevIn) {
                    out.add(intersection(pointA, pointB, prev, cur));
                }

                prev = cur;
            }
        }
        Polygon res = new Polygon();
        for (Point2D point : out) {
            res.addPoint(point);
        }
        return res;
    }

    // Vektorový součin
    public long cross(Point2D a, Point2D b, Point2D p){
        return (long) (b.getX() - a.getX()) * (p.getY() - a.getY()) - (long) (b.getY() - a.getY()) * (p.getX() - a.getX());
    }

    // Orientace polygonu
    public int getOrientation(Polygon polygon) {
        long area = 0;
        int n = polygon.getSize();
        for (int i = 0; i < n; i++) {
            Point2D p1 = polygon.getPoint(i);
            Point2D p2 = polygon.getPoint((i + 1) % n);
            area += (long) p1.getX() * p2.getY() - (long) p2.getX() * p1.getY();
        }
        return area >= 0 ? 1 : -1;
    }

    // Leží bod P na vnitřní straně hrany A B
    public boolean isInside(Point2D a, Point2D b, Point2D p, int orientation) {
        return cross(a, b, p) * orientation >= 0;
    }

    // průsečík úsečky s-e s přímkou a-b
    public Point2D intersection(Point2D a, Point2D b, Point2D s, Point2D e) {
        double d1 = cross(a, b, s);
        double d2 = cross(a, b, e);
        double t = d1 / (d1 - d2);

        int x = (int) Math.round(s.getX() + t * (e.getX() - s.getX()));
        int y = (int) Math.round(s.getY() + t * (e.getY() - s.getY()));
        return new Point2D(x, y);
    }
}
