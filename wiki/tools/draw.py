"""Draws the animals from the mod's own models and textures.

    python3 tools/draw.py            # every animal, into docs/animals/img/

Side views all have the same scale (SIDE pixels for one block), so they can stand
next to each other. The turned views fill their picture. Needs Pillow and numpy.
"""
import json, math, re, sys
from pathlib import Path
import numpy as np
from PIL import Image

HERE = Path(__file__).resolve().parent.parent
REPO = HERE.parent
ASSETS = REPO / "src/main/resources/assets/dwurdysharks"
JAVA = REPO / "src/main/java/com/dwurdy/sharks"
OUT = HERE / "docs/img/animals"
SIDE = 72


def rot(rx, ry, rz):
    a, b, c = (math.radians(v) for v in (rx, ry, rz))
    X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]])
    Y = np.array([[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]])
    Z = np.array([[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]])
    return Z @ Y @ X


def around(pivot, r):
    m = np.eye(4); p = np.array(pivot, float)
    m[:3, :3] = r; m[:3, 3] = p - r @ p
    return m


def flip(v):
    return [-v[0], v[1], v[2]]


def quads(model, hidden=()):
    """Corner points (top left, top right, bottom left) and texture rectangle of every face. North is the front."""
    geo = model["minecraft:geometry"][0]
    bones = {b["name"]: b for b in geo["bones"]}

    def matrix(b):
        r = b.get("rotation", [0, 0, 0])
        m = around(flip(b.get("pivot", [0, 0, 0])), rot(-r[0], -r[1], r[2]))
        return matrix(bones[b["parent"]]) @ m if b.get("parent") in bones else m

    def off(b):
        return b["name"] in hidden or b.get("parent") in bones and off(bones[b["parent"]])

    out = []
    for b in geo["bones"]:
        if off(b):
            continue
        base = matrix(b)
        for c in b.get("cubes", []):
            m = base
            if "rotation" in c:
                r = c["rotation"]
                m = base @ around(flip(c.get("pivot", [0, 0, 0])), rot(-r[0], -r[1], r[2]))
            sx, sy, sz = c["size"]; g = c.get("inflate", b.get("inflate", 0))
            x0, y0, z0 = -(c["origin"][0] + sx) - g, c["origin"][1] - g, c["origin"][2] - g
            x1, y1, z1 = x0 + sx + 2 * g, y0 + sy + 2 * g, z0 + sz + 2 * g
            fx, fy, fz = (math.floor(v) for v in (sx, sy, sz))
            u, v = c["uv"]
            faces = [
                ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1), (u, v + fz, fz, fy)),
                ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0), (u + fz, v + fz, fx, fy)),
                ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0), (u + fz + fx, v + fz, fz, fy)),
                ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1), (u + 2 * fz + fx, v + fz, fx, fy)),
                ((x1, y1, z1), (x0, y1, z1), (x1, y1, z0), (u + fz, v, fx, fz)),
                ((x1, y0, z1), (x0, y0, z1), (x1, y0, z0), (u + fz + fx, v, fx, fz)),
            ]
            mirror = c.get("mirror", b.get("mirror", False))
            if mirror:
                faces[0], faces[2] = (*faces[0][:3], faces[2][3]), (*faces[2][:3], faces[0][3])
            for a, r_, d, (fu, fv, fw, fh) in faces:
                if fw <= 0 or fh <= 0:
                    continue
                pts = [(m @ np.array([*p, 1.0]))[:3] / 16 for p in (a, r_, d)]
                out.append((*pts, (fu + fw, fv, -fw, fh) if mirror else (fu, fv, fw, fh)))
    return out, geo["description"]["texture_width"], geo["description"]["texture_height"]


def draw(faces, tex, tw, th, ppb, yaw=0.0, pitch=0.0, pad=2, ss=3):
    """Looks at the animal's left side; it swims to the left. Returns the picture and the spot of 0,0,0 in it."""
    view = rot(pitch, 0, 0) @ rot(0, 90 + yaw, 0)
    t = np.asarray(tex.convert("RGBA")).astype(float); H, W = t.shape[:2]
    light = np.array([-0.35, 0.85, 0.45]); light /= np.linalg.norm(light)
    items, lo, hi = [], np.full(2, 1e9), np.full(2, -1e9)
    for a, b, c, uv in faces:
        p, e, f = view @ a, view @ (b - a), view @ (c - a)
        n = np.cross(f, e); ln = np.linalg.norm(n)
        if ln < 1e-9 or abs(n[2]) / ln < 1e-3:
            continue
        n /= ln
        if n[2] < 0: n = -n
        items.append((p, e, f, uv, 0.62 + 0.40 * max(0, n @ light)))
        for q in (p, p + e, p + f, p + e + f):
            lo, hi = np.minimum(lo, q[:2]), np.maximum(hi, q[:2])
    k = ppb * ss
    w, h = (int(math.ceil((hi[i] - lo[i]) * ppb)) + 2 * pad for i in (0, 1))
    img = np.zeros((h * ss, w * ss, 4)); depth = np.full((h * ss, w * ss), -1e9)
    ox, oy = pad * ss - lo[0] * k, pad * ss + hi[1] * k
    for p, e, f, (fu, fv, fw, fh), shade in items:
        c = np.array([p, p + e, p + f, p + e + f]); xs, ys = c[:, 0] * k + ox, oy - c[:, 1] * k
        X0, X1 = max(0, int(xs.min())), min(w * ss, int(xs.max()) + 2); Y0, Y1 = max(0, int(ys.min())), min(h * ss, int(ys.max()) + 2)
        gx, gy = np.meshgrid(np.arange(X0, X1) + .5, np.arange(Y0, Y1) + .5)
        px, py = (gx - ox) / k - p[0], (oy - gy) / k - p[1]
        det = e[0] * f[1] - e[1] * f[0]
        s, r = (px * f[1] - py * f[0]) / det, (e[0] * py - e[1] * px) / det
        inside = (s >= 0) & (s < 1) & (r >= 0) & (r < 1)
        tu = np.floor((fu + s * fw) * W / tw - (1e-6 if fw < 0 else 0)).astype(int) % W
        tv = np.floor((fv + r * fh) * H / th).astype(int) % H
        col = t[tv, tu]; z = p[2] + s * e[2] + r * f[2]
        ok = inside & (col[..., 3] > 25) & (z > depth[Y0:Y1, X0:X1])
        sub, ds = img[Y0:Y1, X0:X1], depth[Y0:Y1, X0:X1]
        sub[ok, :3] = np.minimum(255, col[ok, :3] * shade); sub[ok, 3] = 255; ds[ok] = z[ok]
    a = img[..., 3:] / 255; pre = np.concatenate([img[..., :3] * a, a], -1).reshape(h, ss, w, ss, 4).mean((1, 3))
    rgb = np.where(pre[..., 3:] > 0, pre[..., :3] / np.maximum(pre[..., 3:], 1e-6), 0)
    return Image.fromarray(np.concatenate([rgb, pre[..., 3:] * 255], -1).round().clip(0, 255).astype("uint8"), "RGBA"), (hi - lo)


def animals():
    """id -> (model, texture, scale), from the renderer list and the entity classes."""
    src = (JAVA / "client/renderer").parent.parent.joinpath("init/DwurdySharksModEntityRenderers.java").read_text()
    ents = (JAVA / "init/DwurdySharksModEntities.java").read_text()
    out = {}
    for const, model, rest in re.findall(r'animal\(event, DwurdySharksModEntities\.(\w+), "(\w+)"(.*)', src):
        if const == "ROLL_PARTICLE":
            continue
        id_, cls = re.search(const + r'\s*=\s*animal\("(\w+)",\s*(\w+)::new', ents).groups()
        code = (JAVA / f"entity/{cls}.java").read_text()
        texture = re.search(r'defaultTexture\(\)\s*\{\s*return "(\w+)"', code)
        extra = re.search(r'\.scale\(([\d.]+)F', rest)
        out[id_] = (model, texture.group(1) if texture else None, float(extra.group(1)) if extra else 1.0)
    return out


def main(only):
    OUT.mkdir(parents=True, exist_ok=True); sizes = {}
    for id_, (model, texture, scale) in animals().items():
        if only and id_ not in only:
            continue
        faces, tw, th = quads(json.loads((ASSETS / f"geo/{model}.geo.json").read_text()))
        tex = Image.open(ASSETS / f"textures/entities/{texture}.png")
        side, wh = draw(faces, tex, tw, th, SIDE * scale, pad=1)
        side.save(OUT / f"{id_}.webp", lossless=True)
        long = max(wh)
        turned, _ = draw(faces, tex, tw, th, 620 / long, yaw=32, pitch=14)
        turned.save(OUT / f"{id_}-turned.webp", quality=88)
        sizes[id_] = [round(float(v) * scale, 2) for v in wh]
        print(id_, texture, scale, sizes[id_], side.size)
    if not only:
        (HERE / "tools/sizes.json").write_text(json.dumps(sizes, indent=0) + "\n")


if __name__ == "__main__":
    main(sys.argv[1:])
