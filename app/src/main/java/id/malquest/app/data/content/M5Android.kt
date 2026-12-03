package id.malquest.app.data.content

val M5Android = module(
    id = "m5",
    number = 5,
    title = "Android Malware",
    description = "Dissect an APK: the manifest, dangerous permissions, decompiling with jadx, and banking-trojan patterns.",
    icon = "📱",
) {
    lesson("mob-apk", "APK Anatomy & Dangerous Permissions", "Manifest, DEX, and red flags", 15) {
        h("An APK is just a ZIP file")
        p("""An **APK** is a ZIP archive (starting with `PK`, bytes `50 4B`) holding an Android app's code and resources.
            You can inspect it without installing the app.""")
        table(
            listOf("APK content", "Purpose"),
            listOf("AndroidManifest.xml", "Package name, components, permissions (binary XML)"),
            listOf("classes.dex", "Dalvik/ART bytecode (compiled Java/Kotlin)"),
            listOf("resources.arsc, res/", "Compiled resources"),
            listOf("assets/", "Raw files; sometimes an encrypted payload"),
            listOf("lib/<abi>/*.so", "Native libraries (ELF)"),
            listOf("META-INF/", "Signatures (v1 scheme); v2+ live in the signing block"),
        )
        h("Commonly abused permissions")
        table(
            listOf("Permission / feature", "Typical abuse"),
            listOf("RECEIVE_SMS, READ_SMS", "Stealing OTP codes"),
            listOf("BIND_ACCESSIBILITY_SERVICE", "Reading the screen & auto-clicking (banking trojans)"),
            listOf("SYSTEM_ALERT_WINDOW", "Overlays: fake login screens on top of banking apps"),
            listOf("BIND_NOTIFICATION_LISTENER_SERVICE", "Reading notifications containing OTPs/messages"),
            listOf("REQUEST_INSTALL_PACKAGES", "Installing a next-stage APK (dropper)"),
            listOf("BIND_DEVICE_ADMIN", "Blocking uninstall, locking the screen"),
        )
        info("A widespread scam sends fake APKs through chat apps (\"wedding invitation\", \"traffic ticket\", \"parcel tracking\") to steal SMS OTPs and take over accounts.")
        h("Analysis tools")
        code("bash", """
            unzip -l sample.apk_                    # list the archive
            apktool d sample.apk_ -o out/           # decode manifest + smali
            jadx-gui sample.apk_                    # decompile to Java
            aapt dump permissions sample.apk_       # list permissions
        """)
        code("xml", """
            <uses-permission android:name="android.permission.RECEIVE_SMS" />
            <uses-permission android:name="android.permission.READ_SMS" />
            <service android:name=".SyncService"
                android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE" ... />
            <receiver android:name=".SmsReceiver">
              <intent-filter><action android:name="android.provider.Telephony.SMS_RECEIVED" /></intent-filter>
            </receiver>
        """, caption = "Suspicious manifest snippet from an \"invitation\" app")
        tip("Compare the permissions with what the app claims to do. An invitation app doesn't need SMS or Accessibility access.")
        p("""**MobSF** can analyze an APK statically and automatically (permissions, components, strings, certificate), while the
            **OWASP MASTG** guide covers mobile app security testing techniques in depth.""")
        video("kKNyrDTJplM", "JADX Deep Dive: Reverse Engineering Android Applications", "Redfox Cybersecurity")

        answer("What are the first two ASCII characters of an APK file (since it's a ZIP)?", "50 4B 03 04", "PK", why = "\"PK\" comes from Phil Katz, creator of the ZIP format.")
        mcq("The file inside an APK that holds the app's bytecode is...", listOf("resources.arsc", "classes.dex", "MANIFEST.MF", "assets/config.json"), 1, "DEX = Dalvik Executable.")
        mcq("A \"Parcel Tracker\" app requests these. Which is most suspicious?", listOf("INTERNET", "RECEIVE_SMS + Accessibility Service", "ACCESS_NETWORK_STATE", "VIBRATE"), 1, "This combination is typical of OTP stealers / banking trojans.")
        tf("SYSTEM_ALERT_WINDOW can be abused to show a fake login screen over another app.", true, "This is called an overlay attack.")
        fill("Decompile an APK to readable Java:", "___ sample.apk_", listOf("jadx-gui", "strings", "upx -d", "vol -f"), 0, "jadx turns DEX into readable Java.", lang = "bash")
        arrange(
            "Order a static triage of a suspicious APK:",
            "Compute the SHA-256 & look it up in threat intel",
            "Read the AndroidManifest (permissions & components)",
            "Decompile with jadx",
            "Look for URLs/endpoints & encrypted strings",
            "Report IOCs & techniques",
            why = "The manifest gives a quick overview before you dive into the code.",
        )

        analyst {
            lab("Grab the APK of a legitimate open-source app (e.g. from F-Droid), open it in jadx-gui, and find the main Activity from the manifest.")
            lab("Run `aapt dump permissions` or view the manifest via apktool, then judge whether the permissions fit the app's purpose.")
            detect("In MDM/enterprise settings, block installs from unknown sources and watch for apps holding Accessibility + SMS.")
            detect("Train users: never install an APK sent over chat, even from a known contact.")
        }
        source(Sources.OWASP_MASTG, Sources.ANDROID_DOCS, Sources.JADX, Sources.MOBSF, Sources.MITRE_ATTACK)
    }
}
