public class PlaceBombCommand implements PlayerCommand {

    private Player player;

    public PlaceBombCommand(Player player) {
        this.player = player;
    }

    public void execute() {
        player.placeBomb();
    }
}