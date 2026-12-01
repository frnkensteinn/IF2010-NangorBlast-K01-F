// MultiplayerSession mengelola data sesi permainan multiplayer.
// Class ini menyimpan Player, shared score, GameState, GameMap, dan Timer.

package nangorblast.game;

import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class MultiplayerSession {

    private final java.util.List<Player> players =
        new java.util.ArrayList<Player>(); // Menyimpan daftar Player yang mengikuti sesi permainan.

    private int sharedScore; // Menyimpan skor bersama yang dikumpulkan seluruh Player.
    private GameState gameState = GameState.PLAYING; // Menyimpan kondisi sesi permainan, dengan kondisi awal PLAYING.
    private final GameMap map; // Menyimpan map yang digunakan selama sesi berlangsung.
    private final Timer timer; // Menyimpan timer untuk membatasi durasi permainan.

    // Constructor default untuk membuat sesi dengan durasi 300 detik.
    public MultiplayerSession(GameMap map) {
        this(map, 300); // Memanggil constructor utama dengan durasi default 300 detik.
    }

    // Constructor untuk membuat sesi dengan map dan durasi permainan tertentu.
    public MultiplayerSession(GameMap map, double durationSeconds) {
        if (map == null)
            throw new IllegalArgumentException("GameMap tidak boleh null"); // Memastikan sesi memiliki map.

        this.map = map; // Menyimpan map yang digunakan sesi.
        timer = new Timer(durationSeconds); // Membuat timer berdasarkan durasi yang diberikan.
    }

    // Menambahkan Player ke sesi jika belum ada dan jumlah Player belum mencapai dua.
    public void addPlayer(Player player) {
        if (player != null && players.size() < 2 && !players.contains(player))
            players.add(player); // Menambahkan Player jika memenuhi seluruh ketentuan.
    }

    // Menghapus Player dari sesi.
    // Mengembalikan true jika Player berhasil dihapus.
    public boolean removePlayer(Player player) {
        return players.remove(player);
    }

    // Memeriksa apakah seluruh Player dalam sesi sudah dikalahkan.
    public boolean isAllPlayersDefeated() {
        if (players.isEmpty()) return false; // Sesi tanpa Player tidak dianggap sebagai kondisi semua Player kalah.

        for (Player player : players)
            if (player.getLives() > 0) return false; // Mengembalikan false jika masih ada Player yang memiliki nyawa.

        return true; // Mengembalikan true jika tidak ada Player yang masih hidup.
    }

    // Memeriksa apakah setidaknya satu Player sudah mencapai pintu keluar.
    public boolean hasPlayerReachedExit() {
        Position exit = map.getExitPosition(); // Mengambil posisi pintu keluar dari map.

        if (exit == null) return false; // Mengembalikan false jika map tidak memiliki pintu keluar.

        for (Player player : players)
            if (player.getPosition().equals(exit)) return true; // Mengembalikan true jika posisi salah satu Player sama dengan posisi exit.

        return false; // Tidak ada Player yang mencapai pintu keluar.
    }

    // Menambahkan nilai ke shared score sesi.
    public void addScore(int score) {
        sharedScore += score; // Menambahkan skor yang diperoleh ke total skor bersama.
    }

    // Memperbarui timer sesi berdasarkan waktu yang berlalu.
    public void updateTime(double deltaTime) {
        timer.update(deltaTime); // Meneruskan waktu yang berlalu kepada Timer.
    }

    // Mengembalikan salinan daftar Player agar daftar internal tidak diubah langsung dari luar.
    public java.util.List<Player> getPlayers() {
        return new java.util.ArrayList<Player>(players);
    }

    // Mengembalikan total shared score.
    public int getSharedScore() { return sharedScore; }

    // Mengembalikan kondisi sesi permainan saat ini.
    public GameState getGameState() { return gameState; }

    // Mengubah kondisi sesi dan menyesuaikan timer jika permainan dijeda atau dilanjutkan.
    public void setGameState(GameState gameState) {
        if (gameState == null) return; // Mengabaikan perubahan jika state baru tidak tersedia.

        this.gameState = gameState; // Menyimpan kondisi sesi yang baru.

        if (gameState == GameState.PAUSED)
            timer.pause(); // Menghentikan timer ketika permainan dijeda.
        else if (gameState == GameState.PLAYING)
            timer.resume(); // Melanjutkan timer ketika permainan kembali berjalan.
    }

    // Mengembalikan GameMap yang digunakan sesi.
    public GameMap getMap() { return map; }

    // Mengembalikan Timer yang digunakan sesi.
    public Timer getTimer() { return timer; }
}
