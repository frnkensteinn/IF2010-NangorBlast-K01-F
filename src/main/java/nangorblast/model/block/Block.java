// Block merupakan abstract class untuk semua block pada map.
// Selama masih aktif, block menghalangi pergerakan dan ledakan.

package nangorblast.model.block;

import nangorblast.model.Direction;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.player.Player;
import nangorblast.model.powerup.PowerUpTile;

public abstract class Block extends Tile {

    protected boolean active = true; // Menandai apakah block masih ada pada map.

    // Constructor untuk membuat block yang tidak bisa dilewati dan menahan ledakan.
    public Block(Position position) {
        super(position, false, true);
    }

    // Menentukan apakah bomb tertentu bisa menghancurkan block ini.
    public abstract boolean canBeDestroyedBy(Bomb bomb);

    // Menentukan apakah block ini bisa dihancurkan, apa pun jenis bombnya.
    public abstract boolean isDestructible();

    // Menangani ledakan dengan Template Method Pattern.
    // Urutannya sama untuk semua block, yang berbeda hanya canBeDestroyedBy().
    public final boolean onExplosion(Bomb source) {
        if (!active || source == null || !canBeDestroyedBy(source)) return false;

        deactivate();
        return true; // Hanya true pada ledakan yang benar-benar menghancurkan block.
    }

    // Menghilangkan block dari map sehingga tilenya bisa dilewati.
    protected void deactivate() {
        active = false;
        walkable = true;
        blocksExplosion = false;
    }

    // Mengambil Power-Up di dalam block. Block biasa tidak menyimpan apa-apa.
    public PowerUpTile releasePowerUp() { return null; }

    // Mengembalikan status apakah block masih ada pada map.
    public boolean isActive() { return active; }

    // Mengembalikan true jika tile block sudah bisa dilewati.
    public boolean isPassable() { return !active; }

    // Tidak ada efek khusus karena block yang masih aktif tidak bisa diinjak.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Block tidak berubah seiring waktu.
    public void update(double deltaTime) { }
}
