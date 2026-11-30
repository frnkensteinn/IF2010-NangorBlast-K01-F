
// Main merupakan entry point program Nangor Blast.
// Class ini menyiapkan map, sesi multiplayer, Player, Enemy, input keyboard,
// tampilan terminal, dan game loop untuk menjalankan permainan.

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame;

public class Main {

    // Method utama yang pertama kali dijalankan ketika program dimulai.
    public static void main(String[] args) {
        Screen screen = null;

        try {
            GameMap map = createDemoMap();

            MultiplayerSession session = new MultiplayerSession(map, 300);

            // Membuat Player pertama pada titik spawn map.
            Player player1 = new Player(1, map.getPlayerSpawns().get(0));
            session.addPlayer(player1);

            // Membuat Player kedua jika tersedia titik spawn kedua.
            if (map.getPlayerSpawns().size() > 1) {
                Player player2 = new Player(2, map.getPlayerSpawns().get(1));
                session.addPlayer(player2);
            }

            Game game = Game.getInstance();
            game.initialize(map, session);

            // Membuat Enemy pada seluruh titik spawn Enemy.
            for (Position spawn : map.getEnemySpawns()) {
                game.addEnemy(new Enemy(spawn));
            }

            // Membuat BossEnemy jika tersedia titik spawn Boss.
            if (map.getBossSpawn() != null) {
                game.addEnemy(new BossEnemy(map.getBossSpawn()));
            }

            // Mengatur input keyboard.
            InputHandler input = new InputHandler();

            registerPlayerOne(input, player1, map);

            if (session.getPlayers().size() > 1) {
                registerPlayerTwo(input, session.getPlayers().get(1), map);
            }

            // Membuat terminal Swing dan Screen Lanterna.
            SwingTerminalFrame terminal = new SwingTerminalFrame("Nangor Blast");
            terminal.setVisible(true);

            screen = new TerminalScreen(terminal);
            screen.startScreen();
            screen.setCursorPosition(null);

            TerminalInput terminalInput = new TerminalInput(screen);
            TerminalUI terminalUI = new TerminalUI(screen);

            long previous = System.nanoTime();
            boolean running = true;

            // Game loop.
            while (running) {
                running = terminalInput.pollAndDispatch(input);

                long now = System.nanoTime();
                double deltaTime = (now - previous) / 1_000_000_000.0;
                previous = now;

                // Memperbarui permainan jika sesi sedang berlangsung.
                if (session.getGameState() == GameState.PLAYING) {
                    game.update(Math.min(deltaTime, 0.1));
                }

                terminalUI.render(map, session);

                Thread.sleep(16);
            }

        } catch (Exception e) {
            System.err.println("Game berhenti: " + e.getMessage());
            e.printStackTrace();

        } finally {
            // Menutup Screen ketika permainan selesai.
            if (screen != null) {
                try {
                    screen.stopScreen();
                } catch (Exception ignored) {
                }
            }
        }
    }

    // Mendaftarkan kontrol Player pertama.
    private static void registerPlayerOne(
            InputHandler input,
            Player player,
            GameMap map) {

        input.setCommand("w", new MoveCommand(player, Direction.UP, map));
        input.setCommand("s", new MoveCommand(player, Direction.DOWN, map));
        input.setCommand("a", new MoveCommand(player, Direction.LEFT, map));
        input.setCommand("d", new MoveCommand(player, Direction.RIGHT, map));

        input.setCommand(" ", new PlaceBombCommand(player));
        input.setCommand("e", new DetonateCommand(player));

        input.setCommand("1", new SelectBombCommand(player, BombType.NORMAL));
        input.setCommand("2", new SelectBombCommand(player, BombType.PUMPED));
        input.setCommand("3", new SelectBombCommand(player, BombType.REMOTE));
    }

    // Mendaftarkan kontrol Player kedua.
    private static void registerPlayerTwo(
            InputHandler input,
            Player player,
            GameMap map) {

        input.setCommand("UP", new MoveCommand(player, Direction.UP, map));
        input.setCommand("DOWN", new MoveCommand(player, Direction.DOWN, map));
        input.setCommand("LEFT", new MoveCommand(player, Direction.LEFT, map));
        input.setCommand("RIGHT", new MoveCommand(player, Direction.RIGHT, map));

        input.setCommand("m", new PlaceBombCommand(player));
        input.setCommand("n", new DetonateCommand(player));
    }

    // Membuat map Blue Resort sesuai layout spesifikasi.
    private static GameMap createDemoMap() {
        int width = 14;
        int height = 10;

        MapBuilder builder = new MapBuilder(width, height);

        // Layout map Blue Resort.
        String[] layout = {
            "##############",
            "#P...W...D..X#",
            "#.##W##.##.E.#",
            "#..SWG...D...#",
            "###WWW##.##..#",
            "#.E.W...#....#",
            "#D..G...W..B.#",
            "#...S.E.W....#",
            "#E......D...E#",
            "##############"
        };

        // Mengubah simbol layout menjadi tile pada GameMap.
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                builder.setCell(
                    new Position(x, y),
                    layout[y].charAt(x)
                );
            }
        }

        return builder.build();
    }
}