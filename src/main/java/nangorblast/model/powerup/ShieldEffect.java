package nangorblast.model.powerup;

import nangorblast.model.player.Player;
import nangorblast.model.player.ShieldState;

// BXX: menahan satu damage berikutnya
public class ShieldEffect implements PowerUpEffect {

    @Override
    public void apply(Player player){
        player.setState(new ShieldState());
    }
}
