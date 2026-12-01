package nangorblast.model.player;

import nangorblast.model.Direction;
import nangorblast.model.map.GameMap;

// BXX: player yang punya perisai
public class ShieldState implements PlayerState {

    @Override
    public void handleMove(Player player, Direction dir, GameMap map) {
        PlayerMovement.move(player, dir, map);
    }

    // perisai pecah, nyawa tidak berkurang. kebal sebentar supaya tidak langsung kena lagi
    @Override
    public void handleDamage(Player player) {
        player.setState(new InvulnerableState());
    }

    @Override
    public void update(Player player, double deltaTime, GameMap map) { }
}
