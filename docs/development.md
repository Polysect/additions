# Development

All supported Minecraft versions live in this branch. Additions currently targets
Minecraft **1.21.1**, **26.2** and **26.3**, on both Fabric and NeoForge, matching
LuckyBlock's target set. The default target is 26.3.

## Source ownership

```text
core/src/main/java/           Minecraft-independent action rules and parsing
core/src/test/java/           Deterministic regression tests
shared/src/main/java/         Shared addon, gameplay, and action implementation
shared/src/main/resources/    Canonical assets, templates, and mixin configuration
loaders/fabric/src/           Shared Fabric integration
loaders/neoforge/src/         Shared NeoForge integration
versions/<minecraft>/
  target.properties          Minecraft, loader, API, and Java versions
  *replacements.json         Checked API compatibility edits
  *source-overrides.txt      Explicit legacy API implementation replacements
  common/src/main/java/      Version-specific platform adapters
  common/src/main/resources/ Explicit resource overrides
  fabric/                    Fabric build and mod metadata
  neoforge/                  NeoForge build and mod metadata
gradle/                      Shared loader builds and source preparation
.run/                        Shared IntelliJ Gradle configurations
```

Keep addon semantics and action definitions shared. Version-specific sources
exist only for Minecraft API compatibility, not copies of gameplay logic.
Source preparation fails if a compatibility edit no longer matches exactly once
or if a target adapter duplicates a shared class without an explicit override.
Loader-specific adapters live under `versions/<minecraft>/<loader>/src/main/java/`.
Keep overrides limited to API/data-format differences. Edit canonical sources, never
the generated files under `build/generated/sources/`.

The 1.21.1 adapters retain item actions, cooldowns, food, tools and transformations,
armor, launchers/projectiles, recipes, structures, and the action runtime. Spear
jabs and movement-based charging are implemented for the legacy engine rather
than reducing spears to swords. Newer Minecraft's built-in spear components and
animations are not native 1.21.1 APIs; exact vanilla balancing/visual behavior is
not a claim of this compatibility layer. Native Minecraft component IDs and
vanilla assets still need to exist in the selected game version.


## Shared drop engine

The JSON runtime lives in the separate `drop-engine` Git repository. Place
that checkout beside this repository for local development. Set
`-PdropEngineCheckout=/path/to/drop-engine` to use a custom checkout.

A standalone checkout can build against the pinned source bundle by setting
`-PdropEngineRepository=<maven-url-or-directory>` or the
`DROP_ENGINE_REPOSITORY` environment variable. The CI workflow reads the
`DROP_ENGINE_REPOSITORY` GitHub repository variable. The loader builds compile
the shared sources against the selected Minecraft version and package them in
this mod's private Java namespace.

## Building and testing

Run the wrapper with Java 25 or newer. Minecraft 1.21.1 compiles with Java 21;
26.2 and 26.3 compile with Java 25. `core` uses Java 21 bytecode and has no
Minecraft dependency. Gradle resolves the matching toolchains.

```sh
./gradlew buildAll
./gradlew 1.21.1
./gradlew 26.2
./gradlew 26.3
./gradlew -PminecraftTarget=26.3 buildCurrentVersion
./gradlew -PminecraftTarget=26.3 buildFabric
./gradlew -PminecraftTarget=26.3 buildNeoForge
./gradlew :core:test verifyProjectLayout
./gradlew -PminecraftTarget=26.3 :fabric:test :neoforge:test
./scripts/build-all.sh
```

`buildAll` builds all six installable jars, regardless of the selected target.
The named version tasks run isolated nested Gradle builds sequentially to avoid
mixing Minecraft classpaths. `build` builds both loaders for the selected target.
CI independently builds/tests each target in its version matrix.

Final installable jars are collected in root `build/libs/`, named
`additions-<minecraft>-<loader>-<mod_version>.jar`. Sources go in
`build/libs/sources/`. Install only a matching loader jar, not sources or development
jars. Each loader bundles `core` and the Adventure libraries used by action text;
there is no separately installed core dependency. Intermediate loader outputs
remain under `versions/<minecraft>/<loader>/build/`.

## IDE and development runs

Reload the root Gradle project. Thirteen shared configurations are provided:
`[build] all versions`, plus `[build] fabric <version>`,
`[client] fabric <version>`, `[build] neoforge <version>`, and
`[client] neoforge <version>` for each supported target.

Loader-generated IDE launches are disabled. Every per-target configuration uses
the root project and explicitly sets `-PminecraftTarget=<version>`.
`verifyProjectLayout` checks their names, arguments, and task paths.

```sh
./gradlew -PminecraftTarget=26.3 :fabric:runClient
./gradlew -PminecraftTarget=26.3 :neoforge:runClient
./gradlew -PminecraftTarget=26.3 :fabric:runServer
./gradlew -PminecraftTarget=26.3 :neoforge:runServer
```

Each target/loader has its own game directory. Addons go in that directory's
`addons/` folder. Existing addons and worlds in the former root `run/` directory
are not deleted or automatically moved.

For an isolated startup test, pass `-PgameDirectory=build/smoke/<target>/<loader>`.
Shared definition regression tests run against each target's Minecraft classes
on Fabric and through NeoForge's JUnit/FML environment on NeoForge. They cover
all block types, tools and action bindings, recipes, tabs, and validation errors.

To exercise dynamic content registration and resource generation in a client:

```sh
python3 scripts/prepare-smoke-addon.py build/smoke/26.3/fabric
./gradlew -PminecraftTarget=26.3 -PgameDirectory=build/smoke/26.3/fabric :fabric:runClient
```

Repeat with `neoforge` for the other loader. The disposable addon contains ten
block variants (including furnace, directional and partial-hitbox blocks), all
tool types, armor, food, a launcher, a throwable, an action wand, a recipe and a
creative tab, custom item/block/projectile geometry, launcher draw-stage models,
and a rotated per-face-UV armor model with equipment textures. Textures are small
generated checkerboards, distinct from missing-texture placeholders.
Test placing/using these items in a disposable creative world; the
wand's right-click action sends formatted text, applies a particle-free effect,
and drops items. Preparing the fixture does not accept the server EULA or touch
existing worlds.

## Adding another target

Add the version to `settings.gradle`, create its target properties, compatibility
adapters/edits and both loader metadata/build files, add its four `.run/`
configurations, and extend the CI matrix. Run the layout/core checks, build both
loaders, and test client/server startup before calling the target supported.
Do not add version-specific copies of the action engine.
