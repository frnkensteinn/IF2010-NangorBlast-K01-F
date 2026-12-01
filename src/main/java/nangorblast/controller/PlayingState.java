// PlayingState menangani tombol saat permainan berlangsung.
// Tombolnya mengikuti instruksi yang tampil di TerminalUI.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.bomb.BombType;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;

public class PlayingState implements InputState {

    private final InputHandler handler = new InputHandler(); // Menyimpan pasangan tombol dan command.

    // Constructor untuk mendaftarkan tombol semua Player.
    public PlayingState(java.util.List<Player> players, GameMap map) {
        registerPlayerOne(players.get(0), map);
        if (players.size() > 1) registerPlayerTwo(players.get(1), map);
    }

    // Mendaftarkan tombol Player pertama.
    private void registerPlayerOne(Player player, GameMap map) {
        registerMoves(player, map, "w", "s", "a", "d");
        handler.setCommand(" ", new PlaceBombCommand(player));
        handler.setCommand("b", new PlaceBombCommand(player)); // Tombol B mengikuti contoh di spesifikasi.
        handler.setCommand("e", new DetonateCommand(player));
        handler.setCommand("1", new SelectBombCommand(player, BombType.NORMAL));
        handler.setCommand("2", new SelectBombCommand(player, BombType.PUMPED));
        handler.setCommand("3", new SelectBombCommand(player, BombType.REMOTE));
    }

    // Mendaftarkan tombol Player kedua.
    private void registerPlayerTwo(Player player, GameMap map) {
        registerMoves(player, map, "UP", "DOWN", "LEFT", "RIGHT");
        handler.setCommand("m", new PlaceBombCommand(player));
        handler.setCommand("n", new DetonateCommand(player));
        handler.setCommand("8", new SelectBombCommand(player, BombType.NORMAL));
        handler.setCommand("9", new SelectBombCommand(player, BombType.PUMPED));
        handler.setCommand("0", new SelectBombCommand(player, BombType.REMOTE));
    }

    // Mendaftarkan empat tombol gerak.
    private void registerMoves(Player player, GameMap map, String up, String down, String left, String right) {
        handler.setCommand(up, new MoveCommand(player, Direction.UP, map));
        handler.setCommand(down, new MoveCommand(player, Direction.DOWN, map));
        handler.setCommand(left, new MoveCommand(player, Direction.LEFT, map));
        handler.setCommand(right, new MoveCommand(player, Direction.RIGHT, map));
    }

    // Memproses tombol. Command dijalankan lewat Game supaya tidak bentrok dengan thread lain.
    public boolean handleInput(String cmd, Game game) {
        if (cmd.equalsIgnoreCase("p")) {
            game.pause();
            return true;
        }

        return game.execute(() -> handler.handleInput(cmd));
    }

    // Mengembalikan petunjuk tombol.
    public String hint() { return "P: PAUSE | ESC: MENU"; }
}
