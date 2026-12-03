package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class NormalBomb extends Bomb{
    public NormalBomb(Position position, int blastRange, Player owner){
        super(position, blastRange, owner, 3.0, BombType.NORMAL);
    }

    @Override
    public char getSymbol(){
        return 'o';
    }
}
