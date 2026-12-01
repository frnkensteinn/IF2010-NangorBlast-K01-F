// DestructibleBlock merupakan block yang bisa dihancurkan semua jenis bomb.
// Block ini juga bisa menyimpan Power-Up.

package nangorblast.model.block;

import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.powerup.PowerUpTile;

public class DestructibleBlock extends Block {

    private PowerUpTile hiddenPowerUp; // Power-Up di dalam block, null kalau kosong.

    // Constructor untuk membuat block tanpa Power-Up.
    public DestructibleBlock(Position position) {
        super(position);
    }

    // Semua bomb bisa menghancurkan block ini.
    public boolean canBeDestroyedBy(Bomb bomb) { return true; }

    // Selalu true karena block ini memang bisa dihancurkan.
    public boolean isDestructible() { return true; }

    // Menghancurkan block secara langsung. Method ini yang dipanggil Explosion.
    public void destroy() {
        deactivate();
    }

    // Mengembalikan status apakah block sudah hancur.
    public boolean isDestroyed() { return !active; }

    // Menyimpan Power-Up di dalam block dan mengganti isi sebelumnya.
    public void hidePowerUp(PowerUpTile powerUp) {
        hiddenPowerUp = powerUp;
    }

    // Mengeluarkan Power-Up setelah block hancur. Hanya bisa sekali.
    @Override
    public PowerUpTile releasePowerUp() {
        if (active) return null; // Isinya belum boleh keluar selama block masih utuh.

        PowerUpTile released = hiddenPowerUp;
        hiddenPowerUp = null;
        return released;
    }

    // Mengembalikan D jika masih utuh dan titik jika sudah hancur.
    public char getSymbol() { return active ? 'D' : '.'; }
}
