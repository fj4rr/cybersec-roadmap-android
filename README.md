# MalQuest 🔬

> Malware analysis, from zero to analyst.

An Android app for learning **malware analysis from scratch**. It follows the content structure of
[KodeQuest](https://github.com/fj4rr/KodeQuest) (reading, videos, and quizzes for every lesson) but has
**no game features**: no XP, levels, streaks, badges, coins, or kingdom. It's a straight course with a polished
dark "SOC night shift" look: an animated hex-rain radar banner, progress ring, shimmering progress bars, and
bold gradient module cards.

> All material is **educational and defensive**. The app ships no malware samples. Practice only in your own isolated VM.

## Download

Grab the latest APK from **[Releases](https://github.com/fj4rr/cybersec-roadmap-android/releases/latest)**
(`MalQuest-vX.Y.Z.apk`), open it on your phone, and allow "Install unknown apps" when Android asks.
Requires Android 8.0 (API 26) or newer.

## What's inside

| Module | Lessons | Questions | Videos |
|---|---|---|---|
| 1. Malware Analysis Foundations | What is malware · Building a safe lab · Workflow, hashes & IOCs | 19 | 5 |
| 2. Static Analysis | The PE format · Strings & obfuscation · Packers & entropy · Imports, APIs & capa | 26 | 5 |
| 3. Dynamic Analysis | Host behavior (Sysinternals/Sysmon) · Network & C2 · Sandboxes & anti-analysis | 18 | 5 |
| 4. Reverse Engineering | x86/x64 assembly for analysts · Ghidra & x64dbg · Unpacking & injection concepts | 18 | 5 |
| 5. Android Malware | APK anatomy & dangerous permissions (jadx, apktool, MobSF) | 6 | 1 |
| 6. Detection, Forensics & Reporting | YARA rules · Memory forensics (Volatility 3) · MITRE ATT&CK, Sigma & reporting | 18 | 3 |
| **Total** | **17 lessons** | **105** | **24** |

Every lesson has three tabs:

- **📖 Read**: reading with tables, code/command examples, tip and lab-safety callouts, plus its sources & licenses.
- **🎬 Video**: hand-picked YouTube videos (play in-app, fullscreen, or open in the YouTube app).
- **🔎 Practice**: safe lab exercises (no dangerous samples) and how the material is used for detection & response.

Question types: multiple choice, true/false, short answer (decode XOR/Base64, hex values, API names), fill in a
command/rule, and put steps in order. After each quiz you get a score and a **review of missed questions** with explanations.

Other features: progress per module, "continue learning", manual mark-complete, lesson bookmarks, a list of quizzes
worth retrying, a searchable **glossary** of 47 terms, and a lab ethics/safety screen on first launch.
Every lesson is open from the start (no locking).

## Code layout

```
app/src/main/java/id/malquest/app/
├── MainActivity.kt
├── platform/                 # the only Android-specific code
│   ├── Platform.kt           # BackHandler + YouTube player (android-youtube-player)
│   └── DataStoreProgressStore.kt
├── data/
│   ├── Model.kt              # Module, Lesson, Block, Challenge, AnalystNote, Video, SourceRef
│   ├── Progress.kt           # progress (JSON) + ProgressRules (pure logic)
│   ├── Quiz.kt               # answer checking (pure logic)
│   └── content/              # lessons written in a Kotlin DSL (compiler-checked)
│       ├── Dsl.kt  Sources.kt  Course.kt  Glossary.kt
│       └── M1Foundations.kt … M6Detection.kt
└── ui/
    ├── App.kt  AppController.kt
    ├── theme/  components/
    └── screens/              # Home, Module, Lesson, Quiz, Glossary, Saved, About, Ethics
```

Logic and content don't depend on Android, so they're testable on a plain JVM.

### Adding a lesson

```kotlin
lesson("st-new", "Title", "Summary", minutes = 12) {
    h("Subheading"); p("Paragraph with **bold** and `code`.")
    table(listOf("Column", "Meaning"), listOf("a", "b"))
    code("bash", "sha256sum sample.exe_")
    safety("Lab safety reminder")
    video("YOUTUBE_ID_11", "Video title", "Channel")
    mcq("Question?", listOf("A", "B"), correct = 1, why = "Explanation")
    answer("Decode this:", "aGk=", "hi", why = "...")
    analyst { lab("Safe exercise ..."); detect("Detection idea ...") }
    source(Sources.WIKI_MALWARE)
}
```

`ContentTest` fails if a lesson is light on reading, has fewer than 5 questions, lacks a theory or practice question,
has no analyst practice, cites an unregistered source, has an invalid/duplicate video ID, or a glossary link is broken.

## Building

You need Android Studio (Ladybug or newer) or JDK 17 + Android SDK 35.

```bash
./gradlew testDebugUnitTest   # content, quiz, and progress tests
./gradlew assembleDebug       # APK lands in app/build/outputs/apk/debug/
```

Every push/PR runs the **Build APK** workflow and uploads the debug APK as an artifact. To publish a release, push a `v*` tag
(e.g. `git tag v0.1.0 && git push origin v0.1.0`) or run **Actions → Release APK**; the workflow tests, builds,
and attaches `MalQuest-<tag>.apk` to a GitHub Release.

Stack: Kotlin 2.1, AGP 8.7, Jetpack Compose (BOM 2024.12), Material 3, DataStore, kotlinx.serialization, minSdk 26.

## Licenses

- Code: MIT (`LICENSE`)
- Lesson text: CC BY-SA 4.0, written from open sources (`CONTENT_LICENSE.md`)
- Videos: embedded from YouTube, copyright belongs to their creators
