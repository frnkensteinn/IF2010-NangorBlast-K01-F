// PumpedBomb merupakan jenis bom yang dapat menghancurkan ReinforcedBlock.
// Bom ini tetap menggunakan fuse otomatis seperti NormalBomb.

package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.player.Player;

public class PumpedBomb extends Bomb {

    private double fuse = 2.0; // Menyimpan sisa waktu sebelum bom meledak, dengan waktu awal 2 detik.

    // Constructor untuk membuat PumpedBomb dengan posisi, jangkauan, dan pemilik tertentu.
    public PumpedBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner); // Menginisialisasi atribut umum melalui constructor Bomb.
    }

    // Mengurangi waktu fuse dan menjalankan ledakan ketika waktunya habis.
    public void update(double deltaTime) {
        if (detonated) return; // Menghentikan proses jika bom sudah meledak.

        fuse -= Math.max(0, deltaTime); // Mengurangi fuse berdasarkan waktu yang berlalu.
        if (fuse <= 0) detonate(); // Meledakkan bom ketika fuse habis.
    }

    // Menjalankan ledakan PumpedBomb satu kali.
    public void detonate() {
        if (detonated) return; // Mencegah ledakan dijalankan berulang kali.

        detonated = true; // Menandai bom sudah meledak.
        new Explosion(position, blastRange, true).explode(); // Membuat ledakan dengan kemampuan menghancurkan ReinforcedBlock.
    }

    // Menandakan bahwa PumpedBomb dapat menghancurkan ReinforcedBlock.
    public boolean canDestroyReinforced() { return true; }
}
