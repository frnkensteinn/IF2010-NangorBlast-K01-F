// PowerUpTile merupakan lantai yang di atasnya ada Power-Up.
// Tile ini muncul setelah DestructibleBlock yang berisi Power-Up hancur.

package nangorblast.model.powerup;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.player.Player;

public class PowerUpTile extends Tile {

    private final PowerUp powerUp; // Power-Up yang didapat Player.
    private final char symbol; // Simbol Power-Up pada map.

    // Constructor untuk menaruh Power-Up pada posisi tertentu.
    public PowerUpTile(Position position, PowerUp powerUp, char symbol) {
        super(position, true, false); // Bisa dilewati dan tidak menahan ledakan.
        this.powerUp = powerUp;
        this.symbol = symbol;
    }

    // Memberikan Power-Up ke Player yang menginjak tile ini.
    public void onStep(Player player, Direction dir, GameMap map) {
        Game.getInstance().collectPowerUp(this, player);
    }

    // Power-Up tidak hilang walaupun lama tidak diambil.
    public void update(double deltaTime) { }

    // Mengembalikan Power-Up yang disimpan.
    public PowerUp getPowerUp() { return powerUp; }

    // Mengembalikan simbol Power-Up.
    public char getSymbol() { return symbol; }
}
