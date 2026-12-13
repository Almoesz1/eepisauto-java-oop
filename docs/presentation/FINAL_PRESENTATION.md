# Speaker Notes Storytelling — EEPIS Auto VIP Dealership v3.1 (22 Slide)

Alur presentasi disusun sebagai **cerita yang mengalir dari awal hingga demo**:
- **Pembicara 1 — Mustofa Barakbah (Slide 1 – 12):** Pembukaan, latar belakang masalah, gedung 4 lantai arsitektur, peta kekuatan OOP dalam bahasa sederhana, UML 2.5, serta **kenalan satu per satu dengan 6 karakter mobil**.
- **Pembicara 2 — Reza Ali Muhammad (Slide 13 – 22):** **Cerita User VIP & `DealerAdmin`**, brankas keamanan saldo & garasi, **Momen Ajaib Polimorfisme**, perjalanan aplikasi di 6 fitur nyata, hingga penutup & *live demo*.

---

### Bagian 1: Mustofa Barakbah (Slide 1 – Slide 12)

- **Slide 1 (Cover):**
  Selamat siang Bapak/Ibu dosen penguji. Saya Mustofa Barakbah bersama Reza Ali Muhammad dari Kelompok 3 mempersembahkan **EEPIS Auto VIP Dealership v3.1** berbasis Java 21 dan JavaFX 21. Hari ini kami akan bercerita bagaimana tiap karakter mobil dan pengguna bekerja harmonis lewat konsep OOP.

- **Slide 2 (Latar Belakang Masalah):**
  Ceritanya berawal dari empat masalah di dealer konvensional: aturan pajak dan servis enam jenis mobil memicu `if-else` bertumpuk, serta stok dan transaksi sering tak sinkron. Dari sisi pembeli, katalog teks terasa kaku dan rincian diskon maupun pajak kurang transparan.

- **Slide 3 (Solusi & Metrik Utama):**
  Untuk menjawabnya, kami mengembangkan ekosistem dealer yang jauh lebih lengkap dibanding UTS: jika di UTS jumlah mobil dan tipe/jenisnya masih lebih sedikit tanpa panel staf, kini di UAS tersedia 30 model CSV (82 unit stok), 6 tipe kendaraan (`EV`, `Gas`, `Hybrid`, `Diesel`, `Hydrogen`, `Supercar`), 8 modul terpadu, serta 2 peran aktif termasuk akun baru `DealerAdmin`. Semua aturan bisnis dikemas rapi dalam hierarki objek.

- **Slide 4 (Arsitektur 4 Lapis — Gedung Dealer 4 Lantai):**
  Bayangkan aplikasi kami seperti gedung dealer 4 lantai: lantai paling atas adalah Tampilan JavaFX yang mengurus tombol dan klik; di bawahnya lantai Simulasi Test Drive 60 FPS dan Pelayan yang mengambil data CSV; lalu lantai dasar adalah Otak Bisnis murni dalam Pure Java tanpa satu pun kode tampilan.

- **Slide 5 (Penerapan Konsep OOP & Design Patterns):**
  Di dalam gedung itu, enam pilar OOP bekerja seperti tokoh cerita: *Encapsulation* jadi brankas saldo dan garasi, *Inheritance* membentuk silsilah mobil dan user, *Composition* merakit mesin masing-masing, *Interface* jadi sertifikat kemampuan, *Polymorphism* membuat satu perintah menghasilkan aksi berbeda, dan empat *Design Pattern* jadi resep arsitekturnya.

- **Slide 6 (UML 2.5 Class Diagram):**
  Ini peta silsilah lengkapnya: di kiri keluarga besar `Vehicle` beserta komponen mesinnya, dan di kanan keluarga besar `User` beserta `BankAccount` dan `Garage`. Sekarang mari kita kenalan dengan keenam karakter mobil kami satu per satu.

- **Slide 7 (Tipe 1 — `ElectricCar`):**
  Kenalan pertama adalah `ElectricCar`, si listrik senyap bebas emisi. Ia lahir langsung dari induk `Vehicle`, membawa komponen `BatteryPack`, dan mengantongi dua sertifikat hijau: `IChargeable` dan `IZeroEmission`—sehingga pajaknya cuma 5%, servisnya hemat Rp 1,8 juta, dan torsinya instan saat Test Drive.

- **Slide 8 (Tipe 2 — `GasCar`):**
  Berikutnya adalah saudara kandungnya, `GasCar` yang bertenaga bensin sport. Ia sama-sama anak `Vehicle`, namun membawa `CombustionEngine` dan hanya mengantongi sertifikat `IRefuelable`—tidak dipaksa punya kontrak baterai—dengan PPN standar 11% dan servis Rp 2,5 juta.

- **Slide 9 (Tipe 3 — `Supercar`):**
  Nah, `Supercar` ini unik—dia cucu dari `Vehicle`! Melalui *Multi-Level Inheritance*, `Supercar` mewarisi `GasCar`, sehingga otomatis membawa mesin bensin dan `IRefuelable`, lalu ia menambahkan bakat sirkuitnya sendiri (`topSpeedKmh`, `0–100 km/jam`), pajak mewah 15%, serta `MODE TRACK`.

- **Slide 10 (Tipe 4 — `HybridCar`):**
  Bagaimana dengan mobil yang bisa dicas listrik sekaligus diisi bensin? Karena di Java satu kelas hanya boleh punya satu induk, `HybridCar` tetap turun dari `Vehicle` lalu menggabungkan dua interface sekaligus (`IChargeable` & `IRefuelable`) sambil merakit `BatteryPack` dan `CombustionEngine`, sehingga pajaknya 8% dan lolos promo `GREENEV`.

- **Slide 11 (Tipe 5 — `DieselCar`):**
  Karakter kelima adalah SUV tangguh `DieselCar` yang merakit `DieselEngine` (turunan `CombustionEngine` bertorsi besar dan 4WD). Di sini kami memakai *Covariant Return Type*: saat ditanya mesinnya lewat `getCombustionEngine()`, ia langsung mengembalikan tipe spesifik `DieselEngine` tanpa perlu *casting*.

- **Slide 12 (Tipe 6 — `HydrogenCar`):**
  Terakhir ada `HydrogenCar` yang bertenaga fuel-cell hidrogen dan hanya membuang uap air H2O. Ini bukti nyata *Interface Segregation*: ia cukup mengimplementasikan `IZeroEmission` saja—tanpa colokan listrik maupun tangki bensin—membawa `FuelCellStack`, dan mendapat insentif pajak terendah 3%. Sekarang giliran Reza bercerita tentang penggunanya!

---

### Bagian 2: Reza Ali Muhammad (Slide 13 – Slide 22)

- **Slide 13 (Hierarki Pengguna — Alur Cerita `User` → VIP / `DealerAdmin`):**
  Terima kasih, Mus. Sekarang bayangkan seseorang baru login ke EEPIS Auto. Sistem mengenalinya dulu dari induk `User`. Jika ia pembeli, `CustomerFactory` langsung mengecek saldo awalnya: di bawah Rp 1 miliar ia masuk skenario 1 (`RegularCustomer`, belum ada diskon tier); tembus Rp 1 miliar ia naik ke `SilverCustomer` dengan diskon 3%; dan kalau saldonya Rp 3 miliar ke atas—ternyata dia tamu VIP (`GoldCustomer`)—yang langsung menurunkan diskon 8%, cashback instan 2% lewat `applyBonus()`, asuransi All-Risk 3 tahun, dan reward Rp 50 juta! Sedangkan kalau yang login staf dealer, ia tidak masuk jalur `Customer`, melainkan ke `DealerAdmin` yang mewarisi `id` dan `name` dari `User` untuk mengelola restock dan tambah unit baru.

- **Slide 14 (Keamanan Data — Brankas VIP & Alur Belanja Terkunci):**
  Begitu sang pembeli resmi menjadi VIP, uang dan mobil koleksinya langsung diamankan. Saldonya dikunci `private` di dalam brankas `BankAccount`, dan mobil yang dibeli masuk ke kubah `Garage` yang hanya mengembalikan daftar *read-only* (`unmodifiableList`) sehingga tidak bisa dimanipulasi dari UI. Saat ia checkout, alur `buyVehicle()` dikunci `final`—saldonya dipotong dulu, stok dikurangi, mobil diparkir ke garasi, barulah cashback 2% (`protected applyBonus()`) dicairkan. Urutannya tidak bisa dilompati atau dipanggil liar dari luar.

- **Slide 15 (Momen Ajaib OOP — Polimorfisme):**
  Lalu di mana letak *Polymorphism*-nya? Ada di satu prinsip sederhana: **satu perintah sama, reaksi berbeda di tiap objek**. Di Test Drive cukup panggil `getDrivingProfile()`, di Pajak dan Reward cukup panggil `calculateTax()` dan `claimDailyReward()`, dan di Checkout cukup satu nama pintu `buyVehicle()` (*Overloading*)—nol `instanceof`!

- **Slide 16 (Fitur 1 — Showroom & Bounded Generics):**
  Sekarang mari lihat perjalanannya langsung di aplikasi. User mulai menjelajah Showroom berisi 30 model (82 unit) dari CSV yang dijaga `VehicleInventory<T extends Vehicle>` dan diurutkan secara modular lewat `VehicleSortStrategy`.

- **Slide 17 (Fitur 2 — Test Drive 2D):**
  Sebelum membeli, user mencoba Test Drive 2D 60 FPS. `TestDriveGame` hanya berbicara dengan kontrak `IDrivable`, sementara rintangan `TrafficCar` dan `CoinPickup` bereaksi lewat `GameEntity.onCollide()`—tiap koin langsung menambah saldo Rp 100.000.

- **Slide 18 (Fitur 3 — Checkout, Promo & Custom Exception):**
  Saat mantap membeli, modal Checkout menggabungkan diskon tier VIP dan validasi `PromoCode`—misalnya `GREENEV` mengecek sertifikat `IZeroEmission` / `IChargeable`—serta menjaga error lewat tiga custom exception jika stok habis atau saldo kurang.

- **Slide 19 (Fitur 4 — Portofolio Garasi & Pajak Polimorfis):**
  Begitu transaksi sukses, mobil masuk ke garasi terlindungi dan halaman Portofolio langsung menghitung estimasi pajak gabungan lintas jenis mobil melalui kontrak `ITaxable`.

- **Slide 20 (Fitur 5 — Servis Berkala & Trade-In):**
  Di halaman Servis dan Trade-In, kontrak dipisah tegas antara `IServiceable` dan `ITradeable`, sehingga checklist servis otomatis membaca komponen nyata seperti `BatteryPack` atau `DieselEngine`.

- **Slide 21 (Fitur 6 & 7 — Giliran `DealerAdmin` & Audit):**
  Sementara di ruang staf, `DealerAdmin` melihat stok berkurang secara *real-time*, omzet dan faktur `INV-2026-xxxx` tercatat oleh Observer `AuditLogService`, serta dapat menambah model baru lewat `VehicleFactory`.

- **Slide 22 (Penutup & Live Demo):**
  Demikian cerita lengkap **EEPIS Auto VIP Dealership v3.1** dari keluarga `Vehicle`, aktor `User` VIP, hingga enam fitur terpadunya. Terima kasih, kode sumber tersedia di `github.com/Almoesz1/eepisauto-java-oop`, dan izin kami lanjutkan ke sesi *live demo* serta tanya jawab.
