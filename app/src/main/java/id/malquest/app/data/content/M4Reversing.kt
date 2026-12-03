package id.malquest.app.data.content

val M4Reversing = module(
    id = "m4",
    number = 4,
    title = "Reverse Engineering",
    description = "Read assembly, use Ghidra & x64dbg, and understand manual unpacking.",
    icon = "🧩",
) {
    lesson("re-asm", "x86/x64 Assembly for Analysts", "Registers, calling conventions, and loop patterns", 18) {
        h("Enough to read, not to write")
        p("""Malware analysts rarely write assembly, but they must be able to **read** common patterns: function calls,
            comparisons, loops, and byte manipulation. Decompilers help, but their output still needs checking against the disassembly.""")
        h("Key registers (x64)")
        bullets(
            "`rax`: function return value.",
            "`rcx`, `rdx`, `r8`, `r9`: the first four arguments (Windows x64).",
            "`rsp`: top of the stack; `rbp`: frame base (optional).",
            "`rip`: address of the next instruction.",
            "`eax`/`ax`/`al` are the low 32/16/8 bits of `rax`.",
        )
        h("Calling conventions")
        table(
            listOf("Convention", "Arguments", "Who cleans the stack"),
            listOf("cdecl (x86)", "Pushed on the stack, right to left", "The caller"),
            listOf("stdcall (x86, WinAPI)", "Pushed on the stack, right to left", "The callee"),
            listOf("Microsoft x64", "RCX, RDX, R8, R9, rest on the stack + 32-byte shadow space", "The caller"),
            listOf("System V x64 (Linux)", "RDI, RSI, RDX, RCX, R8, R9", "The caller"),
        )
        h("Patterns you'll see often")
        code("asm", """
            ; WinAPI call on x64: CreateFileW(path, access, ...)
            lea  rcx, [rel path]        ; arg1
            mov  edx, 0x40000000        ; arg2 = GENERIC_WRITE
            xor  r8d, r8d               ; arg3 = 0
            call qword [rel CreateFileW]
            test rax, rax               ; check the result
        """)
        code("asm", """
            ; Single-byte XOR decode loop (classic obfuscation pattern)
                xor  ecx, ecx
            decode:
                mov  al, [rsi+rcx]
                xor  al, 0x5A
                mov  [rsi+rcx], al
                inc  ecx
                cmp  ecx, 16
                jl   decode
        """, caption = "Spot the pattern: read byte → XOR constant → write back → repeat")
        tip("When you find an XOR loop, note the key, then decode the data statically with Python/CyberChef. No need to run the sample.")

        answer("In the decode loop above, what is the XOR key? (0x.. format)", "xor al, 0x5A", "0x5A", "0x5a", "5A", why = "It's the constant in `xor al, 0x5A`.")
        answer("How many bytes does that loop decode?", "cmp ecx, 16\njl decode", "16", why = "ecx starts at 0 and the loop stops when ecx = 16, so 16 iterations.")
        mcq("On Windows x64, a function's FIRST argument is passed in...", listOf("RAX", "RCX", "RDI", "The stack"), 1, "Microsoft x64: RCX, RDX, R8, R9.")
        mcq("The register that holds a function's return value is...", listOf("RBX", "RSP", "RAX", "RIP"), 2, "The result is in RAX/EAX.")
        tf("With stdcall, the callee cleans the arguments off the stack.", true, "That's why 32-bit WinAPI functions end with `ret N`.")
        fill("The efficient way to zero a register:", "___ eax, eax", listOf("xor", "add", "mov", "cmp"), 0, "x XOR x = 0, and the instruction is short.", lang = "asm")

        analyst {
            lab("Compile a small C program of your own that XORs an array, open it in Ghidra, and match the loop in the disassembly to your C code.")
            lab("Practice with legal crackmes on crackmes.one or picoCTF reversing challenges to build assembly-reading skills.")
            detect("Unique constants in a decode loop (key, length) can become a YARA hex string with wildcards.")
        }
        source(Sources.RE4B, Sources.WIKIBOOKS_X86, Sources.WIKI_X86_CC)
    }

    lesson("re-tools", "Ghidra & x64dbg", "Disassembler/decompiler and debugger", 17) {
        h("Ghidra: advanced static analysis")
        p("""**Ghidra** is the NSA's open-source reverse engineering suite. It disassembles machine code and shows a
            pseudo-C **decompiler** view so the program's logic is easier to read.""")
        bullets(
            "**Import & Auto Analyze**: Ghidra identifies functions, strings, and references.",
            "**Symbol Tree → Imports**: start from interesting APIs (e.g. `CreateRemoteThread`).",
            "**Defined Strings**: find unique strings, then follow the **XREF** (cross-reference) to the code using them.",
            "**Rename & retype**: change `FUN_00401a30` to `decrypt_config` once you understand it. This is the key to productivity.",
            "**Bookmarks & comments**: document findings for the report.",
        )
        h("x64dbg: advanced dynamic analysis")
        p("""**x64dbg** is an open-source debugger for Windows. A debugger lets you run the sample instruction by instruction,
            inspect registers and memory, and pause execution at chosen points. Only use it inside the lab VM.""")
        table(
            listOf("Key / command", "Function"),
            listOf("F2", "Toggle a breakpoint on an instruction"),
            listOf("F7", "Step into (enter the function)"),
            listOf("F8", "Step over (skip the function)"),
            listOf("F9", "Run until the next breakpoint"),
            listOf("bp VirtualAlloc", "Breakpoint on an API (type in the command bar)"),
            listOf("Follow in Dump", "View memory at a given address"),
        )
        tip("A common strategy: set breakpoints on interesting APIs (memory allocation, crypto, network), run, then inspect arguments and buffers when it stops.")
        warn("A debugger means the sample REALLY runs. Make sure the VM is isolated and has a clean snapshot.")
        video("OFAxXXcLXbc", "Ghidra Tutorial for Beginners — Reverse Engineering Your First Program", "Dungeons and Diving - Cyber")
        video("d4Pgi5XML8E", "HackadayU: Reverse Engineering with Ghidra Class 1", "HACKADAY")

        mcq("The Ghidra feature that shows where a string or function is used is...", listOf("Patch", "XREF / cross-reference", "Hex editor", "Script manager"), 1, "XREFs link data/functions to the code that uses them.")
        mcq("In x64dbg, the step-over key is...", listOf("F2", "F7", "F8", "F9"), 2, "F7 step into, F8 step over, F9 run, F2 breakpoint.")
        tf("Ghidra runs the sample to produce its decompiler output.", false, "Ghidra works statically; it never executes the sample.")
        fill("Break when the sample allocates memory:", "bp ___", listOf("VirtualAlloc", "MessageBoxA", "ExitProcess", "lstrlenA"), 0, "Memory allocation often comes right before a payload is unpacked.", lang = "text")
        answer("Which agency developed and open-sourced Ghidra? (abbreviation)", "Apache-2.0, 2019", "NSA", why = "The US National Security Agency released Ghidra in 2019.")
        arrange(
            "Order a Ghidra workflow:",
            "Create a project & import the sample",
            "Run auto-analysis",
            "Look for interesting imports/strings",
            "Follow XREFs to the related functions",
            "Rename functions & variables once understood",
            why = "Start from clues (imports/strings), then build understanding while naming things.",
        )

        analyst {
            lab("Open a small legitimate program in Ghidra, find `main`/`WinMain`, and rename three functions based on their behavior.")
            lab("In x64dbg (in the VM), open `notepad.exe`, set `bp CreateFileW`, then save a file and watch the path argument in RCX.")
            detect("A config-decryption function understood in Ghidra can become a Python config extractor for thousands of samples.")
        }
        source(Sources.GHIDRA, Sources.X64DBG, Sources.RE4B)
    }

    lesson("re-unpack", "Unpacking & Injection Concepts", "Finding the real payload in memory", 16) {
        h("Why manual unpacking?")
        p("""Custom packers have no automatic tool like `upx -d`. But since the program must eventually run, the original code
            **will** appear in memory. Manual unpacking means stopping the sample right after the payload is unpacked and
            copying (dumping) it for static analysis.""")
        h("Common self-unpacking pattern")
        code("text", """
            1. VirtualAlloc(...)            → request new memory
            2. write/decrypt payload        → buffer holds "MZ..." or shellcode
            3. VirtualProtect(..., RX)      → make it executable
            4. jmp/call into the buffer     → run the real payload
        """)
        bullets(
            "Break on `VirtualAlloc`, then **Execute till return** to get the buffer address in RAX.",
            "**Follow in Dump** at that address; continue until an `MZ` header or code shows up.",
            "Dump that memory region (e.g. via Memory Map → Dump, or the Scylla plugin to rebuild imports).",
            "Analyze the dump in PE-bear/Ghidra; the payload is often no longer packed.",
        )
        h("Process injection (to recognize, not to build)")
        p("""Many loaders don't run the payload in their own process but inject it into another one (**T1055**).
            One variant, **process hollowing** (T1055.012), is recognizable by this API sequence:""")
        code("text", """
            CreateProcessW(..., CREATE_SUSPENDED)
            NtUnmapViewOfSection / ZwUnmapViewOfSection
            VirtualAllocEx  →  WriteProcessMemory
            SetThreadContext
            ResumeThread
        """, caption = "Typical process hollowing API sequence (for detection & breakpoints)")
        tip("A breakpoint on `WriteProcessMemory` lets the analyst see the payload buffer about to be injected, and dump it.")
        info("These techniques are covered so analysts can recognize and detect them. Practice only with training samples in an isolated lab.")
        video("YXnNO3TipvM", "Unpacking Redaman Malware & Basics of Self-Injection Packers - ft. OALabs", "LiveOverflow")
        video("Min6DWTHDBw", "Reverse Engineering Quick Tip - Unpacking Process Injection With a Single Breakpoint", "OALabs")
        video("hOxthqy2hdA", "Performing Basic Triage Analysis and Unpacking with x64dbg", "Dr Josh Stroschein - The Cyber Yeti")

        mcq("Why must the real payload appear in memory at some point?", listOf("Windows decrypts it automatically", "Code must be in its original form for the CPU to execute it", "Antivirus forces it", "It doesn't have to"), 1, "The CPU can only execute instructions that have been unpacked.")
        mcq("After breaking on VirtualAlloc and using Execute till return, the new buffer's address is in...", listOf("RCX", "RAX", "RSP", "RIP"), 1, "A function's return value is in RAX.")
        arrange(
            "Order the process hollowing API sequence:",
            "CreateProcessW (CREATE_SUSPENDED)",
            "NtUnmapViewOfSection",
            "VirtualAllocEx",
            "WriteProcessMemory",
            "SetThreadContext",
            "ResumeThread",
            why = "The process is created suspended, emptied & replaced, the thread context is changed, then it resumes.",
        )
        answer("Which 2-character header do you look for in a memory buffer as a sign a PE has been unpacked?", "Follow in Dump → 4D 5A 90 00 ...", "MZ", why = "4D 5A = 'MZ', the start of every PE file.")
        tf("Process hollowing maps to MITRE ATT&CK T1055.012.", true, "It's a sub-technique of Process Injection (T1055).")
        fill("The API that makes memory executable:", "kernel32!___", listOf("VirtualProtect", "ReadFile", "GetTickCount", "CloseHandle"), 0, "VirtualProtect changes page protection (e.g. to PAGE_EXECUTE_READ).")

        analyst {
            lab("Follow the unpacking exercises from the videos above using the training samples they mention, only in an isolated VM with a snapshot.")
            lab("Pack a program of your own with UPX, then try to unpack it MANUALLY in x64dbg (find the tail jump to the OEP) as a safe exercise.")
            detect("EDR and Sysmon (Event ID 8: CreateRemoteThread, Event ID 10: ProcessAccess) help detect injection.")
            detect("Memory scanning (e.g. Volatility `malfind`) finds RWX regions holding code/MZ with no backing file on disk.")
        }
        source(Sources.MITRE_ATTACK, Sources.X64DBG, Sources.MS_WIN32_API, Sources.PMA_BOOK)
    }
}
