# Bedah Malware 🔬

Aplikasi Android untuk belajar **analisis malware dari nol**, berbahasa Indonesia. Strukturnya meniru
[KodeQuest](https://github.com/fj4rr/KodeQuest) (materi bacaan, video, dan latihan soal per pelajaran),
tetapi **tanpa fitur game**: tidak ada XP, level, streak, badge, koin, atau kerajaan. Fokusnya murni kursus.

> Semua materi bersifat **edukatif dan defensif**. Aplikasi tidak berisi sampel malware. Praktik hanya di VM terisolasi milikmu.

## Isi kursus

| Modul | Pelajaran | Soal | Video |
|---|---|---|---|
| 1. Fondasi Analisis Malware | Apa itu malware · Lab yang aman · Alur kerja, hash & IOC | 19 | 5 |
| 2. Analisis Statis | Format PE · Strings & obfuscation · Packer & entropy · Import, API & capa | 26 | 5 |
| 3. Analisis Dinamis | Perilaku di host (Sysinternals/Sysmon) · Jaringan & C2 · Sandbox & anti-analisis | 18 | 5 |
| 4. Reverse Engineering | Assembly x86/x64 untuk analis · Ghidra & x64dbg · Konsep unpacking & injeksi | 18 | 5 |
| 5. Malware Android | Anatomi APK & izin berbahaya (jadx, apktool, MobSF) | 6 | 1 |
| 6. Deteksi, Forensik & Pelaporan | Rule YARA · Forensik memori (Volatility 3) · MITRE ATT&CK, Sigma & laporan | 18 | 3 |
| **Total** | **17 pelajaran** | **105** | **24** |

Setiap pelajaran punya tiga tab:

- **📖 Materi**: bacaan dengan tabel, contoh kode/perintah, callout tips & keamanan lab, plus daftar sumber & lisensi.
- **🎬 Video**: video YouTube pilihan (diputar di dalam aplikasi, fullscreen, atau dibuka di aplikasi YouTube).
- **🔎 Praktik**: latihan lab yang aman (tanpa sampel berbahaya) dan cara materi dipakai untuk deteksi & respons.

Tipe soal: pilihan ganda, benar/salah, jawaban singkat (decode XOR/Base64, nilai hex, nama API), lengkapi perintah/rule,
dan susun urutan langkah. Setelah latihan, ada ringkasan skor dan **tinjauan jawaban yang salah** beserta penjelasannya.

Fitur lain: progres per modul, "lanjutkan belajar", tandai selesai manual, simpan (bookmark) pelajaran, daftar latihan
yang perlu diulang, **glosarium** 47 istilah yang bisa dicari, dan layar etika/keamanan lab saat pertama dibuka.
Semua pelajaran terbuka sejak awal (tidak ada sistem kunci).

## Struktur kode

```
app/src/main/java/id/bedahmalware/app/
├── MainActivity.kt
├── platform/                 # satu-satunya kode khusus Android
│   ├── Platform.kt           # BackHandler + pemutar YouTube (android-youtube-player)
│   └── DataStoreProgressStore.kt
├── data/
│   ├── Model.kt              # Module, Lesson, Block, Challenge, AnalystNote, Video, SourceRef
│   ├── Progress.kt           # progres (JSON) + ProgressRules (logika murni)
│   ├── Quiz.kt               # pemeriksaan jawaban (logika murni)
│   └── content/              # materi ditulis dengan Kotlin DSL (dicek compiler)
│       ├── Dsl.kt  Sources.kt  Course.kt  Glossary.kt
│       └── M1Fondasi.kt … M6Deteksi.kt
└── ui/
    ├── App.kt  AppController.kt
    ├── theme/  components/
    └── screens/              # Home, Module, Lesson, Quiz, Glossary, Saved, About, Ethics
```

Logika dan konten tidak bergantung ke Android, jadi bisa dites di JVM biasa.

### Menambah pelajaran

```kotlin
lesson("st-baru", "Judul", "Ringkasan", minutes = 12) {
    h("Subjudul"); p("Paragraf dengan **tebal** dan `kode`.")
    table(listOf("Kolom", "Arti"), listOf("a", "b"))
    code("bash", "sha256sum sampel.exe_")
    safety("Pengingat keamanan lab")
    video("YOUTUBE_ID_11", "Judul video", "Kanal")
    mcq("Pertanyaan?", listOf("A", "B"), correct = 1, why = "Penjelasan")
    answer("Decode ini:", "aGk=", "hi", why = "...")
    analyst { lab("Latihan aman ..."); detect("Ide deteksi ...") }
    source(Sources.WIKI_MALWARE)
}
```

`ContentTest` gagal jika pelajaran kurang materi, kurang dari 5 soal, tidak punya soal teori dan praktik,
tidak punya praktik analis, sumbernya belum terdaftar, ID video tidak valid/dobel, atau tautan glosarium rusak.

## Build

Butuh Android Studio (Ladybug atau lebih baru) atau JDK 17 + Android SDK 35.

```bash
./gradlew testDebugUnitTest   # tes konten, kuis, dan progres
./gradlew assembleDebug       # APK di app/build/outputs/apk/debug/
```

Setiap push/PR menjalankan workflow **Build APK** dan mengunggah APK debug sebagai artifact. Untuk rilis, push tag `v*`
atau jalankan **Actions → Release APK**.

Stack: Kotlin 2.1, AGP 8.7, Jetpack Compose (BOM 2024.12), Material 3, DataStore, kotlinx.serialization, minSdk 26.

## Lisensi

- Kode: MIT (`LICENSE`)
- Teks materi: CC BY-SA 4.0, ditulis ulang dari sumber terbuka (`CONTENT_LICENSE.md`)
- Video: disematkan dari YouTube, hak cipta milik kreatornya
