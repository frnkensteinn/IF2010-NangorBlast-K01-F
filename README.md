# Nangor Blast

Game Bomberman berbasis CLI untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek, dikerjakan kelompok K01-F. Kami mendapat map tipe B, Blue Resort, dengan boss Leviathan.

## Deskripsi singkat

Pemain mengendalikan Deeper. Untuk menang, pemain harus mengalahkan 5 Normal Enemy dan Leviathan, lalu sampai ke pintu keluar sebelum waktu 300 detik habis. Di Blue Resort ada Water Tile yang memperlambat gerak, serta Switch yang membuka dan menutup Gate.

## Kebutuhan

- Java JDK 21 atau lebih baru
- Gradle, sudah termasuk lewat Gradle Wrapper (`gradlew`)
- GNU Make

## Cara kompilasi dan menjalankan

```bash
make build     # kompilasi
make run       # menjalankan permainan di terminal (default)
make run-gui   # menjalankan permainan dengan GUI Swing
make clean     # menghapus hasil build
```

## Kontrol

Menu utama:

| Tombol | Aksi |
|---|---|
| 1 | Main 1 player |
| 2 | Main 2 player |
| 3 | How to Play |
| 4 | Keluar |
| 5 | Map Maker |

Saat bermain:

| Aksi | Player 1 | Player 2 |
|---|---|---|
| Bergerak | W / A / S / D | Panah |
| Pasang bomb | Space atau B | M |
| Ledakkan Remote Bomb | E | N |
| Pilih Normal / Pumped / Remote Bomb | 1 / 2 / 3 | 8 / 9 / 0 |

Tombol P untuk pause dan ESC untuk kembali ke menu. Saat pause, tekan P untuk lanjut, R untuk mengulang, atau M untuk kembali ke menu. Setelah menang atau kalah, tekan R untuk main lagi atau M untuk ke menu.

Remote Bomb baru bisa dipilih setelah pemain mengambil Power-Up Remote Detonator.

## Simbol di layar

Simbol map mengikuti legenda di spesifikasi. Untuk bomb dan Power-Up tambahan, kami memakai simbol berikut:

| Simbol | Arti |
|---|---|
| `o` | Normal Bomb |
| `O` | Pumped Bomb |
| `Q` | Remote Bomb |
| `*` | Area ledakan |
| `k` | Power-Up Shield (fitur kreativitas) |

## Struktur repository

```
src/main/java/nangorblast/
  Main.java          entry point
  model/             Position, Direction
    player/          Player dan state-nya (F01)
    bomb/            Bomb, jenis bomb, BombFactory (F02)
    explosion/       Explosion (F03)
    block/           Block dan turunannya (F04)
    enemy/           Enemy, NormalEnemy, Leviathan (F05)
    powerup/         PowerUp, efek Power-Up, Shield (F06, BXX)
    map/             GameMap dan Tile Blue Resort (F07)
  game/              Game, GameState, sesi, timer, thread loop (F00, F09)
  game/score/        ScoreManager (F08)
  level/             LevelFactory, MapLoader, validasi map (F00, B05)
  controller/        input keyboard, command, input state (F09)
  view/              tampilan terminal Lanterna dan GUI Swing (F09, B01)
  mapmaker/          Map Maker (B03)
config/              file map (blue_resort.txt)
doc/                 dokumen (class diagram, pembagian tugas, buklet)
Makefile             otomasi build, run, clean
```

Package disusun per domain mengikuti MVC: `model` untuk data dan aturan game, `controller` untuk input, dan `view` untuk tampilan. Class baru masuk ke package yang sesuai dengan domainnya.

## Pembagian tugas

| Nama | NIM | Bagian |
|---|---|---|
| Owen Reyhan Martua Pasaribu | 18225081 | F00, F04, F08, F09, B05 |
| Michelle Nataneilla | 18225071 | F01, F07, B03, B04 |
| Ihsan Fadhlih Akbar | 18225021 | F02, F03, F06, B02, BXX |
| Gregory Natio Mateus Sihombing | 18225009 | F05, B01 |

## Daftar fitur dan status

| Kode | Fitur | Status |
|---|---|---|
| F00 | Inisialisasi Permainan | Selesai |
| F01 | Player | Selesai |
| F02 | Bomb | Selesai |
| F03 | Explosion | Selesai |
| F04 | Block | Selesai |
| F05 | Enemy (Normal dan Leviathan) | Selesai |
| F06 | Power-Up | Selesai |
| F07 | Map Blue Resort | Selesai |
| F08 | Score | Selesai |
| F09 | Game Flow | Selesai |
| B01 | GUI | Selesai |
| B02 | Bomb Kick | Selesai |
| B03 | Map Maker | Selesai |
| B04 | Local Multiplayer | Selesai |
| B05 | Design Pattern | Selesai |
| BXX | Kreativitas: Power-Up Shield | Selesai |
