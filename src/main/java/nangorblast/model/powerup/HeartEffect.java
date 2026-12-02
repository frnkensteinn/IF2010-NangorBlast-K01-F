package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class HeartEffect implements PowerUpEffect {

    @Override
    public void apply(Player player){
        player.increaseLife();
    }
}
