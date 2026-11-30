// F07 - GATETILE
// Observer Pattern: GateTile menjadi Observer dari SwitchTile.
// Gate akan terbuka ketika Switch diaktifkan.

public class GateTile extends Tile implements SwitchObserver {

    private boolean open;
    private boolean pendingClose;
    private double closeTimer;
    private GameMap map;

    public GateTile(Position position) {
        super(position, false, true);

        open = false;
        pendingClose = false;
        closeTimer = 0;
    }

    // Menghubungkan GateTile dengan GameMap.
    public void setMap(GameMap map) {
        this.map = map;
    }

    public void toggle() {
        open = !open;
        walkable = open;
        blocksExplosion = !open;
    }

    // Dipanggil ketika SwitchTile mengirim notifikasi.
    public void onSwitchTriggered(GameMap map) {
        if (map != null) {
            this.map = map;
        }

        open = true;
        walkable = true;
        blocksExplosion = false;

        pendingClose = true;
        closeTimer = 6.0;
    }

    public void update(double deltaTime) {
        if (!pendingClose) {
            return;
        }

        closeTimer -= deltaTime;

        if (closeTimer <= 0) {

            // Gate tidak boleh menutup jika masih ditempati.
            if (map != null && !map.isOccupied(position)) {
                open = false;
                walkable = false;
                blocksExplosion = true;

                pendingClose = false;
            }
        }
    }

    public void onStep(Player player, Direction dir, GameMap map) {
    }

    public char getSymbol() {
        return open ? 'g' : 'G';
    }
}