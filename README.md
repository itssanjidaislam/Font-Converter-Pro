# Font Converter Pro

অফলাইন বাংলা টাইপিং ও ফন্ট কনভার্টার (Android)।

**অবস্থা: 0.2.0।** হোম স্ক্রিন, লাইট/ডার্ক থিম ও ফোনেটিক টাইপিং স্ক্রিন আছে। কনভার্টার, কিবোর্ড, ডকুমেন্ট, ফন্ট ও এক্সপোর্ট এখনো তৈরি হয়নি।
GitHub Actions-এ টেস্ট, debug ও release বিল্ড সফল হয়েছে।

## বিল্ড (কম্পিউটারে)
দরকার: JDK 21, Android SDK Platform 34।

    ./gradlew testDebugUnitTest assembleDebug

APK: `app/build/outputs/apk/debug/app-debug.apk`

## বিল্ড (শুধু ফোন থাকলে)
প্রজেক্টটি GitHub রিপোতে তুললে Actions ট্যাবের "Build APK" নিজে চলবে।
সফল হলে সেই রানের Artifacts থেকে `FontConverterPro-debug-apk` নামান (zip-এর ভেতরে APK)।

## ফাইলগুলো
| ফাইল | কাজ |
|---|---|
| `settings.gradle.kts` | রিপোজিটরি, মডিউল, R8 সংস্করণ পিন |
| `build.gradle.kts` | প্লাগইন ঘোষণা |
| `gradle.properties` | বিল্ড অপশন |
| `gradle/libs.versions.toml` | সব সংস্করণ এক জায়গায় |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Gradle 8.13 wrapper |
| `app/build.gradle.kts` | SDK, Compose, ডিপেন্ডেন্সি |
| `AndroidManifest.xml` | অ্যাপ ঘোষণা; কোনো পারমিশন নেই |
| `MainActivity.kt` | শুরুর স্ক্রিন ও বাংলা রেন্ডার পরীক্ষা |
| `core/theme/ThemeMode.kt` | সিস্টেম/লাইট/ডার্ক বাছাইয়ের যুক্তি |
| `core/theme/Theme.kt` | Material 3 রঙ |
| `res/values*/` | লেখা, রঙ, উইন্ডো থিম |
| `res/drawable*/ic_launcher*` | অ্যাপ আইকন |
| `ThemeModeTest.kt` | থিম যুক্তির টেস্ট |
| `typing/phonetic/PhoneticEngine.kt` | রোমান থেকে বাংলা (নিয়মভিত্তিক) |
| `PhoneticEngineTest.kt` | ফোনেটিক টেস্ট |
| `core/preferences/Settings.kt` | থিম পছন্দ DataStore-এ রাখা |
| `navigation/AppNavigation.kt` | স্ক্রিন বদলানো |
| `presentation/home/` | ড্যাশবোর্ড ও আইকন |
| `presentation/phonetic/PhoneticScreen.kt` | ফোনেটিক টাইপিং, কপি, শেয়ার |
| `presentation/settings/SettingsScreen.kt` | থিম ও প্রাইভেসি |
| `presentation/common/Common.kt` | পেছনে-বোতামসহ উপরের বার |
| `.github/workflows/build.yml` | ক্লাউডে APK বিল্ড |
| `.gitignore` | রিপোতে যা যাবে না |
| `docs/ARCHITECTURE.md` | পরিকল্পনা (A–I) |
