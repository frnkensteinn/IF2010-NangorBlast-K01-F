package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class SpeedUpEffect implements PowerUpEffect {
    public static final double BASE_SPEED = 1.0;
    public static final double STEP = 0.5;      // +50% dari speed awal
    public static final double MAX_SPEED = 2.0; // maksimal +100%

    @Override
    public void apply(Player player){
        player.setSpeed(Math.min(player.getSpeed() + STEP * BASE_SPEED, MAX_SPEED));
    }
}
