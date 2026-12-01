// BombMapLoop merupakan thread yang menjalankan fuse bomb dan mekanisme map seperti Gate.

package nangorblast.game;

public class BombMapLoop extends GameLoop {

    // Constructor dengan jeda 50 ms.
    public BombMapLoop(Game game) {
        super(game, 50);
    }

    // Memperbarui bomb dan tile pada map.
    protected void tick(double deltaTime) {
        game.updateBombsAndMap(deltaTime);
    }
}
