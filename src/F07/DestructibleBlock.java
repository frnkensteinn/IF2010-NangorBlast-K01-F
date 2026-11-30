// DestructibleBlock merupakan blok yang awalnya menghalangi pergerakan dan ledakan,
// tetapi dapat dihancurkan oleh ledakan yang memenuhi ketentuannya.

public class DestructibleBlock extends Tile {

    private boolean destroyed; // Menandai apakah blok sudah dihancurkan.

    // Constructor untuk membuat blok yang awalnya tidak dapat dilewati dan menghalangi ledakan.
    public DestructibleBlock(Position position) {
        super(position, false, true); // Mengatur walkable menjadi false dan blocksExplosion menjadi true.
    }

    // Tidak memberikan efek khusus ketika diinjak karena blok belum dapat dilewati.
    public void onStep(Player player, Direction dir, GameMap map) { }

    // Tidak memiliki kondisi yang perlu diperbarui.
    public void update(double deltaTime) { }

    // Mengembalikan simbol sesuai kondisi blok.
    public char getSymbol() {
        return destroyed ? '.' : 'D'; // Menggunakan titik jika sudah hancur dan D jika masih utuh.
    }

    // Menghancurkan blok sehingga dapat dilewati dan tidak lagi menghalangi ledakan.
    public void destroy() {
        destroyed = true; // Menandai blok sudah dihancurkan.
        walkable = true; // Membuat posisi blok dapat dilewati.
        blocksExplosion = false; // Menghilangkan kemampuan blok untuk menghalangi ledakan.
    }

    // Mengembalikan status apakah blok sudah dihancurkan.
    public boolean isDestroyed() { return destroyed; }

    // Memeriksa apakah blok dapat dihancurkan oleh bom tertentu.
    public boolean onExplosion(Bomb bomb) {
        if (destroyed || bomb == null) return false; // Menolak jika blok sudah hancur atau bom tidak tersedia.

        if (this instanceof ReinforcedBlock && !bomb.canDestroyReinforced())
            return false; // ReinforcedBlock hanya dapat dihancurkan oleh bom yang memiliki kemampuan khusus.

        destroy(); // Menghancurkan blok jika syarat terpenuhi.
        return true; // Menandakan bahwa blok berhasil dihancurkan.
    }
}