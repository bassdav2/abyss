#!/usr/bin/env python3
"""Prüfwerkzeug für den Umbau: Bytecode-Vergleich, Gradle-Läufe, Grössenmessung.

Aufruf (aus der Projektwurzel):
  tools/pruefen.py bytecode [--name] [--alle] [VORHER [NACHHER]]
      Vergleicht den Bytecode zweier Stände. Vorgabe: VORHER=HEAD, NACHHER=Arbeitsbaum.
      Gleich heisst: jede Methode hat dieselben Anweisungen; neu dürfen nur
      Übersetzungszeit-Konstanten (static final mit ConstantValue) und reine
      Konstantenhalter sein. --name erlaubt umbenannte private Mitglieder,
      --alle nimmt src/qa und src/test dazu. Pflicht für die Commit-Arten konst, name, doku.
  tools/pruefen.py schnell      test, checkJavaFormat, goldenMaster (ohne clean, javadoc und Zeittest;
                                darf neben anderen Läufen auf derselben Maschine laufen)
  tools/pruefen.py voll         clean test checkJavaFormat javadoc goldenMaster
  tools/pruefen.py masse [PFAD...]   Dateien über 300 und Methoden über 40 Zeilen; was eine Methode
                                     ist, bestimmt tools/kennzahlen.py (Köpfe von Records, Aufzählungen
                                     und Klassen sind keine), die Länge zählt den Kopf mit

Nur Standardbibliothek. Das JDK kommt aus ABYSS_JDK oder dem Homebrew-Pfad von OpenJDK 25.
"""
import glob
import os
import platform
import re
import shutil
import subprocess
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JDK = os.environ.get("ABYSS_JDK", "/opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home")
GRADLE_CACHE = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1")
GRADLE_JDK = "-Porg.gradle.java.installations.paths=" + JDK
MAX_FILE_LINES = 300
MAX_METHOD_LINES = 40

# --------------------------------------------------------------------------------------------
# Bytecode lesen und vergleichen
# --------------------------------------------------------------------------------------------

BRANCH = re.compile(r"^(if\w+|goto|goto_w|jsr|jsr_w)$")
INSN = re.compile(r"^\s+(\d+): (\w+)\s*(.*)$")
SWITCH_ROW = re.compile(r"^\s+(-?\d+|default): (\d+)$")
MEMBER = re.compile(r"^  \S.*;$")
SKIP_SECTIONS = ("LineNumberTable:", "LocalVariableTable:", "LocalVariableTypeTable:", "StackMapTable:")


def javap(class_dir):
    files = []
    for d, _, fs in os.walk(class_dir):
        files += [os.path.join(d, f) for f in fs if f.endswith(".class")]
    files.sort()
    out = []
    for i in range(0, len(files), 400):
        r = subprocess.run([JDK + "/bin/javap", "-J-Duser.language=en", "-c", "-p", "-v"] + files[i:i + 400],
                           capture_output=True, text=True)
        if r.returncode:
            raise SystemExit("javap: " + r.stderr[:500])
        out.append(r.stdout)
    return "".join(out)


class Methode:
    def __init__(self, kopf):
        self.kopf, self.desc, self.flags, self.roh, self.tabelle, self.throws = kopf, "", "", [], [], ""
        self.lokale = {}  # Slot -> (Name, Signatur), aus LocalVariableTable (nur fuer die Verschiebe-Pruefung)
        self.konst = None


class Klasse:
    def __init__(self):
        self.name, self.kopf, self.flags, self.felder, self.methoden, self.bootstrap = "", "", "", {}, {}, []
        self.reihenfolge = []  # Mitglieder in Deklarationsfolge: ("F"|"M", name, desc)


def parse(text):
    klassen = {}
    for chunk in text.split("Classfile ")[1:]:
        k = parse_klasse(chunk.split("\n"))
        klassen[k.name] = k
    return klassen


def parse_klasse(lines):
    k = Klasse()
    i = 1
    while not lines[i].startswith("{") and not lines[i].startswith("Constant pool:"):
        s = lines[i]
        if not s.startswith(" "):
            k.kopf = s.strip()
        elif s.startswith("  flags:"):
            k.flags = s.split(")", 1)[1].strip()
        elif s.startswith("  this_class:"):
            k.name = s.split("//")[1].strip()
        i += 1
    while lines[i] != "{":
        i += 1
    i += 1
    cur, section = None, None
    while i < len(lines) and lines[i] != "}":
        s = lines[i]
        if MEMBER.match(s):
            cur = Methode(s.strip())
            section = None
        elif cur is not None and s.startswith("    ") and not s.startswith("     "):
            t = s.strip()
            section = t.split(":")[0]
            if t.startswith("descriptor:"):
                cur.desc = t.split(": ", 1)[1]
                name = member_name(cur.kopf)
                if cur.desc.startswith("("):
                    k.methoden[(name, cur.desc)] = cur
                    k.reihenfolge.append(("M", name, cur.desc))
                else:
                    k.felder[(name, cur.desc)] = cur
                    k.reihenfolge.append(("F", name, cur.desc))
            elif t.startswith("flags:"):
                cur.flags = t.split(")", 1)[1].strip()
            elif t.startswith("ConstantValue:"):
                cur.konst = t.split(": ", 1)[1]
        elif cur is not None and section == "Code":
            t = s.strip()
            if t in SKIP_SECTIONS or t.startswith("StackMapTable:"):
                section = "Skip:" + t.split(":")[0]
            else:
                cur.roh.append(s)
        elif cur is not None and section == "Skip:LocalVariableTable":
            p = s.split()
            if len(p) == 5 and p[0].isdigit():
                cur.lokale.setdefault(int(p[2]), (p[3], p[4]))
            elif s.strip() in SKIP_SECTIONS:
                section = "Skip:" + s.strip().split(":")[0]
        elif cur is not None and section and section.startswith("Skip") and s.strip() in SKIP_SECTIONS:
            section = "Skip:" + s.strip().split(":")[0]
        elif cur is not None and section == "Exceptions" and s.strip().startswith("throws"):
            cur.throws = s.strip()
        i += 1
    while i < len(lines) and not lines[i].startswith("BootstrapMethods:"):
        i += 1
    i += 1
    while i < len(lines) and lines[i].startswith("  "):
        s = lines[i]
        if re.match(r"^  \d+: ", s):
            k.bootstrap.append(re.sub(r"#\d+ ", "", s.split(": ", 1)[1]))
        elif s.startswith("      "):
            k.bootstrap[-1] += " | " + re.sub(r"^#\d+ ", "", s.strip())
        i += 1
    return k


def member_name(kopf):
    head = kopf.split(" = ")[0].split("(")[0].rstrip(";")
    head = re.sub(r"<[^<>]*(<[^<>]*>[^<>]*)*>", "", head)
    return head.split()[-1].split(".")[-1] if head.split() else "?"


def anweisungen(k, m):
    """Normalisierte Anweisungen einer Methode: (Opcode, Operand) mit Ordnungszahlen statt Offsets."""
    rows, table, in_table, sw = [], [], False, None
    for s in m.roh:
        t = s.strip()
        if t.startswith("stack="):
            continue
        if t == "Exception table:":
            in_table = True
            continue
        if in_table:
            p = t.split()
            if p and p[0].isdigit():
                table.append(p)
            continue
        if sw is not None:
            r = SWITCH_ROW.match(s)
            if r:
                sw[2].append((r.group(1), int(r.group(2))))
                continue
            if t == "}":
                sw = None
                continue
        g = INSN.match(s)
        if not g:
            continue
        off, op, rest = int(g.group(1)), g.group(2), g.group(3)
        if op in ("tableswitch", "lookupswitch"):
            sw = [off, op, []]
            rows.append(sw)
        else:
            rows.append([off, op, rest])
    ordinal = {r[0]: n for n, r in enumerate(rows)}
    out = []
    for off, op, rest in rows:
        if isinstance(rest, list):
            out.append((op, " ".join("%s>@%d" % (key, ordinal[t]) for key, t in rest)))
        elif BRANCH.match(op):
            out.append((op.replace("_w", ""), "@%d" % ordinal[int(rest.split()[0])]))
        else:
            out.append((("ldc" if op == "ldc_w" else op), operand(k, rest)))
    exc = [("@%d" % ordinal[int(a)], "@%d" % ordinal.get(int(b), len(rows)), "@%d" % ordinal[int(c)], " ".join(d)) for a, b, c, *d in table]
    return out, exc


def operand(k, rest):
    if "//" in rest:
        head, comment = rest.split("//", 1)
        comment = comment.strip()
        extra = re.sub(r"#\d+,?", "", head).strip()
        if comment.startswith("InvokeDynamic #"):
            n, tail = comment[len("InvokeDynamic #"):].split(":", 1)
            comment = "InvokeDynamic {%s}:%s" % (k.bootstrap[int(n)], tail)
        else:
            comment = qualify(k.name, comment)
        return (comment + " " + extra).strip()
    return rest.strip()


def qualify(owner, comment):
    kind, _, ref = comment.partition(" ")
    if kind in ("Field", "Method", "InterfaceMethod") and ":" in ref:
        name, desc = ref.split(":", 1)
        if "." not in name:
            return "%s %s.%s:%s" % (kind, owner, name, desc)
    return comment


def konstantenhalter(k):
    """Neue Klasse, die nur Uebersetzungszeit-Konstanten und den Standardkonstruktor enthaelt."""
    if not k.felder or any(f.konst is None for f in k.felder.values()):
        return False
    eigen = k.name.split("/")[-1]
    return len(k.methoden) == 1 and all(name == eigen and desc == "()V" for name, desc in k.methoden)


def vergleiche(vor, nach, umbenennen=False):
    """Liefert Liste von Abweichungen; leer = bytecodegleich (neue Konstantenfelder ignoriert)."""
    diffs = []
    for name in sorted(set(vor) | set(nach)):
        a, b = vor.get(name), nach.get(name)
        if a is None:
            if not konstantenhalter(b):
                diffs.append("%s: neue Klasse (kein reiner Konstantenhalter)" % name)
            continue
        if b is None:
            diffs.append("%s: Klasse fehlt nachher" % name)
            continue
        karte = umbenennung(a, b) if umbenennen else {}
        diffs += vergleiche_klasse(a, b, karte)
    return diffs


def umbenennung(a, b):
    """Positionsweise Zuordnung umbenannter privater Mitglieder: (art, alt, desc) -> neu."""
    alt = [x for x in a.reihenfolge if (x[1], x[2]) not in (b.felder if x[0] == "F" else b.methoden)]
    neu = [x for x in b.reihenfolge if (x[1], x[2]) not in (a.felder if x[0] == "F" else a.methoden)]
    karte = {}
    for x, y in zip(alt, neu):
        ma = (a.felder if x[0] == "F" else a.methoden)[(x[1], x[2])]
        if x[0] == y[0] and x[2] == y[2] and "ACC_PRIVATE" in ma.flags and len(alt) == len(neu):
            karte[(x[0], x[1], x[2])] = y[1]
    return karte


def vergleiche_klasse(a, b, karte):
    diffs = []
    ren = lambda art, n, d: karte.get((art, n, d), n)
    if (a.kopf, a.flags) != (b.kopf, b.flags):
        diffs.append("%s: Klassenkopf %r -> %r" % (a.name, a.kopf, b.kopf))
    fa = {(ren("F", n, d), d): f for (n, d), f in a.felder.items()}
    for key, f in fa.items():
        g = b.felder.get(key)
        if g is None:
            diffs.append("%s: Feld %s %s fehlt nachher" % (a.name, key[0], key[1]))
        elif (f.flags, f.konst) != (g.flags, g.konst):
            diffs.append("%s: Feld %s geaendert (%s %s -> %s %s)" % (a.name, key[0], f.flags, f.konst, g.flags, g.konst))
    for key, g in b.felder.items():
        if key not in fa and g.konst is None:
            diffs.append("%s: neues Feld %s %s ist keine Uebersetzungszeit-Konstante" % (a.name, key[0], key[1]))
    ma = {(ren("M", n, d), d): m for (n, d), m in a.methoden.items()}
    for key in sorted(set(ma) | set(b.methoden)):
        m, n = ma.get(key), b.methoden.get(key)
        if m is None or n is None:
            diffs.append("%s: Methode %s%s %s" % (a.name, key[0], key[1], "neu" if m is None else "fehlt nachher"))
            continue
        ia, ib = anweisungen(a, m), anweisungen(b, n)
        if karte:
            ia = umschreiben(ia, a.name, karte)
        if (m.flags, m.throws) != (n.flags, n.throws):
            diffs.append("%s.%s%s: Kopf geaendert" % (a.name, key[0], key[1]))
        if ia != ib:
            diffs.append("%s.%s%s: %s" % (a.name, key[0], key[1], erste_abweichung(ia[0], ib[0])))
    return diffs


def umschreiben(ia, owner, karte):
    def f(text):
        for (art, alt, desc), neu in karte.items():
            kind = "Field " if art == "F" else "Method "
            text = text.replace("%s%s.%s:%s" % (kind, owner, alt, desc), "%s%s.%s:%s" % (kind, owner, neu, desc))
            text = text.replace("%s.%s:%s" % (owner, alt, desc), "%s.%s:%s" % (owner, neu, desc))
        return text
    return [(op, f(x)) for op, x in ia[0]], ia[1]


def erste_abweichung(x, y):
    for n, (p, q) in enumerate(zip(x, y)):
        if p != q:
            return "Anweisung %d: %s  ->  %s" % (n, " ".join(p), " ".join(q))
    return "Laenge %d -> %d" % (len(x), len(y))


# --------------------------------------------------------------------------------------------
# Übersetzen ohne Gradle
# --------------------------------------------------------------------------------------------


def jar(group, artifact, version, classifier=""):
    name = "%s-%s%s.jar" % (artifact, version, "-" + classifier if classifier else "")
    hits = glob.glob(os.path.join(GRADLE_CACHE, group, artifact, version, "*", name))
    if not hits:
        raise SystemExit("Bibliothek fehlt im Gradle-Cache: %s:%s:%s (einmal ./gradlew test ausführen)" % (group, artifact, version))
    return sorted(hits)[0]


def latest(group, artifact):
    versions = os.listdir(os.path.join(GRADLE_CACHE, group, artifact))
    return sorted(versions, key=lambda v: [int(x) if x.isdigit() else 0 for x in re.split(r"[.-]", v)])[-1]


def classpaths(build_gradle):
    text = open(build_gradle, encoding="utf-8").read()
    fx = re.search(r"def fxVersion = '([^']+)'", text).group(1)
    junit = re.search(r"junit-bom:([0-9.]+)", text).group(1)
    cls = "mac-aarch64" if platform.machine() == "arm64" else "mac"
    fx_cp = [jar("org.openjfx", "javafx-" + m, fx, cls) for m in ("base", "graphics", "controls", "media")]
    ju = [jar("org.junit.jupiter", a, junit) for a in ("junit-jupiter-api", "junit-jupiter-params")]
    ju += [jar("org.junit.platform", "junit-platform-commons", junit)]
    ju += [jar(g, a, latest(g, a)) for g, a in (("org.opentest4j", "opentest4j"), ("org.apiguardian", "apiguardian-api"), ("org.jspecify", "jspecify"))]
    return fx_cp, ju


def compile_set(src, out, cp):
    files = sorted(glob.glob(os.path.join(src, "**", "*.java"), recursive=True))
    os.makedirs(out, exist_ok=True)
    if not files:
        return
    argfile = out + ".args"
    with open(argfile, "w", encoding="utf-8") as f:
        f.write("\n".join(files))
    r = subprocess.run([JDK + "/bin/javac", "-encoding", "UTF-8", "-g", "-nowarn", "-proc:none", "-cp", os.pathsep.join(cp), "-d", out, "@" + argfile],
                       capture_output=True, text=True)
    if r.returncode:
        sys.stderr.write(r.stderr[-3000:])
        raise SystemExit("javac fehlgeschlagen: " + src)


def build(root, out, alle):
    fx, ju = classpaths(os.path.join(root, "build.gradle"))
    compile_set(root + "/src/main/java", out + "/main", fx)
    if alle:
        compile_set(root + "/src/qa/java", out + "/qa", [out + "/main"] + fx)
        compile_set(root + "/src/test/java", out + "/test", [out + "/main", out + "/qa"] + fx + ju)


def lade(class_dir):
    k = {}
    for sub in ("main", "qa", "test"):
        d = os.path.join(class_dir, sub)
        if os.path.isdir(d):
            for name, kl in parse(javap(d)).items():
                k[sub + ":" + name] = kl
    return k


def export(stand, ziel):
    """Legt den Quellstand eines Commits (oder des Arbeitsbaums bei stand=None) unter ziel ab."""
    if stand is None:
        for rel in ("src/main/java", "src/qa/java", "src/test/java"):
            if os.path.isdir(os.path.join(ROOT, rel)):
                shutil.copytree(os.path.join(ROOT, rel), os.path.join(ziel, rel))
        shutil.copy(os.path.join(ROOT, "build.gradle"), ziel)
        return
    git = subprocess.Popen(["git", "-C", ROOT, "archive", stand, "src", "build.gradle"], stdout=subprocess.PIPE)
    tar = subprocess.run(["tar", "-x", "-C", ziel], stdin=git.stdout)
    if git.wait() or tar.returncode:
        raise SystemExit("git archive fehlgeschlagen für " + stand)


def cmd_bytecode(args):
    name, alle = "--name" in args, "--alle" in args
    staende = [a for a in args if not a.startswith("--")]
    vorher = staende[0] if staende else "HEAD"
    nachher = staende[1] if len(staende) > 1 else None
    t = time.time()
    with tempfile.TemporaryDirectory(prefix="abyss-bytecode-") as tmp:
        klassen = []
        for label, stand in (("vorher", vorher), ("nachher", nachher)):
            quelle, out = os.path.join(tmp, label + "-src"), os.path.join(tmp, label)
            os.makedirs(quelle)
            export(stand, quelle)
            build(quelle, out, alle)
            klassen.append(lade(out))
        diffs = vergleiche(klassen[0], klassen[1], umbenennen=name)
    print("Bytecode %s -> %s: %d/%d Klassen, %d Abweichungen, %.0f s" % (vorher, nachher or "Arbeitsbaum", len(klassen[0]), len(klassen[1]), len(diffs), time.time() - t))
    for d in diffs[:40]:
        print("  " + d[:300])
    if len(diffs) > 40:
        print("  ... und %d weitere" % (len(diffs) - 40))
    print("ERGEBNIS: " + ("ABWEICHUNG" if diffs else "GLEICH"))
    return 1 if diffs else 0


# --------------------------------------------------------------------------------------------
# Gradle-Läufe
# --------------------------------------------------------------------------------------------


def cmd_gradle(tasks, logname):
    log = os.path.join(ROOT, "build", logname)
    t = time.time()
    # Das Protokoll entsteht ausserhalb von build/: `clean` löscht den Ordner während des Laufs.
    with tempfile.NamedTemporaryFile("w", encoding="utf-8", prefix="abyss-pruefen-", suffix=".log", delete=False) as f:
        zwischen = f.name
        r = subprocess.run(["./gradlew"] + tasks + ["-Pgolden.required", GRADLE_JDK, "--console=plain"], cwd=ROOT, stdout=f, stderr=subprocess.STDOUT)
    os.makedirs(os.path.dirname(log), exist_ok=True)
    shutil.move(zwischen, log)
    lines = open(log, encoding="utf-8", errors="replace").read().splitlines()
    wichtig = [s for s in lines if re.search(r"FAILED|BUILD |Abweichung|erste abweichende|expected:|Tests? completed|> Task .*(FAILED)|error:|warning:.*javadoc", s)]
    for s in wichtig[:60]:
        print(s[:400])
    print("Dauer %.0f s, Protokoll: %s" % (time.time() - t, os.path.relpath(log, ROOT)))
    print("ERGEBNIS: " + ("ROT" if r.returncode else "GRUEN"))
    return r.returncode


# --------------------------------------------------------------------------------------------
# Grössenmessung (heuristisch, ohne Parser)
# --------------------------------------------------------------------------------------------

def ohne_kommentare(code):
    out, i, n = [], 0, len(code)
    while i < n:
        c = code[i]
        if code.startswith("//", i):
            j = code.find("\n", i)
            i = n if j < 0 else j
        elif code.startswith("/*", i):
            j = code.find("*/", i + 2)
            j = n - 2 if j < 0 else j
            out.append("\n" * code.count("\n", i, j + 2))
            i = j + 2
        elif code.startswith('"""', i):
            j = code.find('"""', i + 3)
            j = n - 3 if j < 0 else j
            out.append('""' + "\n" * code.count("\n", i, j + 3))
            i = j + 3
        elif c in "\"'":
            j = i + 1
            while j < n and code[j] != c:
                j += 2 if code[j] == "\\" else 1
            out.append(c + c)
            i = j + 1
        else:
            out.append(c)
            i += 1
    return "".join(out)


def methoden(code):
    """Liefert (Name, Startzeile, Zeilenzahl) je Methode und Konstruktor mit Rumpf.

    Was eine Methode ist, entscheidet tools/kennzahlen.py (einordnen): Der Kopf eines Typs (Klasse,
    Schnittstelle, Aufzählung, Record, anonyme Klasse, Rumpf einer Enum-Konstante), kompakte
    Konstruktoren, Initialisierer-Blöcke und Lambdas sind keine Methoden. Gezählt wird von der
    ersten Zeile des Kopfs (Annotationen und ein umbrochener Kopf zählen mit) bis zur Zeile der
    schliessenden Klammer; kennzahlen.py zählt erst ab der Zeile der öffnenden Klammer.
    """
    import kennzahlen  # liegt neben diesem Skript; erst hier geladen, die anderen Befehle brauchen es nicht

    result = []
    stapel = [kennzahlen.Block("datei", auf=-1)]
    for i, c in enumerate(code):
        oben = stapel[-1]
        if c == "(":
            oben.klammern += 1
        elif c == ")":
            oben.klammern -= 1
        elif c == ";" and oben.klammern == 0:
            oben.anweisung_ab = i + 1
            oben.konstanten_offen = False
        elif c == "{":
            art, name, _ = kennzahlen.einordnen(code, i, oben)
            kopf = oben.anweisung_ab + len(code[oben.anweisung_ab:i]) - len(code[oben.anweisung_ab:i].lstrip())
            block = kennzahlen.Block(art, name, i)
            block.kopfzeile = code.count("\n", 0, kopf) + 1
            stapel.append(block)
        elif c == "}" and len(stapel) > 1:
            fertig = stapel.pop()
            stapel[-1].anweisung_ab = i + 1
            if fertig.art == "methode":
                result.append((fertig.name, fertig.kopfzeile, code.count("\n", 0, i) + 1 - fertig.kopfzeile + 1))
    return result


def cmd_masse(args):
    pfade = [a for a in args if not a.startswith("--")] or ["src/main/java"]
    dateien = []
    for p in pfade:
        p = os.path.join(ROOT, p)
        dateien += [p] if p.endswith(".java") else sorted(glob.glob(os.path.join(p, "**", "*.java"), recursive=True))
    gross, lang = [], []
    for d in dateien:
        text = open(d, encoding="utf-8").read()
        zeilen = text.count("\n")
        rel = os.path.relpath(d, ROOT)
        if zeilen > MAX_FILE_LINES:
            gross.append((zeilen, rel))
        for name, start, n in methoden(ohne_kommentare(text)):
            if n > MAX_METHOD_LINES:
                lang.append((n, "%s:%d %s" % (rel, start, name)))
    print("%d Dateien gemessen; %d über %d Zeilen; %d Methoden über %d Zeilen" % (len(dateien), len(gross), MAX_FILE_LINES, len(lang), MAX_METHOD_LINES))
    for n, rel in sorted(gross, reverse=True):
        print("  Datei   %5d  %s" % (n, rel))
    for n, wo in sorted(lang, reverse=True):
        print("  Methode %5d  %s" % (n, wo))
    return 0


def main(argv):
    if len(argv) < 2 or argv[1] in ("-h", "--help"):
        print(__doc__)
        return 64
    befehl, args = argv[1], argv[2:]
    if befehl == "bytecode":
        return cmd_bytecode(args)
    if befehl == "schnell":
        return cmd_gradle(["test", "checkJavaFormat", "goldenMaster", "-Pohne.zeittests"], "pruefen-schnell.log")
    if befehl == "voll":
        return cmd_gradle(["clean", "test", "checkJavaFormat", "javadoc", "goldenMaster"], "pruefen-voll.log")
    if befehl == "masse":
        return cmd_masse(args)
    print(__doc__)
    return 64


if __name__ == "__main__":
    sys.exit(main(sys.argv))
