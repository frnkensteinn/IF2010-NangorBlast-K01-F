package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class RemoteDetonatorEffect implements PowerUpEffect {

    @Override
    public void apply(Player player){
        player.unlockRemote();
    }
}
