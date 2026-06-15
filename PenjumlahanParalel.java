import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/**
 * PenjumlahanParalel
 *
 * Program ini melakukan penjumlahan elemen array secara PARALEL
 * menggunakan framework Fork/Join (ForkJoinPool) dari Java.
 *
 * Pendekatan:
 * - Array dibagi menjadi dua bagian secara rekursif (divide & conquer).
 * - Setiap bagian dijumlahkan secara paralel oleh thread yang berbeda.
 * - Hasil dari setiap bagian digabungkan (joined) untuk mendapat total akhir.
 */
public class PenjumlahanParalel {

    /**
     * SumTask adalah tugas (task) rekursif yang mewarisi RecursiveTask<Long>.
     * RecursiveTask digunakan karena tugas ini menghasilkan nilai kembalian (Long).
     */
    static class SumTask extends RecursiveTask<Long> {

        // Batas ukuran sub-array yang akan dijumlahkan secara langsung (tanpa dibagi lagi)
        private static final int THRESHOLD = 10000;

        // Array data yang akan dijumlahkan
        private int[] data;

        // Indeks awal bagian array yang ditangani oleh task ini
        private int start;

        // Indeks akhir (eksklusif) bagian array yang ditangani oleh task ini
        private int end;

        /**
         * Konstruktor untuk membuat SumTask dengan rentang array tertentu.
         *
         * @param data  Array bilangan bulat yang akan dijumlahkan
         * @param start Indeks awal (inklusif)
         * @param end   Indeks akhir (eksklusif)
         */
        public SumTask(int[] data, int start, int end) {
            this.data = data;
            this.start = start;
            this.end = end;
        }

        /**
         * Metode compute() dipanggil oleh ForkJoinPool saat task dieksekusi.
         * Berisi logika pembagian tugas (fork) dan penggabungan hasil (join).
         */
        @Override
        protected Long compute() {

            // BASIS CASE: Jika ukuran bagian array <= THRESHOLD,
            // lakukan penjumlahan langsung tanpa membagi lagi
            if ((end - start) <= THRESHOLD) {

                long sum = 0;

                // Iterasi dan jumlahkan setiap elemen dalam rentang [start, end)
                for (int i = start; i < end; i++) {
                    sum += data[i];
                }

                return sum; // Kembalikan hasil penjumlahan bagian ini
            }

            // REKURSIF CASE: Bagi array menjadi dua bagian di titik tengah
            int mid = (start + end) / 2;

            // Buat sub-task untuk bagian kiri (start hingga mid)
            SumTask left = new SumTask(data, start, mid);

            // Buat sub-task untuk bagian kanan (mid hingga end)
            SumTask right = new SumTask(data, mid, end);

            // Fork: jalankan sub-task kiri secara asinkron di thread lain (paralel)
            left.fork();

            // Compute: jalankan sub-task kanan di thread saat ini (sinkron)
            long rightResult = right.compute();

            // Join: tunggu sub-task kiri selesai dan ambil hasilnya
            long leftResult = left.join();

            // Gabungkan hasil kiri dan kanan, lalu kembalikan total
            return leftResult + rightResult;
        }
    }

    public static void main(String[] args) {

        // Tentukan ukuran array: 10 juta elemen
        int size = 10000000; // 10 juta data

        // Alokasikan array integer dengan ukuran yang telah ditentukan
        int[] data = new int[size];

        // Buat objek Random untuk menghasilkan angka acak
        Random rand = new Random();

        // Mengisi array dengan angka acak antara 0 - 99
        for (int i = 0; i < size; i++) {
            data[i] = rand.nextInt(100);
        }

        // Buat ForkJoinPool yang akan mengelola thread-thread untuk eksekusi paralel
        // Secara default, jumlah thread = jumlah core CPU yang tersedia
        ForkJoinPool pool = new ForkJoinPool();

        // Catat waktu mulai eksekusi (dalam nanosecond)
        long startTime = System.nanoTime();

        // Jalankan SumTask secara paralel menggunakan ForkJoinPool
        // pool.invoke() akan memblokir hingga seluruh task selesai dan hasilnya dikembalikan
        long total = pool.invoke(
                new SumTask(data, 0, data.length));

        // Catat waktu selesai eksekusi (dalam nanosecond)
        long endTime = System.nanoTime();

        // Hitung durasi eksekusi: konversi dari nanosecond ke millisecond
        double executionTime =
                (endTime - startTime) / 1_000_000.0;

        // Tampilkan hasil penjumlahan dan waktu eksekusi ke konsol
        System.out.println("=== PENJUMLAHAN PARALEL ===");
        System.out.println("Jumlah Total : " + total);
        System.out.println("Waktu Eksekusi : "
                + executionTime + " ms");
    }
}