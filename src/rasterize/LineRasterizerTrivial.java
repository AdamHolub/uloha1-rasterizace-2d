package rasterize;

import raster.Raster;
/*
    Algoritmus DDA (Digital Differential Analyzer)
 */
public class LineRasterizerTrivial extends LineRasterizer {

    public LineRasterizerTrivial(Raster raster) {
        super(raster);
    }

    // Vykreslení úsečky algoritmem DDA
    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        int dx = (x2 - x1);
        int dy = (y2 - y1);
        // zjisteni vetšího rozdílu souřadnic
        int len = Math.max(Math.abs(dx), Math.abs(dy));

        if (len == 0){
            raster.setPixel(x1, y1, color);
            return;
        }
        float lenX = dx / (float) len;
        float lenY = dy / (float) len;

        float x = x1;
        float y = y1;
        for (int i = 0; i <= len; i++) {
            raster.setPixel(Math.round(x), Math.round(y), color);
            x += lenX;
            y += lenY;
        }
    }
}
