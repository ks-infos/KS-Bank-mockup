"""KS銀行 logo kit: masters (symbol, small cut, one-colour, wordmark, lockups). Usage: gen_kit.py OUTDIR"""
import sys, os, math
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "pylib"))
from fontTools.ttLib import TTCollection
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen

OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
g = {"__name__": "gen", "__file__": os.path.join(HERE, "gen.py")}
argv = sys.argv; sys.argv = [argv[0], os.path.join(HERE, "_tmp")]
exec(open(os.path.join(HERE, "gen.py"), encoding="utf-8").read(), g)
sys.argv = argv
import shutil; shutil.rmtree(os.path.join(HERE, "_tmp"), ignore_errors=True)  # gen.py writes concept SVGs there
rpoly, poly = g["rpoly"], g["poly"]
parts = {k: g[k] for k in ("stem", "arm", "rwall", "lwall", "leg")}

Y, D, W = "#FFCC00", "#1A1A1A", "#FFFFFF"
COIN_R = 120

pts = [p for v in parts.values() for p in v]
fcx = (min(p[0] for p in pts) + max(p[0] for p in pts)) / 2
fcy = (min(p[1] for p in pts) + max(p[1] for p in pts)) / 2
FR = max(math.hypot(x - fcx, y - fcy) for x, y in pts)

def seamed(seam):
    """Parts with wider seams (fold units) so one-colour knockouts keep every plane separate."""
    s, dy = math.tan(math.radians(30)), -5
    gv = seam / math.cos(math.radians(30))
    V = lambda c, d: (128 + (c - d) / (2 * s), (c + d) / 2 + dy)
    c1, c2, d1, d2 = 138.7 + gv, 208.04 - gv, 138.7, 97.1
    xl, xr = 128 - seam / 2, 128 + seam / 2
    p = dict(parts)
    p["leg"] = [V(c1, d1), V(c1, d2), V(c2, d2), V(c2, d1)]
    p["lwall"] = [(32, 208 - 96 * s + dy), (xl, 208 - (128 - xl) * s + dy), (xl, 249.6 - (128 - xl) * s + dy), (32, 249.6 - 96 * s + dy)]
    p["rwall"] = [(xr, 208 - (xr - 128) * s + dy), (224, 208 - 96 * s + dy), (224, 249.6 - 96 * s + dy), (xr, 249.6 - (xr - 128) * s + dy)]
    return p

def fold_paths(target, round_=True, seam=None):
    """Fold planes baked into 256-canvas coordinates. Returns dict name -> path d."""
    k = target / FR
    T = lambda p: [(128 + (x - fcx) * k, 128 + (y - fcy) * k) for x, y in p]
    r, r6 = (12 * k, 6 * k) if round_ else (0, 0)
    q = {n: T(v) for n, v in (seamed(seam) if seam else parts).items()}
    rp = lambda pts_, rad: rpoly(pts_, {i: v for i, v in rad.items() if v}) if r else poly(pts_)
    return {
        "stem": rp(q["stem"], {1: r, 3: r}),
        "arm": rp(q["arm"], {1: r, 2: r}),
        "rwall": rp(q["rwall"], {0: r6, 2: r}),
        "lwall": rp(q["lwall"], {1: r6, 3: r}),
        "leg": poly(q["leg"]),
    }

def circ(r, x=128, y=128):
    return f"M{x - r} {y} A{r} {r} 0 1 1 {x + r} {y} A{r} {r} 0 1 1 {x - r} {y} Z"

def symbol_body(kind, small=False):
    mono = kind not in ("primary", "dark")
    f = fold_paths(102 if small else 92, round_=not small, seam=8 if mono else None)
    dark = f"{f['stem']} {f['arm']} {f['rwall']}"
    light = f"{f['lwall']} {f['leg']}"
    if kind == "primary":   # yellow coin, charcoal + white planes
        return (f'<path fill="{Y}" d="{circ(COIN_R)}"/><path fill="{D}" d="{dark}"/>'
                f'<path fill="{W}" d="{light}"/>')
    if kind == "dark":      # charcoal coin, white + yellow planes
        return (f'<path fill="{D}" d="{circ(COIN_R)}"/><path fill="{W}" d="{dark}"/>'
                f'<path fill="{Y}" d="{light}"/>')
    # one colour: coin with every plane knocked out (real holes)
    return f'<path fill="{kind}" fill-rule="evenodd" d="{circ(COIN_R)} {dark} {light}"/>'

def svg(body, w=256, h=256, title="KS銀行 logo"):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w:g} {h:g}" width="{w:g}" height="{h:g}" '
            f'role="img" aria-labelledby="t"><title id="t">{title}</title>{body}</svg>\n')

def save(name, text):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as fh:
        fh.write(text)

# ---------- symbols ----------
for kind, name in (("primary", "ks-bank-symbol"), ("dark", "ks-bank-symbol-dark")):
    save(f"{name}.svg", svg(symbol_body(kind)))
    save(f"{name}-small.svg", svg(symbol_body(kind, small=True), title="KS銀行 logo (small sizes)"))
for colour, suffix in (("#000000", "black"), (W, "white"), (Y, "yellow")):
    save(f"ks-bank-symbol-{suffix}.svg", svg(symbol_body(colour)))

# ---------- wordmark (outlined from BIZ UDPGothic Bold) ----------
font = TTCollection("C:/Windows/Fonts/BIZ-UDGothicB.ttc").fonts[1]
gs, cmap, hmtx = font.getGlyphSet(), font.getBestCmap(), font["hmtx"]
TEXT = "KS銀行"
TRACK = {0: -110, 1: 130, 2: 10}  # extra advance after glyph i (font units): tighten K-S, open S-銀

def wordmark(colour, cap=96):
    """Returns (body, width, top, bottom) with K cap height = cap units, baseline at y=0."""
    bp = BoundsPen(gs); gs[cmap[ord("K")]].draw(bp)
    sc = cap / bp.bounds[3]
    x, ds, ymin, ymax = 0.0, [], 0, 0
    for i, ch in enumerate(TEXT):
        gn = cmap[ord(ch)]
        pen = SVGPathPen(gs, ntos=lambda v: f"{v:.2f}".rstrip("0").rstrip("."))
        gs[gn].draw(TransformPen(pen, (sc, 0, 0, -sc, x, 0)))
        ds.append(pen.getCommands())
        b = BoundsPen(gs); gs[gn].draw(b)
        ymin, ymax = min(ymin, -b.bounds[3] * sc), max(ymax, -b.bounds[1] * sc)
        if i == 0: x0 = b.bounds[0] * sc
        last_right = x + b.bounds[2] * sc
        x += (hmtx[gn][0] + TRACK.get(i, 0)) * sc
    return f'<path fill="{colour}" d="{" ".join(ds)}"/>', x0, last_right, ymin, ymax

def place(body, dx, dy):
    return f'<g transform="translate({dx:.2f} {dy:.2f})">{body}</g>'

for colour, suffix in ((D, ""), (W, "-white"), ("#000000", "-black")):
    body, x0, x1, top, bot = wordmark(colour)
    pad = 8
    save(f"ks-bank-wordmark{suffix}.svg",
         svg(place(body, pad - x0, pad - top), w=x1 - x0 + 2 * pad, h=bot - top + 2 * pad, title="KS銀行 wordmark"))

# ---------- lockups ----------
GAP = 60  # ≈ 1/4 coin diameter: also the clear-space unit
VAR = {  # suffix: (symbol kind, wordmark colour)
    "": ("primary", D), "-dark": ("dark", W), "-black": ("#000000", "#000000"), "-white": (W, W),
}
for suffix, (kind, wcol) in VAR.items():
    sym = symbol_body(kind)
    body, x0, x1, top, bot = wordmark(wcol)
    sbody, sx0, sx1, stop, sbot = wordmark(wcol, cap=60)
    # horizontal: K cap centred on the coin's centre
    tx = 8 + 2 * COIN_R + GAP - x0
    save(f"ks-bank-horizontal{suffix}.svg",
         svg(sym + place(body, tx, 128 + 48), w=tx + x1 + 8, h=256, title="KS銀行 logo"))
    # stacked: coin above, wordmark centred below
    ww = sx1 - sx0
    W_ = max(256, ww + 16)
    sx = (W_ - 256) / 2
    ty = 8 + 2 * COIN_R + GAP * 0.6 - stop
    save(f"ks-bank-stacked{suffix}.svg",
         svg(place(sym, sx, 0) + place(sbody, (W_ - ww) / 2 - sx0, ty), w=W_, h=ty + sbot + 8, title="KS銀行 logo"))
print("ok")
