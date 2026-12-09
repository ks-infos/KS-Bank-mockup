"""KS銀行 logo concepts v1 — writes SVGs into OUT dir (arg 1)."""
import sys, os, math
OUT = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
s = math.tan(math.radians(30))
D, Y = "#1a1a1a", "#ffcc00"

def f(v): return f"{v:.1f}".rstrip("0").rstrip(".")
def poly(pts): return "M" + " L".join(f"{f(x)} {f(y)}" for x, y in pts) + " Z"
def rpoly(pts, rad):
    """rad: dict vertex-index -> corner radius (quadratic approx)."""
    out=[]; n=len(pts)
    for i,(x,y) in enumerate(pts):
        r=rad.get(i,0)
        if not r: out.append(("L",(x,y))); continue
        px,py=pts[i-1]; nx,ny=pts[(i+1)%n]
        def u(ax,ay):
            l=math.hypot(ax,ay); return ax/l,ay/l
        ux,uy=u(px-x,py-y); vx,vy=u(nx-x,ny-y)
        out.append(("L",(x+ux*r,y+uy*r))); out.append(("Q",(x,y),(x+vx*r,y+vy*r)))
    d=""
    for k,o in enumerate(out):
        if o[0]=="L": d+=("M" if k==0 else " L")+f"{f(o[1][0])} {f(o[1][1])}"
        else: d+=f" Q{f(o[1][0])} {f(o[1][1])} {f(o[2][0])} {f(o[2][1])}"
    return d+" Z"
def svg(body, w=256, title="KS銀行 logo"):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} 256" width="{w}" height="256" '
            f'role="img"><title>{title}</title>{body}</svg>\n')
def save(name, text):
    open(os.path.join(OUT, name), "w", encoding="utf-8").write(text)

# ---------- A: group fold, blue planes -> yellow ----------
dy = -5
def A_parts():
    stem = [(92, 16), (128, 16 + 36 * s), (128, 196), (92, 196 - 36 * s)]
    arm = [(128, 97.1), (224, 97.1 - 96 * s), (224, 138.7 - 96 * s), (128, 138.7)]
    lwall = [(32, 208 - 96 * s), (126, 208 - 2 * s), (126, 249.6 - 2 * s), (32, 249.6 - 96 * s)]
    rwall = [(130, 208 - 2 * s), (224, 208 - 96 * s), (224, 249.6 - 96 * s), (130, 249.6 - 2 * s)]
    # leg rhombus, inset 6 from arm and wall (computed in notes)
    g = 3 / math.cos(math.radians(30))
    c1, c2, d1, d2 = 138.7, 208.04 - g, 138.7, 97.1
    V = lambda c, d: (128 + (c - d) / (2 * s), (c + d) / 2)
    leg = [V(c1, d1), V(c1, d2), V(c2, d2), V(c2, d1)]
    mv = lambda p: [(x, y + dy) for x, y in p]
    return [mv(p) for p in (stem, arm, rwall)], [mv(p) for p in (lwall, leg)]

dark, light = A_parts()
R = 12
stem, arm, rwall = dark; lwall, leg = light
A_sym = (f'<path fill="{D}" d="{rpoly(stem,{1:R,3:R})} {rpoly(arm,{1:R,2:R})} {rpoly(rwall,{0:6,2:R})}"/>'
         f'<path fill="{Y}" d="{rpoly(lwall,{1:6,3:R})} {poly(leg)}"/>')
save("a-symbol.svg", svg(A_sym))

# ---------- shared KS letters (cap 68..188, 30° spine) ----------
def K(x0):
    stem = [(x0, 68), (x0 + 24, 68), (x0 + 24, 188), (x0, 188)]
    xL = x0 + 12
    chev = [(xL, 128), (xL + 34.6, 68), (xL + 60, 68), (xL + 25.4, 128), (xL + 60, 188), (xL + 34.6, 188)]
    return [stem, chev]

def S(x0, w=72):
    x1 = x0 + w
    cx = x0 + w / 2
    top_c = 128 - 11.55          # spine top edge at centre
    t0 = top_c - (w / 2) * s      # spine top at x0
    t1 = top_c + (w / 2) * s      # spine top at x1
    th = 23.1
    c = 24
    return [[(x0, 68 + c), (x0 + c * s, 68), (x1, 68), (x1, 88), (x0 + 24, 88), (x0 + 24, t0 + 24 * s),
             (x1, t1), (x1, 188 - c), (x1 - c * s, 188), (x0, 188), (x0, 168), (x1 - 24, 168),
             (x1 - 24, t1 + th - 24 * s), (x0, t0 + th)]]
    return [
        [(x0, 68), (x1, 68), (x1, 88), (x0, 88)],                 # top bar
        [(x0, 68), (x0 + 24, 68), (x0 + 24, t0 + th), (x0, t0 + th)],  # left vertical
        [(x0, t0), (x1, t1), (x1, t1 + th), (x0, t0 + th)],       # 30° spine
        [(x1 - 24, t1), (x1, t1), (x1, 188), (x1 - 24, 188)],     # right vertical
        [(x0, 168), (x1, 168), (x1, 188), (x0, 188)],             # bottom bar
    ]

def KS(x0=50, gap=12):
    return K(x0) + S(x0 + 72 + gap)

def scale(parts, k, cx=128, cy=128):
    return [[(cx + (x - cx) * k, cy + (y - cy) * k) for x, y in p] for p in parts]

def d_of(parts): return " ".join(poly(p) for p in parts)

# ---------- B: yellow tile, dark KS ----------
B_sym = (f'<rect width="256" height="256" rx="56" fill="{Y}"/>'
         f'<path fill="{D}" d="{d_of(scale(KS(), 0.86))}"/>')
save("b-symbol.svg", svg(B_sym))

# ---------- C: coin / 銀行印 seal ----------
def circle(cx, cy, r, cw=True):
    sw = 1 if cw else 0
    return (f"M{cx - r} {cy} A{r} {r} 0 1 {sw} {cx + r} {cy} A{r} {r} 0 1 {sw} {cx - r} {cy} Z")
ks_c = d_of(scale(KS(), 0.62))
C_sym = (f'<path fill="{Y}" fill-rule="evenodd" d="{circle(128,128,120)} {circle(128,128,106)} '
         f'{circle(128,128,98)}"/>'
         f'<path fill="{D}" d="{ks_c}"/>')
save("c-symbol.svg", svg(C_sym))

# ---------- lockups (exploration: live <text>, must be outlined later) ----------
FONT = "'Yu Gothic','YuGothic','Meiryo','Hiragino Sans',sans-serif"
def lockup(name, sym_body):
    body = (f'<g transform="translate(0,24) scale(0.8125)">{sym_body}</g>'
            f'<text x="244" y="168" font-family="{FONT}" font-weight="700" font-size="112" '
            f'fill="{D}" letter-spacing="-2">KS銀行</text>')
    save(name, svg(body, w=640))
lockup("a-lockup.svg", A_sym)
lockup("b-lockup.svg", B_sym)
lockup("c-lockup.svg", C_sym)
print("ok")
