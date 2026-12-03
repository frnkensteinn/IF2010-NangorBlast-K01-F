package nangorblast.mapmaker;

import java.util.ArrayList;
import java.util.List;
import nangorblast.level.InvalidMapException;
import nangorblast.level.LevelValidator;
import nangorblast.model.Position;
import nangorblast.model.map.GameMap;

// Memvalidasi ukuran, jumlah spawn, posisi spawn, dan keterjangkauan map.
public class MapValidator {
    private final LevelValidator levelValidator = new LevelValidator();

    // Memvalidasi map yang sudah dibangun menjadi GameMap.
    public ValidationResult validateMap(GameMap map) {
        List<String> errors = new ArrayList<String>();
        if (map == null) {
            errors.add("Map belum dibuat");
            return new ValidationResult(false, errors);
        }
        validateSize(map, errors);
        validateSpawnCounts(map, errors);
        validateSpawnsWalkable(map, errors);
        if (errors.isEmpty()) {
            try {
                levelValidator.validate(map); // Memakai BFS Owen: D dapat dihancurkan dan Gate/Switch diperhitungkan.
            } catch (InvalidMapException e) {
                errors.add(e.getMessage());
            }
        }
        return new ValidationResult(errors.isEmpty(), errors);
    }

    // Overload ini memeriksa jumlah simbol dari grid sebelum MapBuilder menghilangkan duplikat B/X.
    // Memvalidasi grid asli agar duplikasi simbol B dan X tidak hilang saat build.
    public ValidationResult validateMap(GameMap map, MapBuilder builder) {
        List<String> errors = new ArrayList<String>();
        if (builder == null) return validateMap(map);
        if (builder.getWidth() != 14 || builder.getHeight() != 10)
            errors.add("Ukuran map harus 14 x 10 tile");
        checkCount(errors, "P", builder.countSymbol('P'), 1);
        checkCount(errors, "E", builder.countSymbol('E'), 5);
        checkCount(errors, "B", builder.countSymbol('B'), 1);
        checkCount(errors, "X", builder.countSymbol('X'), 1);
        if (errors.isEmpty()) return validateMap(map);
        return new ValidationResult(false, errors);
    }

    // Memeriksa apakah ukuran map sesuai ketentuan 14 kolom dan 10 baris.
    public boolean validateSize(GameMap map) {
        return map != null && map.getWidth() == 14 && map.getHeight() == 10;
    }

    // Memeriksa jumlah spawn Player, Normal Enemy, Boss, dan exit.
    public boolean validateSpawnCounts(GameMap map) {
        return map != null && map.getPlayerSpawns().size() == 1
            && map.getEnemySpawns().size() == 5 && map.getBossSpawn() != null
            && map.getExitPosition() != null;
    }

    // Memastikan semua titik spawn dan exit berada di tile yang dapat dilewati dan tidak bertumpuk.
    public boolean validateSpawnsWalkable(GameMap map) {
        if (map == null) return false;
        List<Position> spawns = new ArrayList<Position>();
        spawns.addAll(map.getPlayerSpawns());
        spawns.addAll(map.getEnemySpawns());
        if (map.getBossSpawn() != null) spawns.add(map.getBossSpawn());
        if (map.getExitPosition() != null) spawns.add(map.getExitPosition());
        for (int i = 0; i < spawns.size(); i++) {
            Position pos = spawns.get(i);
            if (!map.isWalkable(pos)) return false;
            if (spawns.lastIndexOf(pos) != i) return false;
        }
        return true;
    }

    // Memeriksa apakah exit dapat dicapai dari spawn Player menurut LevelValidator.
    public boolean canReachExit(GameMap map) {
        return map != null && levelValidator.canReach(map, map.getExitPosition());
    }

    // Memeriksa apakah area Boss dapat dicapai dari spawn Player.
    public boolean hasPathToBoss(GameMap map) {
        return map != null && levelValidator.canReach(map, map.getBossSpawn());
    }

    // Menambahkan error jika ukuran GameMap tidak sesuai ketentuan.
    private void validateSize(GameMap map, List<String> errors) {
        if (!validateSize(map)) errors.add("Ukuran map harus 14 x 10 tile");
    }

    // Menambahkan error untuk jumlah spawn yang tidak sesuai.
    private void validateSpawnCounts(GameMap map, List<String> errors) {
        if (map.getPlayerSpawns().size() != 1) errors.add("Map harus memiliki tepat 1 spawn Player (P)");
        if (map.getEnemySpawns().size() != 5) errors.add("Map harus memiliki tepat 5 spawn Normal Enemy (E)");
        if (map.getBossSpawn() == null) errors.add("Map harus memiliki tepat 1 spawn Boss (B)");
        if (map.getExitPosition() == null) errors.add("Map harus memiliki tepat 1 pintu keluar (X)");
    }

    // Menambahkan error jika titik spawn atau exit tidak valid/bertumpuk.
    private void validateSpawnsWalkable(GameMap map, List<String> errors) {
        if (!validateSpawnsWalkable(map)) errors.add("Semua titik spawn dan exit harus berada di tile yang bisa dilalui dan tidak boleh saling menempati");
    }

    // Menambahkan pesan error jika jumlah suatu simbol tidak sesuai ketentuan.
    private void checkCount(List<String> errors, String symbol, int actual, int expected) {
        if (actual != expected) errors.add("Simbol " + symbol + " harus berjumlah tepat " + expected + " (ditemukan " + actual + ")");
    }
}
