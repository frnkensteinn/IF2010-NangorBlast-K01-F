public class DetonateCommand implements PlayerCommand {

    private Player player;

    public DetonateCommand(Player player) {
        this.player = player;
    }

    public void execute() {
        player.detonateRemote();
    }
}