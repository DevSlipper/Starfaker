# FakeStar 1.0.0 for OneClient

For Minecraft Java 1.8.9, Ornithe Calamus Gen 2, Java 25. Built with Fabric Loader 0.20.1. This edition is incompatible with Gen 1.

## Install on Windows

1. Close Minecraft. In OneClient select the 1.8.9 installation and open its Mods section or the mods folder for that instance.
2. Remove the previous FakeStar JAR. Add FakeStar-OneClient-1.0.3.jar and restart the game.
3. Enter /fakestar in chat. This is a command-only mod without a OneConfig menu. Check logs/latest.log in the same instance for fakestar 1.0.3 if it does not respond.
4. Join mc.hypixel.net and run /fakestar set 1000. Use /fakestar preview to see the badge.

## Commands

| Command | Result |
|---|---|
| /fakestar | Show current state and help |
| /fakestar set 1234 | Store a whole number from 0 through 999999 and enable it |
| /fakestar preview | Show the stored prestige locally, even when disabled |
| /fakestar debug | Show the last sidebar title and level row locally, with formatting codes visible |
| /fakestar disable | Display real values and retain the selection |
| /fakestar enable | Show the stored level |
| /fakestar reset | Disable and clear the selection to zero |

Starts disabled. Settings are stored per game directory in config/fakestar.properties and apply to the current session username. Normal typed commands are intercepted at Screen.sendChatMessage. The mod sends no update to the server. Preview works outside Hypixel. To remove the mod, close Minecraft and remove the JAR.

## Rebuild on Windows

Install a 64-bit JDK 25, set JAVA_HOME to the JDK directory, and extract the entire source ZIP. In PowerShell inside the Star103 folder run

    & "$env:JAVA_HOME\\bin\\java.exe" -version
    .\\gradlew.bat clean build

Find the installable file under build\\libs\\FakeStar-OneClient-1.0.3.jar. Gradle 9.2.1 is supplied through its wrapper. The first build needs internet access and curl.exe (included with current Windows). No system Gradle installation is needed. Subsequent builds can use .\\gradlew.bat clean build --offline while caches remain. If a download fails check connectivity and retry. An obsolete Java 8 target warning on JDK 25 is expected.

The build verifies pinned downloads, remaps the vanilla client with Tiny Remapper and Calamus, and compiles against production intermediary names directly. No game files are included in the mod. The source uses the Calamus Gen 2 class and method names directly. The checkStars Java task runs the tests during build and throws on failure.

## Tab, overlays and hotbar

In a Bed Wars match run /fakestar set 1234, hold Tab, then check the green number above the XP bar. Run /fakestar disable to compare. The progress bar and actual player XP remain unchanged. Zero is displayed explicitly. These hooks use the current Bed Wars sidebar title on Hypixel.

FakeStar matches the local tab profile and replaces its badge. If the entry has no badge, it adds one unless an ambiguous numeric bracket is present. The optional HyInfo 3.3.2 integration copies the local display stats with a new Bed Wars badge. It does not edit the original cache. VanillaHUD 3.5.27 has separate hooks for tab measurement and XP visibility. External overlays that fetch their own data may still show the server value.

Use /fakestar debug after opening Tab in a match. Hotbar, Tab and HyInfo show the last selected level used by each hook since the previous command. A value of -1 means that hook has not supplied a level in that interval.

## Display coverage

* Matching is enabled on hypixel.net and its subdomains. Other domains, proxy aliases and offline worlds only get commands and preview.
* Chat, tab, nameplates, lobby text and player info use the vanilla text draw and width paths. A supported line contains a star badge before or after your exact session username, optionally with rank/team tags, or an explicitly owned Bed Wars level such as Alice's Bed Wars Level followed by a colon and a star value. The renderer restores formatting after the replacement. It does not change stored chat components, clicks or server data.
* The Bed Wars sidebar hook replaces the English Level or Stars row after its parts are joined, before both measurement and drawing. It only changes existing rows. An unbracketed row stays unbracketed. Anonymous stats elsewhere are deliberately ignored.
* Split text, nicknames, custom symbols, localized labels and mods that draw their own fonts or replace vanilla screens can prevent matches. Very long badges may affect alignment, chat wrapping or click positions. A text match cannot authenticate who wrote a line that exactly imitates a supported label.
* The default prestige palette is derived from @breezil/hypixel-api 1.2.0 (MIT, see src/main/resources/Breezil-LICENSE.txt). Values beyond 10000 keep that style and extend the digit colors. Actual equipped cosmetics can differ.

## Verification scope

Built on Linux with OpenJDK 25.0.2. The tests cover the numeric range and glyphs, a rainbow color sequence, sample display strings, commands and settings reloads. A headless Fabric pre-launch check used Polyfrost’s published Gen 2 mappings and Loader 0.20.1 to load the three transformed client classes without the rest of the OneClient mod bundle. Additional headless tests loaded the tab class and selected HyInfo and VanillaHUD classes from the OneClient bundle and verified the HyInfo copy operation. Live Hypixel rendering, Windows execution and the full mod bundle were not tested.
