import java.util.Random;

/**
 * PenjumlahanSerial
 *
 * Program ini melakukan penjumlahan elemen array secara SERIAL (berurutan)
 * menggunakan satu thread tunggal (main thread).
 *
 * Pendekatan:
 * - Array diisi dengan angka acak.
 * - Setiap elemen dijumlahkan satu per satu dari indeks 0 hingga akhir.
 * - Digunakan sebagai pembanding terhadap pendekatan paralel.
 */
public class PenjumlahanSerial {

    public static void main(String[] args) {

        // Tentukan ukuran array: 10 juta elemen
        int size = 10000000; // 10 juta data

        // Alokasikan array integer dengan ukuran yang telah ditentukan
        int[] data = new int[size];

        // Buat objek Random untuk menghasilkan angka acak
        Random rand = new Random();

        // Mengisi setiap elemen array dengan angka acak antara 0 - 99
        for (int i = 0; i < size; i++) {
            data[i] = rand.nextInt(100);
        }

        // Catat waktu mulai eksekusi penjumlahan (dalam nanosecond)
        long startTime = System.nanoTime();

        // Inisialisasi variabel akumulator untuk menyimpan hasil penjumlahan
        long total = 0;

        // Penjumlahan serial: iterasi seluruh elemen array satu per satu
        // dan tambahkan nilai setiap elemen ke variabel total
        for (int i = 0; i < data.length; i++) {
            total += data[i];
        }

        // Catat waktu selesai eksekusi (dalam nanosecond)
        long endTime = System.nanoTime();

        // Hitung durasi eksekusi: konversi dari nanosecond ke millisecond
        double executionTime =
                (endTime - startTime) / 1_000_000.0;

        // Tampilkan hasil penjumlahan dan waktu eksekusi ke konsol
        System.out.println("=== PENJUMLAHAN SERIAL ===");
        System.out.println("Jumlah Total : " + total);
        System.out.println("Waktu Eksekusi : "
                + executionTime + " ms");
    }
}