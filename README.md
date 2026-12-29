# MoreSigns

> [!Warning]
> Vibecoded by chatgpt (bruh)


MoreSigns is a Minecraft mod that expands the TrafficCraft road sign catalogue with additional road signs and categories.

The mod integrates directly into the TrafficCraft Creative Pattern Catalogue, allowing players to browse and select additional road sign designs.

## Features

- Adds 66 additional road signs.
- Introduces five additional categories in the Creative Pattern Catalogue.
- Supports multiple road sign shapes and dimensions.
- Includes Russian road signs and supplementary road sign designs.
- Integrates with the existing TrafficCraft catalogue interface.
- Uses the original TrafficCraft sign rendering and selection system.

## Requirements

| Component | Required version |
|---|---|
| Minecraft | 1.21.1 |
| Java | 21 |
| NeoForge | 21.1.265 |
| TrafficCraft | 1.21.1-beta-1.2.0+4 |
| DragonLib | Version compatible with TrafficCraft |
| Architectury API | Version compatible with TrafficCraft |

TrafficCraft and its dependencies are required.

## Installation

1. Install Minecraft 1.21.1.
2. Install NeoForge 21.1.265.
3. Install TrafficCraft 1.21.1-beta-1.2.0+4 and its dependencies.
4. Download the MoreSigns JAR file from the project's releases.
5. Place the JAR file into your Minecraft `mods` directory.
6. Launch Minecraft.

## Usage

1. Launch Minecraft with NeoForge and the required mods.
2. Open the Creative Pattern Catalogue provided by TrafficCraft.
3. Locate the additional MoreSigns categories.
4. Select a category to browse available road signs.
5. Select a road sign to use it through the TrafficCraft interface.

MoreSigns extends the existing catalogue rather than replacing it.

## Building from source

### Requirements

- JDK 21.
- Git.
- Internet connection for downloading Gradle dependencies.

### Clone the repository

```bash
git clone https://github.com/heypers/MoreSigns.git
cd MoreSigns
```

### Build

Linux/macOS:

```bash
chmod +x gradlew
./gradlew build
```

Windows:

```powershell
.\gradlew.bat build
```

The resulting JAR file is generated in:

```text
build/libs/
```

### Run the development client

Linux/macOS:

```bash
./gradlew runClient
```

Windows:

```powershell
.\gradlew.bat runClient
```

### Run the development server

```bash
./gradlew runServer
```

## Project structure

```text
MoreSigns/
├── gradle/
├── src/
│   └── main/
│       ├── java/
│       │   └── org/heypers/moresigns/
│       │       ├── CatalogueAddon.java
│       │       ├── MoreSigns.java
│       │       └── mixin/
│       │           └── CatalogueMixin.java
│       ├── resources/
│       │   ├── assets/
│       │   │   ├── moresigns/
│       │   │   │   ├── lang/
│       │   │   │   ├── catalog.tsv
│       │   │   │   ├── signs.tsv
│       │   │   │   └── credits.txt
│       │   │   └── trafficcraft/
│       │   │       └── textures/
│       │   ├── moresigns.mixins.json
│       │   └── pack.mcmeta
│       └── templates/
│           └── META-INF/
│               └── neoforge.mods.toml
├── build.gradle
├── gradle.properties
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

## Development notes

### Catalogue integration

The main catalogue integration is implemented in `CatalogueAddon.java`.

The `CatalogueMixin.java` class injects additional functionality into the TrafficCraft pattern selection screen.

The addon:

- Adds additional category buttons.
- Loads sign definitions from `signs.tsv`.
- Displays sign textures from the TrafficCraft resource namespace.
- Passes selected signs to the existing TrafficCraft selection system.
- Resets category selection when the catalogue is reloaded.

### Sign definitions

Additional signs are defined in:

```text
src/main/resources/assets/moresigns/signs.tsv
```

The file uses tab-separated values.

Each record contains eight fields:

| Field | Description |
|---|---|
| 1 | Category number |
| 2 | Texture shape |
| 3 | Internal texture ID |
| 4 | Texture width |
| 5 | Texture height |
| 6 | Official sign number |
| 7 | Display name |
| 8 | Internal sign key |

Example:

```text
4	circle	10132	32	32	4.1.1	Движение прямо	4_1_1
```

When adding a sign, make sure that its texture exists at the corresponding resource path.

Texture path format:

```text
assets/trafficcraft/textures/block/sign/<shape>/<shape><id>.png
```

Supported shapes currently include:

- circle
- square
- rectangle
- small_upper

### Localization

Localization files are located in:

```text
src/main/resources/assets/moresigns/lang/
```

Available languages:

- `en_us.json`
- `ru_ru.json`

### Source references and credits

The `catalog.tsv` file contains source information for road sign designs.

The `credits.txt` file documents references and attribution information.

Please preserve source references and licensing information when modifying or adding assets.

## Contributing

Contributions are welcome.

Before submitting changes:

1. Check that the project builds successfully.
2. Verify that new textures use the correct resource paths.
3. Keep sign definitions consistent with the TSV format.
4. Update localization files when adding new user-visible text.
5. Preserve third-party attribution and licensing information.

See [CONTRIBUTING.md](CONTRIBUTING.md) for additional guidelines.

## Security

For information about reporting security vulnerabilities, see [SECURITY.md](SECURITY.md).

## License

The licensing terms for MoreSigns and its included third-party assets must be respected independently.

See the repository's licensing information and `src/main/resources/LICENSE` for the applicable third-party license.

## Dependencies and credits

- [TrafficCraft](https://modrinth.com/mod/trafficcraft)
- [NeoForge](https://neoforged.net/)
- [Minecraft](https://www.minecraft.net/)
- [Wikimedia Commons](https://commons.wikimedia.org/)

See `src/main/resources/assets/moresigns/credits.txt` for additional references.
