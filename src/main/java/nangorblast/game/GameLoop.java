// GameLoop merupakan abstract class untuk thread yang jalan selama permainan.
// run() memakai Template Method Pattern, jadi subclass cukup mengisi tick().

package nangorblast.game;

public abstract class GameLoop implements Runnable {

    protected final Game game; // Game yang diperbarui oleh loop ini.
    private final long tickMillis; // Jeda antar langkah dalam milidetik.
    private volatile boolean running = true; // volatile karena diubah dari thread lain.

    // Constructor untuk menentukan Game dan jeda antar langkah.
    public GameLoop(Game game, long tickMillis) {
        this.game = game;
        this.tickMillis = tickMillis;
    }

    // Mengulang langkah permainan sampai loop dihentikan.
    public final void run() {
        long previous = System.nanoTime(); // Waktu langkah sebelumnya.

        while (running) {
            try {
                Thread.sleep(tickMillis);
            } catch (InterruptedException e) {
                return; // Thread diminta berhenti.
            }

            long now = System.nanoTime();
            double deltaTime = (now - previous) / 1_000_000_000.0; // Selisih waktu dalam detik.
            previous = now; // Tetap diperbarui saat pause, jadi lamanya pause tidak ikut terhitung.

            game.runStep(this, deltaTime);
        }
    }

    // Memberi tanda supaya loop berhenti.
    public void stop() {
        running = false;
    }

    // Mengembalikan status apakah loop masih berjalan.
    public boolean isRunning() { return running; }

    // Isi satu langkah loop, ditentukan oleh subclass.
    protected abstract void tick(double deltaTime);
}
