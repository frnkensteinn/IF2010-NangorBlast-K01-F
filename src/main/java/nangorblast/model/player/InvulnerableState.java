// InvulnerableState merepresentasikan kondisi Player yang kebal terhadap damage selama 1,5 detik.
// Player tetap dapat bergerak selama berada dalam kondisi ini.

package nangorblast.model.player;

import nangorblast.model.Direction;
import nangorblast.model.map.GameMap;

public class InvulnerableState implements PlayerState {

    private double remainingTime = 1.5; // Menyimpan sisa durasi kekebalan Player dalam detik.

    // Menangani pergerakan Player selama kondisi kebal.
    public void handleMove(Player player, Direction dir, GameMap map) {
        PlayerMovement.move(player, dir, map); // Menggunakan logika pergerakan yang sama dengan NormalState.
    }

    // Mengabaikan damage karena Player sedang berada dalam kondisi kebal.
    public void handleDamage(Player player) { /* Damage diabaikan selama kebal. */ }

    // Mengurangi durasi kekebalan dan mengembalikan Player ke NormalState ketika waktunya habis.
    public void update(Player player, double deltaTime, GameMap map) {
        remainingTime -= Math.max(0, deltaTime); // Mengurangi durasi kebal dan mencegah pengurangan akibat deltaTime negatif.

        if (remainingTime <= 0)
            player.setState(new NormalState()); // Mengganti kondisi Player menjadi normal setelah kekebalan berakhir.
    }
}
