#!/usr/bin/env python3
"""Generates original, copyright-free SVG posters (400x600) and banners (1600x600) for the seed movies.
Run:  python3 scripts/generate_posters.py   (output: src/assets/posters, src/assets/banners)"""
import os, random

MOVIES = [  # file, title lines, tagline, c1, c2, c3, motif
    ("pushpa-2",       ["PUSHPA", "THE RULE"],  "Fire never bows",       "#3a0a0a", "#c0392b", "#f5a623", "hills"),
    ("kalki-2898-ad",  ["KALKI", "2898 AD"],    "The future awakens",    "#0b0b2e", "#6c3bd1", "#27e1d6", "rings"),
    ("devara",         ["DEVARA"],              "Ruler of the coast",    "#04121f", "#0b5f8a", "#5fd0e8", "waves"),
    ("salaar",         ["SALAAR"],              "Ceasefire is over",     "#0a0a0a", "#7a1f0f", "#ff7a1a", "slashes"),
    ("hit-3",          ["HIT", "THREE"],        "Every clue bleeds",     "#06101c", "#123e6b", "#e8f1ff", "target"),
    ("tandel",         ["TANDEL"],              "Love against the tide", "#2a0f2e", "#d9534f", "#ffd27a", "sunset"),
    ("og",             ["OG"],                  "Origin of gangsters",   "#050505", "#5b4300", "#f5c518", "city"),
    ("kingdom",        ["KINGDOM"],             "One crown. One war.",   "#1b0508", "#7d1128", "#f0c36a", "castle"),
    ("placeholder",    ["COMING", "SOON"],      "Poster not available",  "#101828", "#27364f", "#7d93b8", "rings"),
]

def motif(kind, w, h, c1, c2, c3, rnd):
    s = []
    cx, cy = w * (0.72 if w > h else 0.5), h * 0.36
    if kind == "hills":
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.17}" fill="{c3}" opacity=".9"/>')
        for i, (k, o) in enumerate([(0.62, .55), (0.72, .8), (0.82, 1)]):
            pts = [f"0,{h}"]
            x = 0
            while x <= w + 40:
                pts.append(f"{x},{h*k + rnd.randint(-40,40) - i*8}"); x += w / 7
            pts.append(f"{w},{h}")
            s.append(f'<polygon points="{" ".join(pts)}" fill="{c1}" opacity="{o}"/>')
    elif kind == "rings":
        for i in range(7):
            s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*(0.06+i*0.045)}" fill="none" stroke="{c3}" stroke-width="{2 if i%2 else 4}" opacity="{0.9-i*0.1}"/>')
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.05}" fill="{c3}"/>')
        for i in range(14):
            bw, bh = w / 14, h * (0.08 + rnd.random() * 0.22)
            s.append(f'<rect x="{i*bw}" y="{h-bh}" width="{bw-3}" height="{bh}" fill="{c1}"/>')
    elif kind == "waves":
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.12}" fill="{c3}" opacity=".85"/>')
        for i in range(6):
            y = h * (0.55 + i * 0.075)
            s.append(f'<path d="M0,{y} Q{w*0.25},{y-28} {w*0.5},{y} T{w},{y} V{h} H0Z" fill="{c2 if i%2 else c1}" opacity="{0.55+i*0.08}"/>')
    elif kind == "slashes":
        for i in range(9):
            x = rnd.randint(0, int(w)); L = h * (0.5 + rnd.random() * 0.4)
            s.append(f'<line x1="{x}" y1="0" x2="{x-L*0.5}" y2="{L}" stroke="{c3 if i%3==0 else c2}" stroke-width="{rnd.randint(4,16)}" opacity="{0.35+rnd.random()*0.5}"/>')
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.14}" fill="none" stroke="{c3}" stroke-width="6"/>')
    elif kind == "target":
        for i in range(5):
            s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*(0.05+i*0.05)}" fill="none" stroke="{c3}" stroke-width="2" opacity="{0.9-i*0.15}"/>')
        s.append(f'<line x1="{cx-h*0.3}" y1="{cy}" x2="{cx+h*0.3}" y2="{cy}" stroke="{c3}" stroke-width="2"/>')
        s.append(f'<line x1="{cx}" y1="{cy-h*0.3}" x2="{cx}" y2="{cy+h*0.3}" stroke="{c3}" stroke-width="2"/>')
    elif kind == "sunset":
        s.append(f'<circle cx="{cx}" cy="{h*0.5}" r="{h*0.2}" fill="{c3}" opacity=".95"/>')
        for i in range(5):
            y = h * (0.6 + i * 0.07)
            s.append(f'<path d="M0,{y} Q{w*0.25},{y-20} {w*0.5},{y} T{w},{y} V{h} H0Z" fill="{c1}" opacity="{0.45+i*0.12}"/>')
        bx = cx - w*0.08
        s.append(f'<polygon points="{bx},{h*0.62} {bx+w*0.16},{h*0.62} {bx+w*0.12},{h*0.67} {bx+w*0.04},{h*0.67}" fill="#120a14"/>')
        s.append(f'<polygon points="{bx+w*0.08},{h*0.62} {bx+w*0.08},{h*0.5} {bx+w*0.14},{h*0.62}" fill="#120a14"/>')
    elif kind == "city":
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.15}" fill="none" stroke="{c3}" stroke-width="3"/>')
        x = 0
        while x < w:
            bw = rnd.randint(int(w*0.04), int(w*0.09)); bh = h * (0.18 + rnd.random() * 0.38)
            s.append(f'<rect x="{x}" y="{h-bh}" width="{bw-3}" height="{bh}" fill="#0a0a0a" stroke="{c3}" stroke-width="1" opacity=".95"/>')
            x += bw
    elif kind == "castle":
        s.append(f'<circle cx="{cx}" cy="{cy}" r="{h*0.16}" fill="{c3}" opacity=".85"/>')
        base = h * 0.78; cw = w * (0.5 if w < h else 0.25); x0 = cx - cw / 2
        s.append(f'<rect x="{x0}" y="{base-h*0.12}" width="{cw}" height="{h*0.12+ (h-base)}" fill="#12050a"/>')
        for i in range(3):
            tx = x0 + i * cw / 2.6
            s.append(f'<rect x="{tx}" y="{base-h*0.27}" width="{cw*0.22}" height="{h*0.27+(h-base)}" fill="#12050a"/>')
            s.append(f'<polygon points="{tx-4},{base-h*0.27} {tx+cw*0.11},{base-h*0.36} {tx+cw*0.22+4},{base-h*0.27}" fill="#12050a"/>')
    return "\n".join(s)

def build(w, h, title, tag, c1, c2, c3, kind, banner=False, seed=1):
    rnd = random.Random(seed)
    fs = (86 if banner else 58) if len(title[0]) <= 7 else (70 if banner else 46)
    x = 90 if banner else w / 2
    anchor = "start" if banner else "middle"
    ty = h * (0.42 if banner else 0.60)
    texts = "\n".join(
        f'<text x="{x}" y="{ty + i*fs*1.05}" text-anchor="{anchor}" font-family="\'Arial Black\',Impact,sans-serif" font-size="{fs}" font-weight="900" '
        f'fill="#fff" stroke="{c1}" stroke-width="3" paint-order="stroke" letter-spacing="2">{t}</text>' for i, t in enumerate(title))
    tag_y = ty + len(title) * fs * 1.05 + 14
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}">
<defs><linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="{c1}"/><stop offset=".55" stop-color="{c2}"/><stop offset="1" stop-color="{c1}"/></linearGradient>
<linearGradient id="fade" x1="0" y1="0" x2="0" y2="1"><stop offset=".45" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".78"/></linearGradient></defs>
<rect width="{w}" height="{h}" fill="url(#bg)"/>
{motif(kind, w, h, c1, c2, c3, rnd)}
<rect width="{w}" height="{h}" fill="url(#fade)"/>
<text x="{x}" y="{36 if not banner else 60}" text-anchor="{anchor}" font-family="Arial,sans-serif" font-size="{13 if not banner else 18}" letter-spacing="6" fill="{c3}">TELUGU CINEMA</text>
{texts}
<text x="{x}" y="{tag_y}" text-anchor="{anchor}" font-family="Arial,sans-serif" font-size="{16 if not banner else 26}" fill="{c3}" font-style="italic">{tag}</text>
<text x="{x}" y="{h-18 if not banner else h-30}" text-anchor="{anchor}" font-family="Arial,sans-serif" font-size="{11 if not banner else 16}" letter-spacing="5" fill="#ffffffcc">NOW SHOWING  •  BOOK TICKETS</text>
</svg>'''

root = os.path.join(os.path.dirname(__file__), "..", "src", "assets")
for i, (f, title, tag, c1, c2, c3, kind) in enumerate(MOVIES):
    open(os.path.join(root, "posters", f + ".svg"), "w", encoding="utf-8").write(build(400, 600, title, tag, c1, c2, c3, kind, False, i + 1))
    if f != "placeholder":
        open(os.path.join(root, "banners", f + ".svg"), "w", encoding="utf-8").write(build(1600, 600, title, tag, c1, c2, c3, kind, True, i + 11))
print("generated", len(MOVIES), "posters and", len(MOVIES) - 1, "banners")
