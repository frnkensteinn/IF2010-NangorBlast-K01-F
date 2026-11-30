public class WalkableTile extends Tile {

    public WalkableTile(Position position) {
        super(position, true, false);
    }

    public void onStep(Player player, Direction dir, GameMap map) {
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return '.';
    }
}