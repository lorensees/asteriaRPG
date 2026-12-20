#!/usr/bin/env python3
"""Validate ASTERIA JSON, PNG integrity, and cross-resource references."""
import json
import re
import struct
import sys
import zlib
from pathlib import Path

ROOT = Path("src/main/resources")
ASSETS = ROOT / "assets"
errors = []
documents = {}
png_sizes = {}

def fail(path, message):
    errors.append(f"{path}: {message}")

# Validate pack metadata as well as model and recipe JSON.
pack_meta = ROOT / "pack.mcmeta"
if pack_meta.exists():
    try:
        meta = json.loads(pack_meta.read_text(encoding="utf-8"))
        if meta.get("pack", {}).get("pack_format") != 6:
            fail(pack_meta, "pack_format must be 6 for Minecraft 1.16.5")
    except Exception as exc:
        fail(pack_meta, f"invalid pack metadata ({exc})")

# Parse every JSON resource once.
for path in ROOT.rglob("*.json"):
    try:
        documents[path] = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        fail(path, f"invalid JSON ({exc})")

# Validate PNG structure, checksums, and sane power-of-two dimensions.
for path in ROOT.rglob("*.png"):
    data = path.read_bytes()
    if not data.startswith(b"\x89PNG\r\n\x1a\n"):
        fail(path, "invalid PNG signature")
        continue
    offset = 8
    ended = False
    try:
        if len(data) < 33 or data[12:16] != b"IHDR":
            raise ValueError("missing IHDR")
        width, height = struct.unpack(">II", data[16:24])
        if width < 1 or height < 1 or width > 4096 or height > 4096:
            raise ValueError(f"invalid dimensions {width}x{height}")
        if width & (width - 1) or height & (height - 1):
            raise ValueError(f"dimensions must be powers of two, got {width}x{height}")
        png_sizes[path] = (width, height)
        while offset < len(data):
            if offset + 12 > len(data):
                raise ValueError("truncated PNG chunk")
            length = struct.unpack(">I", data[offset:offset + 4])[0]
            kind = data[offset + 4:offset + 8]
            end = offset + 8 + length
            if end + 4 > len(data):
                raise ValueError("truncated PNG chunk data")
            chunk = data[offset + 8:end]
            crc = struct.unpack(">I", data[end:end + 4])[0]
            if zlib.crc32(kind + chunk) & 0xffffffff != crc:
                raise ValueError(f"bad CRC in {kind.decode('ascii', 'replace')} chunk")
            offset = end + 4
            if kind == b"IEND":
                ended = True
                break
        if not ended or offset != len(data):
            raise ValueError("missing IEND or trailing bytes")
    except Exception as exc:
        fail(path, str(exc))

def resource_path(namespace, kind, name, suffix):
    return ASSETS / namespace / kind / (name + suffix)

def resolve_texture(value):
    if not isinstance(value, str) or value.startswith("#"):
        return None
    if ":" in value:
        namespace, location = value.split(":", 1)
    else:
        namespace, location = "asteria", value
    return ASSETS / namespace / "textures" / (location + ".png")

# Check model parents, texture bindings, element bounds and face UVs.
for path, doc in documents.items():
    if "/models/" not in path.as_posix():
        continue
    parent = doc.get("parent")
    if parent and not parent.startswith("minecraft:"):
        namespace, name = parent.split(":", 1) if ":" in parent else ("asteria", parent)
        parent_path = ASSETS / namespace / "models" / (name + ".json")
        if parent_path not in documents:
            fail(path, f"missing parent model {parent}")
    textures = doc.get("textures", {})
    for key, value in textures.items():
        if isinstance(value, str) and not value.startswith("#"):
            target = resolve_texture(value)
            if target is not None and not target.exists():
                fail(path, f"texture '{key}' points to missing file {target}")
    for index, element in enumerate(doc.get("elements", [])):
        for side, vector in (("from", element.get("from")), ("to", element.get("to"))):
            if vector is not None and (len(vector) != 3 or any(v < -16 or v > 32 for v in vector)):
                fail(path, f"element {index} {side} outside model bounds: {vector}")
        for face, face_data in element.get("faces", {}).items():
            texture = face_data.get("texture", "")
            if texture.startswith("#") and texture[1:] not in textures:
                fail(path, f"element {index} face {face} uses undefined texture key {texture}")
            uv = face_data.get("uv")
            if uv is not None and (len(uv) != 4 or any(v < 0 or v > 16 for v in uv)):
                fail(path, f"element {index} face {face} has invalid UV {uv}")

# Check blockstate model references.
for path, doc in documents.items():
    if "/blockstates/" not in path.as_posix():
        continue
    def walk_models(value):
        if isinstance(value, dict):
            for key, child in value.items():
                if key == "model" and isinstance(child, str):
                    namespace, name = child.split(":", 1) if ":" in child else ("asteria", child)
                    target = ASSETS / namespace / "models" / (name + ".json")
                    if target not in documents:
                        fail(path, f"missing block model {child}")
                else:
                    walk_models(child)
        elif isinstance(value, list):
            for child in value:
                walk_models(child)
    walk_models(doc)

# All ASTERIA item/block identifiers currently registered by Java code.
registered = {
    "asteria:great_scythe", "asteria:greatsword", "asteria:great_axe", "asteria:katana",
    "asteria:astral_helmet", "asteria:astral_chestplate", "asteria:astral_leggings",
    "asteria:astral_boots", "asteria:vital_relic", "asteria:swift_relic", "asteria:relic_altar",
}
for path, doc in documents.items():
    if "/recipes/" in path.as_posix():
        if doc.get("type") not in ("minecraft:crafting_shaped", "minecraft:crafting_shapeless"):
            fail(path, f"unsupported recipe type {doc.get('type')}")
        result = doc.get("result", {}).get("item")
        if isinstance(result, str) and result.startswith("asteria:") and result not in registered:
            fail(path, f"recipe result is not registered: {result}")
        def walk_items(value):
            if isinstance(value, dict):
                item = value.get("item")
                if isinstance(item, str) and item.startswith("asteria:") and item not in registered:
                    fail(path, f"ingredient is not registered: {item}")
                for child in value.values():
                    walk_items(child)
            elif isinstance(value, list):
                for child in value:
                    walk_items(child)
        walk_items(doc.get("key", doc.get("ingredients", {})))
    if "/loot_tables/" in path.as_posix():
        def walk_loot(value):
            if isinstance(value, dict):
                name = value.get("name")
                if isinstance(name, str) and name.startswith("asteria:") and name not in registered:
                    fail(path, f"loot table item is not registered: {name}")
                for child in value.values():
                    walk_loot(child)
            elif isinstance(value, list):
                for child in value:
                    walk_loot(child)
        walk_loot(doc)

# Every custom block must have a loot table so it does not vanish when mined.\nfor block in ("relic_altar",):\n    loot = ROOT / "data" / "asteria" / "loot_tables" / "blocks" / (block + ".json")\n    if not loot.exists():\n        fail(loot, "missing block drop loot table")\n\n# Every custom registry item must have an inventory model.
for item in sorted(registered - {"asteria:relic_altar"}):
    name = item.split(":", 1)[1]
    model = ASSETS / "asteria" / "models" / "item" / (name + ".json")
    if model not in documents:
        fail(model, "missing item model for registered item")

# Armor render layers are resolved by IArmorMaterial rather than item models.
armor_source = Path("src/main/java/com/asteria/items/AstralArmorMaterial.java")
if armor_source.exists():
    source = armor_source.read_text(encoding="utf-8")
    match = re.search(r'return\s+"([^"]+)"\s*;', source)
    if match:
        material = match.group(1)
        namespace, name = material.split(":", 1) if ":" in material else ("minecraft", material)
        for layer in (1, 2):
            texture = ASSETS / namespace / "textures" / "models" / "armor" / f"{name}_layer_{layer}.png"
            if texture not in png_sizes:
                fail(texture, "missing armor layer texture")
            elif png_sizes[texture] != (64, 32):
                fail(texture, f"armor layer must be 64x32, got {png_sizes[texture]}")

if errors:
    print("\n".join(errors), file=sys.stderr)
    sys.exit(1)

print(f"ASTERIA resources OK: {len(documents)} JSON files, {len(png_sizes)} PNG files, references and geometry validated.")
