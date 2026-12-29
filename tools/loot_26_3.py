"""Rewrites loot tables written the old way into 26.3's: one "modifier" in place of a list of "functions", one "condition" in place of a
list of "conditions", and "type" in place of "function" and "condition" inside each. 26.3 skips the old names without a word, so a
table written the old way loses its counts and conditions.

    python3 tools/loot_26_3.py <files or folders>
"""
import json
import os
import sys


def one(items, key):
    items = [convert(i, key) for i in items]
    if len(items) == 1:
        return items[0]
    # Several conditions must all hold.
    if key == 'condition':
        return {'type': 'minecraft:all_of', 'terms': items}
    raise SystemExit(f'more than one {key} in a list: write it by hand')


def convert(o, key=None):
    if isinstance(o, list):
        return [convert(v) for v in o]
    if not isinstance(o, dict):
        return o
    out = {}
    for k, v in o.items():
        if k == 'functions':
            out['modifier'] = one(v, 'function')
        elif k == 'conditions':
            out['condition'] = one(v, 'condition')
        elif k == key and isinstance(v, str):
            out['type'] = v
        else:
            out[k] = convert(v)
    return out


def main(paths):
    files = []
    for p in paths:
        if os.path.isdir(p):
            files += [os.path.join(r, f) for r, _, fs in os.walk(p) for f in fs if f.endswith('.json')]
        else:
            files.append(p)
    changed = 0
    for f in sorted(files):
        text = open(f).read()
        d = json.loads(text)
        new = convert(d)
        if new != d:
            indent = 2 if text.startswith('{\n  "') else 1
            open(f, 'w').write(json.dumps(new, indent=indent) + '\n')
            changed += 1
    print(f'{changed} of {len(files)} rewritten')


if __name__ == '__main__':
    main(sys.argv[1:])
