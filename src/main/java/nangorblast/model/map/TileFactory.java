// TileFactory menerapkan Factory Pattern untuk membuat objek Tile berdasarkan simbol map.
// Dengan factory ini, MapBuilder tidak perlu membuat setiap jenis tile secara langsung.

package nangorblast.model.map;

import nangorblast.model.Position;
import nangorblast.model.block.DestructibleBlock;
import nangorblast.model.block.IndestructibleBlock;
import nangorblast.model.block.ReinforcedBlock;

public class TileFactory {

    // Membuat objek Tile berdasarkan simbol dan posisi yang diberikan.
    public Tile createTile(char symbol, Position pos) {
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
            case 's':
                return new SwitchTile(pos); // Membuat switch, baik yang belum aktif maupun yang sudah aktif.

            case 'G':
            case 'g':
                return new GateTile(pos); // Membuat gerbang, baik yang tertutup maupun yang terbuka.

            default:
                return null; // Mengembalikan null jika simbol tidak dikenali.
        }
    }
}
