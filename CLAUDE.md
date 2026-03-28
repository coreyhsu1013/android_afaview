# Android AFAView DVR App

## Project Structure
- Root: `android_badvr_afaview/`
- Modules: `:app` (UI), `:dvr` (core library), `:timelineview` (timeline widget)
- Language: Java 8
- Build: Gradle 8.11.1, compileSdk 36, minSdk 23

## Brand Flavors
Two product flavors: `badvr` and `afa` (our brand: AFA View)
- Flavor sources: `app/src/badvr/`, `app/src/afa/`, `dvr/src/afa/`
- AFA App ID: `remote.iWatchDVR.AFA`, OEM: `xvr2`
- BADVR App ID: `remote.iWatchDVR.Badvr`, OEM: `xvr`
- Default work target: **afa** flavor

## Build & Run
```bash
cd android_badvr_afaview
./gradlew assembleAfaDebug     # Build AFA debug
./gradlew assembleBadvrDebug   # Build BADVR debug
```

## Key Paths
- Activities: `app/src/main/java/com/icatchinc/dvr/Activities/`
- DVR core: `dvr/src/main/java/remotedvr/swiftconnection/`
- Native libs (AFA): `app/src/afa/jniLibs/`
- Keystores: `android_badvr_afaview/keystore/{afa,badvr}/`

## Conventions
- Flavor-specific code goes in `src/{afa,badvr}/` directories
- Shared code stays in `src/main/`
- AFA flavor disables: in-app billing, backup feature
- AFA flavor has its own native JNI libraries (P2P SDK)
