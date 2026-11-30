// TerminalUI merupakan adapter Lanterna untuk menampilkan map, objek permainan,
// status Player, timer, score, dan instruksi kontrol pada terminal.

import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;

public class TerminalUI {

    private final Screen screen; // Menyimpan Screen Lanterna yang digunakan untuk menggambar tampilan permainan.

    // Constructor untuk menghubungkan TerminalUI dengan Screen.
    public TerminalUI(Screen screen) {
        this.screen = screen; // Menyimpan Screen yang akan digunakan untuk rendering.
    }

    // Menggambar ulang seluruh tampilan permainan berdasarkan kondisi map dan sesi saat ini.
    public void render(GameMap map, MultiplayerSession session) throws IOException {
        screen.clear(); // Membersihkan tampilan sebelumnya sebelum menggambar frame baru.

        TextGraphics graphics = screen.newTextGraphics(); // Membuat objek untuk menampilkan teks dan simbol pada terminal.

        graphics.putString(0, 0, "=== NANGOR BLAST ===  |  WASD: P1  |  ARROW: P2  |  ESC: EXIT"); // Menampilkan judul dan petunjuk kontrol.

        // Menggambar setiap tile pada map.
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Position pos = new Position(x, y); // Membuat posisi berdasarkan koordinat tile.
                char symbol = map.getSymbolAt(pos); // Mengambil simbol dasar tile.

                // Mengganti simbol tile dengan simbol bom jika terdapat bom pada posisi tersebut.
                for (Bomb bomb : Game.getInstance().getBombs())
                    if (bomb.getPosition().equals(pos)) symbol = 'o';

                // Mengganti simbol dengan simbol Enemy jika terdapat Enemy yang belum dikalahkan.
                for (Enemy enemy : Game.getInstance().getEnemies())
                    if (!enemy.isDefeated() && enemy.getPosition().equals(pos))
                        symbol = enemy.getSymbol();

                int playerIndex = 0; // Menyimpan urutan Player untuk membedakan simbol masing-masing.

                // Menggambar Player yang masih hidup pada posisi masing-masing.
                for (Player player : session.getPlayers()) {
                    if (player.getLives() > 0 && player.getPosition().equals(pos))
                        symbol = (char) ('1' + playerIndex); // Menggunakan simbol 1 untuk Player pertama, 2 untuk Player kedua, dan seterusnya.

                    playerIndex++; // Melanjutkan indeks untuk Player berikutnya.
                }

                graphics.putString(x + 2, y + 2, String.valueOf(symbol)); // Menampilkan simbol tile atau objek pada koordinat terminal.
            }
        }

        int statusY = map.getHeight() + 3; // Menentukan baris terminal untuk mulai menampilkan informasi status Player.

        // Menampilkan informasi setiap Player.
        for (Player player : session.getPlayers()) {
            graphics.putString(0, statusY++, "P" + player.getPlayerId()
                + " | Lives: " + player.getLives()
                + " | Bombs: " + player.getActiveBombs() + "/" + player.getBombCapacity()
                + " | Range: " + player.getBlastRange()
                + (player.isInvulnerable() ? " | INVULNERABLE" : ""));
        }

        // Menampilkan sisa waktu, shared score, dan status permainan.
        graphics.putString(0, statusY++, "Time: " + (int) Math.ceil(session.getTimer().getRemainingTime())
            + " | Score: " + session.getSharedScore()
            + " | State: " + session.getGameState());

        // Menampilkan petunjuk tombol untuk Player 1 dan Player 2.
        graphics.putString(0, statusY, "P1: WASD + SPACE bomb + E remote | P2: arrows + M bomb + N remote | 1/2/3 select bomb");

        // Menampilkan pesan khusus ketika permainan berakhir.
        if (session.getGameState() == GameState.WIN || session.getGameState() == GameState.LOSE) {
            graphics.putString(0, statusY + 2, "GAME " + session.getGameState() + " - tekan ESC untuk keluar");
        }

        screen.refresh(); // Mengirim hasil gambar ke terminal agar tampilan terbaru terlihat.
    }
}