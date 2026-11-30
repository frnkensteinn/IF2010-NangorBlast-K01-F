// FACTORY PATTERN
// Membuat objek Tile berdasarkan simbol pada layout map.

public class TileFactory {

    public Tile createTile(char symbol, Position pos) {

        if (symbol == '.') {
            return new WalkableTile(pos);
        }

        if (symbol == 'W') {
            return new WaterTile(pos);
        }

        if (symbol == '#') {
            return new IndestructibleBlock(pos);
        }

        if (symbol == 'D') {
            return new DestructibleBlock(pos);
        }

        if (symbol == 'X') {
            return new ExitTile(pos);
        }

        if (symbol == 'S') {
            return new SwitchTile(pos);
        }

        if (symbol == 'G') {
            return new GateTile(pos);
        }

        return null;
    }
}