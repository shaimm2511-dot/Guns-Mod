# Gun and Armour Mod - Minecraft Forge 1.16.5

This is the complete source project assembled from the supplied Claude ZIP, with a ForgeGradle build configuration added.

## Requirements
- Minecraft Java Edition 1.16.5
- Minecraft Forge 1.16.5, Forge 36.2.42
- JDK 8
- Gradle 6.8.3 (recommended for ForgeGradle 4.1)

## Build
Open this folder as a Gradle project in IntelliJ IDEA, using JDK 8 and Gradle 6.8.3, then run the `build` task. Alternatively, copy this project's `src` folder into a clean Forge 1.16.5 MDK 36.2.42 folder, use the MDK's Gradle wrapper configured for Gradle 6.8.3, and run `gradlew.bat build` on Windows.

The compiled mod, if the build succeeds, will be at `build/libs/gunarmor-1.0.0.jar`.

## Important
This package contains source code and build configuration; it is not a compiled or runtime-tested JAR. The supplied source has not been independently verified to compile or work in-game.

## Build automatically on GitHub
1. Create a new GitHub repository.
2. Upload the **contents** of this folder to the repository (keep `.github/workflows/build.yml`).
3. Open the repository's **Actions** tab. The workflow runs on each push; you can also choose **Build GunArmor Mod → Run workflow**.
4. When the run succeeds, open that workflow run and download the `gunarmor-forge-1.16.5` artifact. It contains the compiled JAR from `build/libs`.

A successful workflow is required before a playable JAR exists. If the build fails, open the failed run and inspect the `Build mod` step's log.
