#!/usr/bin/env python3
import argparse
import json
from pathlib import Path
import struct
import zlib


def texture(path, width=16, height=16, seed=0):
    def chunk(kind, data):
        return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))

    pixels = bytearray()
    for row in range(height):
        pixels.append(0)
        for column in range(width):
            light = 210 if (row // 4 + column // 4) % 2 else 70
            pixels.extend(((light + seed * 29) % 256, light, (seed * 47 + 90) % 256, 255))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
                     + chunk(b'IDAT', zlib.compress(bytes(pixels))) + chunk(b'IEND', b''))


def prepare(game_directory):
    addon = game_directory / 'addons' / 'migration_smoke'
    definitions = addon / 'additions'

    def write(relative, value):
        destination = addon / relative
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')

    write('additions.config.json', {'name': 'Migration Smoke Test', 'identifier': 'migration_smoke'})
    write('additions/actions/smoke.json', [
        {'message': '<green>Additions migration smoke test'},
        {'effect': {'id': 'minecraft:speed', 'duration': 40, 'particles': False}},
        {'item': {'id': 'minecraft:stone', 'amount': 2}},
    ])
    block_types = ['generic', 'pillar', 'horizontal_facing', 'crafting_table', 'furnace',
                   'stairs', 'slab', 'fence', 'carpet']
    identifiers = []
    for block_type in block_types:
        identifier = 'smoke_' + block_type
        write('additions/blocks/' + identifier + '.json', {
            'name': 'Smoke ' + block_type, 'identifier': identifier, 'type': block_type,
        })
        identifiers.append(identifier)
    write('additions/blocks/smoke_partial.json', {
        'name': 'Smoke Partial', 'identifier': 'smoke_partial', 'directional': True,
        'hitbox': {'offset': [1, 0, 1], 'size': [14, 12, 14]},
    })
    identifiers.append('smoke_partial')
    for tool_type in ['pickaxe', 'axe', 'shovel', 'hoe', 'sword', 'spear', 'multitool']:
        identifier = 'smoke_' + tool_type
        write('additions/items/' + identifier + '.json', {
            'name': 'Smoke ' + tool_type, 'identifier': identifier, 'type': tool_type, 'tier': 'iron',
        })
        identifiers.append(identifier)
    special_items = [
        {'identifier': 'smoke_wand', 'actions': {'right_click': 'smoke'}},
        {'identifier': 'smoke_food', 'type': 'food', 'nutrition': 4, 'saturation': 0.6,
         'always_edible': True, 'actions': {'eat': 'smoke'}},
        {'identifier': 'smoke_helmet', 'type': 'armor', 'armor_type': 'helmet', 'equipment': 'smoke',
         'armor': 2, 'toughness': 0.0},
        {'identifier': 'smoke_launcher', 'type': 'launcher',
         'projectile': {'texture': 'item/smoke_launcher.png', 'actions': {'hit': 'smoke'}}},
        {'identifier': 'smoke_projectile', 'type': 'projectile',
         'projectile': {'actions': {'hit': 'smoke'}}},
    ]
    for item in special_items:
        item['name'] = item['identifier'].replace('_', ' ').title()
        write('additions/items/' + item['identifier'] + '.json', item)
        identifiers.append(item['identifier'])
    write('additions/tabs/migration_smoke.json', {
        'name': 'Migration Smoke Test', 'identifier': 'migration_smoke',
        'icon': 'additions:smoke_wand', 'items': ['additions:' + identifier for identifier in identifiers],
    })
    write('additions/recipes/smoke_recipe.json', {
        'palette': {'S': 'minecraft:stone'}, 'recipe': ['S', '', '', '', '', '', '', '', ''],
        'result': {'id': 'additions:smoke_generic', 'count': 1},
    })
    for index, identifier in enumerate(identifiers):
        for kind in ['item', 'block']:
            destination = addon / 'assets/additions/textures' / kind / (identifier + '.png')
            texture(destination, seed=index)
    faces = {direction: {'uv': [0, 0, 16, 16], 'texture': '#0'}
             for direction in ['north', 'south', 'east', 'west', 'up', 'down']}
    for identifier in ['smoke_wand', 'smoke_projectile', 'smoke_launcher']:
        write('assets/additions/models/item/' + identifier + '.json', {
            'textures': {'0': 'additions:item/' + identifier, 'particle': '#0'},
            'elements': [{'from': [5, 0, 5], 'to': [11, 16, 11], 'faces': faces}],
        })
    for stage in range(3):
        identifier = 'smoke_launcher_pulling_' + str(stage)
        texture(addon / 'assets/additions/textures/item' / (identifier + '.png'), seed=30 + stage)
        write('assets/additions/models/item/' + identifier + '.json', {
            'parent': 'additions:item/smoke_launcher', 'textures': {'0': 'additions:item/' + identifier},
        })
    write('assets/additions/models/block/smoke_partial.json', {
        'textures': {'0': 'additions:block/smoke_partial', 'particle': '#0'},
        'elements': [{'from': [1, 0, 1], 'to': [15, 12, 15], 'faces': faces}],
    })
    write('assets/additions/equipment/smoke.json', {
        'layers': {kind: [{'texture': 'additions:smoke'}] for kind in ['humanoid', 'humanoid_leggings']},
    })
    for kind in ['humanoid', 'humanoid_leggings']:
        texture(addon / 'assets/additions/textures/entity/equipment' / kind / 'smoke.png', 64, 32, 40)
    write('assets/additions/models/armor/smoke_helmet.json', {
        'texture_size': [64, 32], 'texture': 'additions:entity/equipment/humanoid/smoke',
        'space': 'minecraft',
        'elements': [{'from': [-4, -8, -4], 'to': [4, 0, 4],
                      'rotation': {'origin': [0, -4, 0], 'y': 22.5}, 'faces': faces}],
        'groups': [{'name': 'head', 'children': [0]}],
    })
    print(f'Prepared {len(block_types) + 1} blocks, {len(special_items) + 7} items, an action, a recipe and a tab in {definitions}')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Prepare a disposable addon for manual loader/client smoke tests. Does not accept the Minecraft EULA or alter existing worlds.')
    parser.add_argument('game_directory', type=Path)
    prepare(parser.parse_args().game_directory.resolve())
