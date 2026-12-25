"""
What the Abyss adds to vanilla's bodies on its lower floors and elsewhere: one list of boxes for each creature, from which this writes both the
sheets they're painted on (textures/entity/kin/<name>_parts.png, and what shines on it) and the Java that builds them
(client/abyss/KinParts.java). Run from the repository root. The skins under them are vanilla's, recoloured in kin_skins.py.

A part is (parent, name, (x, y, z, xRot, yRot, zRot), boxes); a box is (x, y, z, w, h, d, material[, grow]).
"""
import math
import random
import zlib
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/entity/kin')
JAVA = Path('src/main/java/darktorch/client/abyss/KinParts.java')
SIZE = 128
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')

BRASS = [(38, 27, 16), (74, 52, 26), (118, 86, 40), (160, 122, 58), (204, 166, 90), (240, 214, 146)]
IRON = [(16, 16, 20), (34, 35, 41), (56, 58, 66), (82, 85, 94), (116, 120, 128), (160, 164, 170)]
PITCH = [(5, 4, 7), (13, 11, 15), (24, 20, 25), (40, 34, 40), (66, 58, 64), (120, 112, 118)]
FLAME = [(178, 44, 10), (236, 96, 18), (252, 158, 40), (255, 214, 104), (255, 246, 196)]
CLOTH = [(14, 11, 13), (28, 23, 25), (45, 37, 38), (66, 54, 52), (92, 77, 70), (122, 104, 92)]
SACK = [(30, 24, 17), (54, 43, 30), (82, 66, 46), (112, 92, 64), (142, 120, 86), (172, 150, 112)]
WOOD = [(22, 16, 12), (42, 31, 23), (66, 50, 36), (92, 72, 52), (122, 98, 72), (150, 126, 96)]
CHAR = [(10, 8, 9), (20, 16, 16), (34, 27, 26), (52, 41, 38), (76, 60, 54), (104, 86, 76)]
BONE = [(58, 52, 44), (92, 84, 70), (128, 118, 98), (164, 154, 130), (196, 188, 164), (222, 216, 196)]
FLESH = [(36, 18, 15), (62, 31, 25), (92, 48, 37), (122, 69, 52), (150, 92, 70), (176, 120, 94)]
HAIR = [(26, 22, 28), (50, 44, 53), (80, 72, 82), (114, 106, 114), (152, 144, 150), (190, 184, 188)]
ICE = [(66, 108, 150), (98, 146, 186), (134, 182, 212), (172, 212, 232), (208, 234, 244), (240, 250, 252)]
WEED = [(10, 14, 14), (18, 25, 23), (28, 38, 33), (42, 54, 44), (62, 74, 56), (88, 98, 74)]
PALLID = [(74, 72, 78), (108, 105, 108), (142, 138, 138), (176, 171, 166), (206, 200, 192), (230, 226, 218)]
LEATHER = [(20, 24, 34), (32, 40, 54), (47, 58, 76), (66, 80, 100), (92, 108, 128), (126, 142, 158)]
PAGE = [(120, 116, 108), (158, 153, 142), (190, 184, 170), (214, 208, 194), (230, 225, 212), (240, 236, 226)]
GLASS = [(255, 176, 60), (255, 206, 104), (255, 232, 160), (255, 248, 214)]


def P(x=0, y=0, z=0, rx=0, ry=0, rz=0):
    return (x, y, z, rx, ry, rz)


def mirror(parts):
    """The same on the other side: names lose 'right_' for 'left_'."""
    out = []
    for parent, name, (x, y, z, rx, ry, rz), boxes in parts:
        swap = lambda n: n.replace('right_', 'left_')
        out += [(parent, name, (x, y, z, rx, ry, rz), boxes), (swap(parent), swap(name), (-x, y, z, rx, -ry, -rz), [(-b[0] - b[3], *b[1:]) for b in boxes])]
    return out


KIN = {
    # ---- Malkuth ----
    # The cap you put a candle out with, on its head, with the long handle going back.
    'snuffer': ('creeper', [
        ('head', 'bell', P(0, -5.4, 0, -0.06), [(-5, -4, -5, 10, 3, 10, 'brass'), (-4, -6, -4, 8, 2, 8, 'brass'), (-3, -8, -3, 6, 2, 6, 'brass'), (-2, -10, -2, 4, 2, 4, 'brass'), (-1, -11, -1, 2, 1, 2, 'brass')]),
        ('bell', 'handle', P(0, -10, 0, 0.42), [(-0.5, -0.5, 0.5, 1, 1, 11, 'brass'), (-1.5, -1.5, 11.5, 3, 3, 1, 'ring')]),
    ]),
    'pitch_creeper': ('creeper', [
        ('head', 'cap', P(), [(-4, -9, -4, 8, 2, 8, 'pitch', 0.55), (-4.7, -7, -4.8, 2, 4, 1, 'drip'), (-1.6, -7, -4.8, 1, 2, 1, 'drip'), (0.6, -7, -4.8, 1, 5, 1, 'drip'), (2.8, -7, -4.8, 2, 3, 1, 'drip'),
                              (-4.9, -7, -2, 1, 5, 2, 'drip'), (-4.9, -7, 1.5, 1, 3, 1, 'drip'), (3.9, -7, -1, 1, 4, 2, 'drip'), (3.9, -7, 2, 1, 6, 1, 'drip'), (-3, -7, 3.8, 2, 5, 1, 'drip'), (1, -7, 3.8, 3, 3, 1, 'drip')]),
        ('head', 'wick', P(0.6, -9.4, 0.5, -0.1, 0, 0.12), [(-1, -2, -1, 2, 2, 2, 'flame_low'), (-0.5, -5, -0.5, 1, 3, 1, 'flame')]),
        ('body', 'yoke', P(), [(-4, 0, -2, 8, 2, 4, 'pitch', 0.5), (-4.6, 2, -2.9, 2, 6, 1, 'drip'), (-1, 2, -2.9, 1, 3, 1, 'drip'), (1.6, 2, -2.9, 2, 4, 1, 'drip'), (-2, 2, 1.9, 2, 7, 1, 'drip'), (2, 2, 1.9, 1, 4, 1, 'drip')]),
    ]),
    # Somebody's lantern on a pole over its shoulder, and a hood against its own light.
    'lamp_bearer': ('zombie', [
        ('head', 'hood', P(), [(-4, -8, -4, 8, 8, 8, 'hood', 0.62), (-2, -8, 4.4, 4, 5, 2, 'cloth')]),
        ('body', 'pole', P(6.6, 9, 2.4, 0.5, 0, 0.06), [(-0.5, -25, -0.5, 1, 32, 1, 'wood'), (-1, -8, -1, 2, 3, 2, 'rope')]),
        ('pole', 'hook', P(0, -25, 0, -0.5, 0, -0.06), [(-0.5, -0.5, -3.5, 1, 1, 4, 'iron'), (-0.5, 0.5, -3.5, 1, 2, 1, 'iron')]),
        ('hook', 'lantern', P(0, 2.4, -3), [(-1.5, 0, -1.5, 3, 1, 3, 'iron'), (-2.5, 1, -2.5, 5, 6, 5, 'lantern'), (-1.5, 7, -1.5, 3, 1, 3, 'iron')]),
        ('body', 'shawl', P(), [(-4, 0, -2, 8, 5, 4, 'rags', 0.6)]),
    ]),
    # A jaw that has come right down, and what it has had inside it.
    'torch_eater': ('zombie', [
        ('head', 'jaw', P(0, -1.6, 1, 0.5), [(-4, 0, -6, 8, 3, 7, 'jaw'), (-3.5, -1.6, -5.8, 1, 2, 1, 'tooth'), (-1.4, -1.2, -5.8, 1, 2, 1, 'tooth'), (0.8, -1.6, -5.8, 1, 2, 1, 'tooth'), (2.6, -1, -5.8, 1, 2, 1, 'tooth')]),
        ('body', 'belly', P(0, 8, -1.4), [(-4.5, -4, -4.2, 9, 8, 6, 'belly'), (-3.5, 3.6, -3.4, 7, 2, 5, 'belly')]),
        ('belly', 'stub_a', P(-2.4, -2, -4, 0.35, 0.35), [(-0.5, -0.5, -4, 1, 1, 4, 'stub')]),
        ('belly', 'stub_b', P(2, 0.4, -4, -0.15, -0.4), [(-0.5, -0.5, -3, 1, 1, 3, 'stub')]),
        ('belly', 'stub_c', P(-0.4, 2.4, -4, 0.5, 0.1), [(-0.5, -0.5, -3, 1, 1, 3, 'stub')]),
    ]),
    # A band over its eyes, and a brass trumpet in each ear.
    'blind_archer': ('skeleton', [
        ('head', 'band', P(), [(-4, -6, -4, 8, 3, 8, 'band', 0.35)]),
        ('head', 'tail_a', P(-1.2, -4.8, 4.2, 0.34, 0, 0.16), [(-1, 0, 0, 2, 9, 1, 'tail')]),
        ('head', 'tail_b', P(1.2, -4.8, 4.2, 0.52, 0, -0.2), [(-1, 0, 0, 2, 6, 1, 'tail')]),
        *mirror([('head', 'right_trumpet', P(-4, -3.4, 0.5, 0, 0.32, 0.34), [(-2, -0.5, -0.5, 2, 1, 1, 'brass'), (-4, -1, -1, 2, 2, 2, 'brass'), (-5, -2, -2, 1, 4, 4, 'brass'), (-6, -3, -3, 1, 6, 6, 'horn')])]),
    ]),
    # A basket of coals on its back with its arrows standing in it.
    'pitch_bow': ('skeleton', [
        ('body', 'basket', P(0, 1, 2.2, 0.06), [(-3, -1, 0, 6, 9, 5, 'basket'), (-2.5, -1.6, 0.5, 5, 1, 4, 'coals')]),
        ('basket', 'arrow_a', P(-1.6, -1, 1.6, 0.1, 0, -0.16), [(-0.5, -9, -0.5, 1, 9, 1, 'wood'), (-1, -12, -1, 2, 3, 2, 'flame')]),
        ('basket', 'arrow_b', P(1.4, -1, 1.5, 0.05, 0, 0.2), [(-0.5, -7, -0.5, 1, 7, 1, 'wood'), (-1, -10, -1, 2, 3, 2, 'flame')]),
        ('basket', 'arrow_c', P(0.2, -1, 3.4, -0.18, 0, 0.03), [(-0.5, -8, -0.5, 1, 8, 1, 'wood'), (-1, -10, -1, 2, 2, 2, 'flame_low')]),
        ('body', 'strap', P(), [(-4, 0, -2, 8, 2, 4, 'strap', 0.35), (-4, 7, -2, 8, 1, 4, 'strap', 0.35)]),
        *mirror([('right_arm', 'right_glove', P(), [(-1, 4, -1, 2, 6, 2, 'pitch', 0.45)])]),
    ]),
    # Stood still, it's a dead tree.
    'dark_walker': ('enderman', [
        *mirror([('head', 'right_bough', P(-2.4, -7.4, 0.6, -0.28, 0, -0.5), [(-0.5, -11, -0.5, 1, 11, 1, 'bark')]),
                 ('right_bough', 'right_fork', P(0, -6, 0, 0.5, 0, 0.85), [(-0.5, -8, -0.5, 1, 8, 1, 'bark')]),
                 ('right_bough', 'right_twig', P(0, -10, 0, -0.7, 0, -0.7), [(-0.5, -6, -0.5, 1, 6, 1, 'bark')]),
                 ('right_fork', 'right_tip', P(0, -5, 0, 0.2, 0, -0.8), [(-0.5, -5, -0.5, 1, 5, 1, 'bark')])]),
        ('head', 'crest', P(0.8, -7.6, 2, -0.5, 0, 0.1), [(-0.5, -8, -0.5, 1, 8, 1, 'bark')]),
        ('body', 'shoulder', P(3.4, 0.5, 1.4, -0.75, 0, 0.7), [(-0.5, -8, -0.5, 1, 8, 1, 'bark')]),
        ('shoulder', 'spur', P(0, -5, 0, 0.3, 0, -0.9), [(-0.5, -5, -0.5, 1, 5, 1, 'bark')]),
        ('body', 'broken', P(-3.2, 3, 1.4, -1, 0, -0.5), [(-0.5, -5, -0.5, 1, 5, 1, 'bark')]),
    ]),
    # A face of her own under all that hair, and hands.
    'night_hag': ('phantom', [
        ('body/head', 'mask', P(-0.5, -0.4, -5, 0.12), [(-3, -3.5, -1, 6, 7, 1, 'mask')]),
        ('body/head', 'hair', P(-0.5, -2, -4), [(-4, -1, 0, 8, 1, 5, 'hair')]),
        *[('body/head', f'lock_{k}', P(x, -2.2, 0.5 + (k % 2) * 0.4, -0.12 - 0.09 * (k % 3), yaw), [(-0.5, 0, 0, 1, 1, n, 'lock')]) for k, (x, yaw, n) in enumerate([(-4.2, -0.35, 9), (-2.8, -0.18, 13), (-1.2, -0.04, 11), (0.4, 0.05, 14), (1.9, 0.2, 10), (3.2, 0.38, 12)])],
        *[(p, n, pose, b) for p, n, pose, b in [
            ('body', 'right_reach', P(-3, 0.6, -6, -0.7, 0, 0.35), [(-0.5, 0, -0.5, 1, 7, 1, 'bone')]), ('right_reach', 'right_hand', P(0, 7, 0, -0.6), [(-1.5, 0, -0.5, 1, 5, 1, 'claw'), (-0.2, 0, -0.5, 1, 6, 1, 'claw'), (1.1, 0, -0.5, 1, 4, 1, 'claw')]),
            ('body', 'left_reach', P(2, 0.6, -6, -0.7, 0, -0.35), [(-0.5, 0, -0.5, 1, 7, 1, 'bone')]), ('left_reach', 'left_hand', P(0, 7, 0, -0.6), [(-2.1, 0, -0.5, 1, 4, 1, 'claw'), (-0.8, 0, -0.5, 1, 6, 1, 'claw'), (0.5, 0, -0.5, 1, 5, 1, 'claw')])]],
    ]),
    # ---- Binah ----
    # What the water put on it: weed off the skull and the arms, and pale caps grown out of the bone.
    'blackwater_bogged': ('skeleton', [
        ('head', 'crown', P(), [(-4, -8, -4, 8, 2, 8, 'weed', 0.45)]),
        *[('head', f'frond_{k}', P(x, -7, z, rx, 0, rz), [(-1, 0, -0.5, 2, n, 1, 'frond')]) for k, (x, z, rx, rz, n) in enumerate([(-3.4, -4.4, 0.04, 0.05, 4), (3.2, -4.5, 0.02, -0.06, 6), (-4.6, -1, 0, 0.12, 8), (4.6, 0.6, 0, -0.1, 7), (-2.4, 4.4, 0.16, 0.04, 9), (0.4, 4.6, 0.22, 0, 11), (2.8, 4.4, 0.14, -0.05, 8)])],
        ('head', 'cap_a', P(-1.8, -8.4, 1, -0.16, 0, -0.2), [(-0.5, -4, -0.5, 1, 4, 1, 'stalk'), (-2, -5.6, -2, 4, 2, 4, 'cap')]),
        ('head', 'cap_b', P(2.2, -8.2, -0.8, 0.1, 0, 0.26), [(-0.5, -2, -0.5, 1, 2, 1, 'stalk'), (-1.5, -3.4, -1.5, 3, 2, 3, 'cap')]),
        ('body', 'cap_c', P(-2.6, 2.4, 1.6, -0.9, 0, -0.3), [(-0.5, -2, -0.5, 1, 2, 1, 'stalk'), (-1.5, -3.4, -1.5, 3, 2, 3, 'cap')]),
        ('body', 'mantle', P(), [(-4, 0, -2, 8, 3, 4, 'weed', 0.5)]),
        *[('body', f'strand_{k}', P(x, 2.6, z, rx, 0, rz), [(-1, 0, -0.5, 2, n, 1, 'frond')]) for k, (x, z, rx, rz, n) in enumerate([(-2.8, -2.4, -0.05, 0.03, 8), (0.2, -2.5, -0.04, 0, 5), (2.9, -2.4, -0.06, -0.04, 10), (-1.6, 2.4, 0.08, 0.04, 11), (2, 2.4, 0.07, -0.03, 7)])],
        ('right_arm', 'right_frond', P(-0.6, 4, 0, 0, 0, 0.06), [(-1, 0, -1.4, 1, 7, 3, 'frond')]),
        ('left_arm', 'left_frond', P(1.6, 2, 0, 0, 0, -0.06), [(-1, 0, -1.4, 1, 9, 3, 'frond')]),
    ]),
    # ---- Chesed ----
    # Clear ice over the rain's dead. The rod is the one thing that still stands out of it.
    'frozen': ('zombie', [
        ('head', 'block', P(0, 0, 0, 0, 0.1), [(-5.5, -9.5, -5.5, 11, 10, 11, 'ice')]),
        ('block', 'shard_a', P(-3, -9, 2, -0.3, 0.3, -0.35), [(-1.5, -5, -1.5, 3, 5, 3, 'shard')]),
        ('block', 'shard_b', P(3.4, -9, -1.6, 0.25, 0.5, 0.3), [(-1, -3, -1, 2, 4, 2, 'shard')]),
        ('body', 'slab', P(0, 0, 0, 0, -0.06), [(-6, -0.6, -4, 12, 10, 8, 'ice')]),
        ('slab', 'shard_c', P(-5, 1, 2, -0.7, 0, -0.9), [(-1.5, -6, -1.5, 3, 7, 3, 'shard')]),
        ('slab', 'shard_d', P(4.4, 0, 2.6, -0.9, 0, 0.7), [(-1, -7, -1, 2, 8, 2, 'shard')]),
        ('slab', 'shard_e', P(0.4, 4, 4, -1.25, 0, 0.1), [(-1.5, -5, -1.5, 3, 6, 3, 'shard')]),
        *[('slab', f'icicle_{k}', P(x, 9.2, z), [(-0.5, 0, -0.5, 1, n, 1, 'shard')]) for k, (x, z, n) in enumerate([(-5, -3.2, 4), (-3, -3.4, 2), (-0.6, -3.4, 5), (2.2, -3.3, 3), (4.8, -3, 4), (-4.8, 3, 3), (-1.6, 3.2, 5), (1.8, 3.2, 2), (4.4, 3.2, 4)])],
        ('right_arm', 'right_cast', P(), [(-4, 4.4, -3, 6, 6, 6, 'ice')]),
        *[('right_arm', f'right_drip_{k}', P(x, 10, z), [(-0.5, 0, -0.5, 1, n, 1, 'shard')]) for k, (x, z, n) in enumerate([(-3, -2, 3), (0.6, 1, 4), (-1.4, 2, 2)])],
        ('left_arm', 'left_cast', P(), [(-1.6, -2.6, -2.6, 5, 5, 5, 'ice', 0.2)]),
        ('left_leg', 'left_boot', P(), [(-3, 6.8, -3.4, 6, 5, 6, 'ice', 0.1)]),
        ('right_leg', 'right_boot', P(), [(-2.4, 9, -2.8, 5, 3, 6, 'ice', 0.1)]),
    ]),
    # Dew that never dries on its back, and something for it to see by.
    'dew_bee': ('bee', [
        ('bone/body', 'ruff', P(), [(-3.5, -4, -5, 7, 7, 3, 'ruff', 0.5)]),
        ('bone/body', 'dew_a', P(-1.2, -4.2, 0.4), [(-1.5, -2, -1.5, 3, 2, 3, 'dew')]),
        ('bone/body', 'dew_b', P(1.6, -4.2, 2.6), [(-1, -1, -1, 2, 1, 2, 'dew')]),
        ('bone/body', 'dew_c', P(1.4, -4.2, -1.4), [(-0.5, -1, -0.5, 1, 1, 1, 'dew')]),
        ('bone/body', 'tail', P(0, -0.6, 5), [(-2.5, -2.5, 0, 5, 5, 2, 'tail_band'), (-1.5, -1.5, 2, 3, 3, 1, 'tail_band')]),
        *mirror([('bone/body', 'right_basket', P(-3.6, 1.6, 2, 0, 0, 0.12), [(-1.4, -1, -1.5, 2, 3, 3, 'pollen')])]),
    ]),
    # ---- Tiferet ----
    # What somebody gave it once. It has kept the ring and the collar clean.
    'city_cat': ('cat', [
        ('head', 'right_ear', P(-1.6, -2, 0.6, -0.12, 0.18, -0.16), [(-1, -3, -0.5, 2, 3, 1, 'fur'), (-0.5, -4, -0.5, 1, 1, 1, 'fur')]),
        ('head', 'left_ear', P(1.6, -2, 0.6, -0.12, -0.18, 0.16), [(-1, -3, -0.5, 2, 3, 1, 'fur'), (-0.5, -4, -0.5, 1, 1, 1, 'fur')]),
        ('right_ear', 'ring', P(-1.3, -1.6, 0), [(-0.5, 0, -1, 1, 2, 2, 'ring_side')]),
        ('head', 'collar', P(0, 0, 0, 0.12), [(-2.5, 1.4, 0.4, 5, 2, 3, 'collar', 0.35)]),
        ('collar', 'bell', P(0, 3.4, 0.4), [(-1, 0, -1, 2, 2, 2, 'brass')]),
    ]),
    # ---- Hod ----
    # Pages pasted over bones, coming away at their corners, and a seal where a heart would be.
    'paper_skeleton': ('skeleton', [
        ('head', 'cap', P(0, -8, 0, 0, 0.12), [(-3.5, -1, -3.5, 7, 1, 7, 'page'), (-2.6, -2, -3, 6, 1, 6, 'page')]),
        ('head', 'peel_a', P(4.1, -7, -1, 0, 0, -0.42), [(-0.5, 0, -2, 1, 5, 4, 'page')]),
        ('head', 'peel_b', P(-4.1, -4, 1.4, 0, 0, 0.3), [(-0.5, 0, -2, 1, 4, 3, 'page')]),
        ('head', 'peel_c', P(0.6, -7, 4.1, 0.36), [(-3, 0, -0.5, 6, 7, 1, 'page')]),
        ('body', 'sheet_a', P(-1.4, 0.6, -2.3, -0.12, 0, 0.1), [(-3, 0, -0.5, 6, 8, 1, 'page')]),
        ('body', 'sheet_b', P(2, 3, -2.4, -0.24, 0, -0.14), [(-2, 0, -0.5, 4, 7, 1, 'page')]),
        ('sheet_a', 'seal', P(1.4, 5.6, -0.7), [(-1, -1, -0.5, 2, 2, 1, 'mark')]),
        ('body', 'sheet_c', P(0, 0.4, 2.3, 0.14, 0, -0.06), [(-3.5, 0, -0.5, 7, 9, 1, 'page')]),
        ('body', 'sheet_d', P(-1, 7, 2.6, 0.3, 0, 0.12), [(-2.5, 0, -0.5, 5, 6, 1, 'page')]),
        *mirror([('right_arm', 'right_cuff', P(-1.2, 1, 0, 0, 0, 0.18), [(-0.5, 0, -1.5, 1, 6, 3, 'page')])]),
        ('right_leg', 'right_peel', P(-1.3, 2, 0, 0, 0, 0.16), [(-0.5, 0, -1.5, 1, 6, 3, 'page')]),
        ('left_leg', 'left_peel', P(0, 4, -1.4, -0.2), [(-1.5, 0, -0.5, 3, 5, 1, 'page')]),
    ]),
    # ---- Chokmah ----
    'reader': ('zombie', [
        ('body', 'book', P(0, 5.4, -8.6, 0.62), [(-0.5, -4.5, -1, 1, 9, 1, 'cover')]),
        ('book', 'right_board', P(-0.4, 0, 0, 0, 0.16), [(-7, -4.5, -1.2, 7, 9, 1, 'cover'), (-6.5, -4, -0.2, 6, 8, 1, 'page')]),
        ('book', 'left_board', P(0.4, 0, 0, 0, -0.16), [(0, -4.5, -1.2, 7, 9, 1, 'cover'), (0.5, -4, -0.2, 6, 8, 1, 'page')]),
        ('book', 'leaf', P(0, 0, 0.9), [(0, -4, 0, 6, 8, 0, 'page')]),
        ('book', 'mark', P(1.4, 4.2, -0.3, -0.5), [(-0.5, 0, 0, 1, 5, 0, 'mark')]),
    ]),
}

# Where vanilla puts the parts of each body, as empty parts to hang things on.
PHANTOM_BODY = [('body', '', P(0, 0, 0, -0.1)), ('tail_base', 'body', P(0, -2, 1)), ('tail_tip', 'tail_base', P(0, 0.5, 6)), ('left_wing_base', 'body', P(2, -2, -8, 0, 0, 0.1)), ('left_wing_tip', 'left_wing_base', P(6, 0, 0, 0, 0, 0.1)),
                ('right_wing_base', 'body', P(-3, -2, -8, 0, 0, -0.1)), ('right_wing_tip', 'right_wing_base', P(-6, 0, 0, 0, 0, -0.1)), ('head', 'body', P(0, 1, -7, 0.2))]


def humanoid(legs, up=0, arm=5):
    y = -up
    return [('head', '', P(0, y + (1 if up else 0), 0)), ('hat', 'head', P()), ('body', '', P(0, y, 0)), ('right_arm', '', P(-arm, y + 2, 0)), ('left_arm', '', P(arm, y + 2, 0)), ('right_leg', '', P(-legs, 12 - (17 if up else 0), 0)), ('left_leg', '', P(legs, 12 - (17 if up else 0), 0))]


BODIES = {
    'zombie': humanoid(1.9), 'skeleton': humanoid(2), 'enderman': humanoid(2, 14),
    'creeper': [('head', '', P(0, 6, 0)), ('body', '', P(0, 6, 0)), ('right_hind_leg', '', P(-2, 18, 4)), ('left_hind_leg', '', P(2, 18, 4)), ('right_front_leg', '', P(-2, 18, -4)), ('left_front_leg', '', P(2, 18, -4))],
    'phantom': PHANTOM_BODY,
    'bee': [('bone', '', P(0, 19, 0)), ('body', 'bone', P()), ('stinger', 'body', P()), ('left_antenna', 'body', P(0, -2, -5)), ('right_antenna', 'body', P(0, -2, -5)), ('right_wing', 'bone', P(-1.5, -4, -3, 0, -0.2618)), ('left_wing', 'bone', P(1.5, -4, -3, 0, 0.2618)),
            ('front_legs', 'bone', P(1.5, 3, -2)), ('middle_legs', 'bone', P(1.5, 3, 0)), ('back_legs', 'bone', P(1.5, 3, 2))],
    'cat': [('head', '', P(0, 15, -9)), ('body', '', P(0, 12, -10, math.pi / 2)), ('tail1', '', P(0, 15, 8, 0.9)), ('tail2', '', P(0, 20, 14)), ('left_hind_leg', '', P(1.1, 18, 5)), ('right_hind_leg', '', P(-1.1, 18, 5)), ('left_front_leg', '', P(1.2, 14.1, -5)), ('right_front_leg', '', P(-1.2, 14.1, -5))],
}

# ---- Paint ----


class Sheet:
    def __init__(self, name):
        self.im, self.glow, self.r = Image.new('RGBA', (SIZE, SIZE)), Image.new('RGBA', (SIZE, SIZE)), random.Random(zlib.crc32(name.encode()))

    def put(self, x, y, c):
        self.im.putpixel((x, y), (*c, 255))

    def shine(self, x, y, c, a=255):
        self.glow.putpixel((x, y), (*c, a))

    def clear(self, x, y):
        self.im.putpixel((x, y), (0, 0, 0, 0))


def face(u, v, w, h, d, name):
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[name]


def pick(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, round(t)))]


LIGHT = {'top': 0.9, 'front': 0.25, 'right': 0, 'left': -0.35, 'back': -0.3, 'bottom': -1.3}


def paint(s, box, m):
    """One box in one material. Light comes from above, edges catch it, and the bottom of everything is darker."""
    u, v, w, h, d = box
    r = s.r
    seed = r.random() * 9
    for n in FACES:
        x0, y0, fw, fh = face(u, v, w, h, d, n)
        for y in range(fh):
            for x in range(fw):
                X, Y, L, side = x0 + x, y0 + y, LIGHT[n], n in ('right', 'front', 'left', 'back')
                down, edge = y / max(1, fh - 1), x in (0, fw - 1) or y in (0, fh - 1)
                j = r.uniform(-0.35, 0.35)
                if m in ('brass', 'ring', 'horn'):
                    t = 3 + L + (1.1 if side and x == min(1, fw - 1) else 0) - (1 if side and x == fw - 1 and fw > 1 else 0) + (0.8 if y == 0 and side else 0) - (0.8 if y == fh - 1 and side and fh > 1 else 0) + j
                    if m == 'horn' and n in ('right', 'left') and not edge:
                        t = 0.4 + 0.5 * (abs(x - (fw - 1) / 2) + abs(y - (fh - 1) / 2)) / 2
                    if m == 'ring' and n in ('front', 'back') and not edge:
                        s.clear(X, Y)
                        continue
                    s.put(X, Y, pick(BRASS, t) if r.random() > 0.07 else (58, 74, 58))
                elif m in ('pitch', 'drip'):
                    t = 1.5 + L * 0.8 + 0.7 * math.sin(x * 1.7 + y * 0.6 + seed) + j
                    if (x + y * 2 + int(seed)) % 7 == 0 and n != 'bottom':
                        t = 4.4
                    if m == 'drip' and side and y == fh - 1:
                        t = 4 if x == 0 else 1
                    s.put(X, Y, pick(PITCH, t))
                elif m in ('flame', 'flame_low', 'coals'):
                    t = (1 - down) * (1.6 if m == 'flame' else 1) + (0.8 if side and not edge else 0) + (2.6 - 2 * down if m == 'flame' else 1) + j if m != 'coals' else r.choice((0, 0, 1, 1, 2, 3))
                    c = pick(FLAME, 1.2 + 2.6 * (1 - abs(down - 0.6)) - (1.2 if edge and side else 0) + j if m == 'flame' else t)
                    s.put(X, Y, c)
                    s.shine(X, Y, c)
                elif m in ('cloth', 'hood', 'rags', 'band', 'tail', 'strap'):
                    ramp = {'hood': SACK, 'cloth': SACK, 'rags': SACK, 'band': CLOTH, 'tail': CLOTH, 'strap': WOOD}[m]
                    t = 2.6 + L * 0.8 + 0.9 * math.sin((x + (0 if n in ('front', 'back') else 3)) * 1.35 + seed + 0.5 * math.sin(y * 0.8)) - 0.9 * down + j
                    if m == 'hood' and n == 'front' and 1 <= x <= fw - 2 and y >= 2:
                        s.clear(X, Y)
                        continue
                    if m == 'hood' and side and y == fh - 1 and r.random() < 0.45 or m in ('rags', 'tail') and y >= fh - 1 - (math.sin(x * 2.1 + seed) > 0.1) and side and fh > 2:
                        s.clear(X, Y)
                        continue
                    if m == 'hood' and n == 'bottom' or m == 'rags' and n in ('top', 'bottom'):
                        s.clear(X, Y)
                        continue
                    if m == 'band' and y == 0 and side:
                        t += 1.4
                    s.put(X, Y, pick(ramp, t))
                elif m in ('wood', 'bark', 'stub', 'rope'):
                    ramp = {'wood': WOOD, 'bark': CHAR, 'stub': CHAR, 'rope': SACK}[m]
                    along = x if n in ('top', 'bottom') and d > w or n in ('right', 'left') and d > h else y
                    t = (2.6 if m != 'bark' else 2.2) + L + 0.9 * math.sin(along * 1.1 + seed) + j * 1.5 if m != 'rope' else (4 if (x + y) % 2 else 2) + L * 0.6
                    s.put(X, Y, pick(ramp, t))
                    if m == 'stub' and n == 'front':
                        s.put(X, Y, FLAME[2])
                        s.shine(X, Y, FLAME[2])
                    if m == 'stub' and n in ('right', 'left', 'top', 'bottom') and (x == 0 if n == 'left' else x == fw - 1 if n == 'right' else y == fh - 1 if n == 'top' else y == 0):
                        s.put(X, Y, FLAME[1])
                        s.shine(X, Y, FLAME[1])
                elif m == 'iron':
                    s.put(X, Y, pick(IRON, 2.6 + L + (0.9 if edge else 0) * (1 if n != 'bottom' else -1) + j))
                elif m == 'lantern':
                    bar = side and (edge or x == fw // 2 and False)
                    if not side or bar:
                        s.put(X, Y, pick(IRON, 2.4 + L + j))
                    else:
                        near = 1 - (abs(x - (fw - 1) / 2) + abs(y - fh * 0.55)) / 5
                        c = pick(GLASS, near * 4)
                        s.put(X, Y, c)
                        s.shine(X, Y, c)
                elif m == 'basket':
                    weave = (x + y) % 2 == 0
                    if side and not edge and weave and y > 1:
                        c = pick(FLAME, r.choice((0, 0, 1, 1, 2)) - down)
                        s.put(X, Y, c)
                        s.shine(X, Y, c, 220)
                    else:
                        s.put(X, Y, pick(IRON, 2.2 + L + j))
                elif m in ('jaw', 'belly'):
                    t = 2.4 + L + 0.7 * math.sin(x * 0.9 + seed) * math.sin(y * 0.8 + seed) - 0.9 * down * side + j
                    s.put(X, Y, pick(FLESH, t))
                    if m == 'jaw' and n == 'top':
                        k = 1 - abs(x - (fw - 1) / 2) / fw - abs(y - fh * 0.6) / fh
                        c = pick(FLAME, k * 3) if 0 < x < fw - 1 and y > 1 else (30, 12, 10)
                        s.put(X, Y, c)
                        s.shine(X, Y, c, 255 if c in FLAME else 0)
                    if m == 'belly' and side:
                        # The skin's stretched thin enough to see what's in there.
                        k = math.sin(x * 1.3 + 1.6 * math.sin(y * 0.7 + seed) + seed)
                        if k > 0.72 and not edge:
                            s.put(X, Y, (150, 58, 24))
                            s.shine(X, Y, pick(FLAME, 1 + 2 * (1 - down)), 235)
                        elif not edge and n == 'front':
                            s.shine(X, Y, (214, 84, 22), 95)
                elif m in ('tooth', 'bone', 'claw'):
                    ramp = BONE if m != 'claw' else CHAR
                    s.put(X, Y, pick(ramp, (4 if m != 'claw' else 4 - 3 * down) + L * 0.8 - (1.4 * down if m == 'tooth' else 0) + j))
                elif m in ('hair', 'lock'):
                    along = y if n in ('top', 'bottom') else x
                    t = 2.7 + L * 0.8 + 1.1 * math.sin(x * 2.2 + seed) * (n in ('top', 'back')) - (1.6 * along / max(1, (fh if n in ('top', 'bottom') else fw) - 1) if m == 'lock' and n != 'right' else 0) + j
                    s.put(X, Y, pick(HAIR, t))
                elif m in ('ice', 'shard'):
                    # Clear in the middle and white along its edges, with a crack or two going through.
                    crack = abs(math.sin(x * 0.9 + y * 0.55 + seed * 3)) < 0.09 or abs(math.sin(x * 0.4 - y * 0.8 + seed)) < 0.05
                    t = 2.2 + L * 0.8 + (1.9 if edge else 0) + (1.3 if crack else 0) + 0.5 * math.sin((x - y) * 0.7 + seed) + j
                    a = 236 if edge else 200 if crack else 176 if m == 'shard' else 118
                    s.im.putpixel((X, Y), (*pick(ICE, t if m == 'ice' else t + 0.6 - 0.8 * down), a))
                elif m in ('weed', 'frond'):
                    t = 2 + L * 0.7 + 1.2 * math.sin(x * 2.1 + seed + 0.4 * math.sin(y * 0.9)) - (0.9 * down if m == 'frond' else 0) + j
                    ragged = side and (m == 'weed' and y == fh - 1 and r.random() < 0.55 or m == 'frond' and y > fh * 0.55 and fw > 1 and (x + int(seed)) % 2 and r.random() < 0.7)
                    if ragged:
                        s.clear(X, Y)
                        continue
                    s.put(X, Y, pick(WEED, t))
                elif m in ('cap', 'stalk'):
                    t = 3.1 + L * 0.9 - (1.6 if side and y == fh - 1 and m == 'cap' else 0) + j
                    if m == 'cap' and n == 'bottom':
                        t = 1 + (x + y) % 2
                    s.put(X, Y, pick(PALLID, t))
                elif m == 'dew':
                    c = pick(ICE, 2.2 + L + (2.5 if n == 'top' and x == 0 and y == 0 or n in ('front', 'right') and x == 0 and y == 0 else 0))
                    s.im.putpixel((X, Y), (*c, 190))
                    if n == 'top' and x == 0 and y == 0:
                        s.shine(X, Y, (255, 255, 255))
                elif m == 'ruff':
                    if n in ('front', 'back') and 0 < x < fw - 1 and 0 < y < fh - 1:
                        s.clear(X, Y)
                        continue
                    s.put(X, Y, pick(PALLID, 3.4 + L + (0.9 if (x * 3 + y * 5) % 4 == 0 else 0) - 0.8 * down * side + j))
                elif m == 'tail_band':
                    s.put(X, Y, pick(LEATHER if (y if n not in ('right', 'left') else x) % 2 == 0 else BRASS, (1.6 if (y if n not in ('right', 'left') else x) % 2 == 0 else 3.6) + L + j))
                elif m == 'pollen':
                    c = pick(BRASS, 4 + L + r.uniform(-0.9, 0.9))
                    s.put(X, Y, c)
                elif m == 'fur':
                    t = 1.5 + L * 0.7 + (0.8 if edge else 0) + j
                    s.put(X, Y, BRASS[3] if n == 'front' and not edge else pick(CLOTH, t))
                elif m == 'ring_side':
                    s.put(X, Y, pick(BRASS, 4 + L + (y == 0)))
                elif m == 'collar':
                    if n in ('top', 'bottom'):
                        s.clear(X, Y)
                        continue
                    s.put(X, Y, pick(BRASS, 3.4 + L + (1 if y == 0 else -0.6)) if x % 2 == 0 or y == 0 else (32, 70, 92) if x % 4 == 1 else (120, 38, 34))
                elif m == 'cover':
                    t = 2.2 + L + (1 if edge else 0) + j
                    s.put(X, Y, BRASS[3] if n == 'front' and x in (0, fw - 1) and y in (0, fh - 1) else pick(LEATHER, t))
                elif m == 'page':
                    lines = n in ('front', 'back') and 0 < x < fw - 1 and 0 < y < fh - 1 and y % 2 == 1 and (x + y * 3 + int(seed)) % 7 != 0
                    s.put(X, Y, pick(PAGE, 4.2 + L * 0.6 - (3.6 if lines else 0) - (0.8 if n not in ('front', 'back') and (x + y) % 2 else 0) + j * 0.5))
                elif m == 'mark':
                    s.put(X, Y, (128, 34, 36) if y < fh - 1 else (88, 22, 26))
                elif m == 'mask':
                    s.put(X, Y, pick(BONE, 3.6 + L * 0.6 - 1.2 * down + j))
                else:
                    raise SystemExit(m)


HAG = (".2222.", "2:22:2", "1#11#1", "12::21", ".2112.", ".:##:.", "..11..")


def marks(s, name, places):
    """The few things that have to be drawn by hand."""
    if name == 'night_hag':
        x0, y0, w, h = face(*places['mask'][0], 'front')
        for y, row in enumerate(HAG):
            for x, ch in enumerate(row):
                if ch == '#':
                    s.put(x0 + x, y0 + y, (18, 12, 18))
                    if y == 2:
                        s.put(x0 + x, y0 + y, (214, 40, 40))
                        s.shine(x0 + x, y0 + y, (255, 72, 60))
                elif ch == ':':
                    s.put(x0 + x, y0 + y, (44, 34, 42))
                elif ch == '.':
                    s.put(x0 + x, y0 + y, BONE[1])
                else:
                    s.put(x0 + x, y0 + y, BONE[2 + int(ch)])


def pack(boxes):
    """Puts every box's sheet somewhere on the page, tallest first."""
    x = y = row = 0
    where = {}
    for k, (w, h, d) in sorted(enumerate(boxes), key=lambda b: -(b[1][1] + b[1][2])):
        bw, bh = 2 * (w + d), h + d
        if x + bw > SIZE:
            x, y, row = 0, y + row, 0
        if y + bh > SIZE:
            raise SystemExit('too much for one sheet')
        where[k], x, row = (x, y), x + bw, max(row, bh)
    return [where[k] for k in range(len(boxes))]


def num(v):
    return f'{round(v, 4):g}' + ('f' if v != int(v) else '')


def java(name, body, parts, uv):
    camel = ''.join(w.title() if i else w for i, w in enumerate(name.split('_')))
    out = [f'    static LayerDefinition {camel}() {{', '        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition root = mesh.getRoot();']
    var = {'': 'root'}
    pose = lambda p: 'PartPose.ZERO' if not any(p) else f'PartPose.offset({", ".join(map(num, p[:3]))})' if not any(p[3:]) else f'PartPose.offsetAndRotation({", ".join(map(num, p))})'
    used = {b.split('/')[-1] for b, *_ in parts} | {p for _, p, _ in BODIES[body]}
    ident = lambda n: ''.join(w.title() if i else w for i, w in enumerate(n.split('_')))
    for n, parent, p in BODIES[body]:
        var[n] = ident(n)
        out.append(f'        {"PartDefinition " + ident(n) + " = " if n in used else ""}{var[parent]}.addOrReplaceChild("{n}", CubeListBuilder.create(), {pose(p)});')
    k = 0
    for parent, n, p, boxes in parts:
        cubes = 'CubeListBuilder.create()'
        for b in boxes:
            u, v = uv[k]
            grow = f', new CubeDeformation({num(b[7])})' if len(b) > 7 else ''
            cubes += f'.texOffs({u}, {v}).addBox({", ".join(map(num, b[:6]))}{grow})'
            k += 1
        var[n] = ident(n)
        out.append(f'        {"PartDefinition " + var[n] + " = " if n in used else ""}{var[parent.split("/")[-1]]}.addOrReplaceChild("{n}", {cubes}, {pose(p)});')
    return '\n'.join(out + [f'        return LayerDefinition.create(mesh, {SIZE}, {SIZE});', '    }'])


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    code = []
    for name, (body, parts) in KIN.items():
        boxes = [b for *_, bs in parts for b in bs]
        uv = pack([b[3:6] for b in boxes])
        s, places, k = Sheet(name), {}, 0
        for _, n, _, bs in parts:
            for b in bs:
                box = (*uv[k], *b[3:6])
                paint(s, box, b[6])
                places.setdefault(n, []).append(box)
                k += 1
        marks(s, name, places)
        s.im.save(OUT / f'{name}_parts.png')
        s.glow.save(OUT / f'{name}_parts_glow.png')
        code.append(java(name, body, parts, uv))
    JAVA.write_text('''package darktorch.client.abyss;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** What each reskinned creature has that vanilla's hasn't, on empty copies of vanilla's bodies (see AddedParts). Written by tools/kin.py; change it there. */
final class KinParts {
    private KinParts() {}

''' + '\n\n'.join(code) + '\n}\n')


if __name__ == '__main__':
    main()
