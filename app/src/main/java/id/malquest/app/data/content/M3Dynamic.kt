package id.malquest.app.data.content

val M3Dynamic = module(
    id = "m3",
    number = 3,
    title = "Dynamic Analysis",
    description = "Watch a sample's behavior in the lab: processes, files, registry, network, and automated sandboxes.",
    icon = "🧪",
) {
    lesson("dy-host", "Monitoring Host Behavior", "Procmon, Process Explorer, Autoruns, Sysmon", 16) {
        h("What are we watching?")
        p("""Dynamic analysis runs the sample **in an isolated lab** and records what it does: processes created, files written,
            registry changes, and network connections. It answers "what's the impact?" much faster than reading code.""")
        h("Sysinternals tools (free from Microsoft)")
        table(
            listOf("Tool", "Use"),
            listOf("Process Monitor (Procmon)", "Records file, registry, process, and network activity in real time"),
            listOf("Process Explorer", "Process tree, loaded DLLs, digital signatures, in-memory strings"),
            listOf("Autoruns", "Every autostart (persistence) location in Windows"),
            listOf("TCPView", "Active TCP/UDP connections per process"),
            listOf("Sysmon", "Detailed event logging into the Windows Event Log for a SIEM"),
        )
        h("Common persistence locations")
        code("text", """
            HKCU\Software\Microsoft\Windows\CurrentVersion\Run
            HKLM\Software\Microsoft\Windows\CurrentVersion\Run
            %APPDATA%\Microsoft\Windows\Start Menu\Programs\Startup\
            Scheduled Tasks  (C:\Windows\System32\Tasks\)
            Services         (HKLM\SYSTEM\CurrentControlSet\Services\)
            WMI event subscription
        """, caption = "Check these with Autoruns before and after running the sample")
        h("Effective Procmon technique")
        bullets(
            "Start capturing **before** running the sample and stop after 1–3 minutes.",
            "Filter on `Process Name is sample.exe` and its child processes too.",
            "Focus on `WriteFile`, `RegSetValue`, `Process Create`, and `TCP Connect` operations.",
            "Compare registry snapshots before/after (Regshot) for a summary of changes.",
        )
        info("A strange process tree is a strong signal: `WINWORD.EXE` → `powershell.exe` → `rundll32.exe` almost never happens in normal use.")
        video("HBvlI5Jz8vM", "Dynamic Malware Analysis with Process Monitor | TryHackMe", "Motasem Hamdan")
        video("2cClIjUTQO0", "Intro to SysInternals for Malware Analysis", "Ryan Pressley")

        mcq("The Sysinternals tool that shows EVERY autostart location is...", listOf("TCPView", "Autoruns", "Procmon", "Sigcheck"), 1, "Autoruns checks Run keys, services, scheduled tasks, WMI, and more.")
        mcq("Which Procmon event most strongly suggests persistence?", listOf("ReadFile C:\\Windows\\win.ini", "RegSetValue HKCU\\...\\CurrentVersion\\Run\\Updater", "QueryDirectory C:\\Users", "Thread Exit"), 1, "A new Run key value makes the program start at every logon.")
        tf("Procmon should start capturing after the sample has finished running.", false, "Capture from before execution so no early activity is missed.")
        mcq("This process tree is most suspicious because...", listOf("explorer.exe must never start programs", "An Office document launches hidden PowerShell that downloads something", "PowerShell is always malicious", "Nothing is odd"), 1,
            "Document macro → script interpreter → download is a classic initial-access pattern.",
            code = """
                explorer.exe
                └─ WINWORD.EXE  invoice.docm
                   └─ powershell.exe -w hidden -enc SQBFAFgA...
            """)
        answer("Which Sysinternals tool logs events (process create, network connect, etc.) into the Windows Event Log for a SIEM?", "Microsoft-Windows-?/Operational", "Sysmon", why = "Sysmon Event ID 1 = Process Create, ID 3 = Network Connection.")
        arrange(
            "Order the basic dynamic analysis steps:",
            "Revert to the clean snapshot",
            "Take a baseline (Autoruns/Regshot)",
            "Start Procmon & traffic capture",
            "Run the sample",
            "Stop capturing & compare with the baseline",
            why = "A baseline makes the sample's changes easy to spot.",
        )

        analyst {
            lab("No malware needed: capture Procmon while opening Notepad and saving a file. Find your own `WriteFile` event.")
            lab("Run Autoruns, save the results, install any legitimate app, then compare (File → Compare).")
            detect("Deploy Sysmon with a community config (e.g. SwiftOnSecurity/sysmon-config) and ship the logs to your SIEM.")
            detect("Alert on Office processes spawning `powershell.exe`, `cmd.exe`, `wscript.exe`, or `mshta.exe`.")
        }
        source(Sources.MS_SYSINTERNALS, Sources.MITRE_ATTACK, Sources.PMA_BOOK)
    }

    lesson("dy-net", "Network Analysis & C2", "Wireshark, INetSim, beacons, and DGAs", 15) {
        h("Why the network matters")
        p("""Almost all modern malware talks to a **Command and Control (C2)** server to receive commands, download modules,
            or send stolen data. Network traffic yields valuable IOCs: domains, IPs, URLs, user-agents, TLS certificates.""")
        h("Simulating the internet with INetSim / FakeNet-NG")
        p("""In the lab, the sample must never reach the real internet. **INetSim** (on REMnux) or **FakeNet-NG** (on FLARE-VM)
            pretend to be DNS, HTTP, SMTP, and other servers, so the sample "thinks" it is online and reveals its requests.""")
        h("Reading traffic in Wireshark")
        table(
            listOf("Filter", "Use"),
            listOf("dns", "Which domains the sample looks up"),
            listOf("http.request", "URLs, methods, user-agents"),
            listOf("tls.handshake.type == 1", "Client Hello: see the SNI (server name)"),
            listOf("ip.addr == 10.0.0.5", "All traffic to/from one host"),
            listOf("tcp.flags.syn == 1 && tcp.flags.ack == 0", "New connection attempts"),
        )
        h("Common C2 patterns")
        bullets(
            "**Beaconing**: repeated connections at a regular interval (e.g. every 60 seconds ± jitter).",
            "**Odd user-agents** that don't match any browser on the host.",
            "**DGA** (Domain Generation Algorithm): many DNS queries for random domains, most returning NXDOMAIN.",
            "Data Base64-encoded in URL parameters or a POST body.",
            "Abusing legitimate services (Discord, Telegram, Pastebin) as C2.",
        )
        code("text", """
            10:00:01  DNS  A  k3j9x2qpl.biz      → NXDOMAIN
            10:00:01  DNS  A  zq81mmd0aa.biz     → NXDOMAIN
            10:00:02  DNS  A  p0xk2b7vtr.biz     → 203.0.113.50
            10:00:02  HTTP POST /gate.php  UA: "Mozilla/4.0 (compatible)"
        """, caption = "Log pointing to a DGA (fictional data, IP from a documentation block)")
        tip("malware-traffic-analysis.net (Brad Duncan) offers practice PCAPs you can analyze safely without running any malware.")
        video("1gItl6oNlgU", "How to Analyze Malware Traffic in Wireshark for Beginners", "Tech Explorer Labs")
        video("hL04q6fXHV8", "SF18US: Analyzing Windows malware traffic with Wireshark (Bradley Duncan)", "SharkFest Wireshark Developer and User Conference")
        video("pXamsIO5zU4", "Part 1 - Malware Traffic Analysis for Beginners | Wireshark/Tshark & PCAP Analysis", "Girithar Ram Ravindran")

        fill("Wireshark filter that shows only HTTP requests:", "http.___", listOf("request", "response", "host", "len"), 0, "`http.request` shows every request.", lang = "text")
        mcq("Lots of DNS queries for random domains returning NXDOMAIN suggests...", listOf("A broken DNS server", "A Domain Generation Algorithm (DGA)", "Windows Update", "A DDoS against us"), 1, "The malware tries many algorithm-generated domains until it finds a live one.")
        tf("In the lab, give the sample real internet access so its behavior is complete.", false, "Use INetSim/FakeNet. Real internet access is risky and can tip off the attacker.")
        mcq("Connecting to the same server every ~60 seconds on a regular schedule is called...", listOf("Handshake", "Beaconing", "Phishing", "Fragmentation"), 1, "A beacon is a routine check-in with the C2.")
        answer("In a TLS Client Hello, which field reveals the destination domain? (3-letter abbreviation)", "tls.handshake.extensions_server_name", "SNI", why = "Server Name Indication is visible even when the traffic is encrypted (unless ECH is used).")
        mcq("The REMnux tool that simulates DNS/HTTP/SMTP services for a sample is...", listOf("INetSim", "Ghidra", "Volatility", "jadx"), 0, "INetSim = Internet Services Simulation Suite.")

        analyst {
            lab("Download a practice PCAP from malware-traffic-analysis.net (the archive password is on the site). Open it in Wireshark inside the VM, not on the host.")
            lab("Use Statistics → Conversations and Statistics → HTTP → Requests to find the chattiest hosts.")
            detect("Block & monitor C2 domains/IPs on DNS firewalls and proxies; hunt for other hosts that contacted them.")
            detect("Detect beaconing in proxy logs by looking for steady-interval connections to rare domains.")
        }
        source(Sources.WIKI_C2, Sources.WIKI_DGA, Sources.WIRESHARK, Sources.INETSIM)
    }

    lesson("dy-sandbox", "Automated Sandboxes & Anti-Analysis", "CAPE, sandbox reports, and evasion tricks", 13) {
        h("Automated sandboxes")
        p("""A **sandbox** runs the sample in an instrumented VM and produces a report: processes, API calls, files, registry,
            network traffic, screenshots, and memory dumps. Examples: **CAPE** (open source, Cuckoo's successor), and online
            services like ANY.RUN, Hybrid Analysis, or Joe Sandbox.""")
        bullets(
            "**Pros**: fast, consistent, scales to hundreds of samples.",
            "**Cons**: can be fooled, limited run time, and public services expose samples/results to others.",
        )
        warn("Don't upload internal documents or samples from sensitive incidents to a public sandbox. Many services make results public by default.")
        h("Anti-analysis techniques (to recognize)")
        table(
            listOf("Category", "What the malware looks for"),
            listOf("VM detection", "VM vendor drivers/MAC addresses, process names like `vmtoolsd.exe`"),
            listOf("Debugger detection", "IsDebuggerPresent, PEB flags, timing checks (RDTSC)"),
            listOf("Delays", "Very long sleeps so the sandbox runs out of time"),
            listOf("User interaction", "Waiting for mouse movement or clicks"),
            listOf("Environment", "System language/keyboard, CPU/RAM count, uptime"),
        )
        p("""As an analyst, your job is to **recognize** these techniques in reports or code, then adjust the lab
            (e.g. add RAM, hide VM artifacts) or bypass them while debugging.""")
        info("ATT&CK mapping: Virtualization/Sandbox Evasion = **T1497**, Debugger Evasion = **T1622**.")

        mcq("Why would malware call Sleep for 10 minutes at startup?", listOf("To cool the CPU", "So the sandbox times out before the malicious behavior appears", "To wait for Windows Update", "To shrink the file"), 1, "Many sandboxes only run a sample for a few minutes.")
        tf("Public sandbox results are always private.", false, "Many services make analysis results public by default.")
        mcq("The MITRE ATT&CK technique for Virtualization/Sandbox Evasion is...", listOf("T1027", "T1055", "T1497", "T1566"), 2, "T1027 is obfuscation, T1055 injection, T1566 phishing.")
        answer("Which x86 instruction reads the CPU's time-stamp counter, often used to detect a debugger through timing gaps?", "anti_debug: ??? ; ... ; ??? ; compare the difference", "RDTSC", why = "If the gap between two RDTSC reads is too large, someone is probably single-stepping.")
        mcq("The sample checks for these processes. Which technique is it using?", listOf("Persistence", "VM environment detection", "Exfiltration", "Privilege escalation"), 1, "These are VMware/VirtualBox guest tool processes.",
            code = """
                vmtoolsd.exe
                VBoxService.exe
                VBoxTray.exe
            """)
        arrange(
            "Order an effective way to read a sandbox report:",
            "Check the score & key signatures",
            "Look at the process tree",
            "Check network & DNS activity",
            "Note files/registry keys created",
            "Extract IOCs & map them to ATT&CK",
            why = "From the big picture to the details, then to actionable output.",
        )

        analyst {
            lab("Read a public sandbox report for an old, well-known sample (search by family name) and identify the process tree and C2 domains. No need to download the sample.")
            lab("Read the CAPE documentation on how it extracts malware configuration (config extraction) automatically.")
            detect("Evasion is itself a detection signal: a program enumerating VM processes or checking for debuggers is not normal for office software.")
        }
        source(Sources.WIKI_SANDBOX, Sources.CAPE, Sources.MITRE_ATTACK)
    }
}
