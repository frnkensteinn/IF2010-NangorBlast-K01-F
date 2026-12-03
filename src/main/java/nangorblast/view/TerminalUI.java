
// TerminalUI merupakan adapter Lanterna untuk menampilkan map, objek permainan,
// status Player, timer, score, dan instruksi kontrol pada terminal.

package nangorblast.view;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;

import java.io.IOException;

import nangorblast.game.Game;
import nangorblast.game.GameState;
import nangorblast.game.MultiplayerSession;
import nangorblast.model.Position;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.enemy.BossEnemy;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.explosion.Explosion;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class TerminalUI {

    private final Screen screen;

    public TerminalUI(Screen screen) {
        this.screen = screen;
    }

    public void render(GameMap map, MultiplayerSession session) throws IOException {

        screen.clear();

        TextGraphics graphics = screen.newTextGraphics();
        TerminalSize size = screen.getTerminalSize();

        int terminalWidth = size.getColumns();
        int terminalHeight = size.getRows();

        int tileWidth = terminalWidth >= 50 ? 3 : 2;
        int tileHeight = terminalHeight >= 27 ? 2 : 1;

        int mapWidth = map.getWidth() * tileWidth;
        int mapHeight = map.getHeight() * tileHeight;

        int startX = Math.max(0, (terminalWidth - mapWidth) / 2);
        int startY = 2;

        String title = "=== NANGOR BLAST ===";
        graphics.setForegroundColor(TextColor.ANSI.CYAN);
        graphics.putString(
                Math.max(0, (terminalWidth - title.length()) / 2),
                0,
                title
        );

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {

                Position pos = new Position(x, y);

                char symbol = map.getTile(pos) == null
                        ? ' '
                        : map.getTile(pos).getSymbol();

                // Menggambar bomb.
                for (Bomb bomb : Game.getInstance().getBombs()) {
                    if (bomb.getPosition().equals(pos)) {
                        String bombType = bomb.getType().toString();

                        if (bombType.contains("PUMPED")) {
                            symbol = 'O';
                        } else if (bombType.contains("REMOTE")) {
                            symbol = 'Q';
                        } else {
                            symbol = 'o';
                        }
                    }
                }

                // Menggambar area ledakan.
                for (Explosion explosion : Game.getInstance().getExplosions()) {
                    Position center = explosion.getPosition();
                    int range = explosion.getBlastRange();

                    boolean inExplosion =
                            (pos.getX() == center.getX()
                                    && Math.abs(pos.getY() - center.getY()) <= range)
                            || (pos.getY() == center.getY()
                                    && Math.abs(pos.getX() - center.getX()) <= range);

                    if (inExplosion) {
                        symbol = '*';
                    }
                }

                // F05.3.1: warning dan serangan aktif Boss.
                for (Enemy enemy : Game.getInstance().getEnemies()) {
                    if (enemy instanceof BossEnemy && !enemy.isDefeated()) {

                        BossEnemy boss = (BossEnemy) enemy;

                        if (boss.getWarningTiles().contains(pos)) {
                            symbol = '!';
                        }

                        if (boss.getActiveAttackTiles().contains(pos)) {
                            symbol = '~';
                        }
                    }
                }

                // Menggambar Enemy.
                for (Enemy enemy : Game.getInstance().getEnemies()) {
                    if (!enemy.isDefeated() && enemy.getPosition().equals(pos)) {
                        symbol = Character.toUpperCase(enemy.getSymbol());
                    }
                }

                // Menggambar Player.
                int playerIndex = 0;
                for (Player player : session.getPlayers()) {
                    if (player.getLives() > 0 && player.getPosition().equals(pos)) {
                        symbol = (char) ('1' + playerIndex);
                    }

                    playerIndex++;
                }

                drawTile(
                        graphics,
                        startX + x * tileWidth,
                        startY + y * tileHeight,
                        symbol,
                        tileWidth,
                        tileHeight
                );
            }
        }

        // Status permainan.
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
            );

            // F02.3: jenis bomb yang sedang dipilih.
            graphics.putString(
                    startX,
                    statusY++,
                    "   Bomb: " + player.getSelectedBombType()
            );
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

        // Instruksi kontrol.
        graphics.setForegroundColor(TextColor.ANSI.WHITE);

        graphics.putString(
                startX,
                statusY++,
                "P1: WASD + SPACE + E | P2: ARROWS + M + N"
        );

        graphics.putString(
                startX,
                statusY++,
                "BOMB: 1 NORMAL | 2 PUMPED | 3 REMOTE | ESC: EXIT"
        );

        graphics.putString(
                startX,
                statusY++,
                "BOSS: ! WARNING | ~ ACTIVE ATTACK"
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

    private void drawTile(
            TextGraphics graphics,
            int x,
            int y,
            char symbol,
            int tileWidth,
            int tileHeight) {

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
            case '*':
                color = TextColor.ANSI.RED_BRIGHT;
                break;
            default:
                color = TextColor.ANSI.WHITE;
                break;
        }

        graphics.setForegroundColor(color);

        String tile;

        switch (symbol) {
            case '#':
                tile = repeat('#', tileWidth);
                break;
            case 'W':
                tile = tileWidth == 3 ? "~~~" : "~~";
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

        graphics.putString(x, y, tile);

        if (tileHeight == 2) {

            String lowerTile;

            if (symbol == '#') {
                lowerTile = repeat('#', tileWidth);
            } else if (symbol == 'W') {
                lowerTile = "~~~";
            } else {
                lowerTile = repeat(' ', tileWidth);
            }

            graphics.putString(x, y + 1, lowerTile);
        }
    }

    private String repeat(char character, int count) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < count; i++) {
            result.append(character);
        }

        return result.toString();
    }
}