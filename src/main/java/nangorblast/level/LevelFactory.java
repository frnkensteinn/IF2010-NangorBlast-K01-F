// LevelFactory menerapkan Factory Method Pattern untuk membuat objek sebuah level.
// Setiap map cukup membuat subclass dan menentukan boss serta file mapnya.

package nangorblast.level;

import nangorblast.model.Position;
import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpTile;

public abstract class LevelFactory {

    private static final double POWER_UP_CHANCE = 0.30; // Peluang Destructible Block berisi Power-Up.
    private static final String POWER_UPS = "+frhs"; // Simbol Power-Up yang sudah tersedia.

    private final java.util.Random random; // Sumber angka acak.

    // Constructor menerima Random dari luar supaya hasilnya bisa diatur saat pengujian.
    protected LevelFactory(java.util.Random random) {
        this.random = random;
    }

    // Membuat boss sesuai map. Ini factory method yang wajib diisi subclass.
    protected abstract BossEnemy createBoss(Position pos);

    // Mengembalikan nama map.
    public abstract String getMapName();

    // Mengembalikan lokasi file layout map.
    public abstract String getMapPath();

    // Memeriksa apakah simbol merupakan block.
    public boolean isBlockSymbol(char symbol) {
        return symbol == '#' || symbol == 'D' || symbol == 'R';
    }

    // Memeriksa apakah simbol merupakan Power-Up.
    public boolean isPowerUpSymbol(char symbol) {
        return POWER_UPS.indexOf(symbol) >= 0;
    }

    // Membuat block berdasarkan simbolnya.
    public Block createBlock(char symbol, Position pos) {
        switch (symbol) {
            case '#':
                return new IndestructibleBlock(pos);

            case 'D':
                DestructibleBlock block = new DestructibleBlock(pos);

                if (random.nextDouble() < POWER_UP_CHANCE)
                    block.hidePowerUp(createPowerUp(POWER_UPS.charAt(random(POWER_UPS.length())), pos)); // Jenis Power-Up dipilih acak.

                return block;

            case 'R':
                return new ReinforcedBlock(pos);

            default:
                throw new IllegalArgumentException("Bukan simbol block: " + symbol);
        }
    }

    // Membuat Enemy biasa untuk simbol E dan boss untuk simbol B.
    public Enemy createEnemy(char symbol, Position pos) {
        switch (symbol) {
            case 'E':
                return new Enemy(pos);

            case 'B':
                return createBoss(pos);

            default:
                throw new IllegalArgumentException("Bukan simbol Enemy: " + symbol);
        }
    }

    // Membuat tile Power-Up berdasarkan simbol di spesifikasi.
    public PowerUpTile createPowerUp(char symbol, Position pos) {
        switch (symbol) {
            case '+':
                return new PowerUpTile(pos, new PowerUp(PowerUp.Type.EXTRA_BOMB), symbol); // Bomb Up.

            case 'f':
                return new PowerUpTile(pos, new PowerUp(PowerUp.Type.BLAST_RANGE), symbol); // Fire Up.

            case 's':
                return new PowerUpTile(pos, new PowerUp(PowerUp.Type.SPEED_UP), symbol); // Speed Up.

            case 'r':
                return new PowerUpTile(pos, new PowerUp(PowerUp.Type.REMOTE), symbol); // Remote Detonator.

            case 'h':
                return new PowerUpTile(pos, new PowerUp(PowerUp.Type.EXTRA_LIFE), symbol); // Heart.

            default:
                throw new IllegalArgumentException("Bukan simbol Power-Up: " + symbol);
        }
    }

    // Mengambil angka acak dari 0 sampai bound - 1.
    public int random(int bound) {
        return random.nextInt(bound);
    }
}
