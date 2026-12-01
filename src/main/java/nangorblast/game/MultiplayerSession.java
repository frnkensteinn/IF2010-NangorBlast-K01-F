// MultiplayerSession mengelola data pemain dan konfigurasi kontrol multiplayer.
// Timer, score, dan GameState dikelola oleh Game.

package nangorblast.game;

import nangorblast.controller.KeyBindings;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class MultiplayerSession {

    private final java.util.List<Player> players =
        new java.util.ArrayList<Player>(); // Menyimpan daftar Player yang mengikuti sesi permainan.

    private final java.util.Map<Player, KeyBindings> keyBindings =
        new java.util.HashMap<Player, KeyBindings>(); // Menyimpan konfigurasi tombol masing-masing Player.

    private final GameMap map; // Map yang dipakai oleh seluruh Player dalam sesi.

    // Membuat sesi multiplayer untuk map yang sedang dimainkan.
    public MultiplayerSession(GameMap map) {
        if (map == null)
            throw new IllegalArgumentException("GameMap tidak boleh null"); // Memastikan sesi memiliki map.

        this.map = map; // Menyimpan map yang digunakan sesi.
    }

    // Menambahkan Player ke sesi jika belum ada dan jumlah Player belum mencapai dua.
    public void addPlayer(Player player) {
        addPlayer(player, players.isEmpty() ? KeyBindings.playerOne() : KeyBindings.playerTwo());
    }

    // Menambahkan Player sekaligus konfigurasi tombolnya.
    public void addPlayer(Player player, KeyBindings keys) {
        if (player != null && keys != null && players.size() < 2 && !players.contains(player)) {
            players.add(player);
            keyBindings.put(player, keys);
        }
    }

    // Mengembalikan konfigurasi tombol milik Player tertentu.
    public KeyBindings getKeyBindings(Player player) { return keyBindings.get(player); }

    // Mengembalikan salinan seluruh konfigurasi tombol agar map internal tidak diubah langsung.
    public java.util.Map<Player, KeyBindings> getAllKeyBindings() {
        return new java.util.HashMap<Player, KeyBindings>(keyBindings);
    }

    // Menghapus Player dari sesi.
    // Mengembalikan true jika Player berhasil dihapus.
    public boolean removePlayer(Player player) {
        keyBindings.remove(player);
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
            if (player.isAlive() && player.getPosition().equals(exit)) return true; // Mengembalikan true jika posisi salah satu Player sama dengan posisi exit.

        return false; // Tidak ada Player yang mencapai pintu keluar.
    }

    // Alias nama method sesuai class diagram.
    // Alias method diagram untuk memeriksa Player aktif yang mencapai exit.
    public boolean hasActivePlayerReachedExit() { return hasPlayerReachedExit(); }

    // Memeriksa apakah seluruh Player sudah kalah.
    // Mengembalikan apakah seluruh Player sudah kehabisan nyawa.
    public boolean areAllPlayersDefeated() { return isAllPlayersDefeated(); }

    // Memeriksa apakah semua BossEnemy sudah dikalahkan.
    // Memeriksa apakah tidak ada BossEnemy yang masih hidup di Game.
    public boolean areAllBossesDefeated() {
        for (nangorblast.model.enemy.Enemy enemy : Game.getInstance().getEnemies())
            if (enemy instanceof BossEnemy && !enemy.isDefeated()) return false;
        return true;
    }

    // Mengembalikan salinan daftar Player agar daftar internal tidak diubah langsung dari luar.
    public java.util.List<Player> getPlayers() {
        return new java.util.ArrayList<Player>(players);
    }

    // Mengembalikan GameMap yang digunakan sesi.
    // Mengembalikan map yang digunakan seluruh Player dalam sesi.
    public GameMap getMap() { return map; }

}
