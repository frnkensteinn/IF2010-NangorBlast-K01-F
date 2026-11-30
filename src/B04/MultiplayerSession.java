// Mengelola sesi multiplayer, daftar Player, sharedScore,
// GameState, dan GameMap.
//
// Dependency:
// GameState berasal dari bagian Game.
// Player berasal dari F01.
// GameMap berasal dari F07.

public class MultiplayerSession {

    private java.util.List<Player> players;
    private int sharedScore;
    private GameState gameState;
    private GameMap map;
    // Timer sesi multiplayer.
    private Timer timer;

    public MultiplayerSession(GameMap map) {
        players = new java.util.ArrayList<Player>();
        sharedScore = 0;
        gameState = GameState.PLAYING;
        this.map = map;
        timer = new Timer(300);
    }

    public void addPlayer(Player player) {
        if (player != null && players.size() < 2) {
            players.add(player);
        }
    }

    public boolean isAllPlayersDefeated() {
        if (players.isEmpty()) {
            return false;
        }

        for (Player player : players) {
            if (player.getLives() > 0) {
                return false;
            }
        }

        return true;
    }

    public boolean hasPlayerReachedExit() {
        if (map == null || map.getExitPosition() == null) {
            return false;
        }

        for (Player player : players) {
            if (player.getPosition().equals(map.getExitPosition())) {
                return true;
            }
        }

        return false;
    }

    public void addScore(int score) {
        sharedScore += score;
    }

    public void updateTime(double deltaTime) {
        // Timer multiplayer harus diperbarui satu kali per sesi,
        // bukan satu kali untuk setiap Player.
        timer.update(deltaTime);
    }

    public java.util.List<Player> getPlayers() {
        return players;
    }

    public int getSharedScore() {
        return sharedScore;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }
}