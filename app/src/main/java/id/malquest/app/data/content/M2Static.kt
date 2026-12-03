package id.malquest.app.data.content

val M2Static = module(
    id = "m2",
    number = 2,
    title = "Static Analysis",
    description = "Dissect a file without running it: the PE format, strings, packers, and imported APIs.",
    icon = "🔬",
) {
    lesson("st-pe", "The PE Format (Windows Executables)", "Headers, sections, and anomalies", 16) {
        h("Anatomy of a PE file")
        p("""Windows programs (`.exe`, `.dll`, `.sys`) use the **Portable Executable (PE)** format. Knowing its structure tells
            you what Windows will load into memory and helps you spot files that have been tampered with.""")
        code("text", """
            Offset 0x00  DOS header       "MZ" (4D 5A)
            Offset 0x3C  e_lfanew  ──────► offset of the PE header
                         DOS stub         "This program cannot be run in DOS mode."
                         PE signature     "PE\0\0" (50 45 00 00)
                         COFF File Header Machine, NumberOfSections, TimeDateStamp
                         Optional Header  Magic, AddressOfEntryPoint, ImageBase, Data Directories
                         Section table    .text .rdata .data .rsrc .reloc
        """, caption = "PE structure from top to bottom")
        h("Fields that matter to an analyst")
        table(
            listOf("Field", "Meaning", "Why it matters"),
            listOf("Machine", "0x14C = x86, 0x8664 = x64", "Decides which tools/debugger to use"),
            listOf("TimeDateStamp", "Compile time (can be faked)", "Campaign timeline"),
            listOf("Characteristics", "EXE or DLL, etc.", "DLLs need a special way to run"),
            listOf("Magic", "0x10B = PE32, 0x20B = PE32+ (64-bit)", "Architecture"),
            listOf("AddressOfEntryPoint", "RVA of the first instruction", "Where analysis starts in Ghidra/x64dbg"),
            listOf("Data Directories", "Location of imports, exports, resources, TLS", "Imports hint at behavior"),
        )
        h("Sections")
        bullets(
            "`.text`: executable code.",
            "`.rdata`: read-only data, often holding the import table and strings.",
            "`.data`: global variables.",
            "`.rsrc`: resources (icons, dialogs, sometimes a hidden payload).",
            "`.reloc`: relocation table.",
        )
        p("""Each section has a **VirtualSize** (size in memory) and a **SizeOfRawData** (size on disk).
            An **RVA** (Relative Virtual Address) is an address relative to the ImageBase once the file is loaded.""")
        h("Suspicious anomalies")
        bullets(
            "Unusual section names (`UPX0`, `.xyz`, random names).",
            "A section with SizeOfRawData = 0 but a large VirtualSize: empty room for code unpacked at runtime.",
            "Sections that are both **writable and executable** (RWX).",
            "An entry point outside the `.text` section.",
            "A TimeDateStamp in the future or in 1970/1992.",
            "Extra data after the last section (an **overlay**).",
        )
        tip("Free PE viewers: PE-bear, PEStudio, Detect It Easy (DIE), or the Python `pefile` module.")
        code("python", """
            import pefile  # pip install pefile

            pe = pefile.PE("sample.exe_")
            print(hex(pe.FILE_HEADER.Machine))
            print(hex(pe.OPTIONAL_HEADER.AddressOfEntryPoint))
            for s in pe.sections:
                print(s.Name.rstrip(b"\x00"), hex(s.Misc_VirtualSize), s.SizeOfRawData)
        """, caption = "Reading headers with pefile (static, never runs the file)")
        video("l6GjU8fm8sM", "Malware Theory - Basic Structure of PE Files", "MalwareAnalysisForHedgehogs")
        video("-0DEEbQq8jU", "Malware Theory - PE Malformations and Anomalies", "MalwareAnalysisForHedgehogs")

        answer("The first two bytes of a PE file are `4D 5A`. What are they in ASCII?", "4D 5A", "MZ", why = "\"MZ\" are the initials of Mark Zbikowski, designer of the DOS executable format.")
        mcq("A Machine value of `0x8664` means...", listOf("ARM64", "32-bit x86", "x86-64 (AMD64)", ".NET"), 2, "0x8664 = AMD64. 0x14C = i386.")
        answer("Offset 0x3C holds the bytes `80 00 00 00` (little-endian). At which offset is the PE header? (0x.. format)", "3C: 80 00 00 00", "0x80", "0x00000080", "80", why = "Little-endian stores the lowest byte first, so the value is 0x00000080.")
        mcq("The section holding executable code is usually named...", listOf(".rsrc", ".text", ".reloc", ".data"), 1, ".text holds the machine instructions.")
        tf("The PE header's TimeDateStamp can always be trusted as the real compile time.", false, "Attackers and some compilers easily fake or zero this field.")
        mcq("These sections are most suspicious because...", listOf("Their sizes are even", "RawSize is 0 but VirtualSize is large & executable", "Their names start with a dot", "Nothing is odd"), 1,
            "Empty executable memory is often where a packer unpacks the original code.",
            code = """
                Name   VirtualSize  RawSize  Flags
                UPX0   0x0005A000   0x0      R W X
                UPX1   0x00012000   0x11E00  R W X
            """)

        analyst {
            lab("Open `C:\\Windows\\System32\\notepad.exe` (a legitimate file) in PE-bear: note the Machine, the number of sections, and the entry point.")
            lab("Compare with any system DLL: check the DLL flag in Characteristics and the Export table.")
            detect("YARA's `pe` module can check anomalies, e.g. `pe.number_of_sections == 1` or RWX sections.")
            detect("An identical TimeDateStamp across many samples can link them to the same builder.")
        }
        source(Sources.MS_PE_FORMAT, Sources.WIKI_PE, Sources.RE4B)
    }

    lesson("st-strings", "Strings & Obfuscation", "Finding text clues and undoing simple encoding", 15) {
        h("Strings: the cheapest clue")
        p("""The `strings` command finds runs of printable characters (at least 4 by default). The output often leaks URLs,
            file paths, registry keys, error messages, or commands.""")
        code("bash", """
            strings -n 6 sample.exe_ | less        # ASCII
            strings -n 6 -el sample.exe_ | less    # UTF-16LE ("wide" Windows strings)
            floss sample.exe_                      # + stack strings & decoded strings
        """)
        info("Windows uses lots of **UTF-16LE** (\"wide\") strings: each ASCII character is followed by a `00` byte. Plain `strings` won't find them without `-el`.")
        h("Why malware hides its strings")
        p("""Malware authors know analysts use strings, so they **obfuscate**: Base64, XOR, encryption (RC4/AES), or building
            strings character by character on the stack (**stack strings**). Mandiant's **FLOSS** automatically tries to recover
            stack strings and decoded strings.""")
        h("Single-byte XOR")
        p("XOR is symmetric: `data XOR key XOR key = data`. That's why XOR is so popular for hiding strings.")
        code("python", """
            enc = bytes([0x2B, 0x26, 0x2F, 0x2F, 0x2C])
            key = 0x43
            print(bytes(b ^ key for b in enc).decode())   # hello
        """, caption = "Decoding XOR for analysis (safe, it only processes data)")
        h("Base64")
        p("Base64 uses the characters `A-Z a-z 0-9 + /` and often ends with `=`. Example: `aHR0cDovL2V4YW1wbGUuY29t` → `http://example.com`.")
        tip("**CyberChef** (GCHQ, open source) is the analyst's Swiss Army knife for decoding Base64, XOR, decompression, and more, right in an offline browser.")
        warn("Strings you find can be decoys. Always confirm with other analysis.")
        video("SIem8ZIe1xk", "Malware Analysis Part #1: Basic Static Analysis", "Candan BOLUKBAS")

        answer("Decode this XOR with key 0x43. What's the result?", "data: 2B 26 2F 2F 2C\nkey : 43", "hello", why = "0x2B^0x43=0x68 'h', 0x26^0x43=0x65 'e', 0x2F^0x43=0x6C 'l', 0x2C^0x43=0x6F 'o'.")
        answer("Decode this Base64:", "aHR0cDovL2V4YW1wbGUuY29t", "http://example.com", why = "This is an example URL. In real samples the result is often a C2 URL.")
        mcq("Why does plain `strings` miss some text in Windows programs?", listOf("Because it's AES-encrypted", "Because UTF-16LE strings have 00 bytes between characters", "Because strings only works on Linux", "Because the file is too big"), 1, "Use `strings -el` or FLOSS for wide strings.")
        tf("If `x ^ k = y`, then `y ^ k = x`.", true, "XOR is its own inverse.")
        mcq("The tool built to automatically extract stack strings and decoded strings is...", listOf("Wireshark", "FLOSS", "Procmon", "Autoruns"), 1, "FLOSS = FLARE Obfuscated String Solver.")
        fill("Complete the command to search for UTF-16LE strings:", "strings ___ sample.exe_", listOf("-el", "-a", "-n 2", "-x"), 0, "`-e l` = 16-bit little-endian encoding.", lang = "bash")
        mcq("Which string makes the best IOC?", listOf("\"This program cannot be run in DOS mode\"", "\"kernel32.dll\"", "\"hxxp://cdn-upd4te[.]xyz/gate.php\"", "\"Microsoft Visual C++ Runtime\""), 2, "An unusual URL is highly specific; the other three appear in almost every legitimate program.")

        analyst {
            lab("Run `strings` and `strings -el` on a legitimate program (e.g. `calc.exe`) and compare the output.")
            lab("In CyberChef, build a From Base64 → XOR (key 0x43) recipe and test it with the sample data from this lesson.")
            detect("Unique strings (PDB paths, mutexes, odd user-agents) make great YARA rule material.")
            detect("Search your internal sample repository for the same string to find other variants.")
        }
        source(Sources.FLOSS, Sources.RE4B, Sources.PMA_BOOK)
    }

    lesson("st-packer", "Packers & Entropy", "Recognizing compressed or encrypted files", 14) {
        h("What is a packer?")
        p("""A **packer** compresses or encrypts the original program and adds a small **stub** that unpacks it in memory at
            runtime. Legitimate packers (e.g. **UPX**) shrink files; malware uses packers/crypters to evade detection and make
            static analysis harder.""")
        h("Signs of a packed file")
        bullets(
            "**High entropy** (close to 8) in the main sections.",
            "**Very few imports**, often just `LoadLibraryA` and `GetProcAddress`.",
            "Almost no meaningful strings.",
            "Packer-style section names (`UPX0`, `UPX1`, `.aspack`, `MPRESS1`).",
            "Sections with a tiny/zero RawSize but a large VirtualSize.",
        )
        h("Shannon entropy")
        p("""Entropy measures how random data is, from **0** (every byte the same) to **8 bits per byte** (truly random).
            Ordinary machine code sits around 5–6.5; compressed/encrypted data is usually above 7.2.""")
        code("python", """
            import math
            from collections import Counter

            def entropy(data: bytes) -> float:
                if not data:
                    return 0.0
                counts = Counter(data)
                n = len(data)
                return -sum(c / n * math.log2(c / n) for c in counts.values())

            print(entropy(b"AAAA"))            # 0.0
            print(entropy(bytes(range(256))))  # 8.0
        """)
        h("Unpacking")
        p("""For common packers like UPX, `upx -d sample.exe_` is enough. Custom packers need **manual unpacking**: running
            the sample in a debugger until the original code is unpacked in memory, then dumping it. That's covered in the
            Reverse Engineering module.""")
        tip("Detect It Easy (DIE) and PEiD-style signatures can guess which packer/compiler was used.")
        warn("High entropy doesn't automatically mean malicious. Legitimate installers, ZIP files, and images have high entropy too.")

        answer("What is the entropy (bits/byte) of data where every byte is the same, e.g. `AAAAAAAA`?", "AAAAAAAA", "0", "0.0", why = "There is no uncertainty at all, so entropy = 0.")
        answer("What is the maximum Shannon entropy for byte data, in bits per byte?", "256 possible byte values, evenly spread", "8", "8.0", why = "log2(256) = 8.")
        mcq("This import table most likely belongs to...", listOf("An ordinary legitimate program", "A packed file that resolves APIs at runtime", "A kernel driver", "A .NET file"), 1,
            "A packer only needs these two functions to load every other API dynamically.",
            code = """
                KERNEL32.dll
                  LoadLibraryA
                  GetProcAddress
            """)
        tf("Every file with high entropy is malware.", false, "Legitimate compressed/encrypted files have high entropy too.")
        fill("Unpack a UPX-packed file:", "upx ___ sample.exe_", listOf("-d", "-9", "--best", "-k"), 0, "`-d` = decompress.", lang = "bash")
        mcq("A `.text` section with entropy 7.95 suggests...", listOf("Normal machine code", "The section is probably compressed/encrypted", "A corrupted file", "A 16-bit program"), 1, "Normal machine code rarely goes above ~6.8.")
        arrange(
            "Order what a packed program does when it runs:",
            "Windows loads the packer stub",
            "The stub allocates memory",
            "The stub decrypts/decompresses the original program",
            "The stub fixes up imports (resolves APIs)",
            "Jump to the Original Entry Point (OEP)",
            why = "The jump to the OEP is the main target during manual unpacking.",
        )

        analyst {
            lab("Pack a program you wrote yourself (e.g. hello world) with UPX, compare entropy and imports before/after, then `upx -d`.")
            lab("Run the `entropy` function above on a text file, a ZIP, and an EXE and note the differences.")
            detect("A YARA `math.entropy(...) > 7.2` check on the code section, combined with very few imports, is a common packer heuristic.")
        }
        source(Sources.WIKI_PACKER, Sources.WIKI_ENTROPY, Sources.PMA_BOOK)
    }

    lesson("st-imports", "Imports, Windows APIs & capa", "Inferring capabilities from called functions", 15) {
        h("The Import Address Table (IAT)")
        p("""Windows programs call OS functions through DLLs (`kernel32.dll`, `advapi32.dll`, `wininet.dll`, ...).
            The imported functions are listed in the PE header, so you can **infer capabilities** without running the program.""")
        h("Suspicious API combinations")
        table(
            listOf("Capability", "Example APIs"),
            listOf("Process injection", "OpenProcess, VirtualAllocEx, WriteProcessMemory, CreateRemoteThread"),
            listOf("Persistence", "RegSetValueExW, CreateServiceW, schtasks via CreateProcess"),
            listOf("Download", "URLDownloadToFileW, InternetOpenUrlW, WinHttpSendRequest"),
            listOf("Keylogging", "SetWindowsHookExW, GetAsyncKeyState"),
            listOf("Anti-debug", "IsDebuggerPresent, CheckRemoteDebuggerPresent"),
            listOf("Cryptography", "CryptEncrypt, BCryptEncrypt"),
            listOf("Dynamic resolution", "LoadLibraryA, GetProcAddress"),
        )
        info("Suffix **A** = ANSI version, **W** = Unicode (wide) version. Suffix **Ex** = \"extended\" version with extra parameters. Official docs live on Microsoft Learn.")
        warn("A single API proves nothing: browsers call InternetOpenUrl too. What matters is the **combination** and the **context**.")
        h("capa: automatic capabilities")
        p("""**capa** (Mandiant FLARE) analyzes a file statically and reports its capabilities in plain language, mapped to
            MITRE ATT&CK and the Malware Behavior Catalog (MBC).""")
        code("text", """
            $ capa sample.exe_
            ATT&CK Tactic   ATT&CK Technique
            DEFENSE EVASION Obfuscated Files or Information T1027
            EXECUTION       Shared Modules T1129
            CAPABILITY                          NAMESPACE
            encode data using XOR               data-manipulation/encoding/xor
            inject thread                       host-interaction/process/inject
        """, caption = "Example capa output (simplified)")
        video("i2-NQ_73V50", "Analyzing Portable Executable Files with PEStudio", "Dr Josh Stroschein - The Cyber Yeti")
        video("qfakxEfYudY", "Intro to Static Malware Analysis | TryHackMe", "Motasem Hamdan")

        mcq("This API combination is most typical of...", listOf("Keylogging", "Injecting code into another process", "File encryption", "Downloading files"), 1,
            "Allocate memory in another process, write code there, then start a thread there = process injection (T1055).",
            code = """
                OpenProcess
                VirtualAllocEx
                WriteProcessMemory
                CreateRemoteThread
            """)
        answer("Which Windows API checks whether the process is being debugged? (one function name)", "kernel32!?", "IsDebuggerPresent", why = "The most basic anti-debug trick; easy to bypass in x64dbg.")
        mcq("The `W` suffix in `CreateFileW` means...", listOf("Write", "Wide / Unicode", "Windows 64-bit", "Wait"), 1, "W = wide char (UTF-16), A = ANSI.")
        tf("The presence of `InternetOpenUrlW` alone proves the file is malware.", false, "Plenty of legitimate programs use the internet. Look at combinations and context.")
        fill("The API commonly used to write a Run key value (persistence):", "advapi32!___", listOf("RegSetValueExW", "GetTickCount", "Sleep", "ExitProcess"), 0, "It writes a registry value, e.g. under `HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run`.")
        mcq("capa maps the capabilities it finds to...", listOf("CVE", "MITRE ATT&CK & MBC", "OWASP Top 10", "CVSS"), 1, "That makes reporting and technique-based detection easier.")

        analyst {
            lab("Open any legitimate program in PEStudio/PE-bear and read its import table. Can you guess what it does?")
            lab("Run `capa` on a legitimate program (e.g. `curl.exe`) and see how its network capabilities are reported.")
            detect("EDRs watch injection API sequences (e.g. WriteProcessMemory → CreateRemoteThread into another process) as high-risk behavior.")
            detect("capa results can go straight into a report as a list of ATT&CK techniques.")
        }
        source(Sources.MS_WIN32_API, Sources.CAPA, Sources.MITRE_ATTACK)
    }
}
