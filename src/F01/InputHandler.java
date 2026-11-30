// COMMAND PATTERN
// Memetakan input keyboard ke command yang sesuai.

public class InputHandler {

    private java.util.Map<String, PlayerCommand> commands;

    public InputHandler() {
        commands = new java.util.HashMap<String, PlayerCommand>();
    }

    public void setCommand(String key, PlayerCommand command) {
        commands.put(key, command);
    }

    public void handleInput(String key) {
        PlayerCommand command = commands.get(key);

        if (command != null) {
            command.execute();
        }
    }
}