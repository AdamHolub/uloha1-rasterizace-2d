package rasterize;

import raster.Raster;

import java.util.Stack;

public class SeedFill {
    private final Raster raster;

    public SeedFill(Raster raster) {
        this.raster = raster;
    }

    // Omezení barvou hranice
    public void seedFill(int x, int y, int fillColor, int boundaryColor) {
        if (x < 0 || y < 0 || x >= raster.getWidth() || y >= raster.getHeight()) return;
        if (raster.getPixel(x, y) == boundaryColor || raster.getPixel(x, y) == fillColor) {
            return;
        }
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{x, y});

        while (!stack.isEmpty()) {
            int[] p = stack.pop();
            int px = p[0];
            int py = p[1];

            if (px < 0 || py < 0 || px >= raster.getWidth() || py >= raster.getHeight()) {
                continue;
            }

            int cur = raster.getPixel(px, py);
            if (cur != boundaryColor && cur != fillColor) {
                raster.setPixel(px, py, fillColor);
                stack.push(new int[]{px + 1, py});
                stack.push(new int[]{px - 1, py});
                stack.push(new int[]{px, py + 1});
                stack.push(new int[]{px, py - 1});
            }
        }
    }

    // Omezení barvou pozadí
    public void seedFillBackground(int x, int y, int fillColor, int backgroundColor) {
        if (fillColor == backgroundColor) {return; }

        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{x, y});

        while (!stack.isEmpty()) {
            int[] p = stack.pop();
            int px = p[0];
            int py = p[1];

            if (px < 0 || py < 0 || px >= raster.getWidth() || py >= raster.getHeight()) {
                continue;
            }

            if (raster.getPixel(px, py) != backgroundColor) {
                continue;
            }
            raster.setPixel(px, py, fillColor);
            stack.push(new int[]{px + 1, py});
            stack.push(new int[]{px - 1, py});
            stack.push(new int[]{px, py + 1});
            stack.push(new int[]{px, py - 1});
        }
    }
}
