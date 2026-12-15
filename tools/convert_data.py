#!/usr/bin/env python3
"""Converts IE's 1.21.1 generated data JSON to the 26.1 formats (in place)."""
import json, os, sys, glob

ROOT = sys.argv[1] if len(sys.argv) > 1 else '/home/claude/IE/src/generated/resources'
LIST_KEYS = {'additives', 'ingredients', 'inputs', 'results', 'secondaryOutputs', 'strippingSecondaries',
             'secondaries', 'ores', 'spoils', 'pattern', 'children', 'neoforge:conditions', 'conditions',
             'biome_predicates', 'copyNBT'}
NF_ING_TYPES = {'neoforge:intersection', 'neoforge:compound', 'neoforge:difference', 'neoforge:components',
                'neoforge:block_tag', 'immersiveengineering:fluid_stack'}
RENAMES = {'minecraft:chain': 'minecraft:iron_chain'}


def rename(s):
    return RENAMES.get(s, s)


def is_plain_item(x):
    return isinstance(x, str) and not x.startswith('#')


def alternatives(elems):
    elems = [conv(e) for e in elems]
    if len(elems) == 1:
        return elems[0]
    if all(is_plain_item(e) for e in elems):
        return elems
    return {'neoforge:ingredient_type': 'neoforge:compound', 'children': elems}


def simple_fluid(d):
    if 'tag' in d:
        return '#' + d['tag']
    if 'fluid' in d:
        return rename(d['fluid'])
    return None


def conv(n):
    if isinstance(n, list):
        return alternatives(n)
    if not isinstance(n, dict):
        return n
    keys = set(n.keys())
    if keys == {'item'}:
        return rename(n['item'])
    if keys == {'tag'}:
        return '#' + n['tag']
    if keys == {'fluid'}:
        return rename(n['fluid'])
    t = n.get('type')
    if t == 'immersiveengineering:fluid_stack':
        inner = simple_fluid(n)
        return {'neoforge:ingredient_type': t, 'ingredient': {'ingredient': inner, 'amount': n.get('amount', 1000)}}
    if t in NF_ING_TYPES:
        rest = {k: v for k, v in n.items() if k not in ('type', 'amount')}
        rest = {k: conv_field(k, v) for k, v in rest.items()}
        if t == 'neoforge:components' and 'fluids' in n:
            t = 'immersiveengineering:components'  # NeoForge's version can't be parsed before components are bound
        ing = {'neoforge:ingredient_type': t, **rest}
        if 'amount' in n:
            return {'ingredient': ing, 'amount': n['amount']}
        return ing
    # sized fluid ingredient (old flattened format)
    if 'amount' in n and 'id' not in n and ('tag' in n or 'fluid' in n) and 'type' not in n:
        return {'ingredient': simple_fluid(n), 'amount': n['amount']}
    return {k: conv_field(k, v) for k, v in n.items()}


def conv_field(k, v):
    if k in ('neoforge:conditions', 'conditions', 'biome_predicates', 'dimensions'):
        return v
    if isinstance(v, list) and k in LIST_KEYS:
        out = []
        for e in v:
            out.append(alternatives(e) if isinstance(e, list) else conv(e))
        return out
    if k == 'id' and isinstance(v, str):
        return rename(v)
    return conv(v)


def convert_recipe(d):
    return fix_all_components({k: conv_field(k, v) for k, v in d.items()})


def convert_wolf(d):
    if 'assets' in d:
        return d
    a = {'angry': d['angry_texture'], 'tame': d['tame_texture'], 'wild': d['wild_texture']}
    return {'assets': a, 'baby_assets': a, 'spawn_conditions': []}


def convert_tag(d):
    d = dict(d)
    d['values'] = [rename(v) if isinstance(v, str) else v for v in d['values']]
    return d


def fix_text(v):
    if isinstance(v, str) and v[:1] in '{["':
        try:
            return json.loads(v)
        except ValueError:
            return v
    return v


def fix_components(c):
    c = dict(c)
    if isinstance(c.get('minecraft:enchantments'), dict) and 'levels' in c['minecraft:enchantments']:
        c['minecraft:enchantments'] = c['minecraft:enchantments']['levels']
    if isinstance(c.get('minecraft:stored_enchantments'), dict) and 'levels' in c['minecraft:stored_enchantments']:
        c['minecraft:stored_enchantments'] = c['minecraft:stored_enchantments']['levels']
    if isinstance(c.get('minecraft:attribute_modifiers'), dict) and 'modifiers' in c['minecraft:attribute_modifiers']:
        c['minecraft:attribute_modifiers'] = c['minecraft:attribute_modifiers']['modifiers']
    for k in ('minecraft:item_name', 'minecraft:custom_name'):
        if k in c:
            c[k] = fix_text(c[k])
    if isinstance(c.get('minecraft:lore'), list):
        c['minecraft:lore'] = [fix_text(x) for x in c['minecraft:lore']]
    if 'minecraft:hide_additional_tooltip' in c:
        del c['minecraft:hide_additional_tooltip']
        hidden = [k for k in ('minecraft:banner_patterns', 'minecraft:potion_contents') if k in c]
        if hidden:
            c['minecraft:tooltip_display'] = {'hidden_components': hidden}
    return c


def fix_all_components(n):
    if isinstance(n, dict):
        out = {}
        for k, v in n.items():
            if k == 'components' and isinstance(v, dict):
                out[k] = fix_all_components(fix_components(v))
            else:
                out[k] = fix_all_components(v)
        return out
    if isinstance(n, list):
        return [fix_all_components(e) for e in n]
    return n


def convert_loot(d):
    d = fix_all_components(d)
    for pool in d.get('pools', []):
        pool['entries'] = [e for e in pool.get('entries', []) if not (e.get('type') == 'minecraft:item' and e.get('name') == 'minecraft:air')]
    d['pools'] = [p for p in d.get('pools', []) if p['entries']]
    if not d['pools']:
        del d['pools']
    return d


def process(pattern, fn):
    n = 0
    for f in glob.glob(os.path.join(ROOT, pattern), recursive=True):
        with open(f) as fh:
            d = json.load(fh)
        nd = fn(d)
        if nd != d:
            with open(f, 'w') as fh:
                json.dump(nd, fh, indent=2)
                fh.write('\n')
            n += 1
    print(pattern, n)


process('data/*/recipe/**/*.json', convert_recipe)
process('data/*/wolf_variant/*.json', convert_wolf)
process('data/*/tags/**/*.json', convert_tag)
process('data/*/loot_table/**/*.json', convert_loot)
process('data/*/advancement/**/*.json', fix_all_components)
