// PowerUp merepresentasikan item yang dapat memberikan peningkatan kemampuan kepada Player.

package nangorblast.model.powerup;

import nangorblast.model.player.Player;

public class PowerUp {

    // Type menentukan jenis peningkatan yang diberikan oleh PowerUp.
    public enum Type {
        EXTRA_LIFE,  // Menambah jumlah nyawa Player.
        EXTRA_BOMB,  // Menambah kapasitas maksimum bom yang dapat dipasang bersamaan.
        BLAST_RANGE, // Menambah jangkauan ledakan bom Player.
        SPEED_UP,    // Menambah kecepatan dasar pergerakan Player.
        REMOTE       // Membuka kemampuan menggunakan RemoteBomb.
    }

    private final Type type; // Menyimpan jenis peningkatan yang dimiliki PowerUp.

    // Constructor default yang membuat PowerUp dengan tipe EXTRA_BOMB.
    public PowerUp() {
        this(Type.EXTRA_BOMB); // Memanggil constructor lain dengan tipe default.
    }

    // Constructor untuk membuat PowerUp dengan jenis peningkatan tertentu.
    public PowerUp(Type type) {
        this.type = type == null ? Type.EXTRA_BOMB : type; // Menggunakan EXTRA_BOMB jika tipe yang diberikan null.
    }

    // Menerapkan efek PowerUp kepada Player yang mengambilnya.
    public void applyTo(Player player) {
        if (player == null) return; // Menghentikan proses jika tidak ada Player.

        switch (type) {
            case EXTRA_LIFE:
                player.increaseLife(); // Menambah nyawa Player.
                break;

            case EXTRA_BOMB:
                player.increaseBombCapacity(); // Menambah kapasitas bom Player.
                break;

            case BLAST_RANGE:
                player.increaseBlastRange(); // Menambah jangkauan ledakan bom Player.
                break;

            case SPEED_UP:
                player.increaseSpeed(); // Menambah kecepatan dasar sebesar 0.5 hingga maksimum 2.0.
                break;

            case REMOTE:
                player.unlockRemote(); // Membuka kemampuan menggunakan RemoteBomb.
                break;
        }
    }
}
