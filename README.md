# StarPlayers Android — browser-powered wrapper

Opens https://starplayers.onrender.com/ in an Android Custom Tab (a browser-powered screen, with browser toolbar). No website source changes. Android 7+ (API 24+) with a compatible installed browser. Browser handles cookies, storage, navigation, downloads and networking; support for individual site features depends on that browser. Requires internet. No private data is collected by the wrapper itself, and no cleartext HTTP is enabled by the app. Closing the tab returns to the app screen with Open StarPlayers and Share APK file buttons. A normal browser is the fallback if Custom Tabs are not available.

## Build test APK via GitHub
1. Create a separate private repository. Extract this ZIP and upload its contents at repository root, including hidden `.github/workflows/android-apk.yml`. Do not overwrite the website repository.
2. In GitHub, open Actions > Build Android test APK > Run workflow. Once the job succeeds, download the `StarPlayers-test-APK` artifact and unzip it to get `StarPlayers.apk`.
3. Test the APK on your own Android phone first. Build output is a debug-signed test APK, not a production release. A debug signing key may change between CI runs, making upgrades fail. For production, use your own persistent release signing key and increment versionCode with future app builds; do not publish the key or commit it to Git.

## Build on your computer
Open this directory in Android Studio, with JDK 17, Android SDK platform 35 and build tools 35.0.0. This archive does not include a Gradle wrapper or SDK. Install Gradle 8.9 or set Android Studio to use a local Gradle 8.9 distribution, then run `gradle assembleDebug` at the root. The APK is `app/build/outputs/apk/debug/app-debug.apk`. For release use Android Studio's Generate Signed Bundle / APK and a persistent owner-controlled keystore.

## Share / install
The single APK can be shared as a document with apps that accept APK attachments, or via an authenticated file link. In the installed app, close the browser tab and tap Share APK file. Android's share chooser shows compatible apps; WhatsApp may not appear or may reject APK attachments. Do not bypass security warnings. Only install an APK from a known trusted source; recipients may need to grant the specific source permission to install apps. Google Play and OS policies may apply. Real-money gaming distribution must comply with applicable laws and platform rules; this wrapper does not establish legal compliance.

## Verification status
Source tree and ZIP checked locally. No Android SDK, Gradle or dependency network access was available in the authoring environment: APK compilation, signing, actual device installation, browser compatibility, downloads, Socket.IO, and sharing are not verified. Test Android 7+ and current Android, login persistence, game rendering, back navigation, file download and sharing, weak network/reconnect and server cold starts before releasing.
# Starplayers-game
