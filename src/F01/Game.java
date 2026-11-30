// Game merupakan penghubung utama antara Player, Bomb, Enemy, GameMap, dan MultiplayerSession.
// Class ini menggunakan Singleton Pattern agar hanya ada satu instance Game.

public class Game {

    private static final Game INSTANCE = new Game(); // Membuat satu instance Game yang digunakan bersama.
    private GameMap map; // Menyimpan map yang sedang dimainkan.
    private MultiplayerSession session; // Menyimpan sesi permainan yang sedang berlangsung.
    private final java.util.List<Bomb> bombs = new java.util.ArrayList<Bomb>(); // Menyimpan seluruh bom yang masih dikelola Game.
    private final java.util.List<Enemy> enemies = new java.util.ArrayList<Enemy>(); // Menyimpan seluruh Enemy dalam permainan.

    // Constructor private mencegah pembuatan instance Game dari luar class.
    private Game() { }

    // Mengembalikan satu-satunya instance Game.
    public static Game getInstance() {
        return INSTANCE;
    }

    // Menginisialisasi Game dengan map dan sesi tertentu serta mengosongkan daftar objek sebelumnya.
    public void initialize(GameMap map, MultiplayerSession session) {
        this.map = map; // Menyimpan map permainan.
        this.session = session; // Menyimpan sesi permainan.
        bombs.clear(); // Menghapus daftar bom dari permainan sebelumnya.
        enemies.clear(); // Menghapus daftar Enemy dari permainan sebelumnya.
    }

    // Mengembalikan map yang sedang digunakan.
    public GameMap getMap() { return map; }

    // Mengembalikan sesi permainan yang sedang digunakan.
    public MultiplayerSession getSession() { return session; }

    // Mengembalikan daftar Player dari sesi dalam bentuk salinan.
    public java.util.List<Player> getPlayers() {
        return session == null ? new java.util.ArrayList<Player>() : session.getPlayers();
    }

    // Mengembalikan salinan daftar bom agar daftar internal tidak dapat diubah langsung dari luar.
    public java.util.List<Bomb> getBombs() {
        return new java.util.ArrayList<Bomb>(bombs);
    }

    // Mengembalikan salinan daftar Enemy.
    public java.util.List<Enemy> getEnemies() {
        return new java.util.ArrayList<Enemy>(enemies);
    }

    // Menambahkan Enemy ke dalam permainan jika objeknya tidak null.
    public void addEnemy(Enemy enemy) {
        if (enemy != null) enemies.add(enemy);
    }

    // Menambahkan bom jika posisi bom dapat dilewati dan belum ditempati bom lain.
    public boolean addBomb(Bomb bomb) {
        if (bomb == null || map == null || !map.isWalkable(bomb.getPosition()) || hasBombAt(bomb.getPosition())) return false; // Menolak bom yang tidak valid atau berada di posisi terlarang.

        bombs.add(bomb); // Menambahkan bom ke daftar bom Game.
        return true; // Menandakan bahwa bom berhasil ditambahkan.
    }

    // Memeriksa apakah terdapat bom yang belum meledak pada posisi tertentu.
    public boolean hasBombAt(Position pos) {
        if (pos == null) return false; // Posisi null tidak mungkin ditempati bom.

        for (Bomb bomb : bombs)
            if (!bomb.isDetonated() && bomb.getPosition().equals(pos)) return true; // Mengembalikan true jika ditemukan bom aktif pada posisi tersebut.

        return false; // Tidak ada bom aktif pada posisi tersebut.
    }

    // Meledakkan seluruh RemoteBomb yang dimiliki Player tertentu.
    public void detonateRemoteBombs(Player player) {
        if (player == null) return; // Menghentikan proses jika Player tidak tersedia.

        for (Bomb bomb : new java.util.ArrayList<Bomb>(bombs)) { // Menggunakan salinan daftar agar aman ketika daftar bom berubah.
            if (bomb instanceof RemoteBomb && bomb.getOwner() == player) bomb.detonate(); // Meledakkan RemoteBomb yang pemiliknya adalah Player tersebut.
        }

        cleanupBombs(); // Menghapus bom yang sudah meledak dari daftar Game.
    }

    // Memeriksa apakah terdapat Enemy yang belum kalah pada posisi tertentu.
    public boolean isEnemyAt(Position pos) {
        if (pos == null) return false; // Posisi null tidak mungkin ditempati Enemy.

        for (Enemy enemy : enemies)
            if (!enemy.isDefeated() && enemy.getPosition().equals(pos)) return true; // Mengembalikan true jika ada Enemy aktif pada posisi tersebut.

        return false; // Tidak ditemukan Enemy aktif pada posisi tersebut.
    }

    // Meledakkan seluruh bom aktif yang berada pada posisi tertentu.
    public void detonateBombsAt(Position pos) {
        if (pos == null) return; // Menghentikan proses jika posisi tidak tersedia.

        for (Bomb bomb : new java.util.ArrayList<Bomb>(bombs)) { // Menggunakan salinan daftar untuk menghindari perubahan daftar saat iterasi.
            if (!bomb.isDetonated() && bomb.getPosition().equals(pos)) bomb.detonate(); // Meledakkan bom aktif yang berada pada posisi target.
        }

        cleanupBombs(); // Membersihkan bom yang sudah meledak.
    }

    // Memeriksa apakah suatu posisi sedang ditempati Player, Enemy, atau bom aktif.
    public boolean isOccupied(Position pos) {
        if (pos == null) return false; // Posisi null tidak diperiksa.

        for (Player player : getPlayers())
            if (player.getLives() > 0 && player.getPosition().equals(pos)) return true; // Memeriksa Player yang masih memiliki nyawa.

        for (Enemy enemy : enemies)
            if (!enemy.isDefeated() && enemy.getPosition().equals(pos)) return true; // Memeriksa Enemy yang belum dikalahkan.

        return hasBombAt(pos); // Memeriksa apakah terdapat bom aktif pada posisi tersebut.
    }

    // Mengubah status sesi menjadi WIN ketika Player mencapai pintu keluar.
    public void playerReachedExit(Player player) {
        if (session != null && player != null) session.setGameState(GameState.WIN);
    }

    // Memperbarui seluruh objek dan kondisi permainan berdasarkan waktu yang berlalu.
    public void update(double deltaTime) {
        if (map == null || session == null || session.getGameState() != GameState.PLAYING) return; // Update hanya dilakukan jika map dan sesi tersedia serta permainan sedang berjalan.

        for (Player player : getPlayers())
            if (player.getLives() > 0) player.update(deltaTime, map); // Memperbarui state setiap Player yang masih hidup.

        for (Bomb bomb : new java.util.ArrayList<Bomb>(bombs))
            bomb.update(deltaTime); // Memperbarui waktu dan kondisi setiap bom.

        for (Enemy enemy : new java.util.ArrayList<Enemy>(enemies))
            enemy.update(deltaTime, map, getPlayers()); // Memperbarui perilaku Enemy berdasarkan map dan daftar Player.

        map.update(deltaTime); // Memperbarui kondisi tile atau objek pada map.
        session.updateTime(deltaTime); // Mengurangi sisa waktu permainan.

        cleanupBombs(); // Menghapus bom yang sudah meledak.
        enemies.removeIf(Enemy::isDefeated); // Menghapus Enemy yang sudah dikalahkan.

        // Mengakhiri permainan dengan status LOSE jika semua Player kalah atau waktu habis.
        if (session.isAllPlayersDefeated() || session.getTimer().getRemainingTime() <= 0)
            session.setGameState(GameState.LOSE);
    }

    // Menghapus bom yang sudah meledak dan memperbarui jumlah bom aktif milik pemiliknya.
    private void cleanupBombs() {
        java.util.Iterator<Bomb> iterator = bombs.iterator(); // Membuat iterator untuk menghapus elemen dengan aman.

        while (iterator.hasNext()) {
            Bomb bomb = iterator.next(); // Mengambil bom berikutnya.

            if (bomb.isDetonated()) { // Memeriksa apakah bom sudah meledak.
                iterator.remove(); // Menghapus bom dari daftar Game.
                bomb.getOwner().bombExploded(); // Mengurangi jumlah bom aktif milik Player pemiliknya.
            }
        }
    }
}