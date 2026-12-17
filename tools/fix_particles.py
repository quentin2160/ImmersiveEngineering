#!/usr/bin/env python3
"""26.1 warns (and shows missing textures) for models whose resolved texture map has no 'particle'.
Adds a particle texture to IE models (main + generated) taken from the model's own/inherited textures or its OBJ mtl."""
import json, os, glob, re

IE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ROOTS = [IE + '/src/main/resources/assets/', IE + '/src/generated/resources/assets/', '/home/claude/mcdata/assets/']
FALLBACK = {}


def find(rl, folder, ext):
    ns, path = rl.split(':', 1) if ':' in rl else ('minecraft', rl)
    for r in ROOTS:
        p = f'{r}{ns}/{folder}/{path}{ext}'
        if os.path.exists(p):
            return p
    return None


def load(rl):
    p = find(rl, 'models', '.json')
    return json.load(open(p)) if p else None


def chain_textures(d, depth=0):
    """merged textures of the parent chain, child overriding"""
    if d is None or depth > 20:
        return {}
    tex = {}
    if 'parent' in d:
        tex.update(chain_textures(load(d['parent']), depth + 1))
    tex.update(d.get('textures', {}))
    return tex


def mtl_texture(d):
    model = d.get('model')
    if not model:
        return None
    p = find(model, 'models', '') or find(model.replace('models/', '', 1), 'models', '')
    if p is None:
        ns, path = model.split(':', 1)
        for r in ROOTS:
            q = f'{r}{ns}/{path}'
            if os.path.exists(q):
                p = q
                break
    if p is None:
        return None
    for line in open(p, errors='ignore'):
        if line.startswith('mtllib'):
            mtl = os.path.join(os.path.dirname(p), line.split()[1])
            if os.path.exists(mtl):
                for l in open(mtl, errors='ignore'):
                    parts = l.split()
                    if parts and parts[0] == 'map_Kd' and re.match(r'^[a-z_]+:(block|item)/', parts[-1]):
                        return parts[-1]
    return None


def resolve(tex, v, depth=0):
    while v.startswith('#') and depth < 10:
        v = tex.get(v[1:], '')
        depth += 1
    return v if v and not v.startswith('#') else None


def nested_particle(d, depth=0):
    """particle from nested models (composite children, split inner models)"""
    if depth > 5:
        return None
    for v in (d.values() if isinstance(d, dict) else d):
        if isinstance(v, (dict, list)):
            if isinstance(v, dict) and ('textures' in v or 'parent' in v or 'model' in v):
                tex = chain_textures(v)
                for t in tex.values():
                    r = resolve(tex, t)
                    if r:
                        return r
                if 'model' in v:
                    t = mtl_texture(v)
                    if t:
                        return t
            r = nested_particle(v, depth + 1)
            if r:
                return r
    return None


def special_particle(d):
    loader = d.get('loader', '')
    if loader == 'immersiveengineering:conf_sides':
        return d['base_name'] + '_side_none'
    if loader == 'immersiveengineering:models/conveyor':
        return 'immersiveengineering:block/conveyor/conveyor'
    if loader in ('immersiveengineering:feedthrough', 'immersiveengineering:models/coresample') or d.get('parent') is None and not d.get('elements') and not loader:
        return 'immersiveengineering:block/metal_decoration/steel_scaffolding'
    for e in d.get('elements', []):
        for face in e.get('faces', {}).values():
            if face.get('texture', '').startswith('#'):
                return face['texture']
    return None


def find_particle(d):
    tex = chain_textures(d)
    if 'particle' in tex and resolve(tex, tex['particle']):
        return None
    for k, v in tex.items():
        if resolve(tex, v):
            # reference, so children overriding the texture also get it as particle
            return '#' + k
    for sub in [d] + [v for v in d.values() if isinstance(v, dict)]:
        if isinstance(sub, dict) and 'model' in sub:
            t = mtl_texture(sub)
            if t:
                return t
    return nested_particle(d) or special_particle(d) or 'immersiveengineering:block/metal_decoration/steel_scaffolding'


n = 0
missing = []
for r in ROOTS[:2]:
    for f in glob.glob(r + 'immersiveengineering/models/**/*.json', recursive=True):
        d = json.load(open(f))
        tex = chain_textures(d)
        if 'particle' in tex:
            continue
        p = find_particle(d)
        if p:
            d.setdefault('textures', {})['particle'] = p
            with open(f, 'w') as out:
                json.dump(d, out, indent=2)
            n += 1
        else:
            missing.append(os.path.relpath(f, r))
print('added particle to', n)
print('\n'.join(sorted(missing)))
