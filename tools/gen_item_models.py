#!/usr/bin/env python3
"""Generates assets/immersiveengineering/items/*.json (26.1 item model definitions) from the dumped item list
and the existing models/item/*.json files."""
import json, os, sys

IE = '/home/claude/IE'
items = json.load(open(os.path.join(IE, 'run/ie_items.json')))
roots = [IE + '/src/main/resources/assets/', IE + '/src/generated/resources/assets/', '/home/claude/mcdata/assets/',
         '/home/claude/nfsrc/assets/']
OUT = IE + '/src/generated/resources/assets/immersiveengineering/items'
MODELS_OUT = IE + '/src/generated/resources/assets/immersiveengineering/models/item'
os.makedirs(OUT, exist_ok=True)


def load_model(rl):
    ns, path = rl.split(':') if ':' in rl else ('minecraft', rl)
    for r in roots:
        p = os.path.join(r, ns, 'models', path + '.json')
        if os.path.exists(p):
            return json.load(open(p))
    return None


def uses_ie_loader(rl, depth=0):
    d = load_model(rl)
    if d is None or depth > 20:
        return False
    if str(d.get('loader', '')).startswith('immersiveengineering:'):
        return True
    if 'parent' in d:
        return uses_ie_loader(d['parent'], depth + 1)
    return False


def layer_count(rl, depth=0):
    d = load_model(rl)
    if d is None or depth > 20:
        return 1
    n = sum(1 for k in d.get('textures', {}) if k.startswith('layer'))
    if n:
        return n
    return layer_count(d['parent'], depth + 1) if 'parent' in d else 1


for it in items:
    ns, path = it['id'].split(':')
    model_rl = f'{ns}:item/{path}'
    d = load_model(model_rl)
    loader = d.get('loader') if d else None
    if d is None and path.endswith('_bucket'):
        # buckets have no block/item model anymore, only the definition
        fluid = ns + ':' + path[:-len('_bucket')]
        model = {'type': 'neoforge:fluid_container', 'fluid': fluid,
                 'textures': {'base': 'minecraft:item/bucket', 'fluid': 'neoforge:item/mask/bucket_fluid'}}
    elif loader == 'neoforge:fluid_container' or loader == 'immersiveengineering:potion_bucket':
        fluid = d.get('fluid', 'immersiveengineering:potion')
        model = {'type': 'neoforge:fluid_container', 'fluid': fluid,
                 'textures': {'base': 'minecraft:item/bucket', 'fluid': 'neoforge:item/mask/bucket_fluid'}}
    elif uses_ie_loader(model_rl):
        model = {'type': 'immersiveengineering:model', 'model': model_rl}
    else:
        model = {'type': 'minecraft:model', 'model': model_rl}
        if it['coloured']:
            model['tints'] = [{'type': 'immersiveengineering:coloured_item', 'index': i}
                              for i in range(layer_count(model_rl))]
    if path.startswith('armor_steel_'):
        # armor trims: same materials as vanilla armor, select on the trim material
        piece = path[len('armor_steel_'):]
        vanilla = json.load(open('/home/claude/mcdata/assets/minecraft/items/iron_' + piece + '.json'))['model']
        cases = []
        for case in vanilla['cases']:
            mat = case['when'].split(':')[1]
            trim_model = f'{model_rl}_{mat}_trim'
            trim_path = os.path.join(MODELS_OUT, f'{path}_{mat}_trim.json')
            with open(trim_path, 'w') as f:
                json.dump({'parent': 'minecraft:item/generated', 'textures': {
                    'layer0': f'{ns}:item/{path}', 'layer1': f'minecraft:trims/items/{piece}_trim_{mat}'}}, f, indent=2)
                f.write('\n')
            cases.append({'when': case['when'], 'model': {'type': 'minecraft:model', 'model': trim_model}})
        model = {'type': 'minecraft:select', 'property': 'minecraft:trim_material', 'cases': cases, 'fallback': model}
    with open(os.path.join(OUT, path + '.json'), 'w') as f:
        json.dump({'model': model}, f, indent=2)
        f.write('\n')
print('generated', len(items))
