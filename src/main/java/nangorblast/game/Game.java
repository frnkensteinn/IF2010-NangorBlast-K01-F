// Game menyimpan seluruh kondisi permainan dan menjadi penghubung antarbagian (F00 dan F09).
// Class ini menggunakan Singleton Pattern agar semua thread memakai objek Game yang sama.
// Method yang mengubah data dibuat synchronized karena timer, enemy, bomb, dan input jalan di thread berbeda.

package nangorblast.game;

import nangorblast.controller.GameOverState;
import nangorblast.controller.KeyBindings;
import nangorblast.controller.InputState;
import nangorblast.controller.MenuState;
import nangorblast.controller.PausedState;
import nangorblast.controller.PlayerCommand;
import nangorblast.controller.PlayingState;
import nangorblast.game.score.GameEventListener;
import nangorblast.game.score.ScoreManager;
import nangorblast.level.BlueResortFactory;
import nangorblast.level.InvalidMapException;
import nangorblast.level.LevelFactory;
import nangorblast.level.LevelValidator;
import nangorblast.level.MapLoader;
import nangorblast.model.Position;
import nangorblast.model.block.Block;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.bomb.RemoteBomb;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.map.WalkableTile;
import nangorblast.model.player.Player;
import nangorblast.model.powerup.PowerUpTile;

public class Game {

    public static final int START_TIME = 300; // Waktu permainan dalam detik.

    private static final Game INSTANCE = new Game(); // Satu-satunya objek Game.

    private final EntityStore<Enemy> enemies = new EntityStore<Enemy>(); // Menyimpan Enemy yang belum dikalahkan.
    private final EntityStore<Bomb> bombs = new EntityStore<Bomb>(); // Menyimpan bomb yang masih aktif.
    private final EntityStore<Explosion> explosions = new EntityStore<Explosion>(); // Menyimpan ledakan yang sedang berlangsung, diisi oleh F03.
    private final EntityStore<Block> blocks = new EntityStore<Block>(); // Menyimpan Block yang belum hancur.
    private final EntityStore<PowerUpTile> powerUps = new EntityStore<PowerUpTile>(); // Menyimpan Power-Up yang belum diambil.

    private final java.util.List<GameEventListener> listeners =
        new java.util.ArrayList<GameEventListener>(); // Daftar observer yang diberi tahu saat Enemy kalah.
    private final java.util.List<GameLoop> loops =
        new java.util.ArrayList<GameLoop>(); // Thread permainan yang sedang jalan.

    private final ScoreManager scoreManager = new ScoreManager(); // Menghitung score.
    private final LevelValidator validator = new LevelValidator(); // Mengecek map sebelum dimainkan.
    private LevelFactory levelFactory = new BlueResortFactory(); // Membuat objek untuk map kelompok.

    private GameMap map; // Map yang sedang dimainkan.
    private MultiplayerSession session; // Menyimpan daftar Player dan keyBindings.
    private Timer timer = new Timer(START_TIME); // Timer permainan dikelola langsung oleh Game.
    private GameState gameState = GameState.MENU; // Kondisi permainan dikelola langsung oleh Game.
    private InputState inputState = new MenuState(); // Menentukan arti tombol saat ini.
    private String mapPath; // Path map terakhir, dipakai lagi saat restart.
    private int playerCount = 1; // Jumlah Player, dipakai lagi saat restart.
    private boolean exitRequested; // Menandai program harus ditutup.

    // Constructor private supaya tidak ada yang membuat Game kedua.
    private Game() {
        listeners.add(scoreManager); // Score ikut berubah setiap ada Enemy yang kalah.
    }

    // Mengembalikan satu-satunya objek Game.
    public static Game getInstance() {
        return INSTANCE;
    }

    // Menyiapkan permainan satu Player.
    public void initialize(String path) throws InvalidMapException {
        initialize(path, 1);
    }

    // Menyiapkan permainan baru dari file map.
    // Map dibaca dan divalidasi dulu, jadi kalau gagal permainan yang lama tidak ikut rusak.
    public synchronized void initialize(String path, int numberOfPlayers) throws InvalidMapException {
        if (numberOfPlayers < 1 || numberOfPlayers > 2)
            throw new IllegalArgumentException("Jumlah Player harus 1 atau 2");

        GameMap newMap = new MapLoader(levelFactory).load(path);
        validator.validate(newMap);
        hideRemoteDetonator(newMap);

        stopLoops(); // Thread permainan sebelumnya dihentikan dulu.
        map = newMap;
        mapPath = path;
        playerCount = numberOfPlayers;
        session = new MultiplayerSession(map); // Sesi hanya menyimpan data multiplayer.
        timer = new Timer(START_TIME); // Membuat ulang timer untuk permainan baru.
        gameState = GameState.PLAYING; // Permainan baru dimulai dalam kondisi PLAYING.
        scoreManager.reset();

        clearObjects();
        registerTiles();
        spawnEnemies();
        spawnPlayers();

        inputState = new PlayingState(session.getPlayers(), map);
    }

    // Mengulang map yang sama dari awal.
    // Semua objek dibuat ulang, jadi nyawa, bomb, score, dan timer otomatis kembali ke nilai awal.
    public synchronized void restart() throws InvalidMapException {
        if (mapPath == null) throw new IllegalStateException("Permainan belum pernah dimulai");

        initialize(mapPath, playerCount);
        start();
    }

    // Mengosongkan semua objek dari permainan sebelumnya.
    private void clearObjects() {
        enemies.clear();
        bombs.clear();
        explosions.clear();
        blocks.clear();
        powerUps.clear();
    }

    // Mendata Block dan Power-Up yang ada pada map.
    private void registerTiles() {
        for (Tile tile : allTiles(map)) {
            if (tile instanceof Block) blocks.add((Block) tile);
            if (tile instanceof PowerUpTile) powerUps.add((PowerUpTile) tile);
        }
    }

    // Membuat Normal Enemy dan boss di titik spawn masing-masing.
    private void spawnEnemies() {
        for (Position pos : map.getEnemySpawns())
            enemies.add(levelFactory.createEnemy('E', pos));

        enemies.add(levelFactory.createEnemy('B', map.getBossSpawn()));
    }

    // Membuat Player. Map hanya punya satu spawn, jadi Player kedua ditaruh di tile kosong terdekat.
    private void spawnPlayers() {
        for (int id = 1; id <= playerCount; id++) {
            Player player = new Player(id, findFreeTileNear(map.getPlayerSpawns().get(0)));
            session.addPlayer(player, id == 1 ? KeyBindings.playerOne() : KeyBindings.playerTwo());
        }
    }

    // Menyembunyikan Remote Detonator di salah satu Destructible Block.
    // Spesifikasi F06.3 minta minimal satu Remote Detonator yang pasti bisa didapat.
    private void hideRemoteDetonator(GameMap target) throws InvalidMapException {
        java.util.List<DestructibleBlock> candidates = new java.util.ArrayList<DestructibleBlock>();

        for (Tile tile : allTiles(target)) {
            if (tile instanceof PowerUpTile && tile.getSymbol() == 'r') return; // Sudah ada di layout.

            if (tile instanceof DestructibleBlock && !(tile instanceof ReinforcedBlock))
                candidates.add((DestructibleBlock) tile);
        }

        if (candidates.isEmpty())
            throw new InvalidMapException("Map harus punya Destructible Block atau Remote Detonator");

        DestructibleBlock chosen = candidates.get(levelFactory.random(candidates.size()));
        chosen.hidePowerUp(levelFactory.createPowerUp('r', chosen.getPosition()));
    }

    // Menyalakan thread timer, enemy, dan bomb. Kalau sudah jalan, tidak dinyalakan dua kali.
    public synchronized void start() {
        if (getGameState() != GameState.PLAYING || !loops.isEmpty()) return;

        startLoop(new TimerLoop(this), "timer-loop");
        startLoop(new EnemyLoop(this), "enemy-loop");
        startLoop(new BombMapLoop(this), "bomb-map-loop");
    }

    // Menjalankan satu GameLoop pada thread sendiri. Nama thread membantu waktu debug.
    private void startLoop(GameLoop loop, String name) {
        Thread thread = new Thread(loop, name);
        thread.setDaemon(true); // Thread ikut mati saat program ditutup.
        loops.add(loop);
        thread.start();
    }

    // Memberi tanda berhenti ke semua thread.
    // Sengaja tidak memakai join() karena thread itu bisa saja sedang menunggu lock Game.
    private void stopLoops() {
        for (GameLoop loop : loops)
            loop.stop();

        loops.clear();
    }

    // Menjalankan satu langkah loop kalau permainan memang sedang berjalan.
    public synchronized void runStep(GameLoop loop, double deltaTime) {
        if (loop.isRunning() && getGameState() == GameState.PLAYING) loop.tick(deltaTime);
    }

    // Menjeda permainan. Timer ikut berhenti lewat MultiplayerSession.
    public synchronized void pause() {
        if (getGameState() != GameState.PLAYING) return;

        setGameState(GameState.PAUSED);
        inputState = new PausedState(inputState); // State lama disimpan untuk dipakai lagi saat resume.
    }

    // Melanjutkan permainan dari kondisi terakhir.
    public synchronized void resume() {
        if (getGameState() != GameState.PAUSED) return;

        inputState = ((PausedState) inputState).getPrevious();
        setGameState(GameState.PLAYING);
    }

    // Menghentikan permainan dan kembali ke menu utama.
    public synchronized void backToMenu() {
        stopLoops();
        gameState = GameState.MENU;
        inputState = new MenuState();
    }

    // Menandai program harus ditutup.
    public synchronized void exit() {
        stopLoops();
        exitRequested = true;
    }

    // Menjalankan perintah Player. Perintah ditolak saat pause atau permainan sudah selesai.
    public synchronized boolean execute(PlayerCommand command) {
        if (command == null || getGameState() != GameState.PLAYING) return false;

        command.execute();
        finishCycle();
        return true;
    }

    // Mengurangi waktu permainan.
    public synchronized void updateTimer(double deltaTime) {
        if (getGameState() != GameState.PLAYING) return;

        timer.update(deltaTime);
        checkGameOver();
    }

    // Memperbarui semua Enemy dan mengecek kontak dengan Player.
    public synchronized void updateEnemies(double deltaTime) {
        if (getGameState() != GameState.PLAYING) return;

        for (Enemy enemy : enemies.snapshot())
            if (!enemy.isDefeated()) enemy.update(deltaTime, map, livingPlayers());

        for (Enemy enemy : enemies.snapshot())
            for (Player player : livingPlayers())
                if (!enemy.isDefeated() && enemy.getPosition().equals(player.getPosition()))
                    player.takeDamage(); // Player yang sedang kebal tidak terpengaruh.

        finishCycle();
    }

    // Memperbarui status Player, bomb, dan tile khusus seperti Gate.
    public synchronized void updateBombsAndMap(double deltaTime) {
        if (getGameState() != GameState.PLAYING) return;

        for (Player player : livingPlayers())
            player.update(deltaTime, map);

        for (Bomb bomb : bombs.snapshot())
            bomb.update(deltaTime);

        // B02: bomb yang ditendang maju satu tile kalau jalannya kosong
        for (Bomb bomb : bombs.snapshot())
            if (bomb.readyToSlide(deltaTime)) slideBomb(bomb);

        // F03: ledakan dari bomb yang meledak di tick ini ikut diproses
        for (Explosion explosion : explosions.snapshot())
            explosion.update(deltaTime, map, livingPlayers(), enemies.snapshot(), bombs.snapshot());
        explosions.removeMatching(e -> !e.isActive());

        map.update(deltaTime);
        finishCycle();
    }

    // Menjalankan satu siklus penuh tanpa thread, misalnya untuk pengujian.
    public synchronized void update(double deltaTime) {
        updateTimer(deltaTime);
        updateEnemies(deltaTime);
        updateBombsAndMap(deltaTime);
    }

    // Membereskan objek yang sudah kalah, meledak, atau hancur, lalu mengecek akhir permainan.
    private void finishCycle() {
        cleanupBombs();

        for (Enemy enemy : enemies.removeMatching(e -> e.isDefeated()))
            for (GameEventListener listener : listeners)
                listener.onEnemyDefeated(enemy);

        for (Block block : blocks.removeMatching(b -> !b.isActive()))
            replaceDestroyedBlock(block);

        checkGameOver();
    }

    // Menghapus bomb yang sudah meledak dan mengembalikan kapasitas pemiliknya.
    private void cleanupBombs() {
        for (Bomb bomb : bombs.removeMatching(b -> b.isDetonated()))
            bomb.getOwner().bombExploded();
    }

    // Mengganti Block yang hancur dengan Power-Up di dalamnya, atau lantai biasa kalau kosong.
    private void replaceDestroyedBlock(Block block) {
        PowerUpTile hidden = block.releasePowerUp();

        if (hidden == null) {
            map.setTile(block.getPosition(), new WalkableTile(block.getPosition()));
            return;
        }

        map.setTile(block.getPosition(), hidden);
        powerUps.add(hidden);
    }

    // Memberikan efek Power-Up ke Player yang menginjaknya, lalu menghapusnya dari map.
    public synchronized void collectPowerUp(PowerUpTile tile, Player player) {
        if (player == null || !powerUps.remove(tile)) return; // Power-Up yang sama tidak bisa diambil dua kali.

        tile.getPowerUp().applyTo(player);
        map.setTile(tile.getPosition(), new WalkableTile(tile.getPosition()));
    }

    // Mengecek kondisi WIN dan LOSE. LOSE dicek duluan.
    public synchronized void checkGameOver() {
        if (getGameState() != GameState.PLAYING) return;

        GameState result = checkGameResult();
        if (result == GameState.LOSE) {
            endGame(GameState.LOSE);
        } else if (result == GameState.WIN) {
            int lives = 0;
            for (Player player : livingPlayers()) lives += player.getLives();
            scoreManager.applyWinBonus(lives, getTimer());
            endGame(GameState.WIN);
        }

    }

    // Menentukan hasil permainan berdasarkan Player, Boss, exit, dan timer.
    private GameState checkGameResult() {
        if (session.areAllPlayersDefeated() || timer.isFinished()) return GameState.LOSE;
        if (enemies.isEmpty() && session.areAllBossesDefeated()
                && session.hasActivePlayerReachedExit()) return GameState.WIN;
        return GameState.PLAYING;
    }

    // Mengubah kondisi permainan dan mengatur timer ketika pause atau resume.
    private void setGameState(GameState state) {
        if (state == null) return;
        gameState = state;
        if (state == GameState.PAUSED) timer.pause();
        else if (state == GameState.PLAYING) timer.resume();
    }

    // Memeriksa apakah ada Player hidup yang berdiri di pintu keluar.
    private boolean isPlayerAtExit() {
        for (Player player : livingPlayers())
            if (player.getPosition().equals(map.getExitPosition())) return true;

        return false;
    }

    // Menghentikan permainan dengan hasil WIN atau LOSE.
    private void endGame(GameState result) {
        stopLoops();
        gameState = result;
        inputState = new GameOverState();
    }

    // Dipanggil ExitTile. Menang atau tidaknya tetap ditentukan checkGameOver karena Enemy harus habis dulu.
    public synchronized void playerReachedExit(Player player) {
        checkGameOver();
    }

    // Menambahkan bomb jika tilenya bisa dilewati dan belum ada bomb lain.
    public synchronized boolean addBomb(Bomb bomb) {
        if (bomb == null || map == null || !map.isWalkable(bomb.getPosition()) || hasBombAt(bomb.getPosition())) return false;

        bombs.add(bomb);
        return true;
    }

    // Memeriksa apakah ada bomb aktif pada posisi tertentu.
    public synchronized boolean hasBombAt(Position pos) {
        for (Bomb bomb : bombs.snapshot())
            if (!bomb.isDetonated() && bomb.getPosition().equals(pos)) return true;

        return false;
    }

    // B02: berhenti kalau tile berikutnya block, gate tertutup, batas map, bomb lain, enemy, atau player
    private void slideBomb(Bomb bomb) {
        Position next = bomb.nextPosition();
        boolean blocked = !map.isWalkable(next) || hasBombAt(next) || isEnemyAt(next);

        for (Player player : livingPlayers())
            if (player.getPosition().equals(next)) blocked = true;

        if (blocked) bomb.stopMoving();
        else bomb.moveTo(next);
    }

    // Meledakkan semua Remote Bomb milik Player.
    public synchronized void detonateRemoteBombs(Player player) {
        for (Bomb bomb : bombs.snapshot())
            if (bomb instanceof RemoteBomb && bomb.getOwner() == player) bomb.detonate();
    }

    // Meledakkan bomb yang terkena ledakan lain.
    // Rantai ledakan pasti berhenti karena bomb yang sudah meledak tidak bisa meledak lagi.
    public synchronized void detonateBombsAt(Position pos) {
        for (Bomb bomb : bombs.snapshot())
            if (!bomb.isDetonated() && bomb.getPosition().equals(pos)) bomb.detonate();
    }

    // Menambahkan Enemy baru ke permainan.
    public synchronized void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    // Memeriksa apakah ada Enemy yang masih hidup pada posisi tertentu.
    public synchronized boolean isEnemyAt(Position pos) {
        for (Enemy enemy : enemies.snapshot())
            if (!enemy.isDefeated() && enemy.getPosition().equals(pos)) return true;

        return false;
    }

    // Memeriksa apakah posisi ditempati Player, Enemy, atau bomb.
    public synchronized boolean isOccupied(Position pos) {
        for (Player player : livingPlayers())
            if (player.getPosition().equals(pos)) return true;

        return isEnemyAt(pos) || hasBombAt(pos);
    }

    // Mencari tile kosong yang paling dekat dengan posisi awal memakai BFS.
    public synchronized Position findFreeTileNear(Position start) {
        java.util.Queue<Position> queue = new java.util.LinkedList<Position>();
        java.util.Set<Position> visited = new java.util.HashSet<Position>();
        queue.add(start);
        visited.add(start);

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        while (!queue.isEmpty()) {
            Position pos = queue.remove();
            if (map.isWalkable(pos) && !isOccupied(pos)) return pos;

            for (int i = 0; i < 4; i++) {
                Position next = new Position(pos.getX() + dx[i], pos.getY() + dy[i]);
                if (map.isInsideMap(next) && visited.add(next)) queue.add(next);
            }
        }

        return start; // Semua tile penuh, jadi dikembalikan ke posisi awal.
    }

    // Mengembalikan Player yang masih punya nyawa.
    public synchronized java.util.List<Player> livingPlayers() {
        java.util.List<Player> living = new java.util.ArrayList<Player>();

        for (Player player : getPlayers())
            if (player.getLives() > 0) living.add(player);

        return living;
    }

    // Mengambil semua tile dari sebuah map.
    private java.util.List<Tile> allTiles(GameMap source) {
        java.util.List<Tile> tiles = new java.util.ArrayList<Tile>();

        for (int y = 0; y < source.getHeight(); y++)
            for (int x = 0; x < source.getWidth(); x++)
                tiles.add(source.getTile(new Position(x, y)));

        return tiles;
    }

    // Mendaftarkan observer baru.
    public synchronized void addListener(GameEventListener listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    // Mengganti level. Baru berlaku pada initialize berikutnya.
    public synchronized void setLevelFactory(LevelFactory factory) {
        if (factory != null) levelFactory = factory;
    }

    // Menambahkan ledakan yang sedang berlangsung.
    public synchronized void addExplosion(Explosion explosion) {
        explosions.add(explosion);
    }

    // Menghapus ledakan yang sudah selesai.
    public synchronized void removeExplosion(Explosion explosion) {
        explosions.remove(explosion);
    }

    // Mengembalikan salinan daftar Player dari sesi.
    public synchronized java.util.List<Player> getPlayers() {
        return session == null ? new java.util.ArrayList<Player>() : session.getPlayers();
    }

    // Mengembalikan salinan daftar Enemy yang belum kalah.
    public synchronized java.util.List<Enemy> getEnemies() { return enemies.snapshot(); }

    // Mengembalikan salinan daftar bomb.
    public synchronized java.util.List<Bomb> getBombs() { return bombs.snapshot(); }

    // Mengembalikan salinan daftar ledakan.
    public synchronized java.util.List<Explosion> getExplosions() { return explosions.snapshot(); }

    // Mengembalikan salinan daftar Block yang masih utuh.
    public synchronized java.util.List<Block> getBlocks() { return blocks.snapshot(); }

    // Mengembalikan salinan daftar Power-Up yang belum diambil.
    public synchronized java.util.List<PowerUpTile> getPowerUps() { return powerUps.snapshot(); }

    // Mengembalikan map yang sedang dimainkan.
    public synchronized GameMap getMap() { return map; }

    // Mengembalikan sesi permainan.
    public synchronized MultiplayerSession getSession() { return session; }

    // Mengganti state input, misalnya dari menu utama ke editor map.
    public synchronized void setInputState(InputState state) {
        if (state != null) inputState = state;
    }

    // Mengembalikan state yang sedang menerima tombol.
    public synchronized InputState getInputState() { return inputState; }

    // Mengembalikan factory level yang dipakai.
    public synchronized LevelFactory getLevelFactory() { return levelFactory; }

    // Memeriksa apakah pemain memilih Exit.
    public synchronized boolean isExitRequested() { return exitRequested; }

    // Mengembalikan score saat ini.
    public synchronized int getScore() { return scoreManager.getScore(); }

    // Mengembalikan kondisi permainan. Sebelum ada sesi berarti masih di menu.
    public synchronized GameState getGameState() {
        return gameState;
    }

    // Mengembalikan sisa waktu dalam detik, dibulatkan ke atas seperti yang tampil di layar.
    public synchronized int getTimer() {
        return (int) Math.ceil(timer.getRemainingTime());
    }

    // Memeriksa apakah permainan sudah selesai.
    public synchronized boolean isOver() {
        return getGameState() == GameState.WIN || getGameState() == GameState.LOSE;
    }
}
