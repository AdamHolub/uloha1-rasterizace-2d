package controller;

import model.Line;
import model.Point2D;
import model.Polygon;
import rasterize.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Controller2D {
    private final Panel panel;
    private final LineRasterizer lineRasterizer;
    private final PolygonRasterizer polygonRasterizer;
    private final Polygon polygon;
    private final LineRasterizerAlign rasterizerAlign;
    private final ScanLine scanLine;
    private final SeedFill seedFill;
    private final CohenSutherland clipper = new CohenSutherland(200, 150, 600, 450);
    private final Polygon clipPolygon = new Polygon();
    private final SutherlandHodgman sutherLand = new SutherlandHodgman();

    private boolean SutherLandOn = false;
    private boolean clipWindowOn = false;
    private boolean dragging = false;
    private boolean scanLineOn = false;
    private boolean seedFillOn = false;
    private boolean fillByBoundary = false;
    private boolean clipReversed = false;

    private int startX;
    private int startY;
    private int endX;
    private int endY;

    private int seedX = -1;
    private int seedY = -1;

    private static final int MODE_LINE = 0;
    private static final int MODE_POLYGON = 1;
    private int mode = MODE_LINE;

    private final List<Line> lines = new ArrayList<>();
    private final List<int[]> fills = new ArrayList<>();

    private int currentFillColor = 0x00ff00;

    // Vytvoří rasterizéry
    public Controller2D(Panel panel) {
        this.panel = panel;
        lineRasterizer = new LineRasterizerTrivial(panel.getRaster());
        seedFill = new SeedFill(panel.getRaster());
        scanLine = new ScanLine(panel.getRaster());
        polygonRasterizer = new PolygonRasterizer(lineRasterizer);
        rasterizerAlign = new LineRasterizerAlign(panel.getRaster());
        polygon = new Polygon();

        clipPolygon.addPoint(new Point2D(300, 150));
        clipPolygon.addPoint(new Point2D(500, 150));
        clipPolygon.addPoint(new Point2D(600, 300));
        clipPolygon.addPoint(new Point2D(500, 450));
        clipPolygon.addPoint(new Point2D(300, 450));
        clipPolygon.addPoint(new Point2D(200, 300));

        initListeners();
        drawScene();
    }


    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (seedFillOn && SwingUtilities.isRightMouseButton(e)) {
                    if (!fills.isEmpty()) {
                        fills.remove(fills.size() - 1);
                        drawScene();
                    }
                    return;
                }

                if (!SwingUtilities.isLeftMouseButton(e)) return;

                if (seedFillOn) {
                    fills.add(new int[]{e.getX(), e.getY(), fillByBoundary ? 1 : 0, currentFillColor});
                    drawScene();
                    return;
                }

                startX = e.getX();
                startY = e.getY();
                endX = e.getX();
                endY = e.getY();
                dragging = true;
                updateEnd(e);
            }

            public void mouseReleased(MouseEvent e) {
                if (!dragging) {return;}
                updateEnd(e);
                dragging = false;

                if (mode == MODE_POLYGON) {
                    polygon.addPoint(new Point2D(endX, endY));
                } else {
                    lines.add(new Line(startX, startY, endX, endY));
                }
                drawScene();
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (!dragging) return;
                updateEnd(e);
                drawScene();
            }
        });

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e){
                int k = e.getKeyCode();
                if (k == KeyEvent.VK_C) {
                    lines.clear();
                    polygon.clear();
                    fills.clear();

                    if (clipReversed) {
                        clipPolygon.reverse();
                        clipReversed = false;
                    }

                    mode = MODE_LINE;

                    dragging = false;
                    clipWindowOn = false;
                    SutherLandOn = false;
                    scanLineOn = false;
                    seedFillOn = false;
                    fillByBoundary = false;
                    currentFillColor = 0x00ff00;

                    drawScene();
                }
                if (k == KeyEvent.VK_P) {
                    mode = MODE_POLYGON;
                    seedFillOn = false;
                    dragging = false;
                    drawScene();
                    System.out.println("Režim: Polygon");
                }
                if (k == KeyEvent.VK_L) {
                    mode = MODE_LINE;
                    seedFillOn = false;
                    dragging = false;
                    drawScene();
                    System.out.println("Režim: úsečky");
                }
                if (k == KeyEvent.VK_K) {
                    clipWindowOn = !clipWindowOn;
                    drawScene();
                }
                if (k == KeyEvent.VK_S) {
                    SutherLandOn = !SutherLandOn;
                    drawScene();
                }
                if (k == KeyEvent.VK_E) {
                    scanLineOn = !scanLineOn;
                    drawScene();
                }
                if (k == KeyEvent.VK_F){
                    seedFillOn = !seedFillOn;
                    dragging = false;
                    drawScene();
                }
                if (k == KeyEvent.VK_B) {
                    fillByBoundary = !fillByBoundary;
                    drawScene();
                    System.out.println(fillByBoundary ? "Vypln: hranice" : "Vypln: pozadi");
                }
                if (k == KeyEvent.VK_R) {
                    clipPolygon.reverse();
                    clipReversed = !clipReversed;
                    drawScene();
                }
                if (k == KeyEvent.VK_1) currentFillColor = 0x00ff00; // zelena
                if (k == KeyEvent.VK_2) currentFillColor = 0xffff00; // zluta
                if (k == KeyEvent.VK_3) currentFillColor = 0xff8800; // oranzova
                if (k == KeyEvent.VK_4) currentFillColor = 0xffffff; // bila
            }
        });
    }

    // Spočítání konce čáry podle polohy myši
    private void updateEnd(MouseEvent e){
        endX = e.getX();
        endY = e.getY();

        if (e.isShiftDown() && mode == MODE_LINE) {
            Point2D align = rasterizerAlign.align(startX, startY, endX, endY);
            endX = align.getX();
            endY = align.getY();
        }
    }

    private void updateTitle() {
        java.awt.Window w = SwingUtilities.getWindowAncestor(panel);
        if (w instanceof javax.swing.JFrame) {
            String m = (mode == MODE_POLYGON) ? "polygon" : "úsečky";
            String f = fillByBoundary ? "hranice" : "pozadí";
            ((javax.swing.JFrame) w).setTitle("Režim: " + m
                    + " | F výplň: " + (seedFillOn ? "ZAP" : "VYP") + " (" + f + ")"
                    + " | E scan-line: " + (scanLineOn ? "ZAP" : "VYP")
                    + " | S ořezání polygonu: " + (SutherLandOn ? "ZAP" : "VYP")
                    + " | K okno: " + (clipWindowOn ? "ZAP" : "VYP")
                    + " | ořez. polygon: " + (sutherLand.getOrientation(clipPolygon) > 0 ? "po směru" : "proti směru"));
        }
    }

    private void drawScene() {
        panel.getRaster().clear();
        boolean showPolygon = !clipWindowOn;

        for (Line l : lines) {
            if (clipWindowOn) {
                Line clipped = clipper.clip(l);
                if (clipped != null) {
                    lineRasterizer.rasterize(clipped.getX1(), clipped.getY1(), clipped.getX2(), clipped.getY2());
                }
            } else {
                lineRasterizer.rasterize(l.getX1(), l.getY1(), l.getX2(), l.getY2());
            }
        }

        if(showPolygon) {
            polygonRasterizer.rasterize(polygon);
        }

        if (scanLineOn && showPolygon && polygon.getSize() >= 3) {
            scanLine.fill(polygon, 0x00ff00, 0xff0000);
        }

        if (SutherLandOn) {
            lineRasterizer.setColor(0x00ffff);
            polygonRasterizer.rasterize(clipPolygon);

            if (showPolygon && polygon.getSize() >= 3) {
                Polygon clipped =  sutherLand.clip(polygon, clipPolygon);
                scanLine.fillClipped(polygon, clipPolygon, 0x990099);
                lineRasterizer.setColor(0xff00ff);
                polygonRasterizer.rasterize(clipped);
            }
            lineRasterizer.setColor(0xff0000);
        }

        if (clipWindowOn) {
            lineRasterizer.setColor(0xffffff);
            int wx1 = clipper.getXMin();
            int wy1 = clipper.getYMin();
            int wx2 = clipper.getXMax();
            int wy2 = clipper.getYMax();
            lineRasterizer.rasterize(wx1, wy1, wx2, wy1);
            lineRasterizer.rasterize(wx2, wy1, wx2, wy2);
            lineRasterizer.rasterize(wx2, wy2, wx1, wy2);
            lineRasterizer.rasterize(wx1, wy2, wx1, wy1);
            lineRasterizer.setColor(0xff0000);
        }

        for (int[] f : fills){
            if (f[2] == 1) {
                seedFill.seedFill(f[0], f[1], f[3], 0xff0000);
            } else {
                int bg = panel.getRaster().getPixel(f[0], f[1]);
                seedFill.seedFillBackground(f[0], f[1], f[3], bg);
            }
        }

        if (dragging) {
            if (mode == MODE_POLYGON) {
                if (showPolygon && polygon.getSize() > 0) {
                    Point2D first = polygon.getPoint(0);
                    Point2D second = polygon.getPoint(polygon.getSize() - 1);
                    lineRasterizer.rasterize(endX, endY, first.getX(), first.getY());
                    lineRasterizer.rasterize(endX, endY, second.getX(), second.getY());
                }
            } else {
                lineRasterizer.rasterize(startX, startY, endX, endY);
            }
        }
        panel.repaint();
        updateTitle();
    }
}
