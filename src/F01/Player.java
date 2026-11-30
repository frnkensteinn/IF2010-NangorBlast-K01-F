// F01 - PLAYER
// Dependency dari bagian lain:
// GameMap = F07, Bomb = bagian Bomb, PowerUp = bagian PowerUp.
// Cocokkan constructor dan method dependency setelah kode mereka tersedia.

public class Player {

    private int playerId;
    private Position position;
    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed;
    private boolean invulnerable;
    private boolean remoteUnlocked;
    private PlayerState currentState;

    private static final int MAX_LIVES = 5;
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;

    public Player(int playerId, Position position) {
        this.playerId = playerId;
        this.position = position;
        this.direction = Direction.DOWN;
        this.lives = 3;
        this.bombCapacity = 1;
        this.activeBombs = 0;
        this.blastRange = 1;
        this.speed = 1.0;
        this.invulnerable = false;
        this.remoteUnlocked = false;
        this.currentState = new NormalState();
    }

    public void move(Direction dir, GameMap map) {
        currentState.handleMove(this, dir, map);
    }

    public void placeBomb() {
        if (activeBombs >= bombCapacity) {
            return;
        }

        // Dependency: BombFactory berasal dari F01.
        // Game berasal dari bagian anggota lain.
        Bomb bomb = BombFactory.createBomb(
            selectedBombType, position, blastRange, this
        );

        if (bomb != null) {
            Game.getInstance().addBomb(bomb);
            activeBombs++;
        }
    }

    public void selectBombType(BombType type) {
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return;
        }

        selectedBombType = type;
    }

    public void detonateRemote() {
        if (!remoteUnlocked) {
            return;
        }

        // Dependency: daftar Bomb dikelola oleh Game.
        Game.getInstance().detonateRemoteBombs(this);
    }

    public void takeDamage() {
        currentState.handleDamage(this);
    }

    public void setState(PlayerState state) {
        currentState = state;
        invulnerable = state instanceof InvulnerableState;
    }

    public void update(double deltaTime, GameMap map) {
        currentState.update(this, deltaTime, map);
    }

    // Dipakai untuk mengembalikan kapasitas setelah Bomb meledak.
    public void bombExploded() {
        if (activeBombs > 0) {
            activeBombs--;
        }
    }

    // Dipakai oleh PowerUp.
    public void increaseBombCapacity() {
        if (bombCapacity < MAX_BOMB_CAPACITY) {
            bombCapacity++;
        }
    }

    public void increaseBlastRange() {
        if (blastRange < MAX_BLAST_RANGE) {
            blastRange++;
        }
    }

    public void increaseLife() {
        if (lives < MAX_LIVES) {
            lives++;
        }
    }

    public void unlockRemote() {
        remoteUnlocked = true;
    }

    public void respawn(GameMap map) {
        // Respawn menggunakan posisi spawn atau posisi kosong terdekat.
        // Penentuan posisi disesuaikan dengan implementasi GameMap F07.
        setState(new InvulnerableState());
    }

    public int getPlayerId() {
        return playerId;
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    // Tambahan atribut untuk menyimpan tipe Bomb yang dipilih.
    private BombType selectedBombType = BombType.NORMAL;
}