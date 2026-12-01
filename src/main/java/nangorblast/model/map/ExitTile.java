// ExitTile merupakan tile pintu keluar yang dapat dilewati Player.
// Player yang menginjak tile ini akan mengakhiri permainan dengan status WIN.

package nangorblast.model.map;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class ExitTile extends Tile {

    // Constructor untuk membuat tile keluar yang dapat dilewati dan tidak menghalangi ledakan.
    public ExitTile(Position position) {
        super(position, true, false); // Mengatur walkable menjadi true dan blocksExplosion menjadi false.
    }

    // Menangani Player yang menginjak tile keluar.
    public void onStep(Player player, Direction dir, GameMap map) {
        if (player != null) Game.getInstance().playerReachedExit(player); // Memberi tahu Game bahwa Player telah mencapai pintu keluar.
    }

    // Tidak memiliki kondisi yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol X untuk menggambarkan pintu keluar.
    public char getSymbol() { return 'X'; }
}
