#!/usr/bin/env python3
"""Validate ASTERIA resource JSON and PNG integrity before packaging."""
import json
import struct
import sys
import zlib
from pathlib import Path

ROOT = Path("src/main/resources")
errors = []

for path in ROOT.rglob("*.json"):
    try:
        json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        errors.append(f"{path}: invalid JSON ({exc})")

for path in ROOT.rglob("*.png"):
    data = path.read_bytes()
    if not data.startswith(b"\\x89PNG\\r\\n\\x1a\\n"):
        errors.append(f"{path}: invalid PNG signature")
        continue
    offset = 8
    ended = False
    try:
        while offset < len(data):
            length = struct.unpack(">I", data[offset:offset + 4])[0]
            kind = data[offset + 4:offset + 8]
            chunk = data[offset + 8:offset + 8 + length]
            crc = struct.unpack(">I", data[offset + 8 + length:offset + 12 + length])[0]
            if zlib.crc32(kind + chunk) & 0xffffffff != crc:
                raise ValueError(f"bad CRC in {kind.decode('ascii', 'replace')} chunk")
            offset += length + 12
            if kind == b"IEND":
                ended = True
                break
        if not ended or offset != len(data):
            raise ValueError("missing IEND or trailing bytes")
    except Exception as exc:
        errors.append(f"{path}: {exc}")

if errors:
    print("\\n".join(errors), file=sys.stderr)
    sys.exit(1)

print("ASTERIA resources OK: JSON parsed and all PNG chunks passed CRC checks.")
