// WalkableTile merupakan tile kosong yang dapat dilewati Player dan tidak menghalangi ledakan.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class WalkableTile extends Tile {

    // Constructor untuk membuat tile yang dapat dilewati dan tidak menghalangi ledakan.
    public WalkableTile(Position position) {
        super(position, true, false); // Mengatur walkable menjadi true dan blocksExplosion menjadi false.
    }

    // Tidak memberikan efek khusus ketika diinjak Player.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Tidak memiliki kondisi khusus yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol titik untuk menggambarkan tile kosong.
    public char getSymbol() { return '.'; }
}
