// MoveCommand merupakan implementasi PlayerCommand untuk menjalankan pergerakan Player.

package nangorblast.controller;

import nangorblast.model.Direction;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class MoveCommand implements PlayerCommand {

    private final Player player; // Menyimpan Player yang akan digerakkan.
    private final Direction direction; // Menyimpan arah pergerakan yang akan dilakukan.
    private final GameMap map; // Menyimpan map yang digunakan untuk memeriksa area pergerakan.

    // Constructor untuk menghubungkan Player, arah pergerakan, dan map.
    public MoveCommand(Player player, Direction direction, GameMap map) {
        this.player = player; // Menyimpan Player yang akan menerima perintah.
        this.direction = direction; // Menyimpan arah pergerakan.
        this.map = map; // Menyimpan map tempat Player bergerak.
    }

    // Menjalankan perintah pergerakan melalui method move() milik Player.
    public void execute() {
        player.move(direction, map);
    }
}
