package rasterize;

import raster.Raster;

public abstract class LineRasterizer {
    protected Raster raster;
    protected int color = 0xff0000; // cervena barva

    // Ukládá raster
    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public void setColor(int color) {
        this.color = color;
    }

    // Vykresluje úsečky
    public void rasterize(int x1, int y1, int x2, int y2) {}

}
