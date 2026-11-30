// OBSERVER PATTERN
// SwitchTile sebagai Subject.
// Tidak perlu mengenal GateTile secara langsung.

public class SwitchTile extends Tile {

    private java.util.List<SwitchObserver> observers;

    public SwitchTile(Position position) {
        super(position, true, false);
        observers = new java.util.ArrayList<SwitchObserver>();
    }

    public void attach(SwitchObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void notifyObservers() {
        for (SwitchObserver observer : observers) {
            observer.onSwitchTriggered(null);
        }
    }

    public void onStep(Player player, Direction dir, GameMap map) {
        for (SwitchObserver observer : observers) {
            observer.onSwitchTriggered(map);
        }
    }

    public void update(double deltaTime) {
    }

    public char getSymbol() {
        return 'S';
    }
}