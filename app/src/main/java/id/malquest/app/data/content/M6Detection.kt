package id.malquest.app.data.content

val M6Detection = module(
    id = "m6",
    number = 6,
    title = "Detection, Forensics & Reporting",
    description = "Turn analysis into YARA/Sigma rules, hunt malware in memory, and write ATT&CK-based reports.",
    icon = "🛡️",
) {
    lesson("det-yara", "Writing YARA Rules", "Patterns for recognizing malware families", 16) {
        h("What is YARA?")
        p("""**YARA** identifies and classifies files based on text or binary patterns. It's used widely by analysts, antivirus
            vendors, and threat intel platforms. A rule has three parts: `meta` (description), `strings` (patterns), and
            `condition` (logic).""")
        code("yara", """
            import "pe"

            rule Practice_Loader_XOR
            {
                meta:
                    author      = "MalQuest (practice example)"
                    description = "Detects the fictional loader from this module"
                strings:
                    ${'$'}url  = "cdn-upd4te.xyz" ascii wide nocase
                    ${'$'}gate = "/gate.php" ascii
                    ${'$'}xor  = { 8A 04 ?? 34 5A 88 04 }   // mov al,[..]; xor al,0x5A; mov [..],al
                condition:
                    uint16(0) == 0x5A4D and filesize < 2MB and
                    (${'$'}xor or all of (${'$'}url, ${'$'}gate)) and
                    pe.imports("kernel32.dll", "VirtualAlloc")
            }
        """)
        h("Key elements")
        table(
            listOf("Syntax", "Meaning"),
            listOf("\"text\" ascii wide", "Match both the ASCII and UTF-16LE versions"),
            listOf("nocase", "Ignore letter case"),
            listOf("{ 4D 5A ?? 00 }", "Hex string; `??` = any byte"),
            listOf("{ 6A [2-4] 58 }", "Jump: 2 to 4 arbitrary bytes"),
            listOf("uint16(0) == 0x5A4D", "File starts with \"MZ\" (little-endian)"),
            listOf("2 of (\$s*)", "At least two strings whose names start with \$s match"),
            listOf("#a > 3", "String \$a occurs more than 3 times"),
        )
        code("bash", """
            yara -s practice.yar sample.exe_       # -s: show matching strings
            yara -r practice.yar /mnt/samples/     # -r: recurse into a directory
        """)
        tip("A good rule is specific to a malware family (few false positives) but not so brittle that small changes break it. Always test it against a set of clean files (goodware).")
        warn("Avoid common strings like \"kernel32.dll\" or \"This program cannot be run in DOS mode\" as your only pattern. Almost every EXE has them.")

        mcq("The part of a YARA rule that holds the decision logic is...", listOf("meta", "strings", "condition", "import"), 2, "condition decides when the rule matches.")
        answer("What is `uint16(0)` for a file starting with \"MZ\"? (0x.... format)", "bytes: 4D 5A", "0x5A4D", "0x5a4d", why = "Little-endian: the first byte (4D) becomes the low byte, so 0x5A4D.")
        fill("To match a string in both ASCII AND UTF-16LE, add the modifier:", "\$s1 = \"gate.php\" ascii ___", listOf("wide", "nocase", "fullword", "xor"), 0, "`wide` matches the 16-bit little-endian version.", lang = "yara")
        mcq("The hex string `{ 4D 5A ?? ?? 03 }` means...", listOf("Exactly 4D 5A 3F 3F 03", "4D 5A, any two bytes, then 03", "4D 5A or 03", "A text regex"), 1, "`??` is a single-byte wildcard.")
        tf("`2 of (\$s*)` is true if at least two strings whose names start with \$s are found.", true, "Name wildcards make grouping strings easy.")
        mcq("Which pattern is WORST to use on its own?", listOf("Unique mutex \"x7Q_lockr_2024\"", "Unique PDB path", "\"kernel32.dll\"", "A hardcoded RC4 key"), 2, "kernel32.dll is in almost every Windows program, so it causes tons of false positives.")

        analyst {
            lab("Write a YARA rule that detects the EICAR test file (its standard string is on Wikipedia/eicar.org), then test it with `yara -s`.")
            lab("Run your rule against `C:\\Windows\\System32` to make sure there are no false positives.")
            detect("Use YARA rules in EDR, retro-hunt services, or memory scanning to find variants of the same family.")
            detect("Keep rules in a git repository with review & automated tests, just like code (detection-as-code).")
        }
        source(Sources.YARA_DOCS, Sources.WIKI_EICAR)
    }

    lesson("det-memory", "Memory Forensics with Volatility 3", "Hunting malware in RAM", 16) {
        h("Why memory?")
        p("""Fileless malware, unpacked payloads, and injected code often **live only in RAM**. Memory forensics analyzes a
            copy (dump) of memory to see processes, network connections, DLLs, and suspicious memory regions at the moment the
            dump was taken.""")
        h("Acquisition")
        bullets(
            "Capture a memory dump **before** shutting the machine down (memory is lost on power-off).",
            "Tools: WinPmem, DumpIt, FTK Imager, or a VM memory snapshot in the lab.",
            "Record the time, the dump's hash, and the chain of custody for formal investigations.",
        )
        h("Frequently used Volatility 3 plugins")
        table(
            listOf("Plugin", "Function"),
            listOf("windows.info", "OS info from the dump"),
            listOf("windows.pslist / pstree", "Process list & tree (from the active list)"),
            listOf("windows.psscan", "Scans for process structures; finds hidden/terminated processes"),
            listOf("windows.cmdline", "Each process's command-line arguments"),
            listOf("windows.netscan", "Network connections & ports"),
            listOf("windows.dlllist", "DLLs loaded by a process"),
            listOf("windows.malfind", "Suspicious executable memory regions (code/MZ with no file)"),
        )
        code("bash", """
            vol -f memdump.raw windows.pstree
            vol -f memdump.raw windows.cmdline --pid 4312
            vol -f memdump.raw windows.netscan
            vol -f memdump.raw windows.malfind --pid 4312 --dump
        """)
        info("A process that shows up in `psscan` but NOT in `pslist` may have exited, or may be hidden by a rootkit (DKOM).")
        tip("Practice safely: use public memory images from forensics challenges (CTF/DFIR) instead of infecting your own machine.")
        video("Uk3DEgY5Ue8", "Introduction to Memory Forensics with Volatility 3", "DFIRScience")

        mcq("The plugin for finding executable memory regions holding injected code is...", listOf("windows.info", "windows.malfind", "windows.pslist", "windows.envars"), 1, "malfind looks for private RWX/RX regions containing code or a PE header.")
        mcq("A process appears in psscan but not in pslist. Most likely...", listOf("The dump is corrupt", "The process exited or was hidden (unlinked)", "Wrong Volatility version", "A normal system process"), 1, "pslist walks a linked list; psscan scans for structure patterns, so it can find entries unlinked from the list.")
        fill("Show the command line of PID 4312:", "vol -f memdump.raw windows.___ --pid 4312", listOf("cmdline", "netscan", "info", "filescan"), 0, "windows.cmdline shows the execution arguments.", lang = "bash")
        tf("A memory dump should be taken after shutting the computer down, to be safe.", false, "RAM is volatile; its contents vanish when the machine powers off.")
        mcq("In this pstree, what's most suspicious?", listOf("services.exe → svchost.exe", "explorer.exe → chrome.exe", "svchost.exe → powershell.exe -enc ...", "wininit.exe → lsass.exe"), 2,
            "PowerShell with an encoded command launched by svchost deserves investigation.",
            code = """
                wininit.exe (548)
                └─ services.exe (680)
                   └─ svchost.exe (1024)
                      └─ powershell.exe (4312)  -nop -w hidden -enc SQBFAFgA...
            """)
        answer("Which Volatility 3 plugin shows network connections on Windows? (windows.xxx format)", "vol -f memdump.raw ???", "windows.netscan", "netscan", why = "netscan lists TCP/UDP sockets along with their owning PIDs.")

        analyst {
            lab("Install Volatility 3 on REMnux/Linux and run `windows.info` and `windows.pstree` on a memory image from a public DFIR challenge.")
            lab("Take a memory snapshot of your clean VM as a baseline, then compare its process list with the challenge image.")
            detect("Dumped malfind regions can be scanned with YARA rules to identify the malware family.")
        }
        source(Sources.VOLATILITY3, Sources.WIKI_MEMFOR, Sources.WIKI_ROOTKIT, Sources.NIST_800_61)
    }

    lesson("det-report", "MITRE ATT&CK, Sigma & Reporting", "From technical findings to action", 16) {
        h("A shared language: MITRE ATT&CK")
        p("""**MITRE ATT&CK** is a knowledge base of adversary tactics and techniques based on real-world observations.
            A **tactic** is the goal ("why"), a **technique** is the method ("how"). Mapping findings to ATT&CK makes reports
            easy for other teams to understand and helps measure detection coverage.""")
        table(
            listOf("Analysis finding", "ATT&CK technique"),
            listOf("Malicious email attachment", "T1566.001 Spearphishing Attachment"),
            listOf("Runs PowerShell", "T1059.001 PowerShell"),
            listOf("Registry Run key", "T1547.001 Registry Run Keys / Startup Folder"),
            listOf("XOR strings / packing", "T1027 Obfuscated Files or Information"),
            listOf("Injection into another process", "T1055 Process Injection"),
            listOf("C2 over HTTP(S)", "T1071.001 Web Protocols"),
            listOf("Encrypting victim files", "T1486 Data Encrypted for Impact"),
        )
        h("Sigma: detection rules for logs")
        p("""If YARA is for **files**, **Sigma** is a generic format for **logs** (Sysmon, Windows events, proxies) that can be
            converted into queries for many SIEMs.""")
        code("yaml", """
            title: Office Spawning PowerShell
            status: experimental
            logsource:
              category: process_creation
              product: windows
            detection:
              selection:
                ParentImage|endswith:
                  - '\WINWORD.EXE'
                  - '\EXCEL.EXE'
                Image|endswith: '\powershell.exe'
              condition: selection
            level: high
            tags:
              - attack.execution
              - attack.t1059.001
        """, caption = "A simple Sigma rule")
        h("Structure of an analysis report")
        bullets(
            "**Executive summary**: what it is, its impact, and the key recommendations (one paragraph, no jargon).",
            "**Technical details**: capabilities, persistence, C2 communication, with evidence (screenshots/logs).",
            "**IOCs**: SHA-256 hashes, domains/IPs (defanged), paths, mutexes.",
            "**ATT&CK mapping** and **detection rules** (YARA/Sigma).",
            "**Recommendations**: containment, eradication, and prevention.",
        )
        tip("Share IOCs in a structured format like **STIX 2.1**, and mark sensitivity with **TLP** (CLEAR, GREEN, AMBER, RED).")
        video("Yxv1suJYMI8", "MITRE ATT&CK® Framework", "MITRE")
        video("66MOugK0ibc", "Introduction to the MITRE ATT&CK Framework", "CYBER RANGES")

        mcq("In ATT&CK, \"Persistence\" is a...", listOf("Technique", "Tactic", "Sub-technique", "Threat group"), 1, "Tactic = goal; technique = the way to achieve it.")
        answer("What is the ATT&CK technique ID for Process Injection?", "T????", "T1055", why = "T1055, with sub-techniques such as T1055.012 Process Hollowing.")
        mcq("Malware writes itself to `HKCU\\...\\CurrentVersion\\Run`. The right technique is...", listOf("T1486", "T1547.001", "T1071.001", "T1566.001"), 1, "Registry Run Keys / Startup Folder.")
        fill("Complete the Sigma log category for process creation events:", "logsource:\n  category: ___\n  product: windows", listOf("process_creation", "network_connection", "file_event", "dns_query"), 0, "process_creation matches Sysmon Event ID 1 / Security 4688.", lang = "yaml")
        tf("YARA is designed to match patterns in files/memory, while Sigma is for event logs.", true, "The two complement each other in detection engineering.")
        arrange(
            "Order the sections of a malware analysis report:",
            "Executive summary",
            "Technical details & evidence",
            "IOC list",
            "ATT&CK mapping & detection rules",
            "Recommendations",
            why = "Non-technical readers only need the first section; technical teams continue into the details.",
        )

        analyst {
            lab("Take one public report (e.g. a CISA advisory) and map each finding to an ATT&CK technique using ATT&CK Navigator.")
            lab("Write a Sigma rule for a pattern you found in the Dynamic Analysis lessons, then convert it with `sigma-cli` to your SIEM's format.")
            detect("Use ATT&CK Navigator to visualize which techniques already have detections and which don't (coverage gaps).")
            detect("Feed report IOCs into a threat intel platform (e.g. MISP) so they're distributed to security tooling automatically.")
        }
        source(Sources.MITRE_ATTACK, Sources.SIGMA, Sources.STIX, Sources.NIST_800_61)
    }
}
