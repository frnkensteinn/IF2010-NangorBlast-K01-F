package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class PumpedBomb extends Bomb{
    public PumpedBomb(Position position, int blastRange, Player owner){
        super(position, Math.min(blastRange+2, 7), owner, 4.5, BombType.PUMPED);
    }

    @Override 
    public int getDamage(){
        return 2;
    }

    @Override 
    public boolean canDestroyReinforced(){
        return true;
    }

    @Override
    public char getSymbol(){
        return 'O';
    }
}
