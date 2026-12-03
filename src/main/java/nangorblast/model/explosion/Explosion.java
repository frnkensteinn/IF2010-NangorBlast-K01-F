package nangorblast.model.explosion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import nangorblast.model.Position;
import nangorblast.model.block.Block;
import nangorblast.model.bomb.Bomb;
import nangorblast.model.enemy.Enemy;
import nangorblast.model.map.GameMap;
import nangorblast.model.map.Tile;
import nangorblast.model.player.Player;

public class Explosion {
    public static final double DURATION = 0.5;

    private static final int[][] DIRECTIONS = { {0, -1}, {0, 1}, {-1, 0}, {1, 0} };

    private final Position position;
    private final int blastRange;
    private final Player owner;
    private final Bomb source;
    private double duration;
    private boolean active;

    private List<Position> affectedTiles = new ArrayList<>();
    private final List<Block> hitBlocks = new ArrayList<>();
    private final Set<Object> alreadyHit = new HashSet<>();
    private boolean spread;

    public Explosion(Bomb source){
        this.source = source;
        this.position = source.getPosition();
        this.blastRange = source.getBlastRange();
        this.owner = source.getOwner();
        this.duration = DURATION;
        this.active = true;
    }

    public List<Position> computeAffectedTiles(GameMap map){
        List<Position> affected = new ArrayList<>();
        hitBlocks.clear();
        affected.add(position);

        for (int[] d : DIRECTIONS) {
            for (int step = 1; step <= blastRange; step++) {
                Position p = new Position(position.getX() + d[0] * step, position.getY() + d[1] * step);
                Tile tile = map.getTile(p);
                if (tile == null) break;

                // block dan gate tertutup menahan ledakan, tile-nya sendiri tidak kena api
                if (tile.blocksExplosion()) {
                    if (tile instanceof Block block) {
                        hitBlocks.add(block);
                    }
                    break;
                }
                affected.add(p);
            }
        }
        return affected;
    }

    // dipanggil Game tiap tick selama ledakan masih aktif
    public void update(double dt, GameMap map, List<Player> players, List<Enemy> enemies,
                       List<? extends ExplosionTarget> targets){
        if (!active) return;

        if (!spread) {
            affectedTiles = computeAffectedTiles(map);
            for (Block block : hitBlocks) {
                block.onExplosion(source);
            }
            spread = true;
        }

        // tiap player/enemy cuma kena sekali per ledakan walaupun diam di area api
        for (Player player : players) {
            if (covers(player.getPosition()) && alreadyHit.add(player)) {
                player.takeDamage();
            }
        }

        // nunggu grego - boss cuma kena kalau sedang vulnerable
        for (Enemy enemy : enemies) {
            if (!enemy.isDefeated() && covers(enemy.getPosition()) && alreadyHit.add(enemy)) {
                enemy.takeDamage(source.getDamage());
            }
        }

        for (ExplosionTarget target : targets) {
            if (covers(target.getPosition())) {
                target.onExplosion(source);
            }
        }

        tick(dt);
    }

    public void tick(double dt){
        if (!active) return;
        duration -= dt;
        if (duration <= 0){
            active = false;
        }
    }

    public boolean covers(Position pos){
        return affectedTiles.contains(pos);
    }

    public List<Position> getAffectedTiles(){
        return new ArrayList<>(affectedTiles);
    }

    public boolean isActive(){
        return active;
    }

    public Position getPosition(){
        return position;
    }

    public int getBlastRange(){
        return blastRange;
    }

    public Player getOwner(){
        return owner;
    }

    public Bomb getSource(){
        return source;
    }
}
