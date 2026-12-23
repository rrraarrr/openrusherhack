# rusherhack-deobf

Deobfuscated Fabric 1.21.11 client mod project mapped with official Mojang mappings (`loom.officialMojangMappings()`).

## Requirements

- **JDK 21** (toolchain configured in `build.gradle`)
- Gradle wrapper is included (`./gradlew` / `gradlew.bat`)
- `libs/thirdparty.jar` is included (required dependency on the compile classpath)

## Build & Run

```powershell
# Windows (PowerShell)
.\gradlew.bat clean build --no-daemon "-Dorg.gradle.jvmargs=-Xmx4g"

# Run client in dev
.\gradlew.bat runClient --no-daemon "-Dorg.gradle.jvmargs=-Xmx4g"
```

```bash
# Linux / macOS
./gradlew clean build
./gradlew runClient
```

Built JARs appear in `build/libs/`.

## Notes

- `libs/thirdparty.jar` contains bundled third-party dependencies (`com/github`, `com/jagrosh`, `org/newsclub`) and must stay in `libs/`.
- Optional compile-only dependencies (`sodium`, `baritone`) are resolved via Maven (`build.gradle`).
- `run/`, `build/`, `.gradle/`, `.idea/`, and backup JARs (`libs/rusherhack.jar`) are excluded via `.gitignore`.
- `RusherHackAPI.f_0002` is intentionally kept with its original name for reflection compatibility.
- Runtime lookup helper tables (`LegacyKeyLookup`, `ModernKeyLookup`, `MethodSubscriber*`, `JarEntryHelper`, `NumberSliderItem`) are preserved as-is.
"# openrusherhack" 
