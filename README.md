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
