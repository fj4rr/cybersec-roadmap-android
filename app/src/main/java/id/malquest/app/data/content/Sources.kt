package id.malquest.app.data.content

import id.malquest.app.data.SourceRef

/**
 * Every open source the course material is based on. The in-app text is rewritten/adapted in our own words,
 * with attribution to the original source. Because some sources are CC BY-SA, the MalQuest lesson text
 * is released under CC BY-SA 4.0. Sources with no-derivatives licenses (e.g. commercial books) are only
 * REFERENCED, never copied.
 */
object Sources {
    // ------------------------------------------------------------ encyclopedias & standards
    val WIKI_MALWARE = SourceRef("Wikipedia: Malware", "https://en.wikipedia.org/wiki/Malware", "CC BY-SA 4.0")
    val WIKI_RANSOMWARE = SourceRef("Wikipedia: Ransomware", "https://en.wikipedia.org/wiki/Ransomware", "CC BY-SA 4.0")
    val WIKI_PE = SourceRef("Wikipedia: Portable Executable", "https://en.wikipedia.org/wiki/Portable_Executable", "CC BY-SA 4.0")
    val WIKI_PACKER = SourceRef("Wikipedia: Executable compression", "https://en.wikipedia.org/wiki/Executable_compression", "CC BY-SA 4.0")
    val WIKI_SANDBOX = SourceRef("Wikipedia: Sandbox (computer security)", "https://en.wikipedia.org/wiki/Sandbox_(computer_security)", "CC BY-SA 4.0")
    val WIKI_HASH = SourceRef("Wikipedia: Cryptographic hash function", "https://en.wikipedia.org/wiki/Cryptographic_hash_function", "CC BY-SA 4.0")
    val WIKI_IOC = SourceRef("Wikipedia: Indicator of compromise", "https://en.wikipedia.org/wiki/Indicator_of_compromise", "CC BY-SA 4.0")
    val WIKI_C2 = SourceRef("Wikipedia: Command and control (malware)", "https://en.wikipedia.org/wiki/Command_and_control_(malware)", "CC BY-SA 4.0")
    val WIKI_DGA = SourceRef("Wikipedia: Domain generation algorithm", "https://en.wikipedia.org/wiki/Domain_generation_algorithm", "CC BY-SA 4.0")
    val WIKI_ENTROPY = SourceRef("Wikipedia: Entropy (information theory)", "https://en.wikipedia.org/wiki/Entropy_(information_theory)", "CC BY-SA 4.0")
    val WIKI_EICAR = SourceRef("Wikipedia: EICAR test file", "https://en.wikipedia.org/wiki/EICAR_test_file", "CC BY-SA 4.0")
    val WIKI_ROOTKIT = SourceRef("Wikipedia: Rootkit", "https://en.wikipedia.org/wiki/Rootkit", "CC BY-SA 4.0")
    val WIKI_X86_CC = SourceRef("Wikipedia: x86 calling conventions", "https://en.wikipedia.org/wiki/X86_calling_conventions", "CC BY-SA 4.0")
    val WIKI_MEMFOR = SourceRef("Wikipedia: Memory forensics", "https://en.wikipedia.org/wiki/Memory_forensics", "CC BY-SA 4.0")

    val NIST_800_83 = SourceRef(
        "NIST SP 800-83r1: Guide to Malware Incident Prevention and Handling",
        "https://csrc.nist.gov/pubs/sp/800/83/r1/final",
        "Public domain (US Government work)",
    )
    val NIST_800_61 = SourceRef(
        "NIST SP 800-61r3: Incident Response Recommendations",
        "https://csrc.nist.gov/pubs/sp/800/61/r3/final",
        "Public domain (US Government work)",
    )
    val MITRE_ATTACK = SourceRef(
        "MITRE ATT&CK® — © The MITRE Corporation",
        "https://attack.mitre.org/",
        "MITRE ATT&CK Terms of Use (royalty-free, attribution required)",
    )
    val MS_PE_FORMAT = SourceRef(
        "Microsoft Learn: PE Format",
        "https://learn.microsoft.com/en-us/windows/win32/debug/pe-format",
        "CC BY 4.0 (docs) / MIT (code)",
    )
    val MS_SYSINTERNALS = SourceRef(
        "Microsoft Learn: Sysinternals (Process Monitor, Process Explorer, Autoruns, Sysmon)",
        "https://learn.microsoft.com/en-us/sysinternals/",
        "CC BY 4.0 (docs)",
    )
    val MS_WIN32_API = SourceRef(
        "Microsoft Learn: Win32 API reference",
        "https://learn.microsoft.com/en-us/windows/win32/api/",
        "CC BY 4.0 (docs)",
    )

    // ------------------------------------------------------------ open books & courses
    val RE4B = SourceRef(
        "Reverse Engineering for Beginners — Dennis Yurichev",
        "https://beginners.re/",
        "CC BY-SA 4.0",
    )
    val WIKIBOOKS_X86 = SourceRef("Wikibooks: x86 Disassembly", "https://en.wikibooks.org/wiki/X86_Disassembly", "CC BY-SA 4.0")
    val OWASP_MASTG = SourceRef(
        "OWASP Mobile Application Security Testing Guide (MASTG)",
        "https://mas.owasp.org/MASTG/",
        "CC BY-SA 4.0",
    )
    val ANDROID_DOCS = SourceRef(
        "Android Developers: App manifest & permissions",
        "https://developer.android.com/guide/topics/manifest/manifest-intro",
        "CC BY 2.5 (content) / Apache-2.0 (code)",
    )
    val PMA_BOOK = SourceRef(
        "Practical Malware Analysis — Sikorski & Honig (No Starch Press)",
        "https://nostarch.com/malware",
        "Publisher copyright — referenced as further reading only, not copied",
    )

    // ------------------------------------------------------------ open-source tool documentation
    val YARA_DOCS = SourceRef("YARA documentation (VirusTotal)", "https://yara.readthedocs.io/", "BSD-3-Clause")
    val CAPA = SourceRef("capa — Mandiant FLARE", "https://github.com/mandiant/capa", "Apache-2.0")
    val FLOSS = SourceRef("FLOSS (FLARE Obfuscated String Solver)", "https://github.com/mandiant/flare-floss", "Apache-2.0")
    val FLARE_VM = SourceRef("FLARE-VM — Mandiant", "https://github.com/mandiant/flare-vm", "Apache-2.0")
    val REMNUX = SourceRef("REMnux: A Linux Toolkit for Malware Analysis", "https://docs.remnux.org/", "Referenced only (see site for license)")
    val GHIDRA = SourceRef("Ghidra — NSA", "https://github.com/NationalSecurityAgency/ghidra", "Apache-2.0")
    val X64DBG = SourceRef("x64dbg documentation", "https://help.x64dbg.com/", "GPL-3.0 (tool)")
    val VOLATILITY3 = SourceRef("Volatility 3 documentation", "https://volatility3.readthedocs.io/", "Volatility Software License 1.0")
    val WIRESHARK = SourceRef("Wireshark User's Guide", "https://www.wireshark.org/docs/wsug_html_chunked/", "GPL-2.0")
    val INETSIM = SourceRef("INetSim — Internet Services Simulation Suite", "https://www.inetsim.org/", "GPL-3.0 (tool)")
    val CAPE = SourceRef("CAPE Sandbox documentation", "https://capev2.readthedocs.io/", "GPL-3.0 (tool)")
    val SIGMA = SourceRef("Sigma — generic signature format for SIEM", "https://github.com/SigmaHQ/sigma", "Detection Rule License 1.1")
    val JADX = SourceRef("jadx — Dex to Java decompiler", "https://github.com/skylot/jadx", "Apache-2.0")
    val MOBSF = SourceRef("Mobile Security Framework (MobSF)", "https://github.com/MobSF/Mobile-Security-Framework-MobSF", "GPL-3.0 (tool)")
    val STIX = SourceRef("OASIS STIX 2.1", "https://oasis-open.github.io/cti-documentation/", "OASIS IPR Policy (open specification)")

    /** All sources, for the About screen. */
    val all: List<SourceRef> = listOf(
        WIKI_MALWARE, WIKI_RANSOMWARE, WIKI_PE, WIKI_PACKER, WIKI_SANDBOX, WIKI_HASH, WIKI_IOC, WIKI_C2, WIKI_DGA,
        WIKI_ENTROPY, WIKI_EICAR, WIKI_ROOTKIT, WIKI_X86_CC, WIKI_MEMFOR,
        NIST_800_83, NIST_800_61, MITRE_ATTACK, MS_PE_FORMAT, MS_SYSINTERNALS, MS_WIN32_API,
        RE4B, WIKIBOOKS_X86, OWASP_MASTG, ANDROID_DOCS, PMA_BOOK,
        YARA_DOCS, CAPA, FLOSS, FLARE_VM, REMNUX, GHIDRA, X64DBG, VOLATILITY3, WIRESHARK, INETSIM, CAPE, SIGMA, JADX, MOBSF, STIX,
    )
}
