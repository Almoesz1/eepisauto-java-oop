# Kerangka & Materi Presentasi Akademik: EEPIS Auto VIP Dealership v3.1

**Standar Struktur:** Academic Presentations Skill (*Structured Argument Mode — Situation / Complication / Resolution*)  
**Target Durasi:** 13–15 Menit (13 Slide Utama + 1 Slide Referensi + 3 Slide Appendix Q&A)  
**Target Desain Slide (Standar Akademik):** Widescreen 16:9, latar putih bersih (kecuali Cover & Kesimpulan bernuansa dark navy `#1F4E79`), aksen biru `#2E75B6`, font tunggal sans-serif (Arial/Calibri), judul aksi 24–28 pt bold, isi maksimal ~40 kata per slide minimal 20 pt, 1 visual/exhibit per slide di sisi kiri dengan poin interpretasi di sisi kanan.

---

## 1. Ghost Deck Test (Uji Alur Argumen Lewat Judul Aksi Saja)

> *Sesuai standar `academic-pptx`, membaca seluruh **Action Title** di bawah ini secara berurutan harus sudah membentuk satu cerita utuh dari konteks produk, masalah desain, penerapan setiap pilar OOP, hingga verifikasi.*

1. **[Cover]** Penerapan Arsitektur Object-Oriented Programming (OOP) pada Aplikasi EEPIS Auto VIP Dealership v3.1
2. **[Konteks Produk]** EEPIS Auto VIP Dealership v3.1 menyatukan katalog 30 mobil, transaksi VIP, purna jual, admin dealer, dan simulasi Test Drive 60 FPS dalam satu platform desktop JavaFX.
3. **[Pertanyaan Desain]** Bagaimana merancang sistem dealer multi-kendaraan yang aman secara finansial dan mudah ditambah jenis mobil baru tanpa mengubah kode inti?
4. **[Arsitektur & Class/Object]** Pemisahan 9 sub-package MVC dan pemuatan dataset CSV 30 mobil membuat logika bisnis 100% terpisah dari tampilan JavaFX.
5. **[Pilar 1: Encapsulation]** Enkapsulasi ketat pada `BankAccount`, `Garage`, dan `Vehicle` mencegah saldo negatif, manipulasi garasi, dan transaksi saat stok kosong.
6. **[Pilar 2A: Abstraction / Abstract Class]** Empat abstract class (`User`, `Customer`, `Vehicle`, `GameEntity`) menyimpan atribut dan alur inti bersama sambil mencegah pembuatan objek mentah.
7. **[Pilar 2B: Interface & Multiple Implementation]** Tujuh interface domain terpisah dan interface arsitektur memungkinkan `HybridCar` menggabungkan banyak kapabilitas sekaligus tanpa pewarisan ganda.
8. **[Pilar 3: Inheritance & Composition]** Pewarisan bertingkat (`User` dan `Vehicle`) yang dipadukan dengan komposisi mesin/baterai memangkas duplikasi kode sekaligus menjaga struktur tetap realistis.
9. **[Pilar 4: Runtime Polymorphism]** Dynamic Dispatch menghilangkan 100% pengecekan `instanceof` di UI dan game engine sehingga pajak, servis, reward VIP, dan fisika Test Drive berjalan otomatis.
10. **[Compile-Time Polymorphism & Enums]** Method Overloading dan Rich Enum memungkinkan satu alur pembelian atau servis mendukung banyak variasi input seperti kode promo dan paket perawatan.
11. **[Design Patterns, Generics & Pengujian]** Empat Design Pattern, Bounded Generics, dan 3 suite JUnit 5 menjaga kode tetap rapi, mudah diuji, dan siap dikembangkan.
12. **[Diskusi & Keterbatasan]** Arsitektur OOP sudah kokoh di sisi logika, namun penyimpanan in-memory dan simulasi pembayaran lokal masih menjadi ruang pengembangan berikutnya.
13. **[Kesimpulan — Tetap Tampil Saat Q&A]** Arsitektur OOP murni terbukti membuat EEPIS Auto v3.1 aman, modular, bebas `instanceof`, dan siap diskalakan hingga 6 tipe kendaraan.

---

## 2. Peta Lengkap Slide-by-Slide (Outline + Exhibit + Materi + Panduan Bicara)

---

### SLIDE 1 — Title Slide (Cover)
* **Tipe Slide:** Cover (Latar Dark Navy `#1F4E79`, teks putih, tanpa ikon/gambar dekoratif).
* **Judul Utama (Statement-Framed):**  
  *Membangun Sistem Dealer Otomotif Multi-Kendaraan yang Aman dan Mudah Diperluas Melalui Arsitektur Object-Oriented Programming (OOP)*
* **Subjudul:** Studi Kasus Implementasi: **EEPIS Auto VIP Dealership v3.1** (Java 11 & JavaFX 21)
* **Identitas:** Mustofa Barakbah (3125600065) & Reza Ali Muhammad (3125600061) — 1 D4 IT C, Teknik Informatika, Politeknik Elektronika Negeri Surabaya (PENS)
* **Catatan Presenter (Santai & Lugas):**  
  "Selamat pagi/siang Bapak/Ibu Dosen dan teman-teman. Kami dari Kelompok 3 akan memaparkan bagaimana seluruh prinsip Object-Oriented Programming kami terapkan secara nyata di aplikasi desktop **EEPIS Auto VIP Dealership v3.1**."

---

### SLIDE 2 — Konteks Produk, Tujuan, & Fitur Utama (Motivation / Situation)
* **Action Title:** EEPIS Auto VIP Dealership v3.1 menyatukan katalog 30 mobil, transaksi VIP, purna jual, admin dealer, dan Test Drive 60 FPS dalam satu platform.
* **Exhibit (Kiri):** Diagram ringkas 8 modul aplikasi yang terhubung ke 2 peran pengguna (`Pelanggan VIP` vs `Dealer Admin`).
  * *Anotasi "So What":* **"1 aplikasi desktop, 2 peran pengguna, 6 tipe mobil, 30 unit nyata dari dataset CSV."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Nama & Tujuan:** Simulasi platform dealer mobil modern berbasis JavaFX untuk mengelola jual-beli, aset garasi, dan operasional stok secara terukur.
  * **Fitur Pelanggan:** Showroom + sort/filter, Test Drive 2D, Portofolio & grafik, Servis berkala, Pajak, Trade-In, Riwayat, VIP Lounge.
  * **Fitur Admin:** Restock unit, tambah mobil baru, dan pantau omzet dealer.
* **Sitasi / Sumber Kode:** `App.java`, `primary.fxml`, `src/main/resources/data/vehicles.csv`
* **Penjelasan Presenter (Simpel & Mudah Dicerna):**  
  "Jadi secara sederhana, **EEPIS Auto VIP Dealership** ini adalah aplikasi manajemen dealer mobil modern. Tujuannya bukan cuma menampilkan daftar mobil, tapi menyimulasikan alur bisnis dealer secara utuh: mulai dari pelanggan memilih 30 mobil nyata (dari BYD Dolphin sampai Lamborghini Huracán), mencoba langsung lewat mini-game Test Drive 60 FPS, membeli dengan diskon tier VIP atau kode promo, mengurus servis & pajak, sampai menjual kembali mobilnya lewat Trade-In. Di sisi lain, ada juga mode Staff Admin untuk menambah stok dan mendaftarkan unit baru."

---

### SLIDE 3 — Pertanyaan Desain & Masalah yang Diselesaikan (Complication → Design Question)
* **Action Title:** Bagaimana merancang sistem dealer multi-kendaraan yang aman secara finansial dan mudah ditambah jenis mobil baru tanpa membongkar kode lama?
* **Exhibit (Tengah — Callout Box Akademik):**  
  > **Pertanyaan Inti Desain:**  
  > *"Bagaimana menyusun arsitektur kode agar aturan pajak, servis, depresiasi, dan fisika berkendara dari 6 jenis mobil yang sangat berbeda tetap konsisten, saldo pelanggan tidak bisa dibobol, dan penambahan mobil baru tidak memicu rantai `if-else`?"*
* **Poin Kontribusi (Bawah, ~30 kata):**
  * **Masalah kode prosedural:** Field saldo terbuka rawan negatif; tiap tipe mobil baru memaksa edit `if-else` di UI dan game.
  * **Solusi OOP v3.1:** Enkapsulasi ketat + polimorfisme murni + 4 Design Pattern di atas arsitektur MVC 9 package.
* **Penjelasan Presenter:**  
  "Kenapa aplikasi ini tidak cukup dibuat pakai `if-else` biasa? Bayangkan di dunia nyata: mobil listrik pajaknya 5% dan tidak perlu ganti oli, mobil hidrogen pajaknya 3%, sedangkan supercar pajaknya 15% dan biaya servisnya jauh lebih mahal. Kalau semua aturan itu ditaruh di satu controller pakai `if-else`, begitu ada tipe mobil baru, kita harus bongkar banyak file. Pertanyaan inilah yang menjadi dasar penerapan seluruh pilar OOP di kode kami."

---

### SLIDE 4 — Arsitektur Sistem & Pemetaan Class/Object (Methods / Architecture)
* **Action Title:** Pemisahan 9 sub-package MVC dan pemuatan dataset CSV 30 mobil membuat logika bisnis 100% terpisah dari tampilan JavaFX.
* **Exhibit (Kiri):** Diagram blok 4 lapis package di `src/main/java/eepisauto/`:
  1. **Domain & Kontrak (Murni Java, 0 import JavaFX):** `contract/`, `exception/`, `model.vehicle/`, `model.user/`, `model.finance/`
  2. **Service & Dataset Loader:** `service/` (`DealershipService`, `VehicleDatasetLoader` ← `data/vehicles.csv`)
  3. **Game Engine:** `game/` (`TestDriveGame`, `GameEntity`)
  4. **UI / Presentation:** `controller/PrimaryController` ↔ `primary.fxml` + `main.css`
  * *Anotasi "So What":* **"Domain Model 0% tergantung JavaFX → bisa langsung diuji otomatis lewat JUnit 5."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Class vs Object:** Blueprint ada di `model/*` (48 tipe utama); objek nyata diciptakan saat runtime lewat `CustomerFactory` & `VehicleFactory`.
  * **Dataset Nyata:** `VehicleDatasetLoader.loadDefaultDataset()` membaca 30 mobil dari `vehicles.csv` menjadi objek konkret.
  * **Modularitas JPMS:** Seluruh package diekspor rapi di `module-info.java`.
* **Sitasi / Sumber Kode:** `module-info.java`, `service/VehicleDatasetLoader.java`, `service/DealershipService.java`, `controller/PrimaryController.java`
* **Penjelasan Presenter:**  
  "Sebelum masuk ke tiap pilar, ini peta besar proyek kami. Kami membagi kode menjadi **9 sub-package** dengan pola MVC. Bagian terpentingnya: seluruh package `model`, `contract`, `exception`, dan `service` sama sekali tidak mengimpor JavaFX. Saat aplikasi dibuka, `App.java` memuat `primary.fxml`, lalu `DealershipService` memanggil `VehicleDatasetLoader` untuk membaca 30 baris data mobil di `vehicles.csv` dan mengubahnya menjadi objek-objek Java lewat `VehicleFactory`. Jadi `PrimaryController` tugasnya tipis saja: meneruskan klik tombol ke `DealershipService`."

---

### SLIDE 5 — Pilar 1: Encapsulation & Data Integrity
* **Action Title:** Enkapsulasi ketat pada `BankAccount`, `Garage`, dan `Vehicle` mencegah saldo negatif, manipulasi garasi, dan transaksi saat stok habis.
* **Exhibit (Kiri):** Potongan diagram/kode singkat gerbang validasi:
  ```java
  // BankAccount.java — saldo private, wajib lewat withdraw()
  public void withdraw(double amount) throws DealershipException {
      if (amount <= 0) throw new InvalidTransactionException(...);
      if (this.balance < amount)
          throw new InsufficientBalanceException(amount, this.balance);
      this.balance -= amount;
  }
  ```
  * *Anotasi "So What":* **"`PrimaryController` tidak bisa lagi mengubah saldo atau stok secara langsung."**
* **Poin Teks di Slide (Kanan, ~40 kata):**
  * **Data Hiding:** Seluruh atribut di `Customer`, `Vehicle`, `BankAccount`, dan `Garage` berstatus `private`.
  * **Defensive Collection:** `Garage.getVehicles()` mengembalikan `Collections.unmodifiableList(...)` agar daftar mobil tidak bisa disusupi dari luar.
  * **Validasi Terukur:** Pelanggaran melempar `InsufficientBalanceException`, `OutOfStockException`, atau `InvalidTransactionException`.
* **Sitasi / Sumber Kode:** `model/finance/BankAccount.java`, `model/user/Garage.java`, `model/vehicle/Vehicle.java`, `exception/DealershipException.java`
* **Penjelasan Presenter:**  
  "Pilar pertama adalah **Encapsulation** atau membungkus data agar aman. Di versi awal dulu, saldo dan garasi masih bisa diubah langsung dari controller. Sekarang, semua variabel kami kunci `private`. Saldo ditaruh di dalam class khusus `BankAccount` yang hanya bisa berubah lewat `deposit()` dan `withdraw()`. Begitu juga garasi dibungkus di class `Garage`: saat UI meminta daftar mobil lewat `getGarageVehicles()`, yang diberikan adalah daftar *read-only* (`unmodifiableList`). Kalau saldo kurang atau stok habis, sistem tidak crash, tapi melempar exception khusus turunan `DealershipException` dan memunculkan notifikasi toast di layar."

---

### SLIDE 6 — Pilar 2A: Abstraction (Abstract Class & Kapan Memakainya)
* **Action Title:** Empat abstract class (`User`, `Customer`, `Vehicle`, `GameEntity`) menyimpan atribut dan alur inti bersama sambil mencegah pembuatan objek mentah.
* **Exhibit (Kiri):** Tabel perbandingan singkat **Abstract Class vs Interface** di EEPIS Auto:
  | Aspek | Abstract Class (`Vehicle`, `Customer`, `User`, `GameEntity`) | Interface (`ITaxable`, `IChargeable`, `Repository<T>`, dll.) |
  | :--- | :--- | :--- |
  | **Hubungan** | *"Is-A"* (identitas inti: `ElectricCar` adalah `Vehicle`) | *"Can-Do"* (kapabilitas: `HybridCar` bisa dicharge & diisi bensin) |
  | **Menyimpan State?** | Ya (`price`, `stock`, `BankAccount`, `Garage`) | Tidak (hanya kontrak method + `default`/`static` helper) |
  | **Jumlah per Class** | Maksimal 1 (`extends` tunggal) | Boleh banyak (`implements` jamak) |
  * *Anotasi "So What":* **"Kita pakai `abstract class` saat ada state & alur bersama; pakai `interface` saat mendefinisikan kemampuan terpisah."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Mencegah Objek Mentah:** Mustahil menulis `new Vehicle()` atau `new Customer()` — objek wajib konkret (`ElectricCar`, `GoldCustomer`, dll.).
  * **Kerangka Method Abstrak:** `Vehicle.getSpecs()`, `Customer.calculateDiscount()`, dan `GameEntity.onCollide()` wajib diisi subclass.
* **Sitasi / Sumber Kode:** `model/vehicle/Vehicle.java`, `model/user/User.java`, `model/user/Customer.java`, `game/GameEntity.java`
* **Penjelasan Presenter (Simpel & Lugas):**  
  "Pilar kedua adalah **Abstraction**, dan di proyek ini kami membedakan dengan tegas kapan memakai **Abstract Class** dan kapan memakai **Interface**. Untuk entitas yang punya identitas inti dan data bersama—seperti `Vehicle` yang punya `brand`, `price`, `stock`, atau `Customer` yang punya `BankAccount` dan `Garage`—kami pakai `abstract class`. Tujuannya dua: pertama, mencegah seseorang membuat objek 'mobil umum' yang tidak jelas jenisnya; kedua, mewajibkan setiap turunan mengisi method abstraknya seperti `getSpecs()` dan `calculateDiscount()`."

---

### SLIDE 7 — Pilar 2B: Interface & Multiple Implementation (Kontrak Perilaku)
* **Action Title:** Tujuh interface domain terpisah dan interface arsitektur memungkinkan `HybridCar` menggabungkan banyak kapabilitas sekaligus tanpa pewarisan ganda.
* **Exhibit (Kiri):** Matriks implementasi 7 interface domain (`eepisauto.contract`):
  | Class | `ITaxable`, `IServiceable`, `ITradeable`, `IDrivable` | `IChargeable` | `IRefuelable` | `IZeroEmission` |
  | :--- | :---: | :---: | :---: | :---: |
  | `ElectricCar` | ✓ (via `Vehicle`) | ✓ | — | ✓ |
  | `GasCar` / `DieselCar` / `Supercar` | ✓ (via `Vehicle`) | — | ✓ | — |
  | **`HybridCar`** | ✓ (via `Vehicle`) | **✓** | **✓** | — |
  | **`HydrogenCar`** | ✓ (via `Vehicle`) | — | — | **✓** |
  * *Anotasi "So What":* **"`HybridCar` mengimplementasikan `IChargeable` + `IRefuelable` sekaligus (Multiple Inheritance via Interface)."**
* **Poin Teks di Slide (Kanan, ~40 kata):**
  * **Interface Segregation:** Kontrak dipecah jadi 7 interface kecil di `eepisauto.contract` agar kelas tidak dipaksa mengimplementasi method yang tak relevan.
  * **`default` & `static` Method:** `ITaxable.calculateTax()`, `ITaxable.formatRate()`, dan `IServiceable.calculateServiceCost()` mengurangi duplikasi.
  * **Interface Arsitektur & Java:** `Repository<T>`, `@FunctionalInterface DealershipEventListener`, `Comparable<Vehicle>`, & `Comparator<Vehicle>`.
* **Sitasi / Sumber Kode:** `contract/ITaxable.java`, `contract/IChargeable.java`, `contract/IRefuelable.java`, `contract/IZeroEmission.java`, `service/Repository.java`, `service/DealershipEventListener.java`
* **Penjelasan Presenter (Simpel & Lugas):**  
  "Lalu bagaimana kalau satu objek butuh beberapa kemampuan sekaligus, padahal Java hanya mengizinkan `extends` satu kelas? Jawabannya adalah **Interface**. Kami memecah kemampuan kendaraan menjadi 7 interface kecil di package `eepisauto.contract`—ini penerapan *Interface Segregation Principle*. Misalnya `ElectricCar` tidak perlu tahu soal pengisian bensin, sedangkan `HybridCar` bisa mengimplementasikan `IChargeable` dan `IRefuelable` sekaligus. Selain itu, interface kami juga memakai `default` dan `static` method (seperti `ITaxable.formatRate()`), plus di lapisan service kami memakai interface generik `Repository<T>`, `@FunctionalInterface DealershipEventListener`, dan `Comparable<Vehicle>` untuk pengurutan showroom."

---

### SLIDE 8 — Pilar 3: Inheritance (Multi-Level) & Object Composition
* **Action Title:** Pewarisan bertingkat (`User` dan `Vehicle`) yang dipadukan dengan komposisi komponen menjaga struktur kode realistis tanpa duplikasi.
* **Exhibit (Kiri):** Diagram ringkas 2 pohon Inheritance + panah Composition (`*--`):
  * **Hierarki User:** `User` → `Customer` → `{RegularCustomer, SilverCustomer, GoldCustomer}` **dan** `User` → `DealerAdmin`
  * **Hierarki Vehicle:** `Vehicle` → `{ElectricCar, HybridCar, DieselCar, HydrogenCar, GasCar → Supercar}`
  * **Composition ("Has-A"):** `Customer` *memiliki* `BankAccount` & `Garage`; `Vehicle` *memiliki* `DrivingProfile` + `BatteryPack` / `CombustionEngine` / `DieselEngine` / `FuelCellStack`.
  * *Anotasi "So What":* **"Multi-level inheritance aktif di dua cabang (`User→Customer→Gold` & `Vehicle→GasCar→Supercar`)."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Reusability:** Atribut dasar (`id`, `name`, `brand`, `price`, `stock`) cukup ditulis sekali di superclass.
  * **Cabang Kedua `User`:** `DealerAdmin` mewarisi `User` untuk wewenang `restockVehicle()`.
  * **Covariant & LSP:** `DieselEngine extends CombustionEngine` dikembalikan langsung oleh `DieselCar.getCombustionEngine()`.
* **Sitasi / Sumber Kode:** `model/user/DealerAdmin.java`, `model/vehicle/Supercar.java`, `model/vehicle/DieselCar.java`, `model/vehicle/DieselEngine.java`, `model/vehicle/FuelCellStack.java`
* **Penjelasan Presenter:**  
  "Pilar ketiga adalah **Inheritance** dan **Composition**. Di sisi pengguna, `User` sekarang punya dua cabang nyata: `Customer` (yang turun lagi ke Regular, Silver, Gold) dan `DealerAdmin` untuk staf dealer. Di sisi mobil, kami juga menerapkan pewarisan bertingkat: `Supercar` mewarisi `GasCar` yang mewarisi `Vehicle`, sehingga mewarisi mesin bensin sekaligus menambah atribut `topSpeedKmh` dan `zeroToHundredSec`. Lalu untuk komponen fisiknya, kami pakai **Composition**: pelanggan *punya* `BankAccount` dan `Garage`, sedangkan mobil *punya* `BatteryPack`, `CombustionEngine`, atau `FuelCellStack`. Khusus `DieselCar`, mesin `DieselEngine`-nya merupakan turunan `CombustionEngine`—ini contoh langsung Liskov Substitution dan Covariant Return Type."

---

### SLIDE 9 — Pilar 4: Runtime Polymorphism (Dynamic Dispatch, Nol `instanceof`)
* **Action Title:** Dynamic Dispatch menghilangkan 100% pengecekan `instanceof` di UI dan game engine sehingga aturan tiap mobil dan tier berjalan otomatis.
* **Exhibit (Kiri):** Grafik batang perbandingan tarif pajak (`getTaxRate()`) & biaya servis dasar (`calculateBaseServiceCost()`) dari 6 tipe mobil yang dipanggil lewat satu tipe `Vehicle`:
  * **Pajak (`ITaxable`):** Hidrogen **3%** · EV **5%** · Hybrid **8%** · Bensin/Diesel **11%** · Supercar **15%**
  * **Servis (`IServiceable`):** EV **1,8 Jt** · Hidrogen **2,2 Jt** · Bensin **2,5 Jt** · Diesel **2,75 Jt** · Hybrid **2,9 Jt** · Supercar **5,5 Jt**
  * *Anotasi "So What":* **"0 baris `instanceof` di `PrimaryController.java` & `TestDriveGame.java` — tambah 3 mobil baru, game engine tidak diubah 1 baris pun."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Kendaraan:** Satu panggilan `v.calculateTax()`, `v.getServiceChecklist()`, dan `v.getDrivingProfile()` menghasilkan perilaku unik sesuai kelas aslinya.
  * **Pelanggan:** `customer.claimDailyReward()` otomatis memberi 1 Jt / 10 Jt / 50 Jt sesuai tier.
  * **Mini-Game:** `GameEntity.onCollide()` membedakan `TrafficCar` vs `CoinPickup` secara polimorfis.
* **Sitasi / Sumber Kode:** `controller/PrimaryController.java`, `game/TestDriveGame.java`, `game/GameEntity.java`, `model/user/Customer.java`
* **Penjelasan Presenter:**  
  "Inilah bagian yang paling terasa manfaatnya: **Runtime Polymorphism**. Coba bayangkan, saat kami menambahkan `DieselCar`, `HydrogenCar`, dan `Supercar`, kami **tidak mengubah satu baris pun** di `TestDriveGame.java`! Kenapa? Karena game cukup meminta `car.getDrivingProfile()` untuk tahu akselerasi, top speed, dan warna mobilnya. Begitu juga di halaman Pajak, Servis, Trade-In, dan VIP Lounge: `PrimaryController` tinggal memanggil method milik `Vehicle` atau `Customer`, dan Java otomatis memilih implementasi yang tepat saat program berjalan—tanpa satu pun `instanceof`."

---

### SLIDE 10 — Compile-Time Polymorphism (Method Overloading) & Rich Enums
* **Action Title:** Method Overloading dan Rich Enum memungkinkan satu alur transaksi menangani pembelian dengan promo maupun servis multi-paket secara bersih.
* **Exhibit (Kiri):** Pasangan method *overload* utama di `Customer.java` & `DealershipService.java`:
  ```java
  // Pembelian biasa vs dengan kode promo (EEPIS10 / GREENEV / VIP50JT)
  public final Transaction buyVehicle(Vehicle vehicle)
  public final Transaction buyVehicle(Vehicle vehicle, String promoCode)

  // Servis standar vs paket kustom (STANDARD / PREMIUM / FULL_DIAGNOSTIC)
  public Transaction serviceVehicle(Vehicle vehicle)
  public Transaction serviceVehicle(Vehicle vehicle, ServicePackage pkg)
  ```
  * *Anotasi "So What":* **"`PromoCode.GREENEV` otomatis menolak mobil Bensin/Diesel/Supercar via `InvalidTransactionException`."**
* **Poin Teks di Slide (Kanan, ~36 kata):**
  * **Method & Constructor Overloading:** Juga diterapkan pada `Vehicle.calculateTax()`, `Customer.tradeInVehicle()`, dan `Transaction(...)`.
  * **Rich Enum (Tanpa Magic String):** `PromoCode`, `ServicePackage`, `VehicleCategory`, dan `TransactionType` menyimpan data sekaligus logika perilakunya sendiri.
* **Sitasi / Sumber Kode:** `model/user/Customer.java`, `model/finance/PromoCode.java`, `model/finance/ServicePackage.java`, `model/vehicle/VehicleCategory.java`
* **Penjelasan Presenter:**  
  "Selain polymorphism saat runtime, kami juga menerapkan **Compile-Time Polymorphism** lewat **Method Overloading** dan **Constructor Overloading**. Saat pelanggan beli mobil di modal Checkout: kalau kolom kode promo dikosongkan, sistem memanggil `buyVehicle(car)`. Kalau diisi kode seperti `GREENEV` atau `EEPIS10`, sistem memanggil `buyVehicle(car, promoCode)`. Aturan diskonnya sendiri tidak ditulis pakai `if-else` string biasa, melainkan ditaruh langsung di dalam **Rich Enum** `PromoCode` dan `ServicePackage`."

---

### SLIDE 11 — Design Patterns, Generics, & Pengujian Otomatis
* **Action Title:** Empat Design Pattern, Bounded Generics, dan 3 suite JUnit 5 memastikan arsitektur mudah dirawat dan terverifikasi secara otomatis.
* **Exhibit (Kiri):** Tabel ringkas 5 konsep lanjutan + lokasi implementasi:
  | Konsep / Pola | File di Workspace | Fungsi Praktis di Aplikasi |
  | :--- | :--- | :--- |
  | **Factory Pattern** | `CustomerFactory`, `VehicleFactory` | Buat tier pelanggan & 6 tipe mobil tanpa `if` di UI |
  | **Template Method** | `final Customer.buyVehicle()` | Kunci urutan transaksi atomik, delegasi diskon/bonus |
  | **Observer Pattern** | `DealershipEventListener`, `AuditLogService` | Catat riwayat, faktur `INV-2026-xxxx`, & omzet otomatis |
  | **Strategy Pattern** | `VehicleSortStrategy` (`Comparator`) | Urutkan showroom (harga, merek, stok) secara dinamis |
  | **Bounded Generics** | `VehicleInventory<T extends Vehicle>` | Filter & query katalog aman secara tipe |
  * *Anotasi "So What":* **"3 suite JUnit 5 (`VehicleOopTest`, `CustomerAndTransactionTest`, `ServiceAndPatternsTest`) memverifikasi semua kontrak."**
* **Poin Teks di Slide (Kanan, ~34 kata):**
  * **Static Members & Immutability:** Nomor faktur unik otomatis di `Transaction.SEQUENCE`, plus objek imutabel `PaymentBreakdown`.
  * **Verifikasi Otomatis:** Unit test menguji enkapsulasi, semua 3 custom exception, dataset 30 mobil, dan seluruh Design Pattern.
* **Sitasi / Sumber Kode:** `service/*`, `model/finance/Transaction.java`, `src/test/java/eepisauto/*.java`
* **Penjelasan Presenter:**  
  "Supaya kode tidak sekadar berjalan tapi juga memenuhi standar rekayasa perangkat lunak, kami memakai 4 Design Pattern klasik: **Factory** untuk membuat objek, **Template Method** (`final buyVehicle`) untuk mengunci alur pembayaran agar tidak bisa dirusak subclass, **Observer** (`AuditLogService`) yang otomatis mencatat setiap transaksi ke Riwayat dan menghitung omzet dealer, serta **Strategy** (`VehicleSortStrategy`) untuk pengurutan showroom. Semua kontrak ini kami lengkapi dengan 3 file pengujian otomatis **JUnit 5** di folder `src/test`."

---

### SLIDE 12 — Diskusi, Keterbatasan, & Rencana Pengembangan
* **Action Title:** Arsitektur domain OOP sudah teruji kokoh, namun persistensi in-memory dan simulasi pembayaran lokal masih menjadi batasan utama.
* **Exhibit (Kiri):** Diagram 2 kolom sederhana: **Kekuatan Arsitektur Saat Ini** vs **Batasan & Solusi Mendatang**.
  * *Anotasi "So What":* **"Karena `Repository<T>` sudah berupa interface, migrasi ke SQL hanya butuh 1 class baru tanpa ubah service."**
* **Poin Teks di Slide (Kanan, ~38 kata):**
  * **Keterbatasan 1 (Persistensi):** Data garasi dan riwayat disimpan di memori (`InMemoryRepository`) sehingga ter-reset saat aplikasi ditutup.
  * **Keterbatasan 2 (Pembayaran):** Baru mendukung pembayaran tunai saldo langsung, belum simulasi cicilan/leasing.
  * **Pengembangan Berikutnya:** Implementasi `JdbcRepository<T>` (SQLite/PostgreSQL) dan Strategy `PaymentMethod`.
* **Sitasi / Sumber Kode:** `service/Repository.java`, `service/InMemoryRepository.java`
* **Penjelasan Presenter:**  
  "Secara objektif, sistem ini masih memiliki dua batasan utama. Pertama, penyimpanan transaksi masih di memori (`InMemoryRepository`), jadi data riwayat belum tersimpan permanen setelah aplikasi ditutup. Kedua, metode pembayaran baru mendukung debet tunai langsung. Namun di sinilah keunggulan desain OOP kami: karena `DealershipService` bergantung pada abstraksi `Repository<T>`, besok kalau mau ganti ke database SQL, kita cukup membuat class `JdbcRepository<T>` tanpa harus membongkar logika bisnis maupun tampilan."

---

### SLIDE 13 — Kesimpulan (Conclusions — Tetap di Layar Selama Q&A)
* **Tipe Slide:** Conclusions (Latar Dark Navy `#1F4E79` cerminan Title Slide — **TIDAK diikuti slide "Terima Kasih"**; tetap ditampilkan saat sesi tanya jawab).
* **Label Atas:** Kesimpulan
* **Poin Bernomor (Teks Putih, 21 pt):**
  1. **Enkapsulasi Menjamin Integritas Data:** `BankAccount`, `Garage` (*unmodifiable*), dan 3 subclass `DealershipException` memastikan mustahil terjadi saldo negatif atau transaksi stok kosong.
  2. **Abstraksi & Pewarisan Mendukung Skala Besar:** 7 interface terpisah, 6 tipe mobil (termasuk multi-level `Supercar` & dual-interface `HybridCar`), serta `DealerAdmin` bekerja harmonis dari 30 dataset CSV.
  3. **Polimorfisme Menghapus Ketergantungan `instanceof`:** Seluruh logika pajak, servis, trade-in, reward VIP, dan game Test Drive 60 FPS berjalan dinamis mengikuti objek aslinya.
  4. **Pola Desain & Unit Test Siap Industri:** Factory, Template Method, Observer, Strategy, dan JUnit 5 menjaga kode tetap modular dan mudah dikembangkan ke database nyata.
* **Blok Kontak (Bawah):**  
  `Kelompok 3 · 1 D4 IT C — Teknik Informatika PENS | Repo: eepisauto-java-oop | Siap untuk pertanyaan & masukan`
* **Penjelasan Presenter:**  
  "Sebagai penutup, empat poin di layar merangkum bagaimana seluruh pilar OOP bekerja bersama di **EEPIS Auto VIP Dealership v3.1** untuk menghasilkan aplikasi yang aman, modular, dan mudah diperluas. Kami akhiri pemaparan di sini—silakan apabila Bapak/Ibu Dosen atau rekan-rekan ada pertanyaan atau masukan."

---

### SLIDE 14 — Referensi (References)
* **Tipe Slide:** References (Latar putih bersih, font 13 pt konsisten).
* **Daftar Referensi:**
  1. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
  2. Martin, R. C. (2017). *Clean Architecture: A Craftsman's Guide to Software Structure and Design*. Prentice Hall.
  3. Bloch, J. (2018). *Effective Java* (3rd ed.). Addison-Wesley Professional.
  4. Oracle Corporation. (2024). *The Java Tutorials: Object-Oriented Programming Concepts & Java Platform Module System (JDK 11+)*. docs.oracle.com.
  5. OpenJFX Community. (2025). *JavaFX 21 Documentation (FXML, Canvas, AnimationTimer, Charts)*. openjfx.io.
  6. JUnit Team. (2024). *JUnit 5 User Guide (v5.10.2)*. junit.org/junit5.
  7. Sumber Estimasi Harga OTR Indonesia & Spesifikasi FCEV (2025–2026): BYD Indonesia, Toyota Astra Motor, Lexus Indonesia, BMW Group Indonesia, Edmunds, & BMW PressClub (`src/main/resources/data/vehicles.csv`).

---

## 3. Slide Appendix (Persiapan Sesi Tanya Jawab / Q&A)

### Appendix A — Rincian Polimorfisme 6 Kategori Kendaraan (`vehicles.csv`)
* **Action Title:** Keenam subclass `Vehicle` menerapkan kombinasi pajak, biaya servis, depresiasi, dan karakter Test Drive yang sepenuhnya unik.
* **Exhibit (Tabel Data Lengkap dari Kode):**

| Kategori & Class | Jumlah Unit CSV | Tarif Pajak (`ITaxable`) | Biaya Servis Dasar (`IServiceable`) | Depresiasi (`ITradeable`) | Interface Khusus & Komposisi |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **Hidrogen** (`HydrogenCar`) | 3 | **3%** | Rp 2.200.000 | 24% | `IZeroEmission`, `FuelCellStack` |
| **Listrik** (`ElectricCar`) | 8 | **5%** | Rp 1.800.000 | 25% | `IChargeable`, `IZeroEmission`, `BatteryPack` |
| **Hybrid** (`HybridCar`) | 6 | **8%** | Rp 2.900.000 | 22% | `IChargeable` + `IRefuelable`, `BatteryPack` + `CombustionEngine` |
| **Bensin** (`GasCar`) | 5 | **11%** | Rp 2.500.000 | 30% | `IRefuelable`, `CombustionEngine` |
| **Diesel** (`DieselCar`) | 4 | **11%** | Rp 2.750.000 | 26% | `IRefuelable`, `DieselEngine` (*Covariant*) |
| **Supercar** (`Supercar extends GasCar`) | 4 | **15%** | Rp 5.500.000 | **18%** | Multi-Level Inheritance + `topSpeedKmh` |

---

### Appendix B — Alur Transaksi Atomik `Customer.buyVehicle()` & Hierarki Exception
* **Action Title:** Template Method `final Customer.buyVehicle()` menjamin validasi stok, promo, dan saldo tuntas sebelum mutasi aset terjadi.
* **Exhibit (Alur 5 Tahap):**
  1. Cek stok (`vehicle.getStock() <= 0` → `OutOfStockException`)
  2. Hitung `previewPurchase()` (diskon tier + `PromoCode.parse()` → `InvalidTransactionException` jika promo tidak cocok)
  3. Autodebet `account.withdraw(total)` → `InsufficientBalanceException` (membawa nilai kekurangan saldo `getShortfall()`)
  4. Mutasi atomik: `vehicle.decreaseStock()` + `garage.addVehicle(vehicle)` + `applyBonus()` (cashback 2% otomatis pada `GoldCustomer`)
  5. Kembalikan `Transaction` (`INV-2026-xxxx`) → `DealershipService` memicu Observer `AuditLogService` & cetak `TransactionReceipt`.

---

### Appendix C — Arsitektur OOP Mini-Game `TestDriveGame` (60 FPS)
* **Action Title:** Polimorfisme `DrivingProfile` dan `GameEntity` memisahkan fisika mobil serta objek lintasan dari loop Canvas 60 FPS.
* **Exhibit:**
  * **Fisika Mobil:** `TestDriveGame` membaca `car.getDrivingProfile()` (`acceleration`, `maxSpeed`, `bodyHexColor`, `hudModeLabel`) → EV akselerasi 44, Gas top speed 725, Supercar akselerasi 52 & top speed 800.
  * **Entitas Lintasan (`eepisauto.game`):** `abstract class GameEntity` diturunkan menjadi `TrafficCar` (mengurangi nyawa via `handleTrafficCollision()`) dan `CoinPickup` (menambah skor & bonus saldo Rp 100.000/koin via `collectCoin()`).

---

## 4. Academic QA Checklist (`academic-pptx` Compliance)
- [x] **Mode:** Structured Argument (SCR spine) diterapkan konsisten dari Slide 1–13.
- [x] **Action Titles:** Seluruh 13 slide utama + 3 slide appendix memakai kalimat utuh berisi *takeaway* (bukan label topik).
- [x] **Ghost Deck Test:** Membaca judul Slide 1–13 saja sudah menyampaikan alur argumen lengkap.
- [x] **Exhibit Discipline:** Tepat 1 exhibit per slide lengkap dengan anotasi *"So What"*.
- [x] **Text Discipline:** Poin isi slide ringkas (≤ 40 kata per slide) dengan font target ≥ 20 pt; detail penjelasan masuk ke catatan presenter.
- [x] **End on Conclusions:** Slide 13 adalah Kesimpulan bernomor + kontak tim (bukan slide "Terima Kasih"), diikuti Referensi (Slide 14) dan Appendix A–C.
- [x] **Keterlacakan Kode 100%:** Setiap klaim OOP menunjuk langsung pada nama file, class, interface, dan method nyata di workspace `eepisauto-java-oop`.
