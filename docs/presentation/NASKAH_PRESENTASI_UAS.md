# Naskah Presentasi UAS PBO, Koreografi Live Demo, dan Bank Tanya Jawab

- **Dek Final:** `docs/presentation/EEPIS_Auto_UAS_Final.pdf` (12 slide inti + Daftar Pustaka + Lampiran A)
- **Tim Presentasi:** Kelompok 3. Pembicara 1: **Mustofa Barakbah** (Slide 1 sampai 6), Pembicara 2: **Reza Ali Muhammad** (Slide 7 sampai 12)
- **Target Durasi:** **7,5 sampai 8 menit** paparan slide (~970 kata lisan) + **3 menit** Live Demo = **10,5 sampai 11 menit total** (menyisakan waktu untuk tanya jawab dalam slot 15 menit)

---

## Bagian A: Naskah Lisan Per Slide

### Slide 1: Sampul (Mustofa, 30 detik)
"Selamat siang Bapak/Ibu dosen penguji. Saya Mustofa Barakbah bersama rekan saya Reza Ali Muhammad dari Kelompok 3. Hari ini kami mempresentasikan tugas akhir Pemrograman Berorientasi Objek, yaitu **EEPIS Auto VIP Dealership versi 3.1**. Sistem ini dibangun dengan Java 21 dan JavaFX 21, terdiri dari 55 tipe Java pada 9 paket, memuat 30 model kendaraan dengan total 82 unit stok dari berkas CSV, dan diverifikasi oleh 25 pengujian JUnit 5 yang seluruhnya lulus."

### Slide 2: Latar Belakang dan Pertanyaan Desain (Mustofa, 40 detik)
"Ada empat masalah nyata pada operasional dealer otomotif yang melatarbelakangi perancangan kami. Pertama, dealer menangani enam jenis penggerak kendaraan dengan aturan pajak, servis, dan depresiasi berbeda sehingga rentan menumpuk percabangan `if-else`. Kedua, data saldo dan garasi pelanggan rawan termutasi secara ilegal jika tidak dikunci. Ketiga, perhitungan tier VIP dan kode promo harus berjalan atomik sebelum stok berkurang. Keempat, spesifikasi teks statis belum memberi gambaran karakter berkendara kepada calon pembeli.

Dari empat masalah itu, pertanyaan desain kami adalah bagaimana membangun sistem dealer yang menjaga integritas finansial lewat enkapsulasi ketat, memisahkan layanan dari penyimpanan konkret, dan tetap mudah diperluas."

### Slide 3: Arsitektur Empat Lapisan (Mustofa, 45 detik)
"Untuk menjawabnya, kami membagi aplikasi ke dalam empat lapisan. Lapisan presentasi berisi `PrimaryController` dan mini-game `TestDriveGame`. Lapisan layanan dipimpin `DealershipService` yang menerima abstraksi `Repository<Vehicle>` melalui konstruktor sebagai penerapan Dependency Inversion, serta menyiarkan setiap transaksi ke `AuditLogService` lewat pola Observer. Lapisan kontrak berisi tujuh interface kapabilitas kendaraan, sedangkan lapisan domain di sebelah kanan memiliki nol impor JavaFX agar logika bisnis murni terpisah dari tampilan."

### Slide 4: Enkapsulasi Ketat dan Template Method (Mustofa, 45 detik)
"Pada slide ini terlihat cuplikan kode asli dari `Customer.java` dan `Garage.java`. Proses pembelian dikunci memakai metode `final buyVehicle()` sebagai Template Method, sehingga subclass tidak bisa melompati validasi stok maupun penarikan saldo di `BankAccount`.

Kami juga menutup celah mutasi eksternal pada dua titik. Pertama, `Customer` tidak mengekspos `getGarage()`, sementara metode `addVehicle()` di `Garage` berstatus *package-private* dan daftar kendaraan dikembalikan sebagai `unmodifiableList`. Kedua, metode `applyBonus()` berstatus `protected` agar cashback Gold 2% tidak bisa dipanggil langsung dari luar. Jika saldo kurang, stok habis, atau promo salah, sistem melempar turunan `DealershipException`."

### Slide 5: Pewarisan, Komposisi, dan Interface Segregation (Mustofa, 45 detik)
"Di Java, satu kelas hanya boleh punya satu induk. Karena itu, keenam kategori mobil mewarisi kelas abstrak `Vehicle`, lalu merakit komponen mesinnya melalui komposisi seperti `BatteryPack`, `CombustionEngine`, `DieselEngine`, dan `FuelCellStack`.

Agar interface tidak sekadar menjadi dekorasi, seluruh kontrak kapabilitas benar-benar dikonsumsi di kode produksi: `TestDriveGame` hanya bergantung pada `IDrivable`, kode promo `GREENEV` memeriksa kontrak `IZeroEmission` dan `IChargeable`, sedangkan struk pembelian serta kartu showroom mencetak info pengisian daya, bahan bakar, dan sertifikasi nol emisi secara polimorfis."

### Slide 6: Fitur 1, Showroom 30 Model CSV dan Strategi Sortir (Mustofa, 40 detik)
"Ini tangkapan layar asli halaman Showroom v3.1. `VehicleDatasetLoader` memuat 30 model dari `vehicles.csv` melalui Simple Factory `VehicleFactory`. Dropdown filter memakai objek `CatalogFilterOption` yang diisi otomatis dari enum `VehicleCategory`, menggantikan rantai `if-else` string. Sementara pengurutan memakai pola Strategy pada enum `VehicleSortStrategy` yang mengimplementasikan `Comparator<Vehicle>`. Untuk fitur berikutnya akan dilanjutkan oleh rekan saya, Reza."

### Slide 7: Fitur 2, Simulasi Test Drive 2D (Reza, 40 detik)
"Terima kasih, Mus. Fitur kedua adalah Simulasi Test Drive 2D pada 60 frame per detik. `TestDriveGame` tidak mengimpor kelas `Vehicle` sama sekali, melainkan hanya menerima kontrak `IDrivable` untuk membaca `DrivingProfile` berisi akselerasi, kecepatan puncak, warna bodi, dan mode HUD.

Di dalam arena, rintangan `TrafficCar` dan `CoinPickup` sama-sama mewarisi kelas abstrak `GameEntity`, tetapi reaksi tumbukannya pada `onCollide()` berbeda tanpa satu pun pengecekan `instanceof`. Setiap koin memberi bonus Rp 100.000 melalui `DealershipService`."

### Slide 8: Fitur 3, Checkout, Tier VIP, dan Kode Promo (Reza, 45 detik)
"Pada fitur Checkout, `CustomerFactory` menentukan tier secara otomatis dari saldo awal: Regular tanpa diskon, Silver dengan diskon 3%, dan Gold dengan diskon 8% ditambah cashback saldo 2%.

Saat membayar, sistem menyediakan overloading `buyVehicle(car)` tanpa promo dan `buyVehicle(car, promoCode)` dengan tiga kode promo pada rich enum `PromoCode`: `EEPIS10` untuk diskon 10% semua unit, `GREENEV` sebesar Rp 50 juta khusus kendaraan berkapabilitas `IZeroEmission` atau `IChargeable`, dan `VIP50JT` untuk harga minimal Rp 2 miliar. Pada tangkapan layar asli ini, pembelian Hyundai Ioniq 5 N memakai `GREENEV` langsung merinci lima baris harga hingga total Rp 1.203.300.000."

### Slide 9: Fitur 4 dan 5, Portofolio Pajak Polimorfis dan Servis (Reza, 45 detik)
"Setelah pelanggan membeli Hyundai Ioniq 5 N berjenis listrik dan Toyota GR Yaris berjenis bensin, halaman Portofolio menghitung estimasi pajak polimorfis sebesar Rp 158.500.000, yaitu 5% untuk EV ditambah 11% untuk bensin, bukan tarif rata 11%.

Di sebelah kanan, menu Servis Berkala menyesuaikan biaya dasar dan daftar inspeksi tiap jenis penggerak melalui `IServiceable`, mulai Rp 1,80 juta untuk EV, Rp 2,75 juta untuk Diesel, sampai Rp 5,50 juta untuk Supercar, dikalikan paket Standard, Premium, atau Full Diagnostic. Valuasi Trade-In juga berbeda per kategori lewat `ITradeable`."

### Slide 10: Admin, Observer Audit, dan Bukti Pengujian JUnit 5 (Reza, 45 detik)
"Pada akun kedua, yaitu `DealerAdmin` yang juga mewarisi `User`, staf dapat memantau katalog, menambah stok, dan menambahkan model baru. Tangkapan layar asli ini mencatat 30 model dengan 80 unit stok tersisa dari 82 unit awal setelah dua pembelian tadi, beserta total omzet Rp 2.071.320.000 yang otomatis dicatat Observer `AuditLogService` bersama log cashback Gold 2%.

Di sebelah kanan adalah hasil eksekusi `mvn clean test` pada JDK 21: seluruh 25 metode uji di tiga suite JUnit 5 lulus tanpa kegagalan, mencakup uji Dependency Inversion dengan repositori kustom, refleksi enkapsulasi garasi, simetri `equals()`, dan validasi galat CSV."

### Slide 11: Keterbatasan Arsitektur dan Rencana Pengembangan (Reza, 35 detik)
"Secara jujur, ada empat batasan teknis yang kami catat untuk pengembangan berikutnya. Pertama, penyimpanan masih berjalan di memori, tetapi karena `DealershipService` sudah bergantung pada `Repository<Vehicle>`, migrasi ke SQLite cukup menambah satu kelas repositori baru. Kedua, kalkulasi rupiah masih memakai `double` yang perlu diganti `BigDecimal` atau `long` untuk produksi. Ketiga, `PrimaryController` dapat dipecah menjadi sub-controller per halaman. Keempat, metadata warna UI di `VehicleCategory` dan `DrivingProfile` idealnya dipindahkan ke lapisan tampilan."

### Slide 12: Kesimpulan dan Ajakan Demo (Reza, 25 detik)
"Sebagai ringkasan, EEPIS Auto v3.1 telah menyelaraskan seluruh klaim OOP dengan implementasi aktual di kode dan membuktikannya lewat 25 uji otomatis JUnit 5. Sebelum membuka sesi diskusi dan masukan, izin kami menampilkan live demo aplikasi selama tiga menit."

---

## Bagian B: Koreografi Live Demo (Tepat 3 Menit)

**Persiapan sebelum maju (wajib):**
- Terminal 1 sudah terbuka di folder proyek, siap menjalankan `mvn clean javafx:run`.
- Terminal 2 sudah terbuka di folder proyek, siap menjalankan `mvn clean test`.
- Pastikan resolusi layar tidak memotong jendela 1200x720.

| Menit | Operator | Narator | Aksi Konkret di Layar | Poin OOP yang Ditunjukkan |
| :---: | :--- | :--- | :--- | :--- |
| 0:00 - 0:45 | Mustofa | Reza | Jalankan `mvn javafx:run` -> Login Pelanggan: Nama `Reza Ali`, Saldo `10000000000` -> Filter `Khusus Listrik (EV)` -> Sortir `Harga Termurah`. | `CustomerFactory` (Gold VVIP), `VehicleDatasetLoader` (30 CSV), `VehicleSortStrategy`. |
| 0:45 - 1:25 | Mustofa | Reza | Klik **Test Drive** pada `Hyundai Ioniq 5 N` -> main 10 detik, hindari 1 mobil, tekan `Esc` -> klik **Beli**, masukkan promo `INVALID` (tunjukkan toast tolak & total tidak basi), lalu ganti `GREENEV` -> klik **Terapkan** -> klik **Bayar Sekarang** -> tunjukkan Faktur (`Pengisian`, `Sertifikasi`). | `IDrivable`, `GameEntity`, `InvalidTransactionException`, overloading `buyVehicle()`, `IChargeable`/`IZeroEmission` di faktur. |
| 1:25 - 2:05 | Mustofa | Reza | Buka **Portofolio** (tunjukkan pajak 5% EV) -> buka **Servis**, pilih paket `Premium Care` -> klik **Bayar & Servis**. | `ITaxable`, `IServiceable`, `ServicePackage`, enkapsulasi `Garage`. |
| 2:05 - 3:00 | Reza | Mustofa | Klik **Ganti Akun** -> pilih **Staff / Admin** -> masuk -> tunjukkan stok berkurang dari 82 jadi 81 dan omzet tercatat -> klik `+1 Unit Stok` -> pindah Terminal 2 jalankan `mvn clean test` (tunjukkan `Tests run: 25, Failures: 0`). | `DealerAdmin` (`User` subclass), Observer `AuditLogService`, verifikasi otomatis JUnit 5. |

**Protokol Cadangan (Fallback):** Jika JavaFX gagal tampil di proyektor, jangan panik atau berlama-lama melakukan debug; langsung arahkan ke tangkapan layar asli pada Slide 6 sampai 10, lalu jalankan `mvn clean test` di terminal sebagai bukti kode berjalan.

---

## Bagian C: Bank 10 Pertanyaan Jebakan Penguji dan Jawaban Berbasis Kode

1. **Tanya: "Kalian menyebut `VehicleFactory` dan `CustomerFactory` sebagai Factory Pattern dan menyitasi Gamma dkk. (1994). Itu GoF Factory Method, Abstract Factory, atau cuma Simple Factory?"**
   - **Jawab:** "Keduanya secara teknis adalah **Simple Factory / Static Factory Method** sesuai Bloch (*Effective Java*, Item 1), bukan GoF Factory Method yang memakai pewarisan kelas kreator. Kami sudah meluruskan terminologi itu di Javadoc `VehicleFactory.java` dan Lampiran A, sedangkan rujukan Gamma dkk. kami pakai untuk Template Method, Strategy, Observer, dan Facade."

2. **Tanya: "Kalian bilang bebas `instanceof`, tapi coba cek seluruh kode kalian. Benar-benar nol?"**
   - **Jawab:** "Nol pada dispatch perilaku di `TestDriveGame` dan transaksi bisnis. Kami memakai `instanceof` secara sadar dan sah pada dua tempat: pemeriksaan kapabilitas interface (`IChargeable`, `IRefuelable`, `IZeroEmission`) di `PromoCode.GREENEV`, kartu showroom, dan `TransactionReceipt`, serta pada kontrak `equals()`."

3. **Tanya: "Coba buktikan garasi pelanggan tidak bisa dimutasi dari controller UI!"**
   - **Jawab:** "Di `Customer.java`, kami menghapus getter `getGarage()` dan hanya menyediakan metode baca seperti `getGarageVehicles()` yang mengembalikan `Collections.unmodifiableList`. Di `Garage.java`, metode `addVehicle()` dan `removeAt()` berstatus *package-private* sehingga hanya kelas di paket `eepisauto.model.user` yang dapat memanggilnya. Ini kami buktikan juga dengan uji refleksi di `CustomerAndTransactionTest`."

4. **Tanya: "Kenapa `applyBonus()` di `Customer` sebelumnya `public`? Apa risikonya?"**
   - **Jawab:** "Jika `public`, komponen luar bisa memanggil `goldCustomer.applyBonus(1_000_000_000)` untuk mencetak saldo cashback tanpa membeli mobil. Karena itu di v3.1 kami ubah menjadi `protected` agar hanya dipanggil dari dalam `final buyVehicle()`."

5. **Tanya: "Di mana bukti nyata Dependency Inversion di `DealershipService`?"**
   - **Jawab:** "Di `DealershipService.java` baris 33 dan 58, atribut penyimpanannya bertipe antarmuka `Repository<Vehicle>` dan disuntikkan lewat konstruktor `DealershipService(Repository<Vehicle>)`. Pembuktiannya ada di `ServiceAndPatternsTest.dependencyInversionAcceptsCustomRepositoryImplementation()` yang menyuntikkan repositori kustom tanpa menyentuh satu baris pun kode `DealershipService`."

6. **Tanya: "Kenapa `Supercar` mewarisi `GasCar`? Bagaimana jika ada supercar listrik atau hybrid seperti Ferrari 296 GTB PHEV di CSV kalian?"**
   - **Jawab:** "Itu memang trade-off desain yang kami akui jujur di Slide 11. `Supercar extends GasCar` kami buat untuk mendemonstrasikan pewarisan bertingkat (`Vehicle -> GasCar -> Supercar`), tetapi konsekuensinya mencampur sumbu penggerak dan segmen performa sehingga Ferrari 296 GTB masuk kategori `HYBRID`. Untuk versi produksi, segmen performa lebih tepat dijadikan komposisi atribut atau strategi terpisah."

7. **Tanya: "Kenapa `CombustionEngine.equals()` memakai `getClass() != o.getClass()` bukan `instanceof`?"**
   - **Jawab:** "Karena `CombustionEngine` memiliki subclass `DieselEngine` dengan field tambahan `torqueNm` dan `drivetrain`. Jika memakai `instanceof`, `ce.equals(de)` bisa bernilai `true` sementara `de.equals(ce)` bernilai `false`, melanggar aturan simetri `Object.equals()`. Kami memverifikasi simetri ini di `VehicleOopTest.combustionEngineAndDieselEngineEqualsIsSymmetric()`."

8. **Tanya: "Kenapa masih memakai `double` untuk rupiah? Bukankah rawan galat pembulatan?"**
   - **Jawab:** "Betul Pak/Bu, `double` memiliki risiko ketidakpresisian biner pada aritmetika persentase rupiah. Saat ini kami sudah menambah penjaga `Double.isFinite()` di `BankAccount`, `Vehicle`, dan `PaymentBreakdown` untuk mencegah `NaN`/`Infinity`, dan migrasi ke `BigDecimal` atau `long` rupiah menjadi prioritas pertama di Slide 11."

9. **Tanya: "Kalian bilang lapisan domain bebas JavaFX, tapi kenapa `VehicleCategory` punya nama kelas CSS dan `DrivingProfile` punya warna hex?"**
   - **Jawab:** "Secara dependensi kompilasi memang 0 impor `javafx.*`, sehingga seluruh domain bisa dikompilasi dan diuji tanpa JavaFX. Namun secara desain bersih, menyimpan string kelas CSS dan warna hex di model tetap merupakan kebocoran metadata presentasi. Itu kami catat di Slide 11 untuk dipindahkan ke kelas mapper di lapisan UI pada iterasi berikutnya."

10. **Tanya: "Bagaimana perhitungan omzet di `AuditLogService` jika pelanggan melakukan Trade-In atau mendapat cashback Gold 2%?"**
    - **Jawab:** "Setiap pembelian Gold kini memicu dua event Observer: `PURCHASE` dan `CASHBACK`. Di `AuditLogService`, kami memisahkan `getTotalDealershipRevenue()` (pendapatan kotor dari pembelian dan servis), `getTotalDealershipPayouts()` (pengeluaran trade-in, reward VIP, bonus test drive, dan cashback), serta `getNetDealershipRevenue()` sebagai pendapatan bersih."
