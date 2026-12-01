// Timer mengelola sisa waktu permainan dalam satuan detik.
// Timer dapat diperbarui, dijeda, dilanjutkan, dan diatur ulang.

package nangorblast.game;

public class Timer {

    private double remainingTime; // Menyimpan jumlah waktu yang masih tersisa.
    private boolean running = true; // Menandai apakah timer sedang berjalan.

    // Constructor untuk membuat timer dengan durasi tertentu.
    public Timer(double remainingTime) {
        this.remainingTime = Math.max(0, remainingTime); // Memastikan waktu awal tidak bernilai negatif.
    }

    // Mengurangi sisa waktu selama timer sedang berjalan.
    public void update(double deltaTime) {
        if (running && remainingTime > 0)
            remainingTime = Math.max(0, remainingTime - Math.max(0, deltaTime)); // Mengurangi waktu dan memastikan hasilnya tidak kurang dari nol.
    }

    // Mengembalikan jumlah waktu yang masih tersisa.
    public double getRemainingTime() {
        return remainingTime;
    }

    // Memeriksa apakah waktu permainan sudah habis.
    public boolean isFinished() {
        return remainingTime <= 0; // Timer dianggap selesai ketika sisa waktunya nol atau kurang.
    }

    // Menghentikan sementara perhitungan waktu.
    public void pause() {
        running = false;
    }

    // Melanjutkan perhitungan waktu jika waktu masih tersisa.
    public void resume() {
        if (remainingTime > 0) running = true;
    }

    // Mengatur ulang timer dengan durasi baru dan mengaktifkannya kembali.
    public void reset(double seconds) {
        remainingTime = Math.max(0, seconds); // Menetapkan waktu baru dan memastikan nilainya tidak negatif.
        running = true; // Mengaktifkan timer kembali.
    }
}
