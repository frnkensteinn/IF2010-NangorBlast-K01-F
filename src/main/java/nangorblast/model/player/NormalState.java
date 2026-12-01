// NormalState merepresentasikan kondisi Player normal, yaitu tidak sedang kebal terhadap damage.

package nangorblast.model.player;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.map.GameMap;

public class NormalState implements PlayerState {

    // Menangani pergerakan Player dengan bantuan PlayerMovement.
    public void handleMove(Player player, Direction dir, GameMap map) {
        PlayerMovement.move(player, dir, map); // Menjalankan logika pergerakan yang digunakan bersama oleh state lain.
    }

    // Menangani kondisi ketika Player menerima damage.
    public void handleDamage(Player player) {
        if (player.getLives() <= 0) return; // Mengabaikan damage jika Player sudah tidak memiliki nyawa.

        player.loseLife(); // Mengurangi satu nyawa Player.

        if (player.getLives() > 0)
            player.respawn(Game.getInstance().getMap()); // Memindahkan Player ke titik spawn jika masih memiliki nyawa.
    }

    // Tidak ada perubahan khusus selama Player berada dalam kondisi normal.
    public void update(Player player, double deltaTime, GameMap map) { }
}
