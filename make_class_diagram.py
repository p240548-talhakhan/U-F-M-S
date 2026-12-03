#!/usr/bin/env python3
"""Generates the UML class diagrams of UFMS from the REAL Java source (so diagram == code).
Run:  python3 docs/make_class_diagram.py      (needs Graphviz 'dot')
Relationships drawn: inheritance / interface realization (extends, implements), associations
(fields whose type is a project class; MainFrame's panels as composition) and creation
dependencies (a project class instantiated with 'new' inside another class)."""
import os, re, subprocess, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "src")
PKGS = ["model", "repository", "service", "ui", "main"]
COLORS = {"model": "#EEEEEE", "repository": "#E2F0D9", "service": "#FCE9D2", "ui": "#DDEBF7", "main": "#FFF2CC"}

classes = {}
for pkg in PKGS:
    for fn in sorted(os.listdir(os.path.join(SRC, pkg))):
        if not fn.endswith(".java"): continue
        text = open(os.path.join(SRC, pkg, fn)).read()
        name = fn[:-5]
        decl = re.search(r"public\s+(abstract\s+)?(final\s+)?(class|interface)\s+" + name + r"(?:\s+extends\s+([\w, ]+?))?(?:\s+implements\s+([\w, ]+?))?\s*\{", text) \
            or re.search(r"(abstract\s+)?(final\s+)?(class|interface)\s+" + name + r"(?:\s+extends\s+([\w, ]+?))?(?:\s+implements\s+([\w, ]+?))?\s*\{", text)
        if not decl: sys.exit("cannot parse " + fn)
        abstract, _, kind, ext, impl = decl.groups()
        c = dict(name=name, pkg=pkg, kind="interface" if kind == "interface" else ("abstract" if abstract else "class"),
                 extends=[x.strip() for x in (ext or "").split(",") if x.strip()],
                 implements=[x.strip() for x in (impl or "").split(",") if x.strip()], fields=[], methods=[], text=text)
        body = text[decl.end():]
        # join multi-line member declarations (parameters or 'throws' continued on the next line)
        merged, buf = [], None
        for line in body.split("\n"):
            if buf is not None:
                buf += " " + line.strip()
                if "{" in line or ";" in line: merged.append(buf); buf = None
                continue
            if re.match(r"^    (public|protected|private)\b", line) and "{" not in line and ";" not in line:
                buf = line; continue
            merged.append(line)
        body = "\n".join(merged)
        # class-level members have exactly 4 spaces of indentation in this code base
        for line in body.split("\n"):
            m = re.match(r"^    (private|protected|public)\s+(static\s+)?(final\s+)?([\w<>\[\], ?]+?)\s+(\w+)\s*(=[^;]*)?;\s*(//.*)?$", line)
            if m and "(" not in line.split("=")[0]:
                vis = {"private": "-", "protected": "#", "public": "+"}[m.group(1)]
                c["fields"].append((vis, m.group(5), m.group(4).strip()))
                continue
            m = re.match(r"^    (public|protected|private)\s+(abstract\s+)?(static\s+)?(?:([\w<>\[\], ?]+?)\s+)?(\w+)\((.*?)\)\s*(throws [\w, ]+)?\s*[{;]", line) \
                or (c["kind"] == "interface" and re.match(r"^    ()()()(?=\S)([\w<>\[\], ?]+?)\s+(\w+)\((.*?)\)\s*(throws [\w, ]+)?\s*;", line))
            if m and m.group(5) not in ("if", "for", "while", "return"):
                ret = m.group(4)
                params = re.sub(r"\s+", " ", m.group(6))
                params = ", ".join(p.strip().split(" ")[-1] + ": " + " ".join(p.strip().split(" ")[:-1]) for p in params.split(",") if p.strip())
                c["methods"].append(({"protected": "#", "private": "-"}.get(m.group(1), "+"), m.group(5), params, ret, bool(m.group(2))))
        classes[name] = c
names = set(classes)

def base(t): return re.sub(r"[<>\[\]]", " ", t).split()
def referenced(t): return [x for x in base(t) if x in names]

edges = []   # (from, to, kind, label)
for c in classes.values():
    for e in c["extends"]:
        if e in names: edges.append((c["name"], e, "extends", ""))
    for i in c["implements"]:
        if i in names: edges.append((c["name"], i, "implements", ""))
    for vis, fname, ftype in c["fields"]:
        for r in referenced(ftype):
            if r != c["name"]:
                kind = "composition" if (c["name"] == "MainFrame" and classes[r]["pkg"] == "ui" and r.endswith("Panel")) else "assoc"
                edges.append((c["name"], r, kind, fname))
    for other in names:
        if other != c["name"] and re.search(r"\bnew\s+" + other + r"\s*\(", c["text"]):
            edges.append((c["name"], other, "create", ""))
# an association already drawn is not repeated as a creation dependency; MainFrame creates its panels (composition)
have = {(a, b) for a, b, k, l in edges if k in ("assoc", "composition", "extends", "implements")}
edges = [e for e in edges if not (e[2] == "create" and ((e[0], e[1]) in have))]

edges = [e for e in edges if not (e[1] == "ValidationException" and e[2] == "create")]   # thrown, not a structural relation

def esc(s): return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

def node(c, detail):
    stereo = {"interface": "&laquo;interface&raquo;", "abstract": "&laquo;abstract&raquo;"}.get(c["kind"], "")
    title = ("<I>" + c["name"] + "</I>") if c["kind"] in ("abstract", "interface") else c["name"]
    rows = ['<TR><TD BGCOLOR="%s" ALIGN="CENTER">%s<B>%s</B></TD></TR>' % (COLORS[c["pkg"]], (stereo + "<BR/>") if stereo else "", title)]
    if detail:
        simple = lambda m: re.match(r"^(get|set|is)[A-Z]", m[1]) and c["pkg"] == "model" and m[1] not in ("getPermittedActions", "getRoleName", "getDetails")
        fl = "".join('<BR ALIGN="LEFT"/>' + esc("%s %s: %s" % f) for f in c["fields"])
        rows.append('<TR><TD ALIGN="LEFT" BALIGN="LEFT">%s</TD></TR>' % (fl[len('<BR ALIGN="LEFT"/>'):] + '<BR ALIGN="LEFT"/>' if fl else " "))
        ml = []
        hidden = 0
        for m in c["methods"]:
            if simple(m): hidden += 1; continue
            ptypes = ", ".join(p.split(": ", 1)[1] for p in m[2].split(", ") if ": " in p)   # types only: keeps boxes narrow
            sig = "%s %s(%s)%s" % (m[0], m[1], ptypes, (": " + m[3]) if m[3] else "")
            ml.append(("<I>" + esc(sig) + "</I>") if m[4] else esc(sig))
        if hidden: ml.append("+ %d getters / setters" % hidden)
        rows.append('<TR><TD ALIGN="LEFT" BALIGN="LEFT">%s</TD></TR>' % ("<BR ALIGN=\"LEFT\"/>".join(ml) + ('<BR ALIGN="LEFT"/>' if ml else " ")))
    return '"%s" [shape=plain, label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="3">%s</TABLE>>];' % (c["name"], "".join(rows))

def edge(a, b, kind, label):
    lab = ('label="%s", fontsize=9, ' % label) if label else ""
    if kind == "extends":    return '"%s" -> "%s" [arrowhead=empty, %s];' % (a, b, lab)
    if kind == "implements": return '"%s" -> "%s" [arrowhead=empty, style=dashed, %s];' % (a, b, lab)
    if kind == "composition":return '"%s" -> "%s" [arrowtail=diamond, dir=both, arrowhead=none, %s];' % (a, b, lab)
    if kind == "create":     return '"%s" -> "%s" [style=dashed, arrowhead=open, color="#777777", label="«create»", fontsize=8, fontcolor="#777777"];' % (a, b)
    return '"%s" -> "%s" [arrowhead=open, %s];' % (a, b, lab)

def render(title, pkgs, detail, out, rankdir="LR", nodesep="0.3", ranksep="0.8", drop=lambda e: False, stubs=True, stub_pkgs=None, dpi=130):
    sel = [c for c in classes.values() if c["pkg"] in pkgs]
    sn = {c["name"] for c in sel}
    shown = [e for e in edges if not drop(e)]
    stub_names = set()
    if stubs:
        for a, b, k, l in shown:
            if a in sn and b not in sn and (stub_pkgs is None or classes[b]["pkg"] in stub_pkgs): stub_names.add(b)
            if b in sn and a not in sn and (stub_pkgs is None or classes[a]["pkg"] in stub_pkgs): stub_names.add(a)
    g = ['digraph G {', 'rankdir=%s; nodesep=%s; ranksep=%s; fontname="Helvetica"; labelloc=t; fontsize=20; label="%s";' % (rankdir, nodesep, ranksep, title),
         'node [fontname="Helvetica", fontsize=%d]; edge [fontname="Helvetica", fontsize=9];' % (10 if detail else 12), 'splines=true; pad=0.3;']
    g += [node(c, detail) for c in sel]
    for n in sorted(stub_names):
        c = classes[n]
        g.append('"%s" [shape=box, style="dashed,filled", fillcolor="%s", fontsize=10, label=<%s<BR/><FONT POINT-SIZE="8">(package %s)</FONT>>];' % (
            n, COLORS[c["pkg"]], ("<I>" + n + "</I>") if c["kind"] != "class" else n, c["pkg"]))
    allowed = sn | stub_names
    for a, b, k, l in shown:
        if a in allowed and b in allowed and (a in sn or b in sn):
            g.append(edge(a, b, k, l))
    legend = "".join('<TD BGCOLOR="%s">%s</TD>' % (COLORS[p], p) for p in PKGS)
    g.append('legend [shape=plain, label=<<TABLE BORDER="0" CELLBORDER="1" CELLSPACING="0"><TR><TD>Legend (package colour):</TD>%s</TR></TABLE>>];' % legend)
    g.append("}")
    dot = os.path.join(ROOT, "docs", out + ".dot")
    open(dot, "w").write("\n".join(g))
    subprocess.check_call(["dot", "-Tpng", "-Gdpi=%d" % dpi, dot, "-o", os.path.join(ROOT, "docs", out + ".png")])
    subprocess.check_call(["dot", "-Tsvg", dot, "-o", os.path.join(ROOT, "docs", out + ".svg")])
    os.remove(dot)
    print("wrote", out, len(sel), "classes + %d stubs" % len(stub_names))

no_create_main = lambda e: e[2] == "create" and e[0] in ("Main", "SampleData")
render("UFMS final class diagram - overview", PKGS, False, "class_diagram_overview", nodesep="0.2", ranksep="0.9", dpi=200,
       drop=lambda e: (e[2] == "create" and not (e[0] == "Main" and e[1] in ("MainFrame", "FleetService", "FuelRequestService", "FuelIssueService", "FuelRecordService", "VerificationService")))
       or (e[0] in ("DashboardPanel","VehiclePanel","FuelRequestPanel","FuelRecordsPanel") and e[1] == "User"))
render("Fig A: package model", ["model"], True, "class_diagram_model", rankdir="TB", nodesep="0.3", ranksep="0.8", stub_pkgs=[], dpi=170, drop=no_create_main)
render("Fig B: package repository", ["repository"], True, "class_diagram_repository", rankdir="LR", nodesep="0.25", ranksep="0.9", stub_pkgs=["model"], dpi=170, drop=no_create_main)
render("Fig C: package service", ["service"], True, "class_diagram_service", rankdir="LR", nodesep="0.25", ranksep="0.9", stub_pkgs=["repository", "model"], dpi=170, drop=no_create_main)
render("Fig D: packages ui and main", ["ui", "main"], False, "class_diagram_ui", nodesep="0.25", ranksep="1.0", stub_pkgs=["service", "model"], dpi=170, drop=lambda e: e[2] == "create" and e[0] == "Main" and False)
# machine-readable list of relationships for the report
with open(os.path.join(ROOT, "docs", "class_relationships.txt"), "w") as f:
    for a, b, k, l in sorted(edges):
        f.write("%-12s %-26s -> %-26s %s\n" % (k, a, b, l))
