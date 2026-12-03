// MapMakerState menangani editor map yang dapat digunakan langsung dari menu utama.
// Pemain dapat memilih jenis tile, memindahkan cursor, mengubah isi map, memvalidasi,
// menyimpan, dan langsung memainkan custom map yang sudah valid.

package nangorblast.controller;

import nangorblast.game.Game;
import nangorblast.level.InvalidMapException;
import java.io.IOException;
import nangorblast.mapmaker.MapMakerController;
import nangorblast.mapmaker.ValidationResult;
import nangorblast.model.Position;

public class MapMakerState implements InputState {
    private final MapMakerController editor = new MapMakerController(14, 10);
    private int cursorX = 1;
    private int cursorY = 1;
    private char selected = '.';
    private String message = "Pilih tile dengan angka, arahkan cursor, lalu tekan SPACE untuk memasang";

    // Membuat editor dan mencoba memakai Blue Resort sebagai template awal.
    public MapMakerState() {
        try {
            editor.loadDraft("config/blue_resort.txt");
        } catch (IOException | InvalidMapException | RuntimeException e) {
            editor.reset();
            message = "Template tidak ditemukan. Buat map dari awal dengan tombol 1-0.";
        }
    }

    // Mengolah tombol editor: gerak cursor, pilih tile, tempatkan, validasi, simpan, atau mulai.
    @Override
    public boolean handleInput(String cmd, Game game) {
        if (cmd == null) return false;
        switch (cmd.toUpperCase()) {
            case "UP": cursorY = Math.max(0, cursorY - 1); return true;
            case "DOWN": cursorY = Math.min(editor.getHeight() - 1, cursorY + 1); return true;
            case "LEFT": cursorX = Math.max(0, cursorX - 1); return true;
            case "RIGHT": cursorX = Math.min(editor.getWidth() - 1, cursorX + 1); return true;
            case "1": selected = '.'; break;
            case "2": selected = '#'; break;
            case "3": selected = 'D'; break;
            case "4": selected = 'W'; break;
            case "5": selected = 'S'; break;
            case "6": selected = 'G'; break;
            case "7": selected = 'P'; break;
            case "8": selected = 'E'; break;
            case "9": selected = 'B'; break;
            case "0": selected = 'X'; break;
            case "-": selected = 's'; break;
            case " ":
                editor.placeTile(new Position(cursorX, cursorY), selected);
                message = "Tile " + selected + " dipasang di (" + (cursorX + 1) + ", " + (cursorY + 1) + ")";
                return true;
            case "ENTER":
                ValidationResult ready = editor.validateCurrentMap();
                if (!ready.isValid()) {
                    message = String.join(" | ", ready.getErrors());
                    return true;
                }
                try {
                    editor.saveCustomMap("config/custom_map.txt");
                    game.initialize("config/custom_map.txt", 1);
                    game.start();
                } catch (IOException | InvalidMapException | RuntimeException e) {
                    message = "Map tidak bisa dimainkan: " + e.getMessage();
                }
                return true;
            case "V":
                ValidationResult result = editor.validateCurrentMap();
                message = result.isValid() ? "Map valid. Tekan ENTER untuk menyimpan dan memainkan." : String.join(" | ", result.getErrors());
                return true;
            case "S":
                try {
                    editor.saveCustomMap("config/custom_map.txt");
                    message = "Map berhasil disimpan ke config/custom_map.txt";
                } catch (IOException | InvalidMapException | RuntimeException e) { message = "Gagal menyimpan: " + e.getMessage(); }
                return true;
            case "L":
                try { editor.loadDraft("config/blue_resort.txt"); message = "Template Blue Resort dimuat."; }
                catch (IOException | InvalidMapException | RuntimeException e) { message = "Gagal memuat template: " + e.getMessage(); }
                return true;
            case "BACKSPACE":
                game.setInputState(new MenuState());
                return true;
            default:
                message = "Tombol tidak dikenali.";
                return false;
        }

        message = "Tile terpilih: " + selected + " | SPACE untuk memasang";
        return true;
    }

    // Mengembalikan simbol tile pada koordinat untuk digambar oleh GameScreen.
    public char getCell(int x, int y) { return editor.getCell(new Position(x, y)); }

    // Mengembalikan posisi cursor horizontal.
    public int getCursorX() { return cursorX; }

    // Mengembalikan posisi cursor vertikal.
    public int getCursorY() { return cursorY; }

    // Mengembalikan tile yang sedang dipilih.
    public char getSelected() { return selected; }

    // Mengembalikan pesan bantuan atau hasil operasi terakhir.
    public String getMessage() { return message; }

    // Mengembalikan petunjuk tombol editor.
    @Override
    public String hint() { return "Panah: cursor | 1-0/-: pilih tile | SPACE: pasang | V: validasi | S: simpan | L: template | ENTER: main | BACKSPACE: menu"; }
}
