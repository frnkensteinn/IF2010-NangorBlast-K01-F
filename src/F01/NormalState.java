// STATE PATTERN
// Perilaku Player saat berada dalam kondisi normal.

public class NormalState implements PlayerState {

    public void handleMove(Player player, Direction dir, GameMap map) {
        // Pergerakan ditangani oleh Player.
        // Implementasi collision menggunakan GameMap.
    }

    public void handleDamage(Player player) {
        player.loseLife();

        if (player.getLives() > 0) {
            player.setState(new InvulnerableState());
        }
    }

    public void update(Player player, double deltaTime, GameMap map) {
    }
}