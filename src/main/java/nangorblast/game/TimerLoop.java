// TimerLoop merupakan thread yang mengurangi waktu permainan.

package nangorblast.game;

public class TimerLoop extends GameLoop {

    // Constructor dengan jeda 100 ms.
    public TimerLoop(Game game) {
        super(game, 100);
    }

    // Mengurangi timer sesuai waktu yang berlalu.
    protected void tick(double deltaTime) {
        game.updateTimer(deltaTime);
    }
}
