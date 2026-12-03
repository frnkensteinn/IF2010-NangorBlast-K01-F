// TileFactory menerapkan Factory Pattern untuk membuat objek Tile berdasarkan simbol map.
// Dengan factory ini, MapBuilder tidak perlu membuat setiap jenis tile secara langsung.

package nangorblast.model.map;

import nangorblast.model.Position;
import nangorblast.level.InvalidMapException;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;
import nangorblast.model.powerup.PowerUp;
import nangorblast.model.powerup.PowerUpTile;
import nangorblast.model.powerup.PowerUpType;

public class TileFactory {

    // Membuat objek Tile berdasarkan simbol dan posisi yang diberikan.
    // Membuat jenis Tile yang sesuai dengan simbol di file map.
    public Tile createTile(char symbol, Position pos) throws InvalidMapException {
        switch (symbol) {
            case '.':
            case 'P':
            case 'E':
            case 'B':
                return new WalkableTile(pos); // Simbol titik, spawn Player, spawn Enemy, dan spawn Boss menggunakan tile kosong.

            case 'W':
                return new WaterTile(pos); // Membuat tile air.

            case '#':
                return new IndestructibleBlock(pos); // Membuat blok yang tidak dapat dihancurkan.

            case 'D':
                return new DestructibleBlock(pos); // Membuat blok yang dapat dihancurkan.

            case 'R':
                return new ReinforcedBlock(pos); // Membuat blok khusus yang membutuhkan PumpedBomb.

            case 'X':
                return new ExitTile(pos); // Membuat tile pintu keluar.

            case 'S':
                return new SwitchTile(pos); // Switch selalu menggunakan simbol S.

            case 's':
                return new PowerUpTile(pos, new PowerUp(pos, PowerUpType.SPEED_UP), symbol); // Simbol s adalah Power-Up Speed Up.

            case 'G':
            case 'g':
                return new GateTile(pos); // Membuat gerbang, baik yang tertutup maupun yang terbuka.

            default:
                throw new InvalidMapException("Simbol tile tidak dikenal: '" + symbol + "'"); // Menolak simbol yang tidak memiliki jenis Tile.
        }
    }
}
