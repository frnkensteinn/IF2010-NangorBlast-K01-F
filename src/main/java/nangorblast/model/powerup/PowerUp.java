package nangorblast.model.powerup;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class PowerUp {
    private final Position position;
    private final PowerUpType type;
    private final PowerUpEffect effect;
    private boolean active;

    public PowerUp(Position position, PowerUpType type){
        if (type == null) throw new IllegalArgumentException("Jenis Power-Up wajib ada");
        this.position = position;
        this.type = type;
        this.effect = createEffect(type);
        this.active = true;
    }

    private static PowerUpEffect createEffect(PowerUpType type){
        return switch (type) {
            case BOMB_UP -> new BombUpEffect();
            case FIRE_UP -> new FireUpEffect();
            case SPEED_UP -> new SpeedUpEffect();
            case REMOTE_DETONATOR -> new RemoteDetonatorEffect();
            case HEART -> new HeartEffect();
            case SHIELD -> new ShieldEffect();
        };
    }

    // power-up cuma bisa dipakai sekali
    public void applyTo(Player player){
        if (!active || player == null) return;
        effect.apply(player);
        active = false;
    }

    public boolean isActive(){
        return active;
    }

    public Position getPosition(){
        return position;
    }

    public PowerUpType getType(){
        return type;
    }

    public char getSymbol(){
        return type.getSymbol();
    }
}
