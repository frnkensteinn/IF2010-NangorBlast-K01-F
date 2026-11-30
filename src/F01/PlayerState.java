// STATE PATTERN
// Interface perilaku Player berdasarkan state.

public interface PlayerState {

    void handleMove(Player player, Direction dir, GameMap map);

    void handleDamage(Player player);

    void update(Player player, double deltaTime, GameMap map);
}