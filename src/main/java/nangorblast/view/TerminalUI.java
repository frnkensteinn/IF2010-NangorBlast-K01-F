// TerminalUI merupakan adapter Lanterna untuk menampilkan map, objek permainan,
// status Player, timer, score, dan instruksi kontrol pada terminal.

package nangorblast.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import nangorblast.game.Game;
import nangorblast.game.GameState;
import nangorblast.game.MultiplayerSession;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class TerminalUI {

    private final Screen screen;

    // F05: dipakai untuk tahu kapan HP boss berkurang, supaya B bisa berkedip.
    private static final long HIT_FLASH_NANOS = 600_000_000L;
    private final Map<Enemy, Integer> lastBossHealth = new HashMap<>();
    private final Map<Enemy, Long> bossHitUntil = new HashMap<>();

    // Constructor untuk menghubungkan TerminalUI dengan Screen.
    public TerminalUI(Screen screen) {
        this.screen = screen;
    }

    // Menggambar ulang seluruh tampilan permainan.
    public void render(GameMap map, MultiplayerSession session) throws IOException {
        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();
        TerminalSize size = screen.getTerminalSize();

        updateBossHits();

        int terminalWidth = size.getColumns();
        int terminalHeight = size.getRows();

        // Menentukan ukuran tile berdasarkan ukuran window.
        int tileWidth = terminalWidth >= 50 ? 3 : 2;
        int tileHeight = terminalHeight >= 27 ? 2 : 1;

        int mapWidth = map.getWidth() * tileWidth;
        int mapHeight = map.getHeight() * tileHeight;

        // Memusatkan map pada window.
        int startX = Math.max(0, (terminalWidth - mapWidth) / 2);
        int startY = 2;

        // Judul permainan.
        String title = "=== NANGOR BLAST ===";
        graphics.setForegroundColor(TextColor.ANSI.CYAN);
        graphics.putString(
            Math.max(0, (terminalWidth - title.length()) / 2),
            0,
            title
        );

        // Menggambar map.
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {

                Position pos = new Position(x, y);

                // Mengambil simbol tile asli, bukan marker spawn P/E.
                char symbol = map.getTile(pos) == null
                    ? ' '
                    : map.getTile(pos).getSymbol();

                // Menyimpan status bahaya pada tile.
                boolean warning = false;
                boolean activeAttack = false;

                // Menggambar bom.
                for (Bomb bomb : Game.getInstance().getBombs()) {
                    if (bomb.getPosition().equals(pos)) {
                        symbol = bomb.getSymbol(); // o normal, O pumped, Q remote
                    }
                }

                // F03: area ledakan.
                for (Explosion explosion : Game.getInstance().getExplosions()) {
                    if (explosion.covers(pos)) {
                        symbol = '*';
                    }
                }

                // F05.3.1: indikator warning dan serangan Boss.
                for (Enemy enemy : Game.getInstance().getEnemies()) {
                    if (enemy instanceof BossEnemy) {
                        BossEnemy boss = (BossEnemy) enemy;

                        if (boss.getWarningTiles().contains(pos)) {
                            symbol = '!';
                            warning = true;
                        }

                        if (boss.getActiveAttackTiles().contains(pos)) {
                            symbol = '~';
                            activeAttack = true;
                        }
                    }
                }

                // Menggambar Enemy.
                TextColor bossColor = null;
                for (Enemy enemy : Game.getInstance().getEnemies()) {
                    if (!enemy.isDefeated() && enemy.getPosition().equals(pos)) {
                        symbol = Character.toUpperCase(enemy.getSymbol());
                        if (enemy instanceof BossEnemy) {
                            bossColor = bossColor((BossEnemy) enemy);
                        }
                    }
                }

                // Menggambar Player. F07.2 memakai P; mode 2 player memakai 1 dan 2.
                int playerIndex = 0;
                boolean singlePlayer = session.getPlayers().size() == 1;

                for (Player player : session.getPlayers()) {
                    if (player.getLives() > 0 && player.getPosition().equals(pos)) {
                        symbol = singlePlayer ? 'P' : (char) ('1' + playerIndex);
                    }

                    playerIndex++;
                }

                // Warna indikator bahaya tetap didahulukan; selain itu gunakan warna Boss.
                TextColor overrideColor = activeAttack
                    ? TextColor.ANSI.RED_BRIGHT
                    : warning
                        ? TextColor.ANSI.YELLOW_BRIGHT
                        : bossColor;

                drawTile(
                    graphics,
                    startX + x * tileWidth,
                    startY + y * tileHeight,
                    symbol,
                    tileWidth,
                    tileHeight,
                    overrideColor
                );
            }
        }

        // Menggambar informasi status permainan.
        int statusY = startY + mapHeight + 1;

        graphics.setForegroundColor(TextColor.ANSI.WHITE);
        graphics.putString(startX, statusY++, "PLAYER STATUS");

        for (Player player : session.getPlayers()) {

            graphics.setForegroundColor(
                player.getPlayerId() == 1
                    ? TextColor.ANSI.CYAN
                    : TextColor.ANSI.GREEN
            );

            graphics.putString(
                startX,
                statusY++,
                "P" + player.getPlayerId()
                    + " | Lives: " + player.getLives()
                    + " | Bombs: " + player.getActiveBombs()
                    + "/" + player.getBombCapacity()
                    + " | Range: " + player.getBlastRange()
                    + (player.isInvulnerable() ? " | INVULNERABLE" : "")
                    + (player.isShielded() ? " | SHIELD" : "")
            );

            // F02.3: jenis bomb yang sedang dipilih.
            graphics.putString(startX, statusY++, "   Bomb: " + player.getSelectedBombType());
        }

        // Timer, score, dan state.
        graphics.setForegroundColor(TextColor.ANSI.YELLOW);

        graphics.putString(
            startX,
            statusY++,
            "TIME: " + Game.getInstance().getTimer()
                + " | SCORE: " + Game.getInstance().getScore()
                + " | STATE: " + Game.getInstance().getGameState()
        );

        // F05: HP, fase, dan status rentan boss.
        String bossStatus = bossStatus();
        if (bossStatus != null) {
            graphics.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            graphics.putString(startX, statusY++, bossStatus);
        }

        // Instruksi kontrol.
        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        graphics.putString(
            startX,
            statusY++,
            "P1: WASD + SPACE + E  |  P2: ARROWS + M + N"
        );

        graphics.putString(
            startX,
            statusY++,
            "BOMB: 1 NORMAL | 2 PUMPED | 3 REMOTE | ESC: EXIT"
        );

        // Pesan ketika permainan selesai.
        if (Game.getInstance().getGameState() == GameState.WIN
                || Game.getInstance().getGameState() == GameState.LOSE) {

            graphics.setForegroundColor(
                Game.getInstance().getGameState() == GameState.WIN
                    ? TextColor.ANSI.GREEN
                    : TextColor.ANSI.RED
            );

            graphics.putString(
                startX,
                statusY + 1,
                "GAME " + Game.getInstance().getGameState() + " - PRESS ESC TO EXIT"
            );
        }

        screen.refresh();
    }

    // Mencatat boss yang HP-nya baru berkurang sejak frame sebelumnya.
    private void updateBossHits() {
        long now = System.nanoTime();
        for (Enemy enemy : Game.getInstance().getEnemies()) {
            if (!(enemy instanceof BossEnemy)) continue;
            Integer before = lastBossHealth.put(enemy, enemy.getHealth());
            if (before != null && enemy.getHealth() < before) {
                bossHitUntil.put(enemy, now + HIT_FLASH_NANOS);
            }
        }
    }

    private boolean recentlyHit(Enemy boss) {
        Long until = bossHitUntil.get(boss);
        return until != null && System.nanoTime() < until;
    }

    // Kedip merah saat baru kena, cyan saat rentan, warna biasa saat kebal.
    private TextColor bossColor(BossEnemy boss) {
        if (recentlyHit(boss)) {
            boolean blinkOn = (System.nanoTime() / 100_000_000L) % 2 == 0;
            return blinkOn ? TextColor.ANSI.RED_BRIGHT : TextColor.ANSI.WHITE_BRIGHT;
        }
        return boss.isVulnerable() ? TextColor.ANSI.CYAN_BRIGHT : null;
    }

    // Contoh: "LEVIATHAN HP 6/8 | PHASE 1 | VULNERABLE".
    private String bossStatus() {
        boolean bossExists = false;
        for (Enemy enemy : Game.getInstance().getEnemies()) {
            if (!(enemy instanceof BossEnemy)) continue;
            bossExists = true;
            if (enemy.isDefeated()) continue;

            BossEnemy boss = (BossEnemy) enemy;
            String state = recentlyHit(boss) ? "HIT!"
                : boss.isVulnerable() ? "VULNERABLE" : "IMMUNE";
            return boss.getClass().getSimpleName().toUpperCase()
                + " HP " + boss.getHealth() + "/" + boss.getMaxHealth()
                + " | PHASE " + boss.getCurrentPhase()
                + " | " + state;
        }

        if (!bossExists) return null;

        // Syarat menang: boss dan semua enemy habis, lalu player ke X.
        int left = 0;
        for (Enemy enemy : Game.getInstance().getEnemies()) {
            if (!enemy.isDefeated()) left++;
        }
        return left > 0
            ? "BOSS DEFEATED | ENEMY LEFT: " + left
            : "ALL ENEMIES DEFEATED - GO TO EXIT X";
    }

    // Menggambar satu tile berdasarkan simbol dan jenis objek.
    private void drawTile(
            TextGraphics graphics,
            int x,
            int y,
            char symbol,
            int tileWidth,
            int tileHeight,
            TextColor overrideColor) {

        TextColor color;

        switch (symbol) {
            case '#':
                color = TextColor.ANSI.WHITE;
                break;

            case 'D':
                color = TextColor.ANSI.YELLOW;
                break;

            case 'W':
                color = TextColor.ANSI.BLUE;
                break;

            case 'S':
                color = TextColor.ANSI.GREEN;
                break;

            case 'G':
                color = TextColor.ANSI.MAGENTA;
                break;

            case 'P':
            case '1':
                color = TextColor.ANSI.CYAN;
                break;

            case '2':
                color = TextColor.ANSI.GREEN;
                break;

            case 'E':
                color = TextColor.ANSI.RED;
                break;

            case 'B':
                color = TextColor.ANSI.MAGENTA;
                break;

            case 'X':
                color = TextColor.ANSI.YELLOW;
                break;

            case 'o':
                color = TextColor.ANSI.RED;
                break;

            case 'O':
                color = TextColor.ANSI.RED_BRIGHT;
                break;

            case 'Q':
                color = TextColor.ANSI.YELLOW_BRIGHT;
                break;

            case '!':
                color = TextColor.ANSI.YELLOW_BRIGHT;
                break;

            case '~':
                color = TextColor.ANSI.RED_BRIGHT;
                break;

            default:
                color = TextColor.ANSI.WHITE;
                break;
        }

        // Menggunakan warna pengganti jika tile sedang berbahaya.
        if (overrideColor != null) {
            color = overrideColor;
        }

        graphics.setForegroundColor(color);

        String tile;

        switch (symbol) {
            case '#':
                tile = repeat('#', tileWidth);
                break;

            case 'G':
                tile = tileWidth == 3 ? "[G]" : "G";
                break;

            case 'S':
                tile = tileWidth == 3 ? "[S]" : "S";
                break;

            case 'D':
                tile = tileWidth == 3 ? " D " : "D";
                break;

            case 'X':
                tile = tileWidth == 3 ? " X " : "X";
                break;

            default:
                tile = tileWidth == 3
                    ? " " + symbol + " "
                    : String.valueOf(symbol);
                break;
        }

        // Menampilkan tile pada baris pertama.
        graphics.putString(x, y, tile);

        // Baris kedua digunakan untuk memperbesar tinggi tile.
        if (tileHeight == 2) {
            String lowerTile;

            if (symbol == '#') {
                lowerTile = repeat('#', tileWidth);
            } else {
                lowerTile = repeat(' ', tileWidth);
            }

            graphics.putString(x, y + 1, lowerTile);
        }
    }

    // Membuat string berisi karakter yang diulang.
    private String repeat(char character, int count) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < count; i++) {
            result.append(character);
        }

        return result.toString();
    }
}