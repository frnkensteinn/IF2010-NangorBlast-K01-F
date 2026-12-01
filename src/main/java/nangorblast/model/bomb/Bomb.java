// Bomb merupakan abstract class yang menjadi induk dari semua jenis bom.
// Subclass menentukan cara bom menghitung waktu dan menjalankan detonasi.

package nangorblast.model.bomb;

import nangorblast.model.Position;
import nangorblast.model.player.Player;

public abstract class Bomb {

    protected final Position position; // Menyimpan posisi bom saat dipasang pada map.
    protected final int blastRange; // Menyimpan jangkauan ledakan bom dalam jumlah tile.
    protected final Player owner; // Menyimpan Player yang memasang dan memiliki bom.
    protected boolean detonated; // Menandai apakah bom sudah meledak.

    // Constructor untuk menginisialisasi posisi, jangkauan ledakan, dan pemilik bom.
    public Bomb(Position position, int blastRange, Player owner) {
        if (position == null || owner == null)
            throw new IllegalArgumentException("Position dan owner wajib ada"); // Menolak bom tanpa posisi atau pemilik.

        this.position = position; // Menyimpan posisi bom.
        this.blastRange = Math.max(1, blastRange); // Memastikan jangkauan ledakan minimal satu.
        this.owner = owner; // Menyimpan Player pemilik bom.
    }

    // Memperbarui kondisi bom berdasarkan waktu yang berlalu.
    // Implementasinya ditentukan oleh jenis bom pada subclass.
    public abstract void update(double deltaTime);

    // Menjalankan proses ledakan bom.
    // Implementasinya ditentukan oleh jenis bom pada subclass.
    public abstract void detonate();

    // Mengembalikan posisi bom pada map.
    public Position getPosition() { return position; }

    // Mengembalikan Player yang memasang bom.
    public Player getOwner() { return owner; }

    // Mengembalikan jangkauan ledakan bom.
    public int getBlastRange() { return blastRange; }

    // Mengembalikan status apakah bom sudah meledak.
    public boolean isDetonated() { return detonated; }

    // Menentukan apakah bom dapat menghancurkan ReinforcedBlock.
    // Secara default, bom tidak memiliki kemampuan tersebut.
    public boolean canDestroyReinforced() { return false; }
}
