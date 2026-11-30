public class SelectBombCommand implements PlayerCommand {

    private Player player;
    private BombType type;

    public SelectBombCommand(Player player, BombType type) {
        this.player = player;
        this.type = type;
    }

    public void execute() {
        player.selectBombType(type);
    }
}