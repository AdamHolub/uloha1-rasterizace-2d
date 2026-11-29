package raster;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RasterBufferedImage implements Raster { // BufferedImage Java class ktera reprezentuje raster (tabulka)
    private final BufferedImage image;

    // Vytvoření Rasteru dané šířky a výšky
    public RasterBufferedImage(int width,  int height) {
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    // Obarví pixel pokud splňuje podmínku
    @Override
    public void setPixel(int x, int y, int color){
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            image.setRGB(x, y, color);
        }
    }

    // Vrátí barvu pixelu
    @Override
    public int getPixel(int x, int y) {
        if (x >= 0 && y >= 0 && x < image.getWidth() && y < image.getHeight()) {
            return image.getRGB(x, y) & 0xffffff;
        }
        return -1;
    }

    // Vrací šířku rasteru
    @Override
    public int getWidth() {
        return image.getWidth();
    }

    // Vrací délku rasteru
    @Override
    public int getHeight() {
        return image.getHeight();
    }

    // Vymaže raster
    @Override
    public void clear() {
        Graphics g = image.getGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.dispose();
    }

    public BufferedImage getImage() {
        return image;
    }
}
