public class IndestructibleBlock extends Tile {

    public IndestructibleBlock(Position position) {
        super(position, false, true);
    }

    public void onStep(Player player, Direction dir, GameMap map) {
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return '#';
    }
}