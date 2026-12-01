package nangorblast.model.bomb;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.explosion.ExplosionTarget;
import nangorblast.model.player.Player;

public abstract class Bomb implements ExplosionTarget {
    protected Position position;
    protected  Player owner;
    protected double fuseTime;
    protected int blastRange;
    protected BombType type;
    protected boolean active;
    protected boolean moving;
    protected Direction kickDirection;
    
    public Bomb(Position position, int blastRange, Player owner, double fuseTime, BombType type){
        this.position = position;
        this.blastRange = blastRange;
        this.owner = owner;
        this.fuseTime = fuseTime;
        this.type = type;
        this.active = true;
    }
    
    public void tick(double dt){
        if (!active) return;
        fuseTime -= dt;
        if(fuseTime <= 0){
            trigger();
        }
    }

    public Explosion explode(){
        return new Explosion(this);
    }

    public void trigger(){
        if(!(active)) return;
        active = false;
        Game.getInstance().addExplosion(explode());
    }

    public boolean isActive(){
        return active;
    }

    public int getDamage(){
        return 1;
    }

    public boolean canDestroyReinforced(){
        return false;
    }

    @Override
    public boolean onExplosion(Bomb source){
        if(!(active)) return false;
        trigger();
        return true;
    }

    // B02- cek tabrakan dilakukan Game, bomb menyimpan arah dan posisi

    public static final double SLIDE_INTERVAL = 0.1; // detik per tile

    protected double slideTimer;

    public void kick(Direction dir){
        if (!active || moving || dir == null) return;
        kickDirection = dir;
        moving = true;
        slideTimer = SLIDE_INTERVAL;
    }

    // true kalau sudah waktunya maju satu tile
    public boolean readyToSlide(double dt){
        if (!active || !moving) return false;
        slideTimer -= dt;
        if (slideTimer > 0) return false;
        slideTimer += SLIDE_INTERVAL;
        return true;
    }

    public Position nextPosition(){
        int dx = 0;
        int dy = 0;
        switch (kickDirection) {
            case UP -> dy = -1;
            case DOWN -> dy = 1;
            case LEFT -> dx = -1;
            case RIGHT -> dx = 1;
        }
        return new Position(position.getX() + dx, position.getY() + dy);
    }

    public void moveTo(Position next){
        if (next != null) {
            position = next;
        }
    }

    public void stopMoving(){
        moving = false;
        kickDirection = null;
    }

    public boolean isMoving(){
        return moving;
    }

    public Direction getKickDirection(){
        return kickDirection;
    }

    // dipakai Game dan TerminalUI

    public void update(double deltaTime){
        tick(deltaTime);
    }

    public void detonate(){
        trigger();
    }

    public boolean isDetonated(){
        return !active;
    }

    @Override
    public Position getPosition(){
        return position;
    }

    public Player getOwner(){
        return owner;
    }

    public int getBlastRange(){
        return blastRange;
    }

    public BombType getType(){
        return type;
    }

    // simbol di tampilan terminal, beda untuk tiap jenis bomb
    public abstract char getSymbol();
}
