# Multi-version migration validation

Validated on October 30, 2026, on macOS arm64 with Gradle 9.8.0 and Java 27
running Gradle. Targets match LuckyBlock: Minecraft 1.21.1 (Java 21 toolchain),
26.2 and 26.3 (Java 25 toolchains), each on Fabric and NeoForge.

## Builds and automated tests

`./gradlew buildAll` succeeds and collects both loaders for all three Minecraft targets.
The selected-target `buildCurrentVersion` and both loaders' `runClient` task paths
also resolve correctly. The thirteen shared IntelliJ configurations pass
`verifyProjectLayout`.

Passing suites in the final build:

- Core: 22 Minecraft-independent arithmetic/rotation tests.
- Minecraft 1.21.1 Fabric: 37 tests.
- Minecraft 1.21.1 NeoForge: 38 tests.
- Minecraft 26.2 Fabric: 28 tests.
- Minecraft 26.2 NeoForge: 29 tests.
- Minecraft 26.3 Fabric: 28 tests.
- Minecraft 26.3 NeoForge: 29 tests.

That is 211 passing test cases across the core and six loader/target suites, with
no skipped tests. Shared tests cover all block definition types, tool/action
bindings, recipes/tabs, invalid definitions, dispatch order and immutability,
child paths, templates, and item component/NBT handling. Resource-pack tests read
actual generated resources and verify custom model geometry, texture aliases,
exact PNG bytes, block/armor/equipment assets, and launcher-stage textures and
parent chains. Geometry tests cover UV rotations and element transforms;
equipment tests cover layer textures and dye colors. Legacy-only tests exercise
the real shaped-recipe codec, structured/legacy text-component conversions,
hitbox codecs, spear charge windows, bow draw predicates and armor discovery.
The legacy NeoForge suite also loads the client movement-mixin target with its
injection contract active. Charging spears bypass legacy food/bow slowdown and
sprint restrictions; other item use retains the vanilla movement behavior.
NeoForge tests run in the loader's real JUnit/FML environment, not a bare
patched-Minecraft classpath.

## Client startup smoke tests

All six target/loader clients were launched with the disposable addon created
by `scripts/prepare-smoke-addon.py`. Every run loaded ten blocks, twelve items,
one recipe and one creative tab, registered the projectile/furnace types, and
completed resource/texture-atlas and sound-engine initialization, including
loading the fixture's custom armor geometry. The fixture also supplies actual
PNG textures, custom item/block/projectile models, launcher draw-stage models
and equipment layers. Clients were stopped after startup; these were not manual
in-world gameplay walkthroughs.

This caught and fixed a NeoForge registry-freeze failure that compilation alone
did not detect. Blocks now construct during the block registry event, block item
suppliers run during the item registry event, and creative tabs construct during
their registration event. This registration lifecycle was checked on all three targets.

Custom-asset runs additionally caught and fixed texture aliases such as `#0`
being rewritten to invalid resource paths. On 1.21.1, the vanilla model scan now
excludes Additions armor model JSON while the armor reload listener can still
discover it, avoiding attempts to parse armor geometry as ordinary block models.
NeoForge now reloads and renders custom armor as well as Fabric.

Fabric 1.21.1 emits vanilla's `No data fixer registered for
additions:addon_projectile` diagnostic while registering the custom projectile.
Startup still completes. NeoForge lowers the same diagnostic to DEBUG. Saving
is not disabled to suppress it: normal projectile NBT remains supported, but
automatic future vanilla data-fixer migrations for that modded entity are not
provided.

## Artifact checks

All six installable jars contain their matching version metadata, shared/core
classes, target adapters, every mixin declared by their target's configuration,
and nine embedded Adventure-related libraries. Source jars are separate in
`build/libs/sources/`. Ambiguously named artifacts from the previous build layout
were preserved under `build/legacy-libs/`, not left among the installable jars.
The 1.21.1 jars contain Java 21 bytecode; 26.2/26.3 contain Java 25 bytecode.

## Scope and remaining manual checks

Client smoke tests establish initialization and addon registration/resource
loading, not the correctness of every interaction or visual detail. Test wand
activation, launcher aim/draw animation, projectile impacts, tool transformations,
furnace speed, partial hitboxes and custom armor rendering in a disposable world
before a public release. Exact vanilla spear balancing/animation parity across
engines is not asserted. An in-world automation attempt could not proceed
because the UI automation service did not expose the running Java game window;
no wand activation or worn-armor visual result is claimed. No full dedicated-server
world/session was run and the server EULA was not accepted. Fabric's settings-only
server bootstrap succeeds;
NeoForge's launcher rejects the intentional settings-only early exit because
there is no running Minecraft server thread, so that is not counted as a server
pass.

LuckyBlock's companion changes (effect particle visibility and direct look-vector
templates) passed its 34 unit tests and compilation on both loaders for all three
of its existing Minecraft targets. Those changes were not published or packaged
as a LuckyBlock release in this task.
