package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class RemoteBomb extends Bomb {
    public RemoteBomb(Position position, int blastRange, Player owner){
        super(position, blastRange, owner, Double.POSITIVE_INFINITY , BombType.REMOTE);
    }

    @Override 
    public void tick(double dt){
        
    }

    @Override
    public char getSymbol(){
        return 'Q';
    }
}
