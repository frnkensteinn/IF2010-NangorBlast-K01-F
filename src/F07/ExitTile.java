// Tile pintu keluar Blue Resort.
// Dependency: Game berasal dari bagian Game.

public class ExitTile extends Tile {

    public ExitTile(Position position) {
        super(position, true, false);
    }

    public void onStep(Player player, Direction dir, GameMap map) {
        // Pemeriksaan syarat menang dilakukan oleh Game.
        // Player harus memenuhi syarat menyelesaikan level.
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return 'X';
    }
}