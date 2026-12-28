#!/usr/bin/env python3
"""Make the Signal Relay and the Answering Light: textures, models, block states, items, recipes, drops and tags.

Everything is written from the tables below, so edit this file and run it again; never edit what it writes. The block
textures are finished by ``neroland_style.py``. Needs Pillow, and numpy for ``--preview``.

Usage, from the repo root:
    python3 tools/gen_signal_assets.py            # write everything
    python3 tools/gen_signal_assets.py --check    # fail if a file on disk differs
    python3 tools/gen_signal_assets.py --preview  # also draw the blocks into wiki/images/
"""

import argparse
import io
import json
import math
import random
import sys
import tempfile
from pathlib import Path

from PIL import Image

from neroland_style import save_block

REPO = Path(__file__).resolve().parents[1]
MAIN = REPO / "common" / "src" / "main"
RES = MAIN / "resources"
ASSETS = RES / "assets" / "neroquests"
DATA = RES / "data"
IMAGES = REPO / "wiki" / "images"
NS = "neroquests:"

# --- Textures -------------------------------------------------------------------------------------------------------

HULL = (44, 52, 68)
HULL_LIGHT = (74, 86, 108)
HULL_DARK = (25, 30, 41)
BRASS = (190, 142, 74)
BRASS_LIGHT = (236, 197, 124)
BRASS_DARK = (118, 82, 44)
SCREEN = (9, 20, 30)
CYAN = (82, 217, 242)
CYAN_LIGHT = (204, 250, 255)
VIOLET = (156, 110, 242)
GOLD = (255, 205, 104)


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def canvas(colour):
    return Image.new("RGBA", (16, 16), colour + (255,))


def grain(img, seed, amount):
    rng = random.Random(seed)
    for y in range(16):
        for x in range(16):
            r, g, b, a = img.getpixel((x, y))
            d = rng.randint(-amount, amount)
            img.putpixel((x, y), tuple(max(0, min(255, c + d)) for c in (r, g, b)) + (a,))
    return img


def dots(img, points, colour):
    for p in points:
        img.putpixel(p, colour + (255,))


def frame(img, x1, y1, x2, y2, light, dark):
    for x in range(x1, x2 + 1):
        dots(img, [(x, y1)], light)
        dots(img, [(x, y2)], dark)
    for y in range(y1, y2 + 1):
        dots(img, [(x1, y)], light)
        dots(img, [(x2, y)], dark)


def hull():
    """Dark plating: four panels, a rivet in each and worn edges."""
    img = grain(canvas(HULL), "hull", 4)
    for x, y in ((0, 0), (8, 0), (0, 8), (8, 8)):
        frame(img, x, y, x + 7, y + 7, HULL_LIGHT, HULL_DARK)
        dots(img, [(x + 2, y + 2)], HULL_LIGHT)
        dots(img, [(x + 3, y + 3)], HULL_DARK)
    dots(img, [(5, 7), (13, 0), (9, 15), (0, 12)], mix(HULL_LIGHT, BRASS, 0.5))
    return img


def brass():
    img = grain(canvas(BRASS), "brass", 7)
    for i in range(16):
        dots(img, [(i, 0), (0, i), (i, 8)], BRASS_LIGHT)
        dots(img, [(i, 7), (i, 15), (15, i)], BRASS_DARK)
    return img


def panel(pulses):
    """The console's screen: the signal runs across it, two pulses while it asks and three once it is answered."""
    img = canvas(HULL)
    frame(img, 0, 0, 15, 15, HULL_LIGHT, HULL_DARK)
    frame(img, 1, 1, 14, 14, BRASS_DARK, BRASS)
    for y in range(2, 14):
        for x in range(2, 14):
            colour = mix(SCREEN, (18, 48, 62), (13 - y) / 14)
            if x % 4 == 1 or y % 4 == 2:
                colour = mix(colour, CYAN, 0.10)
            dots(img, [(x, y)], colour)
    peaks = {2: (5, 9), 3: (4, 7, 10)}[pulses]
    for x in range(2, 14):
        near = min(abs(x - p) for p in peaks)
        dots(img, [(x, 10)], CYAN if near else CYAN_LIGHT)
    for p in peaks:
        for y in range(4, 10):
            dots(img, [(p, y)], mix(CYAN_LIGHT, CYAN, (y - 4) / 6))
            for side in (p - 1, p + 1):
                if y > 6 and side not in peaks:
                    was = img.getpixel((side, y))[:3]
                    dots(img, [(side, y)], mix(was, CYAN, 0.45))
    dots(img, [(3, 12), (5, 12)], GOLD if pulses == 3 else CYAN)
    dots(img, [(11, 12), (12, 12)], VIOLET)
    return img


def glow(colour, seed):
    """A light seen through frosted glass: brightest in the middle, with a crisp rim."""
    img = canvas(colour)
    for y in range(16):
        for x in range(16):
            away = math.hypot(x - 7.5, y - 7.5) / 10.6
            dots(img, [(x, y)], mix((255, 255, 255), colour, min(1.0, 0.25 + away)))
    for i in range(16):
        dots(img, [(i, 0), (0, i)], mix(colour, (255, 255, 255), 0.55))
        dots(img, [(i, 15), (15, i)], mix(colour, (0, 0, 0), 0.22))
    return grain(img, seed, 4)


def plinth():
    """The top of the foot: rings of brass inlay round the middle, like ripples."""
    img = grain(canvas(HULL), "plinth", 4)
    for y in range(16):
        for x in range(16):
            r = max(abs(x - 7.5), abs(y - 7.5)) + 0.4 * min(abs(x - 7.5), abs(y - 7.5))
            if abs(r - 8.2) < 0.55:
                dots(img, [(x, y)], BRASS if (x + y) % 5 else BRASS_LIGHT)
            elif r > 9.6:
                dots(img, [(x, y)], HULL_DARK)
    frame(img, 0, 0, 15, 15, HULL_LIGHT, HULL_DARK)
    return img


TEXTURES = {
    "signal_relay_hull": hull,
    "signal_relay_brass": brass,
    "signal_relay_plinth": plinth,
    "signal_relay_screen": lambda: panel(2),
    "signal_relay_screen_answered": lambda: panel(3),
    "signal_glow_cyan": lambda: glow(CYAN, "cyan"),
    "signal_glow_violet": lambda: glow(VIOLET, "violet"),
    "signal_glow_gold": lambda: glow(GOLD, "gold"),
}


def texture_png(name):
    """A block texture as PNG bytes, finished in the Neroland block style and marked."""
    with tempfile.TemporaryDirectory() as folder:
        path = Path(folder) / (name + ".png")
        save_block(TEXTURES[name](), str(path), "neroquests")
        return path.read_bytes()


# --- Models ---------------------------------------------------------------------------------------------------------

SIDES = ("north", "south", "west", "east")


def box(start, end, texture, glows=False, turn=None, **faces):
    """One element. ``faces`` replaces a face's texture, or drops the face with None."""
    named = {}
    for face in ("up", "down") + SIDES:
        ref = faces.get(face, faces.get("sides", texture) if face in SIDES else texture)
        if ref is None:
            continue
        entry = {"texture": "#" + ref}
        if ref.startswith("glow") or ref == "screen":
            entry["uv"] = [0, 0, 16, 16]
        elif max(end) > 16 or min(start) < 0:
            # The game derives a face's texture area from its place, which only works inside the block.
            width = {"west": 2, "east": 2}.get(face, 0)
            tall = 2 if face in ("up", "down") else 1
            entry["uv"] = [0, 0, min(16, end[width] - start[width]), min(16, end[tall] - start[tall])]
        named[face] = entry
    element = {"from": list(start), "to": list(end), "faces": named}
    if turn:
        element["rotation"] = {"origin": turn[0], "axis": turn[1], "angle": turn[2]}
    if glows:
        element["shade"] = False
        element["light_emission"] = 15
    return element


def console():
    parts = [
        box((1, 0, 1), (15, 2, 15), "hull", up="plinth"),
        box((2.5, 2, 2.5), (13.5, 3, 13.5), "brass"),
        box((4, 3, 4), (12, 9, 12), "hull"),
        box((3, 9, 3), (13, 11, 13), "hull"),
        box((4, 11, 4), (12, 11.5, 12), "brass"),
    ]
    for a in (0, 13.5):                              # feet
        for b in (0, 13.5):
            parts.append(box((a, 0, b), (a + 2.5, 3.5, b + 2.5), "brass"))
    for a in (3.25, 11.25):                          # corner posts
        for b in (3.25, 11.25):
            parts.append(box((a, 3, b), (a + 1.5, 9, b + 1.5), "brass"))
    parts += [                                       # a screen on every side
        box((5, 3.5, 3.6), (11, 8.5, 4), "hull", glows=True, north="screen", up=None, down=None, south=None),
        box((5, 3.5, 12), (11, 8.5, 12.4), "hull", glows=True, south="screen", up=None, down=None, north=None),
        box((3.6, 3.5, 5), (4, 8.5, 11), "hull", glows=True, west="screen", up=None, down=None, east=None),
        box((12, 3.5, 5), (12.4, 8.5, 11), "hull", glows=True, east="screen", up=None, down=None, west=None),
    ]
    return parts


def ring(y, inner, thick, texture, tall=0.75):
    """A square ring round the mast."""
    a, b = 8 - inner - thick, 8 + inner + thick
    return [
        box((a, y, a), (b, y + tall, a + thick), texture), box((a, y, b - thick), (b, y + tall, b), texture),
        box((a, y, a + thick), (a + thick, y + tall, b - thick), texture),
        box((b - thick, y, a + thick), (b, y + tall, b - thick), texture),
    ]


def relay(stage):
    parts = console()
    tip = "glow_gold" if stage == 3 else "glow_cyan"
    if stage == 0:                                   # a short listening rod in an open cup
        parts += ring(12.5, 1.75, 0.75, "brass", 0.6)
        parts += [box((7.5, 11.5, 7.5), (8.5, 15, 8.5), "brass"),
                  box((7, 15, 7), (9, 17, 9), tip, glows=True)]
        for a, b in ((5.6, 7.6), (9.6, 7.6), (7.6, 5.6), (7.6, 9.6)):
            parts.append(box((a, 11.5, b), (a + 0.8, 12.5, b + 0.8), "brass"))
        return parts
    parts += [                                       # the mast
        box((7, 11.5, 7), (9, 20, 9), "hull"),
        box((7.4, 20, 7.4), (8.6, 27, 8.6), "brass"),
        box((6.5, 19.4, 6.5), (9.5, 20.4, 9.5), "brass"),
        box((6.9, 14, 6.9), (9.1, 14.8, 9.1), "glow_cyan", glows=True),
        box((6.9, 17, 6.9), (9.1, 17.8, 9.1), "glow_cyan", glows=True),
        box((7, 27, 7), (9, 29, 9), tip, glows=True),
    ]
    for axis, angle, start, end in (                 # four struts from the console to the mast
            ("z", -22.5, (4.2, 11, 7.6), (5, 19.6, 8.4)), ("z", 22.5, (11, 11, 7.6), (11.8, 19.6, 8.4)),
            ("x", 22.5, (7.6, 11, 4.2), (8.4, 19.6, 5)), ("x", -22.5, (7.6, 11, 11), (8.4, 19.6, 11.8))):
        middle = [(s + e) / 2 for s, e in zip(start, end)]
        middle[1] = 11
        parts.append(box(start, end, "brass", turn=(middle, axis, angle)))
    parts += ring(23, 1.6, 0.6, "brass")
    for a, b, c, d in ((6, 7.7, 7.4, 8.3), (8.6, 7.7, 10, 8.3), (7.7, 6, 8.3, 7.4), (7.7, 8.6, 8.3, 10)):
        parts.append(box((a, 23.1, b), (c, 23.6, d), "brass"))
    if stage >= 2:                                   # the array: four pods on arms
        for x, z in ((2, 8), (14, 8), (8, 2), (8, 14)):
            along = z == 8
            low, high = min(x if along else z, 8), max(x if along else z, 8)
            if low == 8:
                low = 9
            else:
                high = 7
            parts.append(box((low, 16, 7.7), (high, 16.6, 8.3), "brass") if along
                         else box((7.7, 16, low), (8.3, 16.6, high), "brass"))
            parts += [
                box((x - 1.5, 14.4, z - 1.5), (x + 1.5, 15.2, z + 1.5), "brass"),
                box((x - 1, 15.2, z - 1), (x + 1, 19.6, z + 1), "glow_violet", glows=True),
                box((x - 1.5, 19.6, z - 1.5), (x + 1.5, 20.4, z + 1.5), "brass"),
                box((x - 0.5, 20.4, z - 0.5), (x + 0.5, 21.6, z + 0.5), "glow_gold" if stage == 3 else "brass",
                    glows=stage == 3),
            ]
    if stage == 3:                                   # the crown
        parts += ring(25.4, 2.6, 0.6, "glow_gold", 0.6)
        for a, b, c, d in ((4.9, 7.7, 7.4, 8.3), (8.6, 7.7, 11.1, 8.3), (7.7, 4.9, 8.3, 7.4), (7.7, 8.6, 8.3, 11.1)):
            parts.append(box((a, 25.5, b), (c, 25.9, d), "brass"))
    return parts


def relay_model(stage):
    return {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {
            "particle": NS + "block/signal_relay_hull",
            "hull": NS + "block/signal_relay_hull",
            "brass": NS + "block/signal_relay_brass",
            "plinth": NS + "block/signal_relay_plinth",
            "screen": NS + "block/signal_relay_screen" + ("_answered" if stage == 3 else ""),
            "glow_cyan": NS + "block/signal_glow_cyan",
            "glow_violet": NS + "block/signal_glow_violet",
            "glow_gold": NS + "block/signal_glow_gold",
        },
        "elements": relay(stage),
    }


def answering_light():
    parts = [
        box((4, 0, 4), (12, 1, 12), "hull", up="plinth"),
        box((5, 1, 5), (11, 1.75, 11), "brass"),
        box((7.25, 1.75, 7.25), (8.75, 4, 8.75), "brass"),
    ]
    # Three lights for the three pulses, each a step higher.
    for (x, z), top, light in (((5, 10), 5, "glow_cyan"), ((11, 10), 8, "glow_gold"), ((8, 5), 11, "glow_violet")):
        parts += [
            box((min(x, 8) - 0.35, 3, min(z, 8) - 0.35), (max(x, 8) + 0.35, 3.7, max(z, 8) + 0.35), "brass")
            if x == 8 else box((min(x, 8) - 0.35, 3, 7.65), (max(x, 8) + 0.35, 3.7, 8.35), "brass"),
            box((x - 0.4, 3, z - 0.4), (x + 0.4, top, z + 0.4), "brass"),
            box((x - 1, top - 0.4, z - 1), (x + 1, top, z + 1), "brass"),
            box((x - 1.25, top, z - 1.25), (x + 1.25, top + 3.5, z + 1.25), light, glows=True),
            box((x - 0.8, top + 3.5, z - 0.8), (x + 0.8, top + 4, z + 0.8), "brass"),
        ]
        if x != 8:
            parts.append(box((x - 0.35, 3, 8.35), (x + 0.35, 3.7, z), "brass"))
    return {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {
            "particle": NS + "block/signal_relay_brass",
            "hull": NS + "block/signal_relay_hull",
            "brass": NS + "block/signal_relay_brass",
            "plinth": NS + "block/signal_relay_plinth",
            "glow_cyan": NS + "block/signal_glow_cyan",
            "glow_violet": NS + "block/signal_glow_violet",
            "glow_gold": NS + "block/signal_glow_gold",
        },
        "elements": parts,
    }


BLOCKS = ("signal_relay", "answering_light")
MODELS = {"signal_relay_%d" % stage: relay_model(stage) for stage in range(4)}
MODELS["answering_light"] = answering_light()

RECIPE = {
    "type": "minecraft:crafting_shaped",
    "category": "misc",
    "pattern": [" L ", "CPC", "IRI"],
    "key": {
        "L": "minecraft:lightning_rod",
        "C": "minecraft:copper_ingot",
        "P": "minecraft:compass",
        "I": "minecraft:iron_ingot",
        "R": "minecraft:redstone_block",
    },
    "result": {"id": NS + "signal_relay", "count": 1},
}

LIGHT_RECIPE = {
    "type": "minecraft:crafting_shaped",
    "category": "building",
    "pattern": ["AAA", " G ", "CCC"],
    "key": {
        "A": "minecraft:amethyst_shard",
        "G": "minecraft:glowstone",
        "C": "minecraft:copper_ingot",
    },
    "result": {"id": NS + "answering_light", "count": 1},
}


def optional(*ids):
    return [{"id": i, "required": False} for i in ids]


TAGS = {
    "minecraft/tags/block/mineable/pickaxe": [NS + b for b in BLOCKS],
    "neroland/tags/item/highlight/machines": optional(NS + "signal_relay"),
    "neroland/tags/item/highlight/tools": optional(NS + "quest_book"),
    "neroland/tags/item/highlight/materials": optional(NS + "answering_light"),
    # What the relay sends with. It is held, not used up.
    "neroquests/tags/item/signal_keys": ["minecraft:lodestone"] + optional("neroruins:origin_lodestar"),
    # What the story asks for. Neroland Core's materials count beside the vanilla ones, since they need a sibling mod.
    "neroquests/tags/item/relay/mast": ["minecraft:iron_block", "minecraft:copper_block"] + optional(
        "#c:ingots/nero_alloy", "#c:ingots/ferronickel", "#c:ingots/starsteel", "#c:ingots/steel"),
    "neroquests/tags/item/relay/lens": ["minecraft:amethyst_block"] + optional(
        "nerolandcore:plasma_glass", "nerolandcore:plasma_glass_block"),
    "neroquests/tags/item/relay/core": ["minecraft:ender_eye"] + optional("#c:gems/void_crystal"),
}


def files():
    """Every file this script owns, as path to bytes."""
    out = {}

    def write(path, value):
        out[path] = (json.dumps(value, indent=2) + "\n").encode()

    for name in TEXTURES:
        out[ASSETS / "textures/block" / (name + ".png")] = texture_png(name)
    for name, model in MODELS.items():
        write(ASSETS / "models/block" / (name + ".json"), model)
    write(ASSETS / "blockstates/signal_relay.json", {"variants": {
        "stage=%d" % s: {"model": NS + "block/signal_relay_%d" % s} for s in range(4)}})
    write(ASSETS / "blockstates/answering_light.json", {"variants": {"": {"model": NS + "block/answering_light"}}})
    write(ASSETS / "models/item/signal_relay.json", {"parent": NS + "block/signal_relay_0"})
    write(ASSETS / "models/item/answering_light.json", {"parent": NS + "block/answering_light"})
    for name in BLOCKS:
        write(ASSETS / "items" / (name + ".json"),
              {"model": {"type": "minecraft:model", "model": NS + "item/" + name}})
        entry = [{"type": "minecraft:item", "name": NS + name}]
        write(DATA / "neroquests/loot_table/blocks" / (name + ".json"), {"type": "minecraft:block", "pools": [
            {"rolls": 1, "entries": entry, "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
        write(MAIN / "resources-26.3/data/neroquests/loot_table/blocks" / (name + ".json"), {
            "type": "minecraft:block",
            "pools": [{"condition": {"type": "minecraft:survives_explosion"}, "entries": entry, "rolls": 1}],
            "random_sequence": NS + "blocks/" + name})
    for name, recipe, category, unlock in (("signal_relay", RECIPE, "misc", "minecraft:compass"),
                                           ("answering_light", LIGHT_RECIPE, "building_blocks",
                                            "minecraft:amethyst_shard")):
        write(DATA / "neroquests/recipe" / (name + ".json"), recipe)
        has = "has_" + unlock.split(":")[1]
        write(DATA / "neroquests/advancement/recipes" / category / (name + ".json"), {
            "parent": "minecraft:recipes/root",
            "criteria": {has: {"trigger": "minecraft:inventory_changed", "conditions": {
                "items": [{"items": unlock}]}}},
            "requirements": [[has]],
            "rewards": {"recipes": [NS + name]}})
    for path, values in TAGS.items():
        write(DATA / (path + ".json"), {"replace": False, "values": values})
    return out


# --- Preview --------------------------------------------------------------------------------------------------------

FACES = {   # which corner holds the texture's top left, and where u and v run from there
    "up": ((0, 1, 0), (0, 1), (2, 1)), "down": ((0, 0, 1), (0, 1), (2, -1)),
    "north": ((1, 1, 0), (0, -1), (1, -1)), "south": ((0, 1, 1), (0, 1), (1, -1)),
    "west": ((0, 1, 0), (2, 1), (1, -1)), "east": ((1, 1, 1), (2, -1), (1, -1)),
}
SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "west": 0.6, "east": 0.6}


def place_uv(name, f, t):
    (x1, y1, z1), (x2, y2, z2) = f, t
    return {"up": (x1, z1, x2, z2), "down": (x1, 16 - z2, x2, 16 - z1),
            "north": (16 - x2, 16 - y2, 16 - x1, 16 - y1), "south": (x1, 16 - y2, x2, 16 - y1),
            "west": (z1, 16 - y2, z2, 16 - y1), "east": (16 - z2, 16 - y2, 16 - z1, 16 - y1)}[name]


def turned(point, rotation):
    if not rotation:
        return point
    angle = math.radians(rotation["angle"])
    a, b = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[rotation["axis"]]
    out, origin = list(point), rotation["origin"]
    u, v = point[a] - origin[a], point[b] - origin[b]
    out[a] = origin[a] + u * math.cos(angle) - v * math.sin(angle)
    out[b] = origin[b] + u * math.sin(angle) + v * math.cos(angle)
    return tuple(out)


def draw(model, size, unit, middle):
    """The model from above at 25 degrees, looking at its north and east sides."""
    import numpy as np

    yaw, pitch = math.radians(38), math.radians(25)
    eye = np.array([math.sin(yaw) * math.cos(pitch), math.sin(pitch), -math.cos(yaw) * math.cos(pitch)])
    right = -np.cross([0.0, 1.0, 0.0], eye)
    right /= np.linalg.norm(right)
    up = -np.cross(eye, right)
    if up[1] < 0:
        up = -up
    big, scale = size * 2, unit * 2
    colour = np.zeros((big, big, 4), np.float32)
    depth = np.full((big, big), -1e9, np.float32)
    texture = {k: np.asarray(Image.open(io.BytesIO(texture_png(v.rsplit("/", 1)[1]))).convert("RGBA"), np.float32)
               for k, v in model["textures"].items()}

    def screen(p):
        v = np.array(p, float) - np.array([8.0, middle, 8.0])
        return np.array([big / 2 + v.dot(right) * scale, big / 2 - v.dot(up) * scale, v.dot(eye)])

    for element in model["elements"]:
        f, t, rotation = element["from"], element["to"], element.get("rotation")
        for name, face in element["faces"].items():
            pick, (ua, us), (va, vs) = FACES[name]
            corner = [t[i] if pick[i] else f[i] for i in range(3)]
            along_u, along_v = list(corner), list(corner)
            along_u[ua] += us * (t[ua] - f[ua])
            along_v[va] += vs * (t[va] - f[va])
            p0, pu, pv = (screen(turned(p, rotation)) for p in (corner, along_u, along_v))
            a, b = pu - p0, pv - p0
            det = a[0] * b[1] - a[1] * b[0]
            if det > -1e-6:                      # edge on, or facing away
                continue
            xs, ys = ([q[i] for q in (p0, pu, pv, pu + pv - p0)] for i in (0, 1))
            x1, x2 = max(0, int(min(xs))), min(big - 1, int(max(xs)) + 1)
            y1, y2 = max(0, int(min(ys))), min(big - 1, int(max(ys)) + 1)
            gx, gy = np.meshgrid(np.arange(x1, x2 + 1) + 0.5, np.arange(y1, y2 + 1) + 0.5)
            dx, dy = gx - p0[0], gy - p0[1]
            s, v = (dx * b[1] - dy * b[0]) / det, (a[0] * dy - a[1] * dx) / det
            z = p0[2] + s * a[2] + v * b[2]
            u1, v1, u2, v2 = face.get("uv") or place_uv(name, f, t)
            texel = texture[face["texture"][1:]][np.clip((v1 + v * (v2 - v1)).astype(int), 0, 15),
                                                 np.clip((u1 + s * (u2 - u1)).astype(int), 0, 15)].copy()
            texel[..., :3] *= SHADE[name] if element.get("shade", True) else 1.0
            window = (slice(y1, y2 + 1), slice(x1, x2 + 1))
            show = (s >= 0) & (s < 1) & (v >= 0) & (v < 1) & (z > depth[window])
            colour[window][show] = texel[show]
            depth[window][show] = z[show]
    return Image.fromarray(colour.clip(0, 255).astype(np.uint8), "RGBA").resize((size, size), Image.LANCZOS)


def preview():
    IMAGES.mkdir(parents=True, exist_ok=True)
    row = Image.new("RGBA", (4 * 256, 320), (0, 0, 0, 0))
    for stage in range(4):
        row.alpha_composite(draw(MODELS["signal_relay_%d" % stage], 320, 8.4, 14).crop((32, 0, 288, 320)),
                            (stage * 256, 0))
    row.save(IMAGES / "signal-relay-stages.png")
    draw(MODELS["answering_light"], 320, 13, 7.5).save(IMAGES / "answering-light.png")


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="fail if a file on disk differs, write nothing")
    parser.add_argument("--preview", action="store_true", help="also draw the blocks into wiki/images/")
    args = parser.parse_args()
    stale = []
    for path, data in files().items():
        if args.check:
            same = path.is_file() and (path.read_bytes() == data if path.suffix != ".png" else
                                       Image.open(path).convert("RGBA").tobytes()
                                       == Image.open(io.BytesIO(data)).convert("RGBA").tobytes())
            if not same:
                stale.append(path.relative_to(REPO).as_posix())
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    if args.preview:
        preview()
    for path in stale:
        print("stale:", path)
    return 1 if stale else 0


if __name__ == "__main__":
    sys.exit(main())
