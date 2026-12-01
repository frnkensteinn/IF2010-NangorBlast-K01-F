// MapValidator bertugas memeriksa apakah sebuah GameMap memenuhi persyaratan dasar.
// Validasi mencakup keberadaan spawn Player, Boss, exit, dan jalur yang dapat dilalui.

package nangorblast.mapmaker;

import nangorblast.model.Position;
import nangorblast.model.map.GameMap;

public class MapValidator {

    // Memeriksa kelayakan map secara keseluruhan.
    public boolean validateMap(GameMap map) {
        return map != null // Memastikan map tersedia.
            && !map.getPlayerSpawns().isEmpty() // Memastikan setidaknya terdapat satu spawn Player.
            && map.getExitPosition() != null // Memastikan posisi pintu keluar tersedia.
            && map.getBossSpawn() != null // Memastikan posisi spawn Boss tersedia.
            && canReachExit(map) // Memastikan Player memiliki jalur menuju pintu keluar.
            && hasPathToBoss(map); // Memastikan Player memiliki jalur menuju Boss.
    }

    // Memeriksa apakah Player dapat mencapai pintu keluar dari spawn pertamanya.
    public boolean canReachExit(GameMap map) {
        return map != null && !map.getPlayerSpawns().isEmpty() && map.getExitPosition() != null
            && findPath(map, map.getPlayerSpawns().get(0), map.getExitPosition()); // Memeriksa keterhubungan jalur spawn pertama dengan exit.
    }

    // Memeriksa apakah Player dapat mencapai lokasi spawn Boss dari spawn pertamanya.
    public boolean hasPathToBoss(GameMap map) {
        return map != null && !map.getPlayerSpawns().isEmpty() && map.getBossSpawn() != null
            && findPath(map, map.getPlayerSpawns().get(0), map.getBossSpawn()); // Memeriksa keterhubungan jalur spawn pertama dengan Boss.
    }

    // Mencari jalur antara dua posisi menggunakan algoritma Breadth-First Search (BFS).
    private boolean findPath(GameMap map, Position start, Position target) {
        if (map == null || start == null || target == null
            || !map.isInsideMap(start) || !map.isInsideMap(target))
            return false; // Menghentikan pencarian jika map atau posisi tidak valid.

        boolean[][] visited = new boolean[map.getHeight()][map.getWidth()]; // Menyimpan status apakah suatu posisi sudah dikunjungi.
        java.util.Queue<Position> queue = new java.util.LinkedList<Position>(); // Menyimpan posisi yang akan diperiksa menggunakan BFS.

        queue.add(start); // Memasukkan posisi awal ke antrean.
        visited[start.getY()][start.getX()] = true; // Menandai posisi awal sudah dikunjungi.

        int[] dx = {0, 0, -1, 1}; // Perubahan koordinat x untuk empat arah pergerakan.
        int[] dy = {-1, 1, 0, 0}; // Perubahan koordinat y untuk empat arah pergerakan.

        // Memproses posisi dalam antrean sampai jalur ditemukan atau seluruh kemungkinan habis.
        while (!queue.isEmpty()) {
            Position current = queue.remove(); // Mengambil posisi paling depan dalam antrean.

            if (current.equals(target)) return true; // Mengembalikan true jika posisi tujuan sudah ditemukan.

            // Memeriksa empat posisi tetangga: atas, bawah, kiri, dan kanan.
            for (int i = 0; i < 4; i++) {
                Position next = new Position(
                    current.getX() + dx[i],
                    current.getY() + dy[i]
                ); // Membuat posisi tetangga berdasarkan arah yang diperiksa.

                // Posisi dimasukkan ke antrean jika berada di dalam map, belum dikunjungi, dan dapat dilewati.
                if (map.isInsideMap(next)
                    && !visited[next.getY()][next.getX()]
                    && map.isWalkable(next)) {

                    visited[next.getY()][next.getX()] = true; // Menandai posisi sebagai sudah dikunjungi.
                    queue.add(next); // Menambahkan posisi ke antrean untuk diperiksa berikutnya.
                }
            }
        }

        return false; // Mengembalikan false jika tidak ditemukan jalur menuju target.
    }
}
