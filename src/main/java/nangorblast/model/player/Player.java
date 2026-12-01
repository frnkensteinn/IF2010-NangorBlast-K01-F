// Player merepresentasikan karakter yang dikendalikan pemain dalam permainan.
// Class ini mengelola posisi, nyawa, kemampuan bom, arah gerak, dan kondisi Player.

package nangorblast.model.player;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.BombFactory;
import nangorblast.model.bomb.BombType;
import nangorblast.model.map.GameMap;

public class Player {

    private final int playerId; // Menyimpan identitas unik Player.
    private Position position; // Menyimpan posisi Player pada map.
    private Direction direction = Direction.DOWN; // Menyimpan arah hadap Player, dengan arah awal ke bawah.
    private int lives = 3; // Menyimpan jumlah nyawa awal Player.
    private int bombCapacity = 1; // Menyimpan jumlah maksimum bom yang dapat dipasang bersamaan.
    private int activeBombs = 0; // Menyimpan jumlah bom milik Player yang saat ini masih aktif.
    private int blastRange = 1; // Menyimpan jangkauan ledakan bom Player.
    private double speed = 1.0; // Menyimpan kecepatan pergerakan Player.
    private boolean invulnerable = false; // Menandai apakah Player sedang kebal terhadap damage.
    private boolean remoteUnlocked = false; // Menandai apakah kemampuan RemoteBomb sudah terbuka.
    private PlayerState currentState = new NormalState(); // Menyimpan state yang sedang mengatur perilaku Player.
    private BombType selectedBombType = BombType.NORMAL; // Menyimpan jenis bom yang sedang dipilih Player.

    private static final int MAX_LIVES = 5; // Menentukan batas maksimum nyawa Player.
    private static final int MAX_BOMB_CAPACITY = 3; // Menentukan batas maksimum kapasitas bom Player.
    private static final int MAX_BLAST_RANGE = 5; // Menentukan batas maksimum jangkauan ledakan bom.

    // Constructor untuk membuat Player dengan ID dan posisi awal tertentu.
    public Player(int playerId, Position position) {
        if (position == null) throw new IllegalArgumentException("Position tidak boleh null"); // Memastikan posisi awal tersedia.

        this.playerId = playerId; // Menyimpan ID Player.
        this.position = position; // Menyimpan posisi awal Player.
    }

    // Meminta state aktif untuk menangani pergerakan Player.
    public void move(Direction dir, GameMap map) {
        currentState.handleMove(this, dir, map);
    }

    // Memasang bom sesuai jenis bom yang sedang dipilih Player.
    public void placeBomb() {
        if (activeBombs >= bombCapacity || Game.getInstance().hasBombAt(position)) return; // Memastikan kapasitas belum penuh dan posisi belum memiliki bom.

        Bomb bomb = BombFactory.createBomb(selectedBombType, position, blastRange, this); // Membuat bom sesuai pilihan Player.
        if (bomb != null && Game.getInstance().addBomb(bomb)) activeBombs++; // Menambahkan bom ke Game dan menghitung jumlah bom aktif jika berhasil.
    }

    // Mengubah jenis bom yang sedang digunakan Player.
    public void selectBombType(BombType type) {
        if (type == null || (type == BombType.REMOTE && !remoteUnlocked)) return; // Menolak pilihan kosong atau RemoteBomb yang belum terbuka.

        selectedBombType = type; // Menyimpan jenis bom yang dipilih.
    }

    // Memerintahkan Game untuk meledakkan RemoteBomb milik Player.
    public void detonateRemote() {
        if (remoteUnlocked) Game.getInstance().detonateRemoteBombs(this); // Hanya dapat dilakukan jika kemampuan RemoteBomb sudah terbuka.
    }

    // Meminta state aktif untuk menangani damage yang diterima Player.
    public void takeDamage() {
        currentState.handleDamage(this);
    }

    // Mengganti state Player dan memperbarui status invulnerability.
    public void setState(PlayerState state) {
        if (state == null) return; // Mengabaikan state yang tidak valid.

        currentState = state; // Menyimpan state baru.
        invulnerable = state instanceof InvulnerableState; // Menyesuaikan status kebal berdasarkan jenis state baru.
    }

    // Memperbarui perilaku state Player berdasarkan waktu yang berlalu.
    public void update(double deltaTime, GameMap map) {
        currentState.update(this, deltaTime, map);
    }

    // Mengurangi jumlah bom aktif setelah salah satu bom milik Player meledak.
    public void bombExploded() {
        if (activeBombs > 0) activeBombs--; // Memastikan jumlah bom aktif tidak menjadi negatif.
    }

    // Menambah kapasitas bom hingga batas maksimum.
    public void increaseBombCapacity() {
        if (bombCapacity < MAX_BOMB_CAPACITY) bombCapacity++;
    }

    // Menambah jangkauan ledakan hingga batas maksimum.
    public void increaseBlastRange() {
        if (blastRange < MAX_BLAST_RANGE) blastRange++;
    }

    // Menambah nyawa Player hingga batas maksimum.
    public void increaseLife() {
        if (lives < MAX_LIVES) lives++;
    }

    // Membuka kemampuan menggunakan RemoteBomb.
    public void unlockRemote() {
        remoteUnlocked = true;
    }

    // Memindahkan Player ke titik spawn yang tidak sedang ditempati setelah kehilangan nyawa.
    public void respawn(GameMap map) {
        if (map == null || lives <= 0) return; // Respawn hanya dilakukan jika map tersedia dan Player masih memiliki nyawa.

        java.util.List<Position> spawns = map.getPlayerSpawns(); // Mengambil seluruh posisi spawn Player yang tersedia.

        for (Position spawn : spawns) {
            if (!Game.getInstance().isOccupied(spawn)) { // Memeriksa apakah titik spawn tidak ditempati Player, Enemy, atau bom.
                position = spawn; // Memindahkan Player ke titik spawn yang tersedia.
                setState(new InvulnerableState()); // Memberikan kekebalan sementara setelah respawn.
                return; // Menghentikan pencarian setelah menemukan titik spawn.
            }
        }

        // Jika semua titik spawn terisi, Player tetap berada di posisi terakhir dan memperoleh kekebalan sementara.
        setState(new InvulnerableState());
    }

    // Mengembalikan ID Player.
    public int getPlayerId() { return playerId; }

    // Mengembalikan posisi Player.
    public Position getPosition() { return position; }

    // Mengembalikan arah hadap Player.
    public Direction getDirection() { return direction; }

    // Mengembalikan jumlah nyawa Player.
    public int getLives() { return lives; }

    // Mengembalikan kapasitas maksimum bom Player.
    public int getBombCapacity() { return bombCapacity; }

    // Mengembalikan jumlah bom Player yang sedang aktif.
    public int getActiveBombs() { return activeBombs; }

    // Mengembalikan jangkauan ledakan bom Player.
    public int getBlastRange() { return blastRange; }

    // Mengembalikan kecepatan pergerakan Player.
    public double getSpeed() { return speed; }

    // Mengembalikan status apakah Player sedang kebal.
    public boolean isInvulnerable() { return invulnerable; }

    // Mengembalikan status apakah kemampuan RemoteBomb sudah terbuka.
    public boolean isRemoteUnlocked() { return remoteUnlocked; }

    // Mengembalikan jenis bom yang sedang dipilih.
    public BombType getSelectedBombType() { return selectedBombType; }

    // Mengubah posisi Player jika posisi baru tidak null.
    public void setPosition(Position position) {
        if (position != null) this.position = position;
    }

    // Mengubah arah hadap Player jika arah baru tidak null.
    public void setDirection(Direction direction) {
        if (direction != null) this.direction = direction;
    }

    // Mengubah kecepatan Player dengan memastikan nilainya minimal 0.1.
    public void setSpeed(double speed) {
        this.speed = Math.max(0.1, speed);
    }

    // Mengurangi satu nyawa Player jika jumlah nyawa masih lebih dari nol.
    public void loseLife() {
        if (lives > 0) lives--;
    }

    // BXX: dipakai HUD untuk menampilkan status perisai
    public boolean isShielded() {
        return currentState instanceof ShieldState;
    }
}
