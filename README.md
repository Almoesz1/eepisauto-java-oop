# EEPIS Auto VIP Dealership (v3.1)

Sistem manajemen showroom otomotif terpadu berbasis **Java 21** dan **JavaFX 21** untuk tugas akhir Pemrograman Berorientasi Objek (PBO) Politeknik Elektronika Negeri Surabaya (PENS), dikerjakan oleh **Kelompok 3** (Mustofa Barakbah dan Reza Ali Muhammad).

## Tim Pengembang (Kelompok 3 — 1 D4 IT C, PENS Surabaya)

| Nama Lengkap | NRP | Kelas |
| :--- | :---: | :---: |
| Mustofa Barakbah | `3125600065` | 1 D4 IT C |
| Reza Ali Muhammad | `3125600061` | 1 D4 IT C |

## Presentasi & Materi

- **[Slide Presentasi PDF (22 Slide)](docs/presentation/PBO_Fitur_OOP_Deck.pdf)** — siap dibaca langsung di GitHub maupun proyektor.
- **[Slide Presentasi HTML Interaktif (22 Slide)](docs/presentation/PBO_Fitur_OOP_Deck.html)** — buka di browser (`Arrow`/`Space` navigasi, `O` overview, `F` fullscreen).
- **[Speaker Notes 22 Slide](docs/presentation/SPEAKER_NOTES_STORYTELLING_22_SLIDES.md)** — naskah pembagian presenter Mustofa & Reza.

## Ringkasan Metrik Proyek

| Komponen | Jumlah | Keterangan |
| :--- | :---: | :--- |
| Tipe Java (`src/main/java`) | 55 tipe | 37 kelas konkret, 4 kelas abstrak, 9 interface, 5 enum (plus `module-info.java`) |
| Paket (`eepisauto.*`) | 9 paket | Pemisahan domain, kontrak, pengecualian, layanan, game 2D, dan controller UI |
| Katalog Dataset CSV | 30 model | 6 kategori penggerak (`ELECTRIC`, `HYBRID`, `GASOLINE`, `DIESEL`, `HYDROGEN`, `SUPERCAR`) |
| Total Stok Fisik Awal | 82 unit | Dimuat otomatis dari `src/main/resources/data/vehicles.csv` |
| Pengujian JUnit 5 | 25 uji | 3 suite (`VehicleOopTest`, `CustomerAndTransactionTest`, `ServiceAndPatternsTest`), 25/25 lulus |

## Arsitektur Sistem

```mermaid
flowchart LR
    UI["PrimaryController (JavaFX 21)"] --> SVC["DealershipService (Facade & DIP)"]
    UI --> GAME["TestDriveGame (60 FPS Canvas)"]
    GAME -->|"bergantung pada kontrak"| IDR["IDrivable"]
    SVC -->|"Dependency Injection"| REPO["Repository&lt;Vehicle&gt;"]
    SVC -->|"Observer Pattern"| OBS["DealershipEventListener / AuditLogService"]
    REPO -.->|"implementasi"| INV["VehicleInventory&lt;Vehicle&gt;"]
    VEH["Vehicle (abstract)"] -.->|"implements"| IDR
    VEH -.->|"implements"| CON["ITaxable / IServiceable / ITradeable"]
    SUB["6 Subclass Vehicle"] -->|"extends"| VEH
    SUB -.->|"ISP"| CAP["IChargeable / IRefuelable / IZeroEmission"]
```

## Penerapan Konsep OOP Utama

- **Enkapsulasi Ketat:** Saldo rekening dikunci di `BankAccount` (termasuk validasi `Double.isFinite`), mutator `Garage` berstatus *package-private* tanpa getter `getGarage()`, `Customer.applyBonus()` berstatus `protected`, dan `DealershipService` hanya mengekspos katalog *read-only*.
- **Template Method (`final`):** Alur `buyVehicle()`, `serviceVehicle()`, `tradeInVehicle()`, `claimDailyReward()`, dan `creditTestDriveBonus()` pada `Customer` dikunci agar aturan transaksi tidak dapat dilompati subclass.
- **Interface Segregation dan Polimorfisme:** `TestDriveGame` hanya bergantung pada `IDrivable`; `PromoCode.GREENEV` mengecek kemampuan `IZeroEmission` dan `IChargeable`; `TransactionReceipt` serta kartu showroom membaca `IChargeable`, `IRefuelable`, dan `IZeroEmission`; serta `GameEntity` (`TrafficCar`, `CoinPickup`) menangani tumbukan lewat `onCollide()` tanpa `instanceof`.
- **Dependency Inversion dan Observer:** `DealershipService` menerima abstraksi `Repository<Vehicle>` melalui konstruktor dan menerbitkan setiap transaksi (termasuk cashback Gold 2%) ke `AuditLogService` serta UI.
- **Hierarki Custom Exception:** `DealershipException` diturunkan menjadi `InsufficientBalanceException`, `OutOfStockException`, dan `InvalidTransactionException`.

## Struktur Direktori

```text
eepisauto-java-oop/
├── pom.xml
├── README.md
├── docs/
│   └── presentation/
│       ├── PBO_Fitur_OOP_Deck.html
│       ├── PBO_Fitur_OOP_Deck.pdf
│       ├── SPEAKER_NOTES_STORYTELLING_22_SLIDES.md
│       ├── EEPIS_Auto_UAS_Final.pdf
│       ├── presentation_final.html
│       ├── NASKAH_PRESENTASI_UAS.md
│       ├── deck_src/
│       └── assets/
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── module-info.java
    │   │   └── eepisauto/
    │   │       ├── contract/       (7 interface kapabilitas kendaraan)
    │   │       ├── controller/     (PrimaryController JavaFX)
    │   │       ├── exception/      (4 checked exception domain)
    │   │       ├── game/           (TestDriveGame & hierarki GameEntity)
    │   │       ├── model/          (vehicle/, user/, finance/)
    │   │       └── service/        (DealershipService, Repository, Factory, Loader, AuditLog)
    │   └── resources/
    │       ├── data/vehicles.csv
    │       ├── eepisauto/primary.fxml
    │       └── styles/main.css
    └── test/
        └── java/eepisauto/         (3 suite JUnit 5, 25 metode uji)
```

## Prasyarat dan Cara Menjalankan

Pastikan **JDK 21** dan **Apache Maven 3.9+** sudah terpasang.

Menjalankan seluruh unit test JUnit 5:

```bash
mvn clean test
```

Menjalankan aplikasi desktop JavaFX:

```bash
mvn clean javafx:run
```

## Keterbatasan dan Rencana Pengembangan

- Penyimpanan saat ini masih berjalan di memori (`InMemoryRepository`); migrasi ke SQLite/PostgreSQL cukup dilakukan dengan menambah satu kelas implementasi `Repository<Vehicle>` baru dan menyuntikkannya ke `DealershipService`.
- Perhitungan moneter masih memakai tipe `double` dan dapat ditingkatkan ke `BigDecimal` atau `long` rupiah untuk sistem produksi riil.
- `PrimaryController` dapat dipecah lebih lanjut menjadi beberapa sub-controller per halaman FXML.
