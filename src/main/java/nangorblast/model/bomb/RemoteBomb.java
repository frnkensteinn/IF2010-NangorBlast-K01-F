// RemoteBomb merupakan jenis bom yang menunggu perintah manual dari pemiliknya untuk meledak.

package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.player.Player;

public class RemoteBomb extends Bomb {

    // Constructor untuk membuat RemoteBomb dengan posisi, jangkauan, dan pemilik tertentu.
    public RemoteBomb(Position position, int blastRange, Player owner) {
        super(position, blastRange, owner); // Menginisialisasi atribut umum melalui constructor Bomb.
    }

    // Tidak mengurangi fuse karena RemoteBomb tidak meledak secara otomatis.
    public void update(double deltaTime) {
        /* Menunggu perintah dari pemilik. */
    }

    // Menjalankan ledakan RemoteBomb ketika menerima perintah detonasi.
    public void detonate() {
        if (detonated) return; // Mencegah bom meledak lebih dari satu kali.

        detonated = true; // Menandai bahwa bom sudah meledak.
        new Explosion(position, blastRange, false).explode(); // Membuat dan menjalankan ledakan yang tidak dapat menghancurkan ReinforcedBlock.
    }
}
