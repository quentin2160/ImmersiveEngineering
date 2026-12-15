#!/usr/bin/env python3
"""Adapts IE's 1.21.1 model JSON to 26.1 quirks (in place).
- NeoForge's OBJ loader only resolves map_Kd through texture slots now: direct texture paths in .mtl files get an
  identity texture slot in the model JSON.
"""
import json, os, glob

IE = '/home/claude/IE'
ROOTS = [IE + '/src/main/resources/assets/', IE + '/src/generated/resources/assets/']


def find_asset(rl, folder=''):
    ns, path = rl.split(':') if ':' in rl else ('minecraft', rl)
    for r in ROOTS:
        p = os.path.join(r, ns, folder, path)
        if os.path.exists(p):
            return p


def mtl_textures(model_json):
    obj = find_asset(model_json['model'])
    if not obj:
        return set()
    mtl_name = model_json.get('mtl_override')
    if not mtl_name:
        for line in open(obj, errors='ignore'):
            if line.startswith('mtllib'):
                mtl_name = line.split(None, 1)[1].strip()
                break
    if not mtl_name:
        return set()
    if ':' in mtl_name:
        mtl = find_asset(mtl_name)
    else:
        mtl = os.path.join(os.path.dirname(obj), mtl_name)
    if not mtl or not os.path.exists(mtl):
        return set()
    out = set()
    for line in open(mtl, errors='ignore'):
        parts = line.split()
        if parts and parts[0] == 'map_Kd':
            tex = parts[-1]
            if not tex.startswith('#'):
                out.add(tex)
    return out


def patch(d):
    """Patches all (possibly nested, e.g. split inner) OBJ models in d, returns whether anything changed"""
    changed = False
    if isinstance(d, list):
        for e in d:
            changed |= patch(e)
        return changed
    if not isinstance(d, dict):
        return False
    for v in d.values():
        changed |= patch(v)
    if d.get('loader') in ('neoforge:obj', 'immersiveengineering:ie_obj') and 'model' in d:
        textures = d.setdefault('textures', {})
        if d['loader'] == 'neoforge:obj':
            for t in mtl_textures(d):
                if t not in textures:
                    textures[t] = t
                    changed = True
        if 'particle' not in textures and textures:
            textures['particle'] = next(v for v in textures.values())
            changed = True
    return changed


n = 0
for r in ROOTS:
    for f in glob.glob(r + 'immersiveengineering/models/**/*.json', recursive=True):
        d = json.load(open(f))
        if patch(d):
            json.dump(d, open(f, 'w'), indent=2)
            n += 1
print('patched obj models', n)
