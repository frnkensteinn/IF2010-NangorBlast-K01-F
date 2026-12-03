package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class FireUpEffect implements PowerUpEffect {

    @Override
    public void apply(Player player){
        player.increaseBlastRange();
    }
}
