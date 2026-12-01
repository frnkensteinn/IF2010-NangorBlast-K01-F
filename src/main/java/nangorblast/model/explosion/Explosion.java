package nangorblast.model.explosion;

import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.player.Player;

public class Explosion {
    public static final double DURATION = 0.5;

    private final Position position;
    private final int blastRange;
    private final Player owner;
    private final Bomb source;
    private double duration;
    private boolean active;
    
    public Explosion(Bomb source){
        this.source = source;
        this.position = source.getPosition();
        this.blastRange = source.getBlastRange();
        this.owner = source.getOwner();
        this.duration = DURATION;
        this.active = true;
    }

    public void tick(double dt){
        if (!active) return;
        duration -= dt;
        if (duration <= 0){
            active = false;
        }
    }

    public boolean isActive()     { return active; }
    public Position getPosition() { return position; }
    public int getBlastRange()    { return blastRange; }
    public Player getOwner()      { return owner; }
    public Bomb getSource()       { return source; }
}
