// BombFactory menerapkan Factory Pattern untuk membuat objek Bomb.
// Jenis objek yang dibuat ditentukan berdasarkan BombType yang dipilih.

package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public class BombFactory {

    // Membuat objek bom sesuai jenis, posisi, jangkauan, dan pemilik yang diberikan.
    public static Bomb createBomb(BombType type, Position position, int blastRange, Player owner) {
        if (type == null) return null; // Mengembalikan null jika jenis bom tidak ditentukan.

        switch (type) {
            case NORMAL:
                return new NormalBomb(position, blastRange, owner); // Membuat NormalBomb.

            case PUMPED:
                return new PumpedBomb(position, blastRange, owner); // Membuat PumpedBomb.

            case REMOTE:
                return new RemoteBomb(position, blastRange, owner); // Membuat RemoteBomb.

            default:
                return null; // Mengembalikan null jika jenis bom tidak dikenali.
        }
    }
}
