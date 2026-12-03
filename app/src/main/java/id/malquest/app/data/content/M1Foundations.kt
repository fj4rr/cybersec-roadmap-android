package id.malquest.app.data.content

val M1Foundations = module(
    id = "m1",
    number = 1,
    title = "Malware Analysis Foundations",
    description = "Know the enemy, build a safe lab, and learn the analyst workflow from triage to report.",
    icon = "🧭",
) {
    lesson("ma-intro", "What Is Malware?", "Definitions, families, and why we analyze", 12) {
        h("Definition")
        p("""**Malware** (malicious software) is software deliberately built to disrupt, damage, steal data from,
            or gain unauthorized access to a system. What separates malware from an ordinary bug is **intent**:
            its behavior is designed to harm the system's owner.""")
        h("Types of malware")
        p("The categories overlap. A single modern sample can be a loader, a stealer, and a backdoor all at once.")
        table(
            listOf("Type", "Key trait"),
            listOf("Virus", "Attaches to other files/programs and spreads when they run"),
            listOf("Worm", "Spreads on its own over the network, no user action needed"),
            listOf("Trojan", "Poses as legitimate software so the victim runs it"),
            listOf("Ransomware", "Encrypts and/or steals data, then demands payment"),
            listOf("RAT / Backdoor", "Gives the attacker remote control"),
            listOf("Infostealer", "Steals credentials, cookies, crypto wallets"),
            listOf("Rootkit", "Hides malware at the OS/kernel level"),
            listOf("Bot", "Victim machines controlled together as a botnet (DDoS, spam)"),
            listOf("Loader / Dropper", "First stage that downloads or drops the next payload"),
        )
        h("Why analyze malware?")
        bullets(
            "**Incident response**: what did this sample do on our network, and how bad is it?",
            "**Detection**: build indicators (hashes, domains, YARA/Sigma rules) so similar attacks get caught.",
            "**Recovery**: find the persistence mechanisms so cleanup is complete.",
            "**Threat intelligence**: link the sample to a campaign or threat actor.",
        )
        info("The analyst's goal is not to \"understand every byte\" but to answer the questions the organization needs answered, as quickly and safely as possible.")
        safety("Everything in this app is defensive. Never run malware on your personal device or a work network. The next lesson covers how to build a safe lab.")
        video("qjZuI0FT9Z8", "Malware Overview", "Computerphile")
        video("pLluFxHrc30", "How WanaCrypt Encrypts Your Files", "Computerphile")
        video("tOlrV51v5MQ", "Intro to Malware Analysis for Beginners | TryHackMe SOC Level 1", "WireDogSec")

        mcq("Malware that spreads by itself over the network WITHOUT a user running it is called...", listOf("Trojan", "Worm", "Virus", "Adware"), 1, "A worm self-replicates over the network (WannaCry abused SMB, for example).")
        mcq("A free \"PDF Converter\" app secretly opens remote access to the PC. The best label is...", listOf("Worm", "Rootkit", "Trojan / RAT", "Ransomware"), 2, "Posing as legitimate software = Trojan; giving remote access = RAT.")
        tf("A malware sample can only belong to one category.", false, "Categories overlap, e.g. a loader that also steals credentials.")
        mcq("In incident response, the main goal of malware analysis is to...", listOf("Rewrite the malware", "Answer questions that drive detection, containment, and recovery", "Hack back the attacker's server", "Share the sample on social media"), 1, "Analysis supports IR decisions: scope, IOCs, and how to clean up.")
        answer("A first-stage component whose job is to download the next payload is called? (one word)", "Stage 1 → download → Stage 2 (main payload)", "loader", "downloader", "dropper", why = "A loader/downloader fetches the payload from the internet; a dropper carries the payload inside itself.")
        arrange(
            "Put a typical modern ransomware intrusion in order:",
            "Initial access (phishing / leaked credentials)",
            "Loader pulls down extra tooling",
            "Lateral movement across the network",
            "Data exfiltration",
            "File encryption & ransom note",
            why = "Modern ransomware often steals data before encrypting it (double extortion).",
        )

        analyst {
            lab("Open MITRE ATT&CK, look up one malware family (e.g. S0366 WannaCry) and note the techniques it uses. No sample needed.")
            lab("Read one public CISA #StopRansomware advisory and mark the sections on initial access, persistence, and IOCs.")
            detect("The malware category drives priorities: an infostealer means rotating every credential; ransomware means checking backups and exfiltration.")
            detect("Use a consistent taxonomy in incident tickets so reports can be searched and compared.")
        }
        source(Sources.WIKI_MALWARE, Sources.WIKI_RANSOMWARE, Sources.NIST_800_83, Sources.MITRE_ATTACK)
    }

    lesson("ma-lab", "Building a Safe Lab", "VMs, snapshots, and network isolation", 14) {
        h("Rule one: treat every sample as dangerous")
        p("""An analysis lab is an **isolated** and **restorable** environment. Malware is free to "wreck" the lab
            without touching real data, and you can return to a clean state in seconds.""")
        h("Minimum lab components")
        bullets(
            "**Hypervisor**: VirtualBox, VMware, or Hyper-V on a host separate from your daily work.",
            "**Windows analysis VM** with FLARE-VM (Mandiant's collection of analysis tools).",
            "**REMnux Linux VM** for static analysis, fake internet services (INetSim), and traffic capture.",
            "**Clean snapshot** before every analysis, reverted when you are done.",
            "**Host-only / internal network** so VMs cannot reach the internet or your LAN.",
        )
        code("text", """
            [ Windows VM (FLARE-VM) ] ──┐
                                        ├── internal network "labnet" (no internet)
            [ REMnux VM + INetSim   ] ──┘
            Windows VM's DNS & gateway point to the REMnux IP
        """, caption = "A simple lab topology")
        p("""**FLARE-VM** is Mandiant's open-source install script that turns a Windows VM into an analysis workstation
            (debuggers, disassemblers, PE viewers, and more). **REMnux** is a Linux distro with hundreds of malware analysis
            tools. They complement each other: Windows to run and debug Windows samples, REMnux for static analysis and
            to act as the "fake internet" for the Windows VM.""")
        h("Safe habits")
        bullets(
            "Store samples in an encrypted ZIP with the conventional password `infected` so they never run or get deleted by antivirus by accident.",
            "Rename samples (e.g. `sample.exe_`) so a stray double-click cannot launch them.",
            "Disable shared folders, bidirectional clipboard, and drag-and-drop between host and VM.",
            "**Defang** IOCs in reports: `hxxp://evil[.]com`, `192.168.1[.]10`, so they can't be clicked.",
            "Don't upload sensitive company files to public services (e.g. VirusTotal): uploads can be seen by others. Search the hash first.",
        )
        warn("Advanced malware may detect the VM and change its behavior. That's normal. What must never happen is a lab that leaks into the production network.")
        tip("To check that antivirus/EDR in the lab works, use the **EICAR test file**: an industry-standard string that is harmless but deliberately detected by every antivirus.")
        video("qGpEK33ENmM", "Ultimate Malware Analysis Lab Setup | FLARE VM + REMnux + Sandbox Guide", "Zero Trust Labs")
        video("as6qWIV8lWM", "Malware Analysis Basics - Setting up Remnux Virtual Machine", "CryptoW@re")

        mcq("The SAFEST VM network mode for running a sample is...", listOf("Bridged to home Wi-Fi", "NAT with internet", "Host-only / internal network", "Directly on the laptop, no VM"), 2, "Host-only/internal cuts off the internet and the LAN.")
        tf("The clean snapshot should be taken AFTER running the sample.", false, "Take the clean snapshot before, then revert the VM after the analysis.")
        answer("What is the conventional password for ZIP archives holding malware samples?", "sample.zip  (AES-256)", "infected", why = "The community convention (MalwareBazaar, vx-underground, etc.) is `infected`.")
        fill("Defang this URL so it is safe to put in a report:", "hxxps://update-check___com/payload", listOf("[.]", ".", "/", ":"), 0, "Dots become `[.]` and `http` becomes `hxxp` so the link is dead.")
        mcq("Why rename a sample to `.exe_`?", listOf("To make it smaller", "So an accidental double-click won't execute it", "To evade antivirus", "YARA requires it"), 1, "Windows won't run `.exe_` as a program by default.")
        arrange(
            "Order the steps of one analysis session in the lab:",
            "Revert the VM to the clean snapshot",
            "Move the sample (encrypted ZIP) into the VM",
            "Start the monitoring tools",
            "Analyze and take notes",
            "Revert the VM to the clean snapshot again",
            why = "Always start and finish from a clean state.",
        )

        analyst {
            lab("Install VirtualBox, create an internal network named `labnet`, and confirm the VM cannot `ping 8.8.8.8`.")
            lab("Take a snapshot named `clean`. Create a text file on the VM's desktop, then revert and prove the file is gone.")
            lab("Test the antivirus in the VM with the EICAR test file from eicar.org (not real malware).")
            detect("In an organization, the analysis lab must be inventoried and kept out of the production domain so it doesn't trigger false incidents.")
        }
        source(Sources.FLARE_VM, Sources.REMNUX, Sources.INETSIM, Sources.WIKI_EICAR, Sources.NIST_800_83)
    }

    lesson("ma-triage", "Workflow, Hashes & IOCs", "Fast triage before deep analysis", 13) {
        h("Four stages of analysis")
        p("Analysis usually moves from fast and safe toward slow and deep:")
        table(
            listOf("Stage", "Example activities", "Runs the sample?"),
            listOf("Basic static", "Hashes, file type, strings, imports, PE header", "No"),
            listOf("Basic dynamic", "Sandbox, Procmon, network traffic", "Yes (in the lab)"),
            listOf("Advanced static", "Disassembly/decompilation in Ghidra", "No"),
            listOf("Advanced dynamic", "Debugging in x64dbg", "Yes (in the lab)"),
        )
        h("Hashes: a file's fingerprint")
        p("""Cryptographic hashes (MD5, SHA-1, **SHA-256**) turn a file into a short, unique string. Change one byte and the
            hash changes completely. SHA-256 is the standard for sharing IOCs. MD5 is still common for lookups even though it
            is vulnerable to collisions.""")
        code("bash", """
            sha256sum invoice.exe_
            # 3f1c...e9a2  invoice.exe_
            file invoice.exe_
            # PE32 executable (GUI) Intel 80386, for MS Windows
        """)
        p("""Besides regular hashes there are **fuzzy hashes** (ssdeep, TLSH) that measure similarity between files, and the
            **imphash** (a hash of the PE import table) that groups samples built from similar code.""")
        h("Indicators of Compromise (IOCs)")
        bullets(
            "**Atomic**: hashes, IPs, domains, URLs, email addresses.",
            "**Host**: mutex names, file paths, registry keys, service names.",
            "**Behavioral**: chains of actions, e.g. Word launching PowerShell that downloads a file.",
        )
        info("The Pyramid of Pain: hashes are trivial for attackers to change, while behaviors/TTPs are the hardest. The best detections target behavior.")
        tip("Triage almost always starts the same way: compute the SHA-256 and look it up in threat intel. Someone may already have analyzed it.")

        mcq("Which stage does NOT run the sample?", listOf("Basic dynamic", "Basic static", "Debugging", "Sandbox"), 1, "Static analysis inspects the file without executing it.")
        answer("How many hex characters long is a SHA-256 hash?", "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", "64", why = "256 bits / 4 bits per hex digit = 64 characters.")
        mcq("This 32-hex-character hash is most likely...", listOf("SHA-256", "SHA-1", "MD5", "ssdeep"), 2, "MD5 = 128 bits = 32 hex digits. SHA-1 is 40 digits.", code = "d41d8cd98f00b204e9800998ecf8427e")
        tf("Changing a single byte of a file completely changes its SHA-256.", true, "That's the avalanche effect of cryptographic hashes.")
        mcq("Which indicator is HARDEST for an attacker to change?", listOf("File hash", "IP address", "Domain name", "Behavior pattern / TTP"), 3, "Changing how they operate (TTPs) costs far more than recompiling or swapping a domain.")
        fill("The hash computed from the PE import table to group samples:", "___hash", listOf("imp", "ss", "sha", "md"), 0, "imphash is built from the list of imported DLLs and functions.")
        arrange(
            "Order the safe first triage steps:",
            "Compute the sample's SHA-256",
            "Look the hash up in threat intel",
            "Identify the file type",
            "Extract strings & imports",
            "Decide whether dynamic analysis is needed",
            why = "Start with what's cheap and doesn't run the sample.",
        )

        analyst {
            lab("Compute the SHA-256 and MD5 of any file on your machine (e.g. `notepad.exe`) with `Get-FileHash` (PowerShell) or `sha256sum`.")
            lab("Change one character of a text file, hash it again, and compare.")
            detect("Feed hashes, domains, and IPs from reports into your EDR/SIEM for retro-hunting: have they ever been seen on our network?")
            detect("Prioritize behavior-based detections (Sigma, EDR rules) because hashes change easily.")
        }
        source(Sources.WIKI_HASH, Sources.WIKI_IOC, Sources.NIST_800_61, Sources.PMA_BOOK)
    }
}
