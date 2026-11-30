// ABSTRACT CLASS
// Parent dari seluruh jenis tile.

public abstract class Tile {

    protected Position position;
    protected boolean walkable;
    protected boolean blocksExplosion;

    public Tile(Position position, boolean walkable, boolean blocksExplosion) {
        this.position = position;
        this.walkable = walkable;
        this.blocksExplosion = blocksExplosion;
    }

    public abstract void onStep(Player player, Direction dir, GameMap map);

    public abstract void update(double deltaTime);

    public abstract char getSymbol();

    public boolean isWalkable() {
        return walkable;
    }

    public boolean blocksExplosion() {
        return blocksExplosion;
    }

    public Position getPosition() {
        return position;
    }
}