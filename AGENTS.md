
# AGENTS.md

## Project overview

MoreSigns is a Minecraft 1.21.1 NeoForge mod written in Java 21.

The project extends the TrafficCraft Creative Pattern Catalogue by adding additional road sign categories and sign definitions.

The mod depends on TrafficCraft and its runtime dependencies.

Do not treat this project as a standalone Minecraft mod or replace TrafficCraft functionality unnecessarily.

## Technology stack

- Java 21
- Minecraft 1.21.1
- NeoForge 21.1.265
- Gradle
- NeoForge ModDevGradle plugin
- SpongePowered Mixin
- TrafficCraft
- DragonLib
- Architectury API

## Project configuration

Important configuration files:

- `build.gradle` — Gradle build configuration and dependencies.
- `gradle.properties` — Minecraft, NeoForge, mod and dependency versions.
- `settings.gradle` — Gradle project configuration.
- `src/main/templates/META-INF/neoforge.mods.toml` — mod metadata template.
- `src/main/resources/moresigns.mixins.json` — Mixin configuration.

The mod ID is `moresigns`.

The Java package is:

```text
org.heypers.moresigns
```

## Architecture

### MoreSigns.java

Main NeoForge mod entry point.

Keep this class minimal unless additional mod initialization is required.

### CatalogueAddon.java

Main catalogue extension implementation.

Responsibilities include:

- Attaching additional categories to the TrafficCraft catalogue.
- Loading sign definitions.
- Creating category and sign selection buttons.
- Displaying sign textures.
- Creating TrafficCraft-compatible sign references.
- Handling category selection and catalogue state.

The implementation uses reflection to interact with TrafficCraft and DragonLib classes.

Important:

- Preserve compatibility with the required TrafficCraft version.
- Do not assume that reflected classes, fields or methods are stable across TrafficCraft versions.
- Avoid unnecessary changes to reflection matching and invocation logic.
- Handle reflection failures without crashing the Minecraft client.
- Keep error logging informative.

### CatalogueMixin.java

Mixin targeting:

```text
de.mrjulsen.trafficcraft.client.screen.TrafficSignPatternSelectionScreen
```

Responsibilities:

- Attach the MoreSigns catalogue extension after screen construction.
- Reset category selection when `loadTextures` is called.

Important:

- Preserve the existing injection points unless the target implementation has been verified.
- Keep `remap=false` for the current non-remapped TrafficCraft targets.
- Use the `moresigns$` prefix for Mixin-specific unique members.

## Resource conventions

### Sign definitions

Primary file:

```text
src/main/resources/assets/moresigns/signs.tsv
```

Each non-empty line must contain exactly eight tab-separated fields:

1. Category ID.
2. Texture shape.
3. Numeric texture ID.
4. Texture width.
5. Texture height.
6. Sign number.
7. Display name.
8. Internal sign key.

Example:

```text
4	circle	10132	32	32	4.1.1	Движение прямо	4_1_1
```

Do not change the column order without updating the parser in `CatalogueAddon.java`.

The parser currently expects exactly eight fields.

### Texture resources

Texture files are stored under:

```text
src/main/resources/assets/trafficcraft/textures/block/sign/
```

The expected texture path is:

```text
<shape>/<shape><id>.png
```

Example:

```text
circle/circle10132.png
```

The resource namespace is `trafficcraft`, not `moresigns`.

Do not move these files into a different namespace without verifying compatibility with TrafficCraft.

### Localization

Localization files:

```text
src/main/resources/assets/moresigns/lang/en_us.json
src/main/resources/assets/moresigns/lang/ru_ru.json
```

When adding a new category or user-visible translation key, update the relevant localization files.

Category translation keys follow this format:

```text
gui.moresigns.category.<category_id>
```

### Catalogue source data

The following files serve different purposes:

- `catalog.tsv` — source catalogue information and references.
- `signs.tsv` — runtime definitions used by the Java implementation.
- `credits.txt` — attribution and source information.

Keep these files consistent when changing sign data.

## Coding guidelines

- Use Java 21-compatible language features.
- Follow the existing package structure.
- Preserve UTF-8 encoding.
- Keep changes focused and minimal.
- Avoid introducing unnecessary dependencies.
- Do not modify generated build output.
- Do not commit local IDE configuration or build artifacts.
- Preserve existing logging and error handling.
- Avoid changing public or reflected integration points without a compatibility reason.

## Build and verification

Use the Gradle wrapper.

Build:

```bash
./gradlew build
```

Windows:

```powershell
.\gradlew.bat build
```

Run the development client:

```bash
./gradlew runClient
```

Run the development server:

```bash
./gradlew runServer
```

Before completing a code change:

1. Run the Gradle build.
2. Check for compilation errors.
3. Verify that resource paths are correct.
4. Verify that TSV records have exactly eight fields.
5. When catalogue integration is modified, test the Creative Pattern Catalogue with the required TrafficCraft version.

Do not claim that runtime testing was performed if only compilation was verified.

## Testing expectations

There is currently no documented dedicated automated test suite.

Prioritize:

- Successful Gradle compilation.
- Correct resource loading.
- Valid TSV structure.
- Correct category registration.
- Correct sign texture resolution.
- Compatibility with the required TrafficCraft version.

## Dependency management

Dependency versions are defined in `gradle.properties`.

Do not arbitrarily upgrade Minecraft, NeoForge, TrafficCraft, DragonLib or Architectury.

When changing dependency versions, verify:

- Artifact availability.
- Runtime compatibility.
- Mixin target compatibility.
- Reflected class and method compatibility.

## Asset and licensing rules

- Preserve original asset attribution.
- Do not remove source references from `catalog.tsv`.
- Update `credits.txt` when adding or replacing third-party assets.
- Verify the source asset's license and attribution requirements before inclusion.
- Do not assume that all repository assets have the same license.

## Change management

When modifying the project:

- Update documentation when behavior or requirements change.
- Keep changes consistent with the current architecture.
- Avoid unrelated refactoring.
- Explain any compatibility implications.
- Never invent API methods or TrafficCraft integration points.
- Inspect the actual source and dependency implementation before relying on undocumented behavior.
