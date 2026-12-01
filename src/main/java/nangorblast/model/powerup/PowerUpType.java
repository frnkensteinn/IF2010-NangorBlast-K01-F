package nangorblast.model.powerup;

public enum PowerUpType {
    BOMB_UP('+'),
    FIRE_UP('f'),
    SPEED_UP('s'),
    REMOTE_DETONATOR('r'),
    HEART('h'),
    SHIELD('k'); // BXX

    private final char symbol;

    PowerUpType(char symbol){
        this.symbol = symbol;
    }

    public char getSymbol(){
        return symbol;
    }

    public static PowerUpType fromSymbol(char symbol){
        for (PowerUpType type : values()) {
            if (type.symbol == symbol) return type;
        }
        throw new IllegalArgumentException("Bukan simbol Power-Up: " + symbol);
    }
}
