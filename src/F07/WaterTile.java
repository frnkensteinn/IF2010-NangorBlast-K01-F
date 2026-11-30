public class WaterTile extends Tile {

    private double speedMultiplier = 0.5;

    public WaterTile(Position position) {
        super(position, true, false);
    }

    public void onStep(Player player, Direction dir, GameMap map) {
        // Efek speed harus diterapkan satu kali saat memasuki tile,
        // bukan dikalikan terus-menerus setiap update.
        player.setSpeed(speedMultiplier);
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return 'W';
    }
}