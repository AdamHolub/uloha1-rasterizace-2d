# KPGR1 2026-2027 - Úloha 1: Rasterizace a ořezávání

Interaktivní program v Javě (Swing), který kreslí do vlastního rasteru. Úsečky, polygony, výplně i ořezávání jsou napsané ručně, bez `Graphics.drawLine` a podobných funkcí.

## Funkce
- **Úsečka** - algoritmus DDA, pružná čára při tažení myší, s **Shiftem** přichycení na vodorovný, svislý a úhlopříčný směr
- **Polygon** - vrcholy se přidávají myší, nový bod se při tažení spojuje s prvním a posledním vrcholem
- **Seed Fill** - Výplň oblasti pomocí Seed Fill se zásobníkem, s omezením hranice nebo barvou pozadí.
- **Scan-line** - vyplnění polygonu po řádcích, funguje i pro nekonvexní polygony
- **Cohen-Sutherland** - ořezání úsečky obdélníkovým oknem
- **Sutherland-Hodgman** - ořezání polygonu konvexním ořezávacím polygonem, podporuje obě orientace vrcholů.
- **Reset** - klávesa `C` smaže plátno a všechny stavy

## Ovládání


| Vstup | Funkce |
|---|---|
| Levé tlačítko myši | stisk = první bod, tažení = pružná čára, uvolnění = potvrzení |
| `Shift` při tažení | přichycení úsečky (vodorovně / svisle / úhlopříčně) |
| `L` | režim úsečky (výchozí) |
| `P` | režim polygonu |
| `F` | režim výplně |
| `B` | omezení výplně: pozadí / hranice |
| `1` `2` `3` `4` | barva výplně: zelená, žlutá, oranžová, bílá |
| Pravé tlačítko (v režimu `F`) | smaže poslední výplň |
| `E` | zapne / vypne scan-line výplň polygonu |
| `K` | zapne / vypne ořezávací okno a ořezávání úseček, při zapnutí se polygon schová |
| `S` | zapne / vypne ořezávání polygonu |
| `R` | obrátí pořadí vrcholů ořezávacího polygonu |
| `C` | smaže vše a resetuje stav |

## Struktura projektu

```text
src/
├── Main.java
├── controller/   Controller2D
├── model/        Point2D, Line, Polygon
├── raster/       Raster, RasterBufferedImage
├── rasterize/    LineRasterizer, LineRasterizerTrivial, PolygonRasterizer,
│                 SeedFill, ScanLine, CohenSutherland, SutherlandHodgman
└── view/         Window, Panel
```

## Poznámky

- Ořezávací okno a ořezávací polygon (šestiúhelník) jsou pevně zadané v kódu.
- Program pracuje s jedním polygonem.
- Použil jsem AI Claude (Anthropic) v chatu. Používal jsem ji především jako pomůcku pro vysvětlení a lepší pochopení fungování algoritmů Sutherland-hodgman a Cohen-Sutherland, částečně také Scan Line. Dále mi pomáhala při hledání chyb v implementaci.
