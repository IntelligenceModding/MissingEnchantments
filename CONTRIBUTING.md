<p align="center">
  <img src="https://raw.githubusercontent.com/IntelligenceModding/MissingEnchantments/refs/heads/assets/Project%20Title.png" alt="Missing Enchantments" width="900">
</p>

<h1 align="center">Contributing to Missing Enchantments</h1>

Thank you for helping improve Missing Enchantments. Bug fixes, new enchantments, balance improvements, compatibility fixes, assets, translations, and documentation are welcome.

## Reporting Problems and Proposing Features

Use the [issue forms](https://github.com/IntelligenceModding/MissingEnchantments/issues/new/choose) for bugs, feature suggestions, and Minecraft or loader support requests. Search existing issues first. For a new enchantment, describe the applicable items, how it's obtained, and how it interacts with existing enchantments before implementing it.

For general help, see [SUPPORT.md](SUPPORT.md). Participants are expected to follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Development Setup

This branch targets **Minecraft 26.1, 26.1.1, and 26.1.2 with NeoForge** and requires **JDK 25**. Use the included Gradle wrapper and configure your IDE's Gradle JVM to use JDK 25.

Gradle defaults to Minecraft 26.1.2. Pass `-Pminecraft_version=26.1` or `-Pminecraft_version=26.1.1` to develop against either earlier release. All targets produce the same `-neoforge-mc26.1.x.jar` filename and resolve the combined ArtemisCore release from Curse Maven. The supported NeoForge range is `[26.1.0.1-beta,26.2)`. Each development run uses `run/<minecraft_version>/<run_name>`. Use `-Pneo_version=<version>` to test another NeoForge build for the selected Minecraft release.

Fork and clone the repository, start from the branch matching the intended Minecraft version and loader, and create a working branch. The current gameplay branch is `26.1.x-neoforge`; the `assets` branch holds repository graphics rather than gameplay source.

## Building and Running

On Linux or macOS:

```sh
chmod +x gradlew
./gradlew runData
./gradlew build
```

On Windows:

```powershell
.\gradlew.bat runData
.\gradlew.bat build
```

Run data generation and the build as separate commands so the build packages the newly generated resources. Release JARs are written to `build/libs/`.

Use `runClient` or `runServer` with the wrapper for development launches. ArtemisCore is required on both sides and is already pulled in by the development runtime.

## Project Structure

- `src/main/java/de/artemis/missingenchantments/` contains the mod entry point and Java sources.
- `src/main/resources/META-INF/neoforge.mods.toml` holds the mod metadata. Gradle fills its placeholders from `gradle.properties`.
- `src/main/resources/assets/missingenchantments/` holds client assets such as translations and the Enchantments Guide book.
- `src/main/resources/data/missingenchantments/` is the namespace for hand-written gameplay data, including enchantment definitions.
- `src/generated/resources/` is the output directory for data generation. Do not commit the generator's `.cache/` directory.

When adding or changing an enchantment, update its Enchantments Guide entry and translation keys alongside the enchantment definition.

Keep the loot modifier definitions and the legacy index in sync. Older NeoForge builds read the index's `entries` list. Newer builds discover the definitions directly and skip the index through its resource condition.

## Pull Requests

Use the [PR template](.github/PULL_REQUEST_TEMPLATE.md). Describe the change, why it fits the mod, and how you tested it. For enchantments, describe the applicable items, how players acquire the enchantment, and how it interacts with existing enchantments. Run the Gradle build and test gameplay changes in the development client or dedicated server where applicable.

Do not add Java code comments, unused helpers, temporary files, extracted NeoForge sources, logs, build output, or IDE state. Follow existing naming and formatting.

Only submit code and assets you have permission to redistribute, with attribution where required. The project uses the [MIT License](LICENSE); do not assume third-party material is covered by it.
