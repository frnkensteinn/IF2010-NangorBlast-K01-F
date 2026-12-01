// NormalBomb merupakan jenis bom biasa yang meledak otomatis setelah fuse habis.

package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.player.Player;

public class NormalBomb extends Bomb {

    private double fuse = 2.0; // Menyimpan sisa waktu sebelum bom meledak, dengan waktu awal 2 detik.

    // Constructor untuk membuat NormalBomb dengan posisi, jangkauan, dan pemilik tertentu.
    public NormalBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner); // Memanggil constructor Bomb untuk menginisialisasi atribut umum.
    }

    // Mengurangi waktu fuse dan meledakkan bom ketika waktunya habis.
    public void update(double deltaTime) {
        if (detonated) return; // Menghentikan update jika bom sudah meledak.

        fuse -= Math.max(0, deltaTime); // Mengurangi fuse berdasarkan waktu yang berlalu dan mencegah deltaTime negatif.
        if (fuse <= 0) detonate(); // Meledakkan bom ketika fuse mencapai nol atau kurang.
    }

    // Menjalankan ledakan NormalBomb satu kali.
    public void detonate() {
        if (detonated) return; // Mencegah bom meledak lebih dari satu kali.

        detonated = true; // Menandai bahwa bom sudah meledak.
        new Explosion(position, blastRange, false).explode(); // Membuat dan menjalankan ledakan biasa yang tidak dapat menghancurkan ReinforcedBlock.
    }
}
