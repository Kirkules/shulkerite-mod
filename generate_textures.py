#!/usr/bin/env python3
"""
Generates texture PNGs for the Shulkerite mod.
Run from the project root: python3 generate_textures.py
No external dependencies required.
"""
import os
import struct
import zlib


def make_png(pixels_rgb: list, width: int = 16, height: int = 16) -> bytes:
    """Encode a flat list of (R, G, B) tuples as a minimal PNG."""
    raw = bytearray()
    for y in range(height):
        raw.append(0)  # filter byte: None
        for x in range(width):
            r, g, b = pixels_rgb[y * width + x]
            raw.extend([r, g, b])

    def chunk(tag: bytes, data: bytes) -> bytes:
        payload = tag + data
        return (struct.pack('>I', len(data)) + payload
                + struct.pack('>I', zlib.crc32(payload) & 0xFFFFFFFF))

    ihdr_data = struct.pack('>IIBBBBB', width, height, 8, 2, 0, 0, 0)
    return (b'\x89PNG\r\n\x1a\n'
            + chunk(b'IHDR', ihdr_data)
            + chunk(b'IDAT', zlib.compress(bytes(raw), 9))
            + chunk(b'IEND', b''))


def make_png_rgba(pixels_rgba: list, width: int = 16, height: int = 16) -> bytes:
    """Encode a flat list of (R, G, B, A) tuples as a minimal RGBA PNG."""
    raw = bytearray()
    for y in range(height):
        raw.append(0)  # filter byte: None
        for x in range(width):
            r, g, b, a = pixels_rgba[y * width + x]
            raw.extend([r, g, b, a])

    def chunk(tag: bytes, data: bytes) -> bytes:
        payload = tag + data
        return (struct.pack('>I', len(data)) + payload
                + struct.pack('>I', zlib.crc32(payload) & 0xFFFFFFFF))

    ihdr_data = struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)  # color_type=6 = RGBA
    return (b'\x89PNG\r\n\x1a\n'
            + chunk(b'IHDR', ihdr_data)
            + chunk(b'IDAT', zlib.compress(bytes(raw), 9))
            + chunk(b'IEND', b''))


def write_texture(rel_path: str, pixels: list, width: int = 16, height: int = 16):
    path = os.path.join(os.path.dirname(__file__), rel_path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(make_png(pixels, width, height))
    print(f"  Written: {rel_path}")


def write_texture_rgba(rel_path: str, pixels: list, width: int = 16, height: int = 16):
    path = os.path.join(os.path.dirname(__file__), rel_path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(make_png_rgba(pixels, width, height))
    print(f"  Written: {rel_path}")


# ── Shared output root ────────────────────────────────────────────────────────
TEX = "src/main/resources/assets/shulkeritemod/textures"

# ─────────────────────────────────────────────────────────────────────────────
#  SHULKERITE ORE BLOCK TEXTURE
#  Based on Copper Ore, with colour mapping:
#    stone grey  →  End Stone yellow
#    dark grey   →  near-black  (was copper-ore shadow/greenish)
#    copper/orange → purple     (the ore itself)
# ─────────────────────────────────────────────────────────────────────────────

# Palette
A = (232, 232, 176)  # bright End Stone highlight
B = (219, 219, 148)  # light End Stone  (primary stone colour)
C = (200, 200, 100)  # medium End Stone
D = (170, 160,  64)  # dark End Stone
E = ( 20,  20,  20)  # very dark / void shadow
F = ( 45,  40,  30)  # dark outline
P = (160,  70, 210)  # light purple  (ore highlight)
Q = (115,  35, 160)  # medium purple (ore body)
R = ( 75,  15, 110)  # dark purple   (ore shadow)

ore_grid = [
#   0  1  2  3  4  5  6  7  8  9 10 11 12 13 14 15
    [B, C, D, B, B, E, E, B, B, D, B, B, B, E, B, B],  #  0
    [A, B, B, B, E, F, R, E, B, B, B, A, B, F, E, B],  #  1
    [B, B, A, E, F, Q, R, F, E, B, B, B, B, F, R, E],  #  2
    [B, B, E, F, Q, P, Q, R, F, D, B, B, D, R, Q, F],  #  3
    [D, E, F, R, P, Q, P, R, F, E, B, D, E, Q, P, F],  #  4
    [B, B, E, F, R, R, R, F, E, B, E, F, R, P, Q, R],  #  5
    [B, D, B, E, F, F, E, B, B, E, F, R, Q, R, Q, F],  #  6
    [B, B, D, B, B, E, E, D, E, F, Q, P, Q, F, E, B],  #  7
    [A, B, B, B, E, F, R, F, F, Q, P, Q, F, E, B, A],  #  8
    [B, C, B, D, B, E, F, R, Q, P, Q, F, B, B, D, B],  #  9
    [B, B, A, B, B, B, E, F, R, R, F, E, B, B, B, B],  # 10
    [D, B, B, B, B, E, F, R, F, E, B, B, B, D, B, B],  # 11
    [B, D, B, B, E, R, Q, F, E, B, D, B, E, E, D, B],  # 12
    [B, B, B, E, F, Q, F, E, B, B, B, E, R, Q, F, E],  # 13
    [A, B, B, B, E, E, B, B, B, B, E, F, Q, P, Q, F],  # 14
    [B, B, D, B, B, B, D, B, B, B, B, E, F, F, E, B],  # 15
]
ore_pixels = [px for row in ore_grid for px in row]
assert len(ore_pixels) == 256

write_texture(f"{TEX}/block/shulkerite_ore.png", ore_pixels)

# ─────────────────────────────────────────────────────────────────────────────
#  RAW SHULKERITE ITEM TEXTURE
#  Pixel layout lifted directly from vanilla raw_copper.png (same nugget shape).
#  Colour mapping:
#    transparent  →  transparent (RGBA alpha=0)
#    green tones  →  black / dark grey   (the raw ore substrate)
#    copper tones →  purple              (the mineral veins)
# ─────────────────────────────────────────────────────────────────────────────

# Colour map: vanilla raw_copper palette index → (R, G, B, A)
_RAW_MAP = {
    0:  (  0,   0,   0,   0),   # transparent
    1:  ( 18,  16,  16, 255),   # darkest green  → near-black
    2:  ( 28,  26,  26, 255),   # dark green     → dark
    3:  ( 44,  42,  42, 255),   # medium green   → medium-dark grey
    4:  ( 62,  60,  60, 255),   # medium-light   → medium grey
    5:  ( 88,  85,  85, 255),   # light green    → lighter grey
    6:  ( 55,  12,  85, 255),   # dark brownish  → darkest purple
    7:  ( 65,  15, 100, 255),   # dark copper    → dark purple
    8:  (115, 112, 112, 255),   # light mint     → light grey
    9:  ( 85,  18, 125, 255),   # dark copper-red  → medium-dark purple
    10: (105,  28, 150, 255),   # brown-orange   → medium purple
    11: (128,  35, 170, 255),   # medium copper  → medium-light purple
    12: (162,  52, 205, 255),   # light copper   → lighter purple
    13: (150, 148, 148, 255),   # very light mint → light grey
    14: (190,  72, 228, 255),   # light copper highlight → light purple
    15: (218, 102, 245, 255),   # very light copper → very light purple
    16: (238, 148, 255, 255),   # lightest pink  → brightest purple highlight
}

# Pixel index grid decoded from vanilla raw_copper.png
_raw_idx = [
    [0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0],
    [0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0],
    [0,  0,  0,  2,  2,  2,  0,  0,  0,  2,  9,  9,  9,  9,  0,  0],
    [0,  0,  2,  4,  3,  3,  2,  2,  2, 10, 14, 15, 15, 12,  9,  0],
    [0,  2,  5,  5,  4,  5,  3,  4, 10, 14, 15, 16, 15, 14,  7,  0],
    [0,  2,  8, 13,  8,  5,  5, 10, 10, 12, 12, 14, 12,  9,  7,  0],
    [9,  3, 10,  5,  4,  3,  3, 10, 11,  9,  9, 11, 12,  7,  0,  0],
    [9, 15, 14,  4, 10,  3, 10, 11,  9,  9, 11, 11, 11,  7,  0,  0],
    [9, 15, 15, 14, 12, 10, 12, 11,  9,  9, 11,  9,  7,  7,  7,  0],
    [7, 14, 15, 12, 14, 12, 11,  9,  9, 11, 15, 12, 14, 11, 11,  7],
    [0,  7, 14, 12, 12, 11,  9, 11,  9, 15, 16, 14, 12, 11,  6,  1],
    [0,  1,  6, 11,  9, 11,  9,  9,  7, 14, 15, 15, 11,  6,  3,  1],
    [0,  1,  4,  3,  6,  9,  7,  7,  7, 12, 12, 11,  9,  3,  3,  1],
    [0,  0,  1,  1,  1,  7,  0,  0,  0,  7, 12,  9,  9,  1,  1,  0],
    [0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  1,  1,  1,  0,  0,  0],
    [0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0,  0],
]

raw_pixels = [_RAW_MAP[idx] for row in _raw_idx for idx in row]
assert len(raw_pixels) == 256

write_texture_rgba(f"{TEX}/item/raw_shulkerite.png", raw_pixels)

# ─────────────────────────────────────────────────────────────────────────────
#  CRUSHED SHULKERITE CRYSTAL ITEM TEXTURE
#  Pixel layout lifted directly from vanilla redstone.png (same powder shape).
#  Colour mapping:
#    transparent  →  transparent (RGBA alpha=0)
#    red tones    →  purple
# ─────────────────────────────────────────────────────────────────────────────

# Colour map: vanilla redstone palette index → (R, G, B, A)
_CRYSTAL_MAP = {
    0: (  0,   0,   0,   0),   # transparent
    1: ( 40,   0,  65, 255),   # darkest red  → darkest purple
    2: ( 55,   4,  90, 255),   # dark red     → dark purple
    3: ( 75,   5, 120, 255),   # medium-dark  → medium-dark purple
    4: (100,   8, 155, 255),   # medium red   → medium purple
    5: (130,   0, 190, 255),   # medium-bright → medium-bright purple
    6: (170,  15, 230, 255),   # bright red   → bright purple
    7: (215,  25, 255, 255),   # brightest red → brightest purple
}

# Pixel index grid decoded from vanilla redstone.png
_crystal_idx = [
    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0, 4, 4, 0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 4, 5, 6, 4, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 4, 6, 7, 6, 3, 1, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 4, 6, 7, 6, 5, 7, 3, 1, 0, 0, 0, 0],
    [0, 0, 0, 4, 6, 6, 6, 7, 6, 3, 4, 3, 1, 0, 0, 0],
    [0, 0, 4, 5, 7, 6, 5, 3, 7, 5, 3, 6, 2, 1, 0, 0],
    [0, 0, 4, 6, 5, 6, 7, 6, 5, 3, 3, 4, 3, 1, 0, 0],
    [0, 0, 1, 3, 6, 7, 6, 5, 3, 6, 3, 3, 2, 1, 0, 0],
    [0, 0, 0, 1, 3, 6, 5, 3, 4, 3, 3, 2, 1, 0, 0, 0],
    [0, 0, 0, 0, 1, 1, 2, 3, 3, 2, 1, 1, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
    [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
]

crystal_pixels = [_CRYSTAL_MAP[idx] for row in _crystal_idx for idx in row]
assert len(crystal_pixels) == 256

write_texture_rgba(f"{TEX}/item/crushed_shulkerite_crystal.png", crystal_pixels)

print("Done.")
