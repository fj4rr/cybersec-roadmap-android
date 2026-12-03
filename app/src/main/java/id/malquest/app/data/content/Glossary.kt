package id.malquest.app.data.content

import id.malquest.app.data.GlossaryTerm

/** Glossary of malware analysis terms, linked to the lesson that covers each one. */
object Glossary {
    val terms: List<GlossaryTerm> = listOf(
        GlossaryTerm("Anti-analysis", "Techniques malware uses to detect or hinder VMs, sandboxes, and debuggers.", "dy-sandbox"),
        GlossaryTerm("APK", "Android app package; essentially a ZIP archive holding the manifest, DEX code, and resources.", "mob-apk"),
        GlossaryTerm("ATT&CK", "MITRE's knowledge base of real-world adversary tactics and techniques.", "det-report"),
        GlossaryTerm("Base64", "Binary-to-text encoding using 64 characters; often used to disguise strings.", "st-strings"),
        GlossaryTerm("Beaconing", "Malware checking in with its C2 server at a fairly regular interval.", "dy-net"),
        GlossaryTerm("C2 (Command and Control)", "Infrastructure an attacker uses to control malware.", "dy-net"),
        GlossaryTerm("Calling convention", "Rules for how arguments are passed and who cleans the stack when calling a function.", "re-asm"),
        GlossaryTerm("capa", "Mandiant tool that statically detects a file's capabilities and maps them to ATT&CK.", "st-imports"),
        GlossaryTerm("Decompiler", "Turns machine code/bytecode back into pseudo high-level code (e.g. Ghidra, jadx).", "re-tools"),
        GlossaryTerm("Defang", "Writing IOCs so they can't be clicked, e.g. hxxp://evil[.]com.", "ma-lab"),
        GlossaryTerm("DEX", "Dalvik Executable: the bytecode format of Android apps.", "mob-apk"),
        GlossaryTerm("DGA", "Domain Generation Algorithm: generates many random domains to find a live C2 server.", "dy-net"),
        GlossaryTerm("Dropper", "Malware that carries a payload inside itself and drops it to disk or memory.", "ma-intro"),
        GlossaryTerm("EICAR", "A standard test file that is harmless but deliberately detected by every antivirus.", "ma-lab"),
        GlossaryTerm("Entropy", "A measure of data randomness (0–8 bits/byte); high values suggest compression/encryption.", "st-packer"),
        GlossaryTerm("Entry point", "The address (RVA) of the first instruction run when a program starts.", "st-pe"),
        GlossaryTerm("FLOSS", "Mandiant tool that extracts hidden strings and stack strings.", "st-strings"),
        GlossaryTerm("Hash", "A file fingerprint (MD5, SHA-1, SHA-256); changes completely if a single byte changes.", "ma-triage"),
        GlossaryTerm("IAT", "Import Address Table: the list of DLL functions a PE program imports.", "st-imports"),
        GlossaryTerm("Imphash", "A hash of the import table, used to group similar samples.", "ma-triage"),
        GlossaryTerm("INetSim", "Internet services simulator for analysis labs (DNS, HTTP, SMTP, etc.).", "dy-net"),
        GlossaryTerm("IOC", "Indicator of Compromise: an artifact that signals a compromise (hash, domain, IP, mutex).", "ma-triage"),
        GlossaryTerm("Loader", "First-stage malware that downloads or loads the next payload.", "ma-intro"),
        GlossaryTerm("malfind", "Volatility plugin that finds suspicious executable memory regions.", "det-memory"),
        GlossaryTerm("OEP", "Original Entry Point: the real program's entry point once the packer stub finishes.", "st-packer"),
        GlossaryTerm("Overlay", "Data appended after a PE file's last section; on Android, a fake screen drawn over another app.", "st-pe"),
        GlossaryTerm("Packer", "A program that compresses/encrypts an executable and unpacks it at runtime.", "st-packer"),
        GlossaryTerm("PE", "Portable Executable: the file format of Windows programs (.exe, .dll, .sys).", "st-pe"),
        GlossaryTerm("Persistence", "How malware survives a reboot (Run keys, services, scheduled tasks).", "dy-host"),
        GlossaryTerm("Process hollowing", "Creating a legitimate process suspended, then replacing its contents with other code (T1055.012).", "re-unpack"),
        GlossaryTerm("Process injection", "Running code inside another process's address space (T1055).", "re-unpack"),
        GlossaryTerm("Ransomware", "Malware that encrypts and/or steals data, then demands a ransom.", "ma-intro"),
        GlossaryTerm("RAT", "Remote Access Trojan: gives an attacker remote control of a device.", "ma-intro"),
        GlossaryTerm("Rootkit", "Malware that hides itself or other malware at the OS/kernel level.", "det-memory"),
        GlossaryTerm("RVA", "Relative Virtual Address: an address relative to the ImageBase once the file is loaded.", "st-pe"),
        GlossaryTerm("Sandbox", "An isolated environment that runs a sample and records its behavior automatically.", "dy-sandbox"),
        GlossaryTerm("Sigma", "A generic detection rule format for logs that converts to many SIEMs.", "det-report"),
        GlossaryTerm("Snapshot", "A saved VM state you can restore (revert) at any time.", "ma-lab"),
        GlossaryTerm("Stack strings", "Strings built character by character on the stack to evade `strings`.", "st-strings"),
        GlossaryTerm("STIX", "OASIS standard format for sharing structured threat intelligence.", "det-report"),
        GlossaryTerm("Sysmon", "Sysinternals tool that logs detailed events into the Windows Event Log.", "dy-host"),
        GlossaryTerm("TLP", "Traffic Light Protocol: information-sharing labels (CLEAR, GREEN, AMBER, RED).", "det-report"),
        GlossaryTerm("TTP", "Tactics, Techniques, and Procedures: an attacker's behavior patterns.", "ma-triage"),
        GlossaryTerm("UTF-16LE", "2-bytes-per-character encoding Windows uses for \"wide\" strings.", "st-strings"),
        GlossaryTerm("XOR", "A symmetric bit operation; popular for simple obfuscation.", "st-strings"),
        GlossaryTerm("XREF", "Cross-reference: a pointer to where a function or data item is used.", "re-tools"),
        GlossaryTerm("YARA", "A rule language for recognizing files/memory by text and binary patterns.", "det-yara"),
    ).sortedBy { it.term.lowercase() }

    fun search(query: String): List<GlossaryTerm> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return terms
        return terms.filter { q in it.term.lowercase() || q in it.definition.lowercase() }
    }
}
