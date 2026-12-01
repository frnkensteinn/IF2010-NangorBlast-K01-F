// ReinforcedBlock merupakan turunan DestructibleBlock yang membutuhkan PumpedBomb untuk dihancurkan.

public class ReinforcedBlock extends DestructibleBlock {

    // Constructor untuk membuat ReinforcedBlock dengan posisi tertentu.
    public ReinforcedBlock(Position position) {
        super(position); // Menggunakan inisialisasi DestructibleBlock.
    }

    // Mengembalikan simbol sesuai kondisi ReinforcedBlock.
    @Override
    public char getSymbol() {
        return isDestroyed() ? '.' : 'R'; // Menggunakan titik jika hancur dan R jika masih utuh.
    }
}