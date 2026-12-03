// Tile merupakan abstract class induk untuk seluruh jenis tile pada GameMap.
// Setiap tile memiliki posisi dan aturan interaksi yang dapat berbeda.

package nangorblast.model.map;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.player.Player;

public abstract class Tile {

    protected final Position position; // Menyimpan koordinat tile pada map.
    protected boolean walkable; // Menentukan apakah Player dapat melewati tile.
    protected boolean blocksExplosion; // Menentukan apakah tile dapat menghentikan perambatan ledakan.

    // Constructor untuk menginisialisasi posisi dan sifat dasar tile.
    public Tile(Position position, boolean walkable, boolean blocksExplosion) {
        this.position = position; // Menyimpan posisi tile.
        this.walkable = walkable; // Menentukan apakah tile dapat dilewati.
        this.blocksExplosion = blocksExplosion; // Menentukan apakah tile menghalangi ledakan.
    }

    // Menentukan efek yang terjadi ketika Player menginjak tile.
    public abstract void onStep(Player player, Direction dir, GameMap map);

    // Overload sesuai class diagram; implementasi lama tetap kompatibel.
    public void onStep(Player player, GameMap map) { onStep(player, null, map); }

    // Menangani Player yang meninggalkan tile.
    public void onExit(Player player) { }

    // Memperbarui kondisi tile berdasarkan waktu yang berlalu.
    public abstract void update(double deltaTime);

    // Mengembalikan karakter yang digunakan untuk menggambarkan tile pada tampilan map.
    public abstract char getSymbol();

    // Mengembalikan status apakah tile dapat dilewati Player.
    public boolean isWalkable() { return walkable; }

    // Mengembalikan status apakah tile menghalangi ledakan.
    public boolean blocksExplosion() { return blocksExplosion; }

    // Mengembalikan posisi tile.
    public Position getPosition() { return position; }
}
