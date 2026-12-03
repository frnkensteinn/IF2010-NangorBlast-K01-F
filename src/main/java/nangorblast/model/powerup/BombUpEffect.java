package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class BombUpEffect implements PowerUpEffect {

    @Override
    public void apply(Player player){
        player.increaseBombCapacity();
    }
}
