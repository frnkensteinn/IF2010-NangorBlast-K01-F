// GameEventListener merupakan interface Observer Pattern untuk kejadian di dalam permainan.

package nangorblast.game.score;

import nangorblast.model.enemy.Enemy;

public interface GameEventListener {

    // Dipanggil satu kali untuk setiap Enemy yang dikalahkan.
    void onEnemyDefeated(Enemy enemy);
}
