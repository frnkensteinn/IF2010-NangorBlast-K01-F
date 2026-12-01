package nangorblast.mapmaker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Menyimpan hasil validasi map beserta seluruh pesan kesalahannya.
public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;

    // Menyimpan status validasi dan menyalin seluruh pesan error.
    public ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = new ArrayList<String>(errors == null ? Collections.<String>emptyList() : errors);
    }

    // Mengembalikan true hanya jika validasi berhasil dan tidak ada pesan error.
    public boolean isValid() { return valid && errors.isEmpty(); }
    // Mengembalikan salinan daftar error agar daftar internal tetap terlindungi.
    public List<String> getErrors() { return new ArrayList<String>(errors); }
}
