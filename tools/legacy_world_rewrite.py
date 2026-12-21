"""Rewrites a saved Minecraft 1.20.1 world so it looks like a Ben's Sharks world.

Every NBT string and compound key that starts with "dwurdysharks:" becomes "benssharks:" in
level.dat (including Forge's registry snapshot), region/, entities/, poi/ and playerdata/.
tools/ci-legacy-migration.sh then loads the rewritten world to prove that the benssharks -> dwurdysharks
remap (compat/LegacyBensSharksIds.java) keeps blocks, items and sharks.

Usage: python3 tools/legacy_world_rewrite.py <world dir>
Needs: pip install nbtlib
"""
import gzip
import io
import struct
import sys
import zlib
from pathlib import Path

import nbtlib
from nbtlib import tag

OLD = "dwurdysharks:"
NEW = "benssharks:"
changed = 0


def rewrite(node):
    """Returns a rewritten copy of an NBT node."""
    global changed
    if isinstance(node, tag.Compound):
        out = tag.Compound()
        for key, value in node.items():
            new_key = key
            if key.startswith(OLD):
                new_key = NEW + key[len(OLD):]
                changed += 1
            out[new_key] = rewrite(value)
        return out
    if isinstance(node, tag.List):
        items = [rewrite(v) for v in node]
        return tag.List[node.subtype](items) if items else node
    if isinstance(node, tag.String) and str(node).startswith(OLD):
        changed += 1
        return tag.String(NEW + str(node)[len(OLD):])
    return node


def rewrite_dat(path):
    data = nbtlib.load(path)
    root = rewrite(data)
    out = nbtlib.File(root, gzipped=True)
    out.save(path)


def rewrite_region(path):
    raw = bytearray(path.read_bytes())
    if len(raw) < 8192:
        return
    header = raw[:4096]
    chunks = {}
    for i in range(1024):
        loc = struct.unpack(">I", header[i * 4:i * 4 + 4])[0]
        offset, count = loc >> 8, loc & 0xFF
        if offset == 0:
            continue
        start = offset * 4096
        length = struct.unpack(">I", raw[start:start + 4])[0]
        compression = raw[start + 4]
        payload = bytes(raw[start + 5:start + 4 + length])
        if compression == 2:
            nbt_bytes = zlib.decompress(payload)
        elif compression == 1:
            nbt_bytes = gzip.decompress(payload)
        else:
            raise SystemExit(f"{path}: unsupported chunk compression {compression}")
        root = nbtlib.File.parse(io.BytesIO(nbt_bytes))
        new_root = nbtlib.File(rewrite(root))
        buf = io.BytesIO()
        new_root.write(buf)
        chunks[i] = zlib.compress(buf.getvalue())
    # Re-lay the file: sectors are packed after the 2-sector header, timestamps kept.
    out = bytearray(8192)
    out[4096:8192] = raw[4096:8192]
    sector = 2
    for i, comp in sorted(chunks.items()):
        body = struct.pack(">I", len(comp) + 1) + bytes([2]) + comp
        sectors = (len(body) + 4095) // 4096
        out[i * 4:i * 4 + 4] = struct.pack(">I", (sector << 8) | sectors)
        out += body + bytes(sectors * 4096 - len(body))
        sector += sectors
    path.write_bytes(bytes(out))


def main():
    world = Path(sys.argv[1])
    rewrite_dat(world / "level.dat")
    for dat in sorted((world / "playerdata").glob("*.dat")):
        rewrite_dat(dat)
    for folder in ("region", "entities", "poi"):
        for mca in sorted((world / folder).glob("*.mca")):
            rewrite_region(mca)
    print(f"Rewrote {changed} dwurdysharks ids to benssharks in {world}")
    if changed == 0:
        raise SystemExit("Nothing was rewritten; the fixture world has no dwurdysharks ids")


if __name__ == "__main__":
    main()
