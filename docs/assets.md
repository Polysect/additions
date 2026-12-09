# Assets and models

Addons can provide client assets under `assets/additions/`.
The same documented addon paths work on Fabric and NeoForge for Minecraft
1.21.1, 26.2 and 26.3. Keep addon model geometry and textures shared; Additions
adapts the version-specific item and armor rendering APIs.

## Item textures and models

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Item texture | `assets/additions/textures/item/<identifier>.png` | usual | Default texture when no override is set. |
| Item model | `assets/additions/models/item/<identifier>.json` | no | Custom model JSON. If omitted, Additions generates a basic model from `grip`. |

Custom models may use normal Minecraft model JSON and can include
Blockbench-exported geometry. For `"type": "projectile"` items, models with
Blockbench `elements` are also used when rendering the thrown entity.
Texture aliases such as `"particle": "#0"` remain aliases, not file paths.

For a bow-grip launcher, optional `models/item/<identifier>_pulling_0.json`
through `_pulling_2.json` override its three draw stages. Custom stage textures
are preserved. On 1.21.1, Additions generates legacy model predicates and
registers draw progress using the launcher's configured `projectile.draw_time`;
26.2/26.3 use item-definition conditions. Custom parent geometry is kept without
introducing cyclic legacy model overrides.

## Block textures and models

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Block texture | `assets/additions/textures/block/<identifier>.png` | usual | Default texture for the block. |
| Block model | `assets/additions/models/block/<identifier>.json` | no | Custom Minecraft/Blockbench model for a `generic` block. Its texture slots can reference `additions:block/<identifier>`. |

For partial custom block geometry, set `"no_occlusion": true` in the block
definition so neighboring block faces remain visible. `generic` blocks can also
use the `hitbox` property documented in [Block definitions](blocks.md#hitboxes).
Set `"directional": true` for a generic model that should rotate horizontally
to face the placing player.

## Armor equipment assets

Armor definitions reference an equipment identifier through `equipment`.

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Equipment asset | `assets/additions/equipment/<equipment>.json` | yes for custom armor look | Minecraft equipment asset format. |
| Humanoid armor texture | `assets/additions/textures/entity/equipment/humanoid/<equipment>.png` | usual | Default layer path; follow paths in the equipment asset for variants. |
| Leggings texture | `assets/additions/textures/entity/equipment/humanoid_leggings/<equipment>.png` | usual | Leggings layer; follows the equipment asset's `humanoid_leggings` entries. |

Minecraft 1.21.1 does not provide the newer equipment-asset system itself.
Additions reads these same equipment JSON layers and textures through its legacy
armor renderer, so addons do not need a separate legacy armor asset tree.

## Custom armor models

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Armor model | `assets/additions/models/armor/<item_identifier>.json` | no | Blockbench-style `elements` and `groups`. Geometry maps to body/head/arms/legs by part names. Per-face UVs and per-element Blockbench `rotation`/`origin` values are supported. |

Custom geometry reloads on both loaders. Per-face UV rotations, box UVs, mirrored
geometry, explicit texture paths, and Blockbench axis/angle rotations are retained
by the common geometry baker. Equipment layers can provide dyeable and undyed
colors; enchanted armor retains its glint.

## Structures

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Structure NBT | `structures/<path>.nbt` (under the addon root) | for structure actions | Referenced by `structure.id` / `structure.type` in actions. |

Placement options (`rotation`, `blockMode`, `centerOffset`, offsets, overlays)
are documented under the [`structure` action](actions.md#structure).

## Projectile textures

| Asset | Path | Required | Notes |
|---|---|---:|---|
| Launcher projectile texture | path from `projectile.texture` under `assets/additions/textures/` | yes when launcher `amount` > 0 | Billboard sprite for fired entities. |
| Throwable texture | item texture, or `projectile.texture` override | default item texture | Used when the projectile has no custom 3D model. |
