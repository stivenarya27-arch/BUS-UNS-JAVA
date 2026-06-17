import java.util.*;

public class HalteBusUNSKompleksitas {

    // Merepresentasikan satu sisi (edge) pada graph.
    // Kompleksitas: O(1) untuk pembuatan objek (hanya assignment field).
    static class Edge {
        int tujuan, waktu;       // tujuan: indeks halte tujuan; waktu: bobot/waktu tempuh edge ini
        Edge(int tujuan, int waktu) {   // Constructor -> O(1)
            this.tujuan = tujuan;       // O(1) 
            this.waktu = waktu;         // O(1)
        }
    }

    // ===================== CLASS DISJOINT SET =====================
    // Struktur Union-Find untuk mengelompokkan halte ke jalur barat/timur.
    static class DisjointSet {
        int[] parent;   // array parent[i] menyimpan "induk" dari himpunan tempat halte i berada

        // Constructor: inisialisasi setiap halte sebagai himpunan tunggal (parent[i] = i)
        // Kompleksitas: O(n) karena loop sebanyak n elemen
        DisjointSet(int n) {
            parent = new int[n];                 // O(1) alokasi array (waktu alokasi diabaikan dlm analisis Big-O elemen)
            for (int i = 0; i < n; i++) {         // loop berjalan n kali -> O(n)
                parent[i] = i;                    // O(1) per iterasi -> total O(n)
            }
        }

        // find(x): mencari root/representatif dari himpunan tempat x berada, dengan path compression
        // Kompleksitas:
        //   - Best case  : O(1) -> ketika x sudah menjadi root (parent[x] == x)
        //   - Worst case : O(V) -> ketika rantai parent yang harus ditelusuri sepanjang V (tanpa union by rank,
        //                   meski ada path compression, kasus terburuk pada pemanggilan pertama tetap O(V))
        int find(int x) {
            if (parent[x] == x) {          // O(1) pengecekan
                return x;                  // O(1) -> ini jalur best case
            }
            return parent[x] = find(parent[x]);   // panggilan rekursif; sekaligus path compression
            // setiap pemanggilan rekursif berkontribusi O(1) di luar rekursi -> total mengikuti
            // kedalaman rantai parent yang ditelusuri (worst case O(V))
        }

        // union(x, y): menggabungkan dua himpunan (jalur) menjadi satu
        // Kompleksitas:
        //   - Best case  : O(1) -> jika root sudah sama atau root cepat ditemukan
        //   - Worst case : O(V) -> mengikuti worst case dari find, karena union memanggil find dua kali
        void union(int x, int y) {
            int px = find(x);     // O(1) best / O(V) worst -> tergantung kedalaman rantai parent x
            int py = find(y);     // O(1) best / O(V) worst -> tergantung kedalaman rantai parent y
            if (px != py) {       // O(1) pengecekan
                parent[py] = px;  // O(1) penggabungan -> root py mengikuti root px
            }
        }
    }

    // ===================== VARIABEL GLOBAL =====================
    // TOTAL: jumlah indeks halte (indeks 0 tidak dipakai, halte aktif 1..9) -> deklarasi O(1)
    static int TOTAL = 10, busAPosisi = 1, busBPosisi = 6;
    static boolean busAPenuh = false, busBPenuh = false;

    // Array nama halte berdasarkan indeks -> deklarasi & inisialisasi literal array, O(1) relatif
    static String[] NAMA = {
        "", "HALTE UNS INN", "HALTE FT", "HALTE FEB",
        "HALTE FH", "HALTE PASCA", "HALTE GERBANG UTARA",
        "HALTE FK", "HALTE MIPA", "HALTE FP"
    };

    // graph: adjacency list, setiap indeks halte memiliki ArrayList<Edge> berisi tetangganya
    static ArrayList<Edge>[] graph = new ArrayList[TOTAL];   // O(1) deklarasi referensi array (belum diisi)
    static DisjointSet ds = new DisjointSet(TOTAL);          // O(TOTAL) = O(V) karena constructor DisjointSet melakukan loop

    // ===================== FUNGSI jalurA =====================
    // Mengecek apakah halte 'a' termasuk Jalur Barat (Bus A), dengan membandingkan root-nya
    // dengan root halte 1 (UNS Inn, representatif Jalur Barat).
    // Kompleksitas: mengikuti kompleksitas find()
    //   - Best case  : O(1)
    //   - Worst case : O(V)
    static boolean jalurA(int a) {
        if (ds.find(a) == ds.find(1)) {   // 2x pemanggilan find -> tetap dalam orde O(V) worst case (bukan O(2V), konstanta diabaikan)
            return true;                  // O(1)
        } else {
            return false;                 // O(1)
        }
    }

    // ===================== FUNGSI hitungWaktu =====================
    // Menghitung estimasi waktu tempuh dari halte 'dari' ke halte 'ke' menggunakan DFS.
    // Kompleksitas:
    //   - Best case  : O(1) -> ketika dari == ke, langsung return 0 tanpa memanggil dfs
    //   - Worst case : O(V + E) -> mengikuti worst case dfs() ketika seluruh halte & edge harus ditelusuri
    static int hitungWaktu(int dari, int ke) {
        if (dari == ke) {           // O(1) pengecekan -> jalur best case
            return 0;               // O(1)
        }
        int[] h = {-1};                          // O(1) inisialisasi array hasil, -1 = penanda "belum ditemukan"
        dfs(dari, ke, 0, new boolean[TOTAL], h);  // new boolean[TOTAL] -> O(V) alokasi+inisialisasi default false
                                                   // pemanggilan dfs -> O(V+E) worst case (dibahas di fungsi dfs)
        return h[0];                              // O(1)
    }

    // ===================== FUNGSI dfs (rekursif) =====================
    // Depth-First Search untuk menyusuri graph dari 'cur' menuju 'tujuan', mengakumulasikan waktu 'w'.
    // Kompleksitas:
    //   - Best case  : O(1) -> ketika cur sudah sama dengan tujuan pada panggilan pertama
    //   - Worst case : O(V + E) -> setiap vertex dikunjungi maksimal satu kali (ditandai visited),
    //                   dan setiap edge diperiksa maksimal satu kali secara keseluruhan
    static void dfs(int cur, int tujuan, int w, boolean[] v, int[] h) {
        if (cur == tujuan) {        // O(1) pengecekan -> jalur best case
            h[0] = w;                // O(1) simpan hasil akumulasi waktu
            return;                  // O(1) hentikan rekursi
        }
        v[cur] = true;               // O(1) tandai halte saat ini sebagai sudah dikunjungi (mencegah infinite loop pada graf sirkular)

        for (Edge e : graph[cur]) {  // loop terhadap seluruh tetangga 'cur' -> berkontribusi pada total O(E) di seluruh pemanggilan dfs
            if (!v[e.tujuan]) {      // O(1) pengecekan visited per tetangga
                dfs(e.tujuan, tujuan, w + e.waktu, v, h);  // panggilan rekursif -> bagian dari total O(V+E)
                if (h[0] != -1) {    // O(1) pengecekan apakah hasil sudah ditemukan oleh rekursi di bawah
                    return;          // O(1) -> backtrack lebih awal begitu hasil ditemukan (memangkas penelusuran sisa)
                }
            }
        }
    }

    // ===================== FUNGSI tampilkanHalte =====================
    // Menampilkan daftar halte beserta status & posisi masing-masing bus (Jalur Barat & Jalur Timur).
    // Kompleksitas: O(V) -> dua buah loop terpisah, masing-masing berjalan sebanyak (TOTAL-1) kali;
    //   best case dan worst case sama karena seluruh halte selalu diperiksa & ditampilkan satu per satu.
    static void tampilkanHalte() {
        String statusA = busAPenuh ? "PENUH" : "Aman";   // O(1)
        System.out.println("\n[ JALUR BARAT - BUS A (" + statusA + ") | Posisi: " + NAMA[busAPosisi] + " ]"); // O(1)

        for (int i = 1; i < TOTAL; i++) {     // loop sebanyak (TOTAL-1) kali -> O(V)
            if (jalurA(i)) {                  // O(1) best / O(V) worst per panggilan (lihat fungsi jalurA)
                System.out.printf(" %d. %s%n", i, NAMA[i]);  // O(1) per cetak
            }
        }
        // Catatan: karena jalurA() dipanggil di dalam loop sebanyak V kali, kompleksitas total bagian ini
        // sebenarnya O(V) x kompleksitas jalurA -> tetap didominasi O(V) karena find() pada kasus ini sangat dangkal (path compression)

        String statusB = busBPenuh ? "PENUH" : "Aman";   // O(1)
        System.out.println("[ JALUR TIMUR - BUS B (" + statusB + ") | Posisi: " + NAMA[busBPosisi] + " ]"); // O(1)

        for (int i = 1; i < TOTAL; i++) {     // loop sebanyak (TOTAL-1) kali -> O(V)
            if (!jalurA(i)) {                 // O(1) best / O(V) worst per panggilan
                System.out.printf(" %d. %s%n", i, NAMA[i]);  // O(1) per cetak
            }
        }
    }

    public static void main(String[] args) {

        // --- Inisialisasi graph: membuat ArrayList kosong untuk setiap halte ---
        // Kompleksitas: O(V) -> loop sebanyak TOTAL kali
        for (int i = 0; i < TOTAL; i++) {        // O(V)
            graph[i] = new ArrayList<>();        // O(1) per iterasi -> total O(V)
        }

        // Data rute & bobot waktu untuk Jalur Barat (Bus A) dan Jalur Timur (Bus B)
        // Deklarasi array literal -> O(1) relatif (ukuran tetap/konstan, tidak bergantung input)
        int[] ruteA = {1, 2, 3, 4, 5}, waktuA = {3, 4, 4, 5, 10};
        int[] ruteB = {6, 7, 8, 9},    waktuB = {3, 3, 2, 6};

        // --- Membangun edge & union untuk Jalur Barat ---
        // Kompleksitas: O(E_A) -> loop sebanyak panjang ruteA (di sini tetap, 5 elemen)
        for (int i = 0; i < ruteA.length; i++) {                                  // O(E_A)
            graph[ruteA[i]].add(new Edge(ruteA[(i + 1) % ruteA.length], waktuA[i])); // O(1) tambah edge ke adjacency list
            ds.union(ruteA[i], ruteA[(i + 1) % ruteA.length]);                    // O(1) best / O(V) worst (lihat union)
        }
        // --- Membangun edge & union untuk Jalur Timur ---
        // Kompleksitas: O(E_B) -> loop sebanyak panjang ruteB (di sini tetap, 4 elemen)
        for (int i = 0; i < ruteB.length; i++) {                                  // O(E_B)
            graph[ruteB[i]].add(new Edge(ruteB[(i + 1) % ruteB.length], waktuB[i])); // O(1) tambah edge
            ds.union(ruteB[i], ruteB[(i + 1) % ruteB.length]);                    // O(1) best / O(V) worst
        }
        // Total inisialisasi graph & disjoint set di atas: O(V + E), sesuai klaim laporan

        Scanner sc = new Scanner(System.in);   // O(1) membuat objek Scanner

        while (true) {                          // loop tak terbatas, berhenti via 'break' saat peran == 3
            System.out.print("\n=== BUS KAMPUS UNS ===\n1. Supir\n2. Penumpang\n3. Keluar\nPilih opsi (1-3): "); // O(1)

            if (!sc.hasNextInt()) {             // O(1) pengecekan tipe input
                sc.next();                       // O(1) membuang token tidak valid
                System.out.println("Input tidak valid. Masukkan angka 1-3."); // O(1)
                continue;                        // O(1) -> kembali ke awal loop
            }
            int peran = sc.nextInt();            // O(1) membaca input
            if (peran < 1 || peran > 3) {        // O(1) validasi rentang
                System.out.println("Pilihan tidak valid. Masukkan angka 1-3."); // O(1)
                continue;                         // O(1)
            }

            if (peran == 1) {                     // O(1) pengecekan
                System.out.print("Armada (1: Bus A, 2: Bus B): "); // O(1)
                if (!sc.hasNextInt()) {             // O(1)
                    sc.next();                      // O(1)
                    System.out.println("Input tidak valid. Masukkan angka 1 atau 2."); // O(1)
                    continue;                        // O(1)
                }
                int pilihBus = sc.nextInt();        // O(1)
                if (pilihBus != 1 && pilihBus != 2) { // O(1) validasi
                    System.out.println("Armada tidak valid. Pilih 1 atau 2."); // O(1)
                    continue;                         // O(1)
                }

                System.out.print("Kapasitas (1: Penuh, 0: Aman): "); // O(1)
                if (!sc.hasNextInt()) {              // O(1)
                    sc.next();                        // O(1)
                    System.out.println("Input tidak valid. Masukkan angka 0 atau 1."); // O(1)
                    continue;                          // O(1)
                }
                int inputPenuh = sc.nextInt();        // O(1)
                if (inputPenuh != 0 && inputPenuh != 1) { // O(1) validasi
                    System.out.println("Kapasitas tidak valid. Pilih 0 atau 1."); // O(1)
                    continue;                            // O(1)
                }
                boolean penuh = inputPenuh == 1;        // O(1)

                tampilkanHalte();                       // O(V) -> lihat analisis fungsi tampilkanHalte
                System.out.print("Masukkan Nomor Halte Sekarang: "); // O(1)
                if (!sc.hasNextInt()) {                  // O(1)
                    sc.next();                            // O(1)
                    System.out.println("Input tidak valid. Masukkan angka 1-9."); // O(1)
                    continue;                              // O(1)
                }
                int nomor = sc.nextInt();                // O(1)
                if (nomor < 1 || nomor > 9) {             // O(1) validasi rentang halte
                    System.out.println("Halte tidak valid."); // O(1)
                    continue;                               // O(1)
                }

                if (pilihBus == 1) {                      // O(1)
                    if (!jalurA(nomor)) {                  // O(1) best / O(V) worst -> lihat jalurA
                        System.out.println("Bus A tidak lewat Jalur Timur!"); // O(1)
                        continue;                            // O(1)
                    }
                    busAPenuh = penuh;                     // O(1) update status
                    busAPosisi = nomor;                    // O(1) update posisi
                } else {
                    if (jalurA(nomor)) {                    // O(1) best / O(V) worst
                        System.out.println("Bus B tidak lewat Jalur Barat!"); // O(1)
                        continue;                             // O(1)
                    }
                    busBPenuh = penuh;                      // O(1) update status
                    busBPosisi = nomor;                     // O(1) update posisi
                }
                System.out.println("Data berhasil diperbarui."); // O(1)
                // Total cabang SUPIR (kasus normal/sukses): O(V) -> didominasi oleh tampilkanHalte()

            } else if (peran == 2) {                       // O(1) pengecekan
                tampilkanHalte();                           // O(V)
                System.out.print("Nomor Halte Asal: ");      // O(1)
                if (!sc.hasNextInt()) {                       // O(1)
                    sc.next();                                 // O(1)
                    System.out.println("Input tidak valid. Masukkan angka 1-9."); // O(1)
                    continue;                                   // O(1)
                }
                int awal = sc.nextInt();                      // O(1)

                System.out.print("Nomor Halte Tujuan: ");      // O(1)
                if (!sc.hasNextInt()) {                          // O(1)
                    sc.next();                                     // O(1)
                    System.out.println("Input tidak valid. Masukkan angka 1-9."); // O(1)
                    continue;                                       // O(1)
                }
                int tujuan = sc.nextInt();                      // O(1)

                if (awal < 1 || awal > 9 || tujuan < 1 || tujuan > 9) { // O(1) validasi rentang
                    System.out.println("Halte tidak valid.");    // O(1)
                    continue;                                      // O(1)
                }
                if (awal == tujuan) {                            // O(1) pengecekan
                    System.out.println("Halte asal dan tujuan sama."); // O(1)
                    continue;                                       // O(1)
                }
                if (jalurA(awal) != jalurA(tujuan)) {            // O(1) best / O(V) worst -> 2x panggilan jalurA
                    System.out.println("Rute Berbeda! Bus A (1-5) | Bus B (6-9)"); // O(1)
                    continue;                                       // O(1)
                }

                String namaBus; boolean penuh; int posBus;         // O(1) deklarasi
                if (jalurA(awal)) {                                // O(1) best / O(V) worst
                    namaBus = "Bus A (Barat)"; penuh = busAPenuh; posBus = busAPosisi; // O(1)
                } else {
                    namaBus = "Bus B (Timur)"; penuh = busBPenuh; posBus = busBPosisi; // O(1)
                }

                System.out.println("\n--- INFO PERJALANAN ---\nStatus Bus: " + namaBus + " | Posisi: " + NAMA[posBus]); // O(1)

                if (penuh) {                                      // O(1) pengecekan status bus
                    System.out.println("Bus PENUH! Disarankan jalan kaki ke halte berikutnya"); // O(1)
                } else {
                    int tiba = hitungWaktu(posBus, awal);          // O(1) best / O(V+E) worst -> lihat hitungWaktu
                    if (tiba == 0) {                                // O(1)
                        System.out.println("Bus sudah di halte Anda!"); // O(1)
                    } else {
                        System.out.println("Estimasi Bus Tiba: " + tiba + " menit."); // O(1)
                    }
                    System.out.println("Waktu Perjalanan ke Tujuan: " + hitungWaktu(awal, tujuan) + " menit."); // O(1) best / O(V+E) worst
                }
                // Total cabang PENUMPANG (kasus normal): O(V+E) -> didominasi oleh dua kali pemanggilan hitungWaktu()

            } else {
                break;       // O(1) -> keluar dari while(true), mengakhiri program
            }
        }
        sc.close();          // O(1) menutup resource Scanner
    }
}