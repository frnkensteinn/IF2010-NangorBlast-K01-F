// EnemyLoop merupakan thread yang menjalankan Normal Enemy dan boss.

package nangorblast.game;

public class EnemyLoop extends GameLoop {

    // Constructor dengan jeda 50 ms.
    public EnemyLoop(Game game) {
        super(game, 50);
    }

    // Memperbarui semua Enemy.
    protected void tick(double deltaTime) {
        game.updateEnemies(deltaTime);
    }
}
