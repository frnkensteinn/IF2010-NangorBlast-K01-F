// ScoreManager menghitung score permainan sesuai aturan F08.
// Class ini jadi observer, sehingga Game tidak perlu tahu cara menghitung score.

package nangorblast.game.score;

import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Enemy;

public class ScoreManager implements GameEventListener {

    public static final int NORMAL_ENEMY = 100; // Score untuk satu Normal Enemy.
    public static final int BOSS_ENEMY = 500; // Score untuk satu boss.
    public static final int PER_LIFE = 100; // Bonus untuk setiap nyawa yang tersisa.
    public static final int PER_SECOND = 10; // Bonus untuk setiap detik yang tersisa.

    private int score; // Score yang sudah terkumpul.
    private boolean bonusGiven; // Menandai bonus WIN sudah diberikan.

    // Menambah score ketika ada Enemy yang kalah.
    public void onEnemyDefeated(Enemy enemy) {
        score += enemy instanceof BossEnemy ? BOSS_ENEMY : NORMAL_ENEMY;
    }

    // Menambah bonus nyawa dan waktu. Hanya dipanggil saat WIN.
    public void applyWinBonus(int lives, int time) {
        if (bonusGiven) return; // Bonus tidak boleh masuk dua kali.

        bonusGiven = true;
        score += Math.max(0, lives) * PER_LIFE + Math.max(0, time) * PER_SECOND;
    }

    // Mengembalikan score saat ini.
    public int getScore() { return score; }

    // Mengembalikan score ke 0 untuk permainan baru.
    public void reset() {
        score = 0;
        bonusGiven = false;
    }
}
