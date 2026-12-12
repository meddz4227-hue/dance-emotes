#!/usr/bin/env python3
"""Draws the Ottoman textures and writes the item/model JSON files (needs Pillow)."""
import json, math, os
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/custom_gear')
N = 32
R2 = math.sqrt(2)

# material ramps: dark, mid, light, shine
MATS = {
    'wooden':    [(92,62,30),(143,101,52),(181,136,76),(214,174,110)],
    'stone':     [(72,72,76),(116,116,120),(152,152,156),(196,196,200)],
    'copper':    [(128,62,42),(190,102,68),(227,140,96),(255,190,150)],
    'iron':      [(112,120,132),(170,178,190),(212,218,228),(250,252,255)],
    'golden':    [(168,108,8),(228,170,24),(252,214,64),(255,248,170)],
    'diamond':   [(20,120,128),(44,190,186),(100,232,218),(206,255,246)],
    'netherite': [(34,28,34),(64,55,62),(96,84,92),(150,132,142)],
}
GOLD = [(132,88,10),(206,154,32),(248,206,78),(255,240,160)]
SILVER = [(110,118,130),(176,184,196),(222,228,236),(255,255,255)]
WOOD = [(58,32,18),(100,56,30),(136,80,42),(168,108,62)]
RED = [(108,12,20),(172,24,34),(214,44,50),(246,100,90)]
GREEN = [(10,70,48),(18,112,76),(36,150,104),(110,200,150)]
TURQ = (40,206,200); RUBY = (232,30,60); OUT = (30,18,14,255)

class Canvas:
    def __init__(self): self.px = {}
    def paint(self, test, ramp, shade=None):
        """test(u, v): u runs bottom-left -> top-right, v is positive toward bottom-right."""
        hit = set()
        for y in range(N):
            for x in range(N):
                X, Y = x + .5, y + .5
                u = (X + (N - Y)) / R2
                v = (X - (N - Y)) / R2
                if test(u, v): hit.add((x, y))
        for (x, y) in hit:
            up = (x, y-1) not in hit or (x-1, y) not in hit
            dn = (x, y+1) not in hit or (x+1, y) not in hit
            i = 2 if up and not dn else 0 if dn and not up else 1
            self.px[(x, y)] = ramp[i] + (255,)
        return hit
    def dot(self, u, v, color):
        X = (u + v) / R2; Y = N - (u - v) / R2
        self.px[(int(X), int(Y))] = color + (255,)
    def gem(self, u, v, color):
        self.dot(u, v, color)
        X = int((u + v) / R2); Y = int(N - (u - v) / R2)
        self.px[(X, Y-1)] = tuple(min(255, c+80) for c in color) + (255,)
    def image(self):
        img = Image.new('RGBA', (N, N))
        for (x, y), c in self.px.items():
            if 0 <= x < N and 0 <= y < N: img.putpixel((x, y), c)
        for y in range(N):
            for x in range(N):
                if (x, y) in self.px: continue
                if any((x+a, y+b) in self.px for a, b in ((1,0),(-1,0),(0,1),(0,-1))):
                    img.putpixel((x, y), OUT)
        return img

def rod(u0, u1, w, c=0.0): return lambda u, v: u0 <= u <= u1 and abs(v - c) <= w
def disc(cu, cv, r): return lambda u, v: (u-cu)**2 + (v-cv)**2 <= r*r
def diamond(cu, cv, a, b): return lambda u, v: abs(u-cu)/a + abs(v-cv)/b <= 1

def shaft(c, u0, u1, w=1.2):
    c.paint(rod(u0, u1, w), WOOD)
    for k in range(int(u0)+3, int(u0)+12, 3):      # red leather wrap
        c.paint(rod(k, k+1.3, w), RED)
    c.paint(rod(u0, u0+2, w+.7), GOLD)

def sword(m):
    """Kilij: curved blade with a wider false edge (yalman) and hooked grip."""
    c = Canvas(); ramp = MATS[m]
    def curve(u): return -((u - 14) / 24.0) ** 2 * 4.5
    def blade(u, v):
        if not 13 <= u <= 41: return False
        w = 1.9 if u < 30 else 3.1
        if u > 36: w = 3.1 * (41 - u) / 5 + .3
        return abs(v - curve(u)) <= w
    c.paint(blade, ramp)
    for u in range(16, 31, 2): c.dot(u, curve(u) - .2, GOLD[2] if m != 'golden' else WOOD[2])   # inlay
    def grip(u, v):
        bend = max(0, 8 - u) * .5
        return 4 <= u <= 11 and abs(v - bend) <= 1.6
    c.paint(grip, WOOD)
    for u in (6, 8.5): c.dot(u, max(0, 8-u)*.5, GOLD[2])
    c.paint(disc(4.3, 2.4, 2.0), GOLD)
    c.paint(lambda u, v: 11 <= u <= 13.4 and abs(v) <= 6, GOLD)
    c.paint(diamond(13.5, 0, 3.6, 2), GOLD)
    for s in (-6, 6): c.paint(disc(12.2, s, 1.5), GOLD)
    c.gem(12.2, 0, RUBY)
    return c

def axe(m):
    """Tabar: crescent blade, back spike and top finial."""
    c = Canvas(); ramp = MATS[m]
    shaft(c, 2, 39)
    moon = lambda u, v: (u-31)**2/90 + (v+3.5)**2/60 <= 1 and (u-31)**2 + (v-2.2)**2 >= 46 and v < -.5
    c.paint(moon, ramp)
    c.paint(lambda u, v: 29 <= u <= 33 and -4 <= v <= 0, ramp)
    c.paint(lambda u, v: 1 <= v <= 7 and abs(u-31) <= (7-v)*.45, ramp)
    c.paint(rod(28, 34, 1.8), GOLD)
    c.paint(diamond(40.5, 0, 3, 1.5), GOLD)
    c.gem(31, 0, TURQ)
    for u, v in ((27, -7), (31, -8.5), (35, -7)): c.dot(u, v, GOLD[2] if m != 'golden' else RED[2])
    return c

def pickaxe(m):
    c = Canvas(); ramp = MATS[m]
    shaft(c, 2, 37)
    def head(u, v):
        a = abs(v)
        if a > 13: return False
        mid = 35 - (v*v) / 24.0
        return abs(u - mid) <= 2.6 * (1 - a/14.0) + .35
    c.paint(head, ramp)
    c.paint(rod(32, 38, 2.1), GOLD)
    c.paint(diamond(39.5, 0, 3, 1.5), GOLD)
    for s in (-5.5, 5.5): c.dot(35 - s*s/24, s, GOLD[2] if m != 'golden' else RED[2])
    c.gem(35, 0, RUBY)
    return c

def shovel(m):
    """Tulip (lale) shaped blade."""
    c = Canvas(); ramp = MATS[m]
    shaft(c, 2, 28)
    c.paint(disc(32, 0, 5.6), ramp)
    c.paint(lambda u, v: 32 <= u <= 43 and abs(v) <= 5.6*(1-((u-32)/11)**2), ramp)
    for s in (-1, 1):
        c.paint(lambda u, v, s=s: 33 <= u <= 40 and abs(v - s*(3.6 + (u-33)*.18)) <= 1.2, ramp)
    for u in range(31, 40, 2): c.dot(u, 0, GOLD[2] if m != 'golden' else RED[2])
    c.paint(rod(25.5, 28.5, 2.2), GOLD)
    c.gem(27, 0, TURQ)
    return c

def hoe(m):
    """Crescent (hilal) blade."""
    c = Canvas(); ramp = MATS[m]
    shaft(c, 2, 37)
    moon = lambda u, v: disc(31, -6.5, 7.6)(u, v) and not disc(27.5, -6, 6.6)(u, v)
    c.paint(moon, ramp)
    c.paint(lambda u, v: 33 <= u <= 37 and -5 <= v <= 1, ramp)
    c.paint(rod(32.5, 37.5, 1.9), GOLD)
    c.paint(diamond(39.5, 0, 2.6, 1.4), GOLD)
    c.gem(35, 0, TURQ)
    return c

def spear(m):
    """Mizrak with a horsehair tassel (tug)."""
    c = Canvas(); ramp = MATS[m]
    c.paint(rod(1, 32, 1.0), WOOD)
    c.paint(rod(1, 3, 1.6), GOLD)
    for k in (9, 12): c.paint(rod(k, k+1.3, 1.0), GREEN)
    c.paint(lambda u, v: 22 <= u <= 30 and 0 <= v <= 1.5 + (30-u)*.75, RED)
    c.paint(lambda u, v: 24 <= u <= 30 and -(1.5 + (30-u)*.5) <= v <= 0, RED)
    c.paint(diamond(37.5, 0, 7, 3.3), ramp)
    for u in (34, 36, 38, 40): c.dot(u, 0, ramp[3])
    c.paint(disc(30.5, 0, 2.2), GOLD)
    c.gem(30.5, 0, TURQ)
    return c

def mace():
    """Gurz: fluted head."""
    c = Canvas(); ramp = [(70,76,92),(128,138,158),(184,194,212),(240,246,255)]
    shaft(c, 2, 28, 1.3)
    c.paint(disc(32, 0, 7.6), ramp)
    for a in (-5, 0, 5):
        c.paint(lambda u, v, a=a: disc(32, 0, 7.4)(u, v) and abs(v - a*math.sqrt(max(0, 1-((u-32)/8)**2))) <= .7, GOLD)
    c.paint(rod(23.5, 26, 2.6), GOLD)
    c.paint(diamond(41, 0, 3.2, 1.6), GOLD)
    c.gem(32, 0, RUBY)
    return c

def bow(pull):
    """Composite Ottoman bow; drawn in screen space. pull: None or 0..2."""
    c = Canvas()
    def stroke(points, r, color_ramp):
        hit = set()
        for (ax, ay), (bx, by) in zip(points, points[1:]):
            for i in range(41):
                px, py = ax+(bx-ax)*i/40, ay+(by-ay)*i/40
                for y in range(int(py-r-1), int(py+r+2)):
                    for x in range(int(px-r-1), int(px+r+2)):
                        if (x+.5-px)**2 + (y+.5-py)**2 <= r*r: hit.add((x, y))
        for (x, y) in hit:
            up = (x, y-1) not in hit or (x-1, y) not in hit
            c.px[(x, y)] = color_ramp[2 if up else 1] + (255,)
    def bez(p0, p1, p2, p3):
        out = []
        for i in range(25):
            t = i/24; s = 1-t
            out.append(tuple(s**3*p0[k] + 3*s*s*t*p1[k] + 3*s*t*t*p2[k] + t**3*p3[k] for k in (0, 1)))
        return out
    k = {None: 0, 0: .6, 1: 1.3, 2: 2.0}[pull]
    tipA = (25+k, 3+k*.4); tipB = (3+k*.4, 25+k)
    limbA = bez((9, 9), (11, 3), (20, 2), tipA)
    limbB = bez((9, 9), (3, 11), (2, 20), tipB)
    nock = None if pull is None else (16 + 3.2*pull + 1, 16 + 3.2*pull + 1)
    string = [tipB, tipA] if nock is None else [tipB, nock, tipA]
    stroke(string, .55, [(150,140,120),(232,224,200),(255,250,232)])
    stroke(limbA, 1.7, WOOD); stroke(limbB, 1.7, WOOD)
    stroke(limbA[6:9], 1.9, GOLD); stroke(limbB[6:9], 1.9, GOLD)
    stroke(limbA[14:16], 1.8, GREEN); stroke(limbB[14:16], 1.8, GREEN)
    stroke([tipA, (tipA[0]+3, tipA[1]-1.5)], 1.1, GOLD); stroke([tipB, (tipB[0]-1.5, tipB[1]+3)], 1.1, GOLD)
    stroke([(7.6, 10.4), (10.4, 7.6)], 2.1, RED)
    if nock:
        head = (nock[0]-17, nock[1]-17)
        stroke([nock, head], .7, [WOOD[1], WOOD[2], WOOD[3]])
        stroke([head, (head[0]+1.5, head[1]+1.5)], 1.6, SILVER)
        for d in (1.0, 3.0):
            b = (nock[0]-d, nock[1]-d)
            stroke([b, (b[0]+2.2, b[1])], .6, RED); stroke([b, (b[0], b[1]+2.2)], .6, RED)
    return c

def dump(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f: json.dump(data, f, indent=2); f.write('\n')

def tex(name, canvas):
    os.makedirs(f'{ROOT}/textures/item', exist_ok=True)
    canvas.image().save(f'{ROOT}/textures/item/{name}.png')

def model(name, parent, texture=None):
    dump(f'{ROOT}/models/item/{name}.json', {'parent': parent, 'textures': {'layer0': f'custom_gear:item/{texture or name}'}})

def ref(name): return {'type': 'minecraft:model', 'model': f'custom_gear:item/{name}'}

def item(name, mdl): dump(f'{ROOT}/items/{name}.json', {'model': mdl})

for m in MATS:
    for kind, draw in (('sword', sword), ('pickaxe', pickaxe), ('axe', axe), ('shovel', shovel), ('hoe', hoe)):
        n = f'{m}_{kind}'; tex(n, draw(m)); model(n, 'minecraft:item/handheld'); item(n, ref(n))
    n = f'{m}_spear'; tex(n, spear(m))
    model(n, 'minecraft:item/generated'); model(n + '_in_hand', 'minecraft:item/spear_in_hand', n)
    item(n, {'type': 'minecraft:select', 'property': 'minecraft:display_context',
             'cases': [{'when': ['gui', 'ground', 'fixed', 'on_shelf'], 'model': ref(n)}],
             'fallback': ref(n + '_in_hand')})

tex('mace', mace()); model('mace', 'minecraft:item/handheld_mace'); item('mace', ref('mace'))

for n, p in (('bow', None), ('bow_pulling_0', 0), ('bow_pulling_1', 1), ('bow_pulling_2', 2)):
    tex(n, bow(p)); model(n, 'minecraft:item/bow')
item('bow', {'type': 'minecraft:condition', 'property': 'minecraft:using_item', 'on_false': ref('bow'),
    'on_true': {'type': 'minecraft:range_dispatch', 'property': 'minecraft:use_duration', 'scale': 0.05,
        'fallback': ref('bow_pulling_0'), 'entries': [
            {'threshold': 0.65, 'model': ref('bow_pulling_1')}, {'threshold': 0.9, 'model': ref('bow_pulling_2')}]}})

# mod icon + preview sheet
Image.open(f'{ROOT}/textures/item/diamond_sword.png').resize((128, 128), Image.NEAREST).save(f'{ROOT}/icon.png')
names = [f'{m}_{k}' for m in MATS for k in ('sword','axe','pickaxe','shovel','hoe','spear')]
names += ['mace','bow','bow_pulling_0','bow_pulling_1','bow_pulling_2']
S = 4; cell = N*S + 8
sheet = Image.new('RGBA', (cell*6, cell*math.ceil(len(names)/6)), (139,139,139,255))
for i, n in enumerate(names):
    im = Image.open(f'{ROOT}/textures/item/{n}.png').resize((N*S, N*S), Image.NEAREST)
    sheet.alpha_composite(im, (i%6*cell+4, i//6*cell+4))
sheet.save(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'preview.png'))
