package raster;

public interface Raster {
    void setPixel(int x, int y, int color); // obarvi pixel na danych souradnicich danou barvou
    int getPixel(int x, int y); // vraci barvu pixelu na daných souřadnicích
    int getWidth(); // šiřka rasteru
    int getHeight(); // délka rasteru
    void clear(); // maže raster
}
