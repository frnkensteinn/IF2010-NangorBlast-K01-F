// COMMAND PATTERN
// Menjalankan aksi pergerakan Player.

public class MoveCommand implements PlayerCommand {

    private Player player;
    private Direction direction;
    private GameMap map;

    public MoveCommand(Player player, Direction direction, GameMap map) {
        this.player = player;
        this.direction = direction;
        this.map = map;
    }

    public void execute() {
        player.move(direction, map);
    }
}