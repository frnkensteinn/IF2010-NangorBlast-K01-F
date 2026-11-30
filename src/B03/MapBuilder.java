// BUILDER PATTERN
// Menyusun GameMap berdasarkan grid simbol.

public class MapBuilder {

    private char[][] grid;
    private int width;
    private int height;

    public MapBuilder(int width, int height) {
        this.width = width;
        this.height = height;
        grid = new char[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = '.';
            }
        }
    }

    public void setCell(Position pos, char symbol) {
        if (pos != null
                && pos.getX() >= 0 && pos.getX() < width
                && pos.getY() >= 0 && pos.getY() < height) {
            grid[pos.getY()][pos.getX()] = symbol;
        }
    }

    public GameMap build() {
        GameMap map = new GameMap();
        TileFactory factory = new TileFactory();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position pos = new Position(x, y);
                Tile tile = factory.createTile(grid[y][x], pos);

                if (tile != null) {
                    map.setTile(pos, tile);
                }
            }
        }

        return map;
    }
}