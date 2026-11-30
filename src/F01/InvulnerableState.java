// STATE PATTERN
// Player kebal terhadap damage selama 1.5 detik setelah respawn.

public class InvulnerableState implements PlayerState {

    private double remainingTime;

    public InvulnerableState() {
        remainingTime = 1.5;
    }

    public void handleMove(Player player, Direction dir, GameMap map) {
        // Player tetap dapat bergerak saat invulnerable.
    }

    public void handleDamage(Player player) {
        // Damage diabaikan selama invulnerable.
    }

    public void update(Player player, double deltaTime, GameMap map) {
        remainingTime -= deltaTime;

        if (remainingTime <= 0) {
            player.setState(new NormalState());
        }
    }
}