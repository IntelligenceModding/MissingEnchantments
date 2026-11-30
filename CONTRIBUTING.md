# Contributing to Missing Enchantments

Use the `1.21.1-neoforge` branch for work targeting Minecraft 1.21.1 on NeoForge. Import the project into IntelliJ IDEA as a Gradle project and set the Gradle JVM to JDK 21. The [README](README.md#building) lists the wrapper commands for building, running, and generating resources.

## Project structure

- `src/main/java/de/artemis/missingenchantments/` contains the mod entry point and Java sources.
- `src/main/resources/META-INF/neoforge.mods.toml` holds the mod metadata. Gradle fills its placeholders from `gradle.properties`.
- `src/main/resources/assets/missingenchantments/` holds client assets such as translations.
- `src/main/resources/data/missingenchantments/` is the namespace for hand-written gameplay data.
- `src/generated/resources/` is the output directory for data generation.

## Pull requests

Describe the change, why it fits the mod, and how you tested it. For enchantments, describe the applicable items, how players acquire the enchantment, and how it interacts with existing enchantments. Run the Gradle build and test gameplay changes in the development client or dedicated server where applicable.

Use the [support guide](SUPPORT.md) to report bugs or discuss feature ideas. Contributions follow the [MIT License](LICENSE) and the [Code of Conduct](CODE_OF_CONDUCT.md).
