// PlayingState menangani tombol saat permainan berlangsung.
// Tombolnya mengikuti instruksi yang tampil di TerminalUI.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.model.Direction;
import nangorblast.model.bomb.BombType;
import nangorblast.model.map.GameMap;
import nangorblast.model.player.Player;
import java.awt.event.KeyEvent;

public class PlayingState implements InputState {

    private final InputHandler handler = new InputHandler(); // Menyimpan pasangan tombol dan command.

    // Constructor untuk mendaftarkan tombol semua Player.
    public PlayingState(java.util.List<Player> players, GameMap map) {
        for (Player player : players) {
            nangorblast.controller.KeyBindings keys = Game.getInstance().getSession().getKeyBindings(player);
            if (keys != null) registerPlayer(player, map, keys);
        }
        // Tombol pemilihan jenis Bomb tetap mengikuti spesifikasi permainan.
        if (!players.isEmpty()) registerBombSelection(players.get(0), "1", "2", "3");
        if (players.size() > 1) registerBombSelection(players.get(1), "8", "9", "0");
    }

    // Mendaftarkan seluruh tombol gerak, bom, dan detonasi milik satu Player.
    private void registerPlayer(Player player, GameMap map, KeyBindings keys) {
        registerAction(player, map, keys.getUp(), Action.UP);
        registerAction(player, map, keys.getDown(), Action.DOWN);
        registerAction(player, map, keys.getLeft(), Action.LEFT);
        registerAction(player, map, keys.getRight(), Action.RIGHT);
        registerAction(player, map, keys.getPlaceBomb(), Action.PLACE_BOMB);
        registerAction(player, map, keys.getDetonate(), Action.DETONATE);
        if (player.getPlayerId() == 1) handler.setCommand("b", new PlaceBombCommand(player)); // Alias tombol Bomb sesuai instruksi awal.
    }

    // Menghubungkan satu key code dengan command sesuai aksi Player.
    private void registerAction(Player player, GameMap map, int keyCode, Action action) {
        String key = keyCode == KeyEvent.VK_UP ? "UP"
            : keyCode == KeyEvent.VK_DOWN ? "DOWN"
            : keyCode == KeyEvent.VK_LEFT ? "LEFT"
            : keyCode == KeyEvent.VK_RIGHT ? "RIGHT"
            : keyCode == KeyEvent.VK_SPACE ? " "
            : String.valueOf((char) keyCode).toLowerCase();
        switch (action) {
            case UP: handler.setCommand(key, new MoveCommand(player, Direction.UP, map)); break;
            case DOWN: handler.setCommand(key, new MoveCommand(player, Direction.DOWN, map)); break;
            case LEFT: handler.setCommand(key, new MoveCommand(player, Direction.LEFT, map)); break;
            case RIGHT: handler.setCommand(key, new MoveCommand(player, Direction.RIGHT, map)); break;
            case PLACE_BOMB: handler.setCommand(key, new PlaceBombCommand(player)); break;
            case DETONATE: handler.setCommand(key, new DetonateCommand(player)); break;
            default: break;
        }
    }

    // Mendaftarkan tombol untuk memilih NormalBomb, PumpedBomb, dan RemoteBomb.
    private void registerBombSelection(Player player, String normal, String pumped, String remote) {
        handler.setCommand(normal, new SelectBombCommand(player, BombType.NORMAL));
        handler.setCommand(pumped, new SelectBombCommand(player, BombType.PUMPED));
        handler.setCommand(remote, new SelectBombCommand(player, BombType.REMOTE));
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
