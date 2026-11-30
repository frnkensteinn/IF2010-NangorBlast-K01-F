// Dependency: Bomb berasal dari bagian Bomb.
// Tile ini dapat dihancurkan oleh ledakan.

public class DestructibleBlock extends Tile {

    private boolean destroyed;

    public DestructibleBlock(Position position) {
        super(position, false, true);
        destroyed = false;
    }

    public void onStep(Player player, Direction dir, GameMap map) {
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return destroyed ? '.' : 'D';
    }

    public void destroy() {
        destroyed = true;
        walkable = true;
        blocksExplosion = false;
    }

    public boolean onExplosion(Bomb bomb) {
        if (bomb == null || destroyed) {
            return false;
        }

        destroy();
        return true;
    }
}