// WaterTile merupakan tile air yang dapat dilewati Player dan tidak menghalangi ledakan.
// Player yang menginjaknya akan mengalami penurunan kecepatan.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class WaterTile extends Tile {

    private final double speedMultiplier = 0.5; // Menentukan kecepatan Player ketika menginjak air, yaitu 50% dari nilai normal.

    // Constructor untuk membuat tile air yang dapat dilewati dan tidak menghalangi ledakan.
    public WaterTile(Position position) {
        super(position, true, false); // Mengatur walkable menjadi true dan blocksExplosion menjadi false.
    }

    // Mengurangi kecepatan Player ketika menginjak tile air.
    public void onStep(Player player, Direction dir, GameMap map) {
        if (player != null) player.setSpeed(speedMultiplier); // Mengatur kecepatan Player menjadi 0.5 jika Player tersedia.
    }

    // Tidak memiliki kondisi yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol W untuk menggambarkan tile air.
    public char getSymbol() { return 'W'; }
}
