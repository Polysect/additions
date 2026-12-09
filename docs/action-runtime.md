# Action runtime

The shared `DropEngine` dispatches each recognized key independently. Additions
supplies its operation order, which applies regardless of JSON key order: command, item, block, entity, repeat, random, fill, explosion, sound,
particle, structure, effect, impulse. New operations run afterward: message, time,
difficulty. Use an array when a different inter-operation order is required.

The executor still owns arrays, delay scheduling, repeat/random expansion, template
evaluation and per-operation error isolation. Handlers retain the original child
JSON paths, including `.repeat`, `.drops[n]`, array indices and operation names.
Command evaluation still uses the parent context while failures use `.command`.
Unknown keys are ignored as before. No selection, luck or lucky-block fields are
required.

## Additional operations

```json
[
  {"message": "<gold>Hello #pName!</gold>"},
  {"time": "day"},
  {"difficulty": "normal"}
]
```

Like LuckyBlock, `message` broadcasts a MiniMessage-formatted system message to
all connected players. It supports the existing action templates. `time` and
`difficulty` use vanilla commands through the same permissioned action source as
other command-backed operations; vanilla validation and dimension behavior apply.

## Direct item pipeline

`item.type` / `item.id`, `amount`, command-style `components`, `nbt`, position and
template fields remain supported. Items are parsed into a real `ItemStack` on
1.21.1, 26.2 and 26.3, then copied into `ItemEntity` stacks bounded by the parsed stack's
actual maximum, including component overrides. There is no item-summon command or
hardcoded vanilla stack-size list. Empty/air stacks do not spawn entities.

```json
{"item": {
  "type": "minecraft:stone",
  "amount": 40,
  "components": "[minecraft:max_stack_size=16]",
  "nbt": "{components:{\"minecraft:custom_name\":\"Gift\"},addon_marker:1b}",
  "pos": "clicked"
}}
```

`nbt` is evaluated using the existing legacy/template conversion. Its `components`
member is decoded as a current-version component patch and applied after the
command-style components. Other fields are merged into `minecraft:custom_data`,
preserving previously supplied custom data. They are not injected into an item
entity's serialized `Item` record; use `type`/`id` and `amount` for identity/count,
and current components for names, enchantments and other vanilla item behavior.
Legacy arbitrary NBT is retained as data, not automatically interpreted as old
vanilla item tags. Invalid item/component/NBT input logs a failure and skips that
item operation without suppressing subsequent operations.

Clicked, hit/target and raycast position resolution, direct `#pLookVector` templates,
and the effect `particles` flag are unchanged. Item motion retains its existing
randomized launch velocity. `ActionPlatform` handles command source and velocity
sync. The shared engine's `ItemDataFormat` parses registry-aware item data for
both Additions and LuckyBlock.

## Regression checks

The engine repository tests scalar arithmetic. Additions core tests horizontal offset rotation.
Shared JUnit 5 tests cover registry ordering/immutability, child paths, direct look
and scalar/vector templates, and item NBT/component decoding against each target's
Minecraft classes. The latter require a target-specific test classpath; the core
module has no Minecraft dependency.

Item-data unit tests use a local direct item holder with explicitly bound common
item components. Bootstrap alone does not bind modern built-in item components;
the fixture avoids mutating global registry holders or requiring a server/datapack
reload, while still exercising the real component decoder and stack validation.

In-game integration checks (not covered by the pure/core tests):

- Put multiple operations in reverse JSON key order; verify the order above.
- Make an item operation invalid; verify later operations still run and the log
  includes the action ID and `.item` child path, including in repeat/delay children.
- Spawn amount 40 with max-stack-size 16; verify 16/16/8, copied components and NBT.
- Exercise clicked, hit and raycast anchors, including a raycast miss (no spawn).
- Apply an effect with `particles:false`; verify no effect particles appear.
- Trigger a direct-look projectile template and a delayed/repeated action; verify
  direction, timing, repeat indices and diagnostic paths are unchanged.
