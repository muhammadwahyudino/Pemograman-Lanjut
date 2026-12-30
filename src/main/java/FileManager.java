import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String FILE_NAME = "data_reservasi.csv";

    public static List<Reservasi> loadData() {
        List<Reservasi> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                try {
                    Reservasi r = Reservasi.fromCsvRow(line);
                    if (r != null) list.add(r);
                } catch (Exception e) {
                    System.err.println("Baris rusak dilewati: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca file: " + e.getMessage());
        }
        return list;
    }

    public static void saveData(List<Reservasi> list) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Reservasi r : list) {
                bw.write(r.toCsvRow());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan file: " + e.getMessage());
        }
    }
}
