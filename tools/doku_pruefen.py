#!/usr/bin/env python3
"""Hält die Dokumentation gegen den Code: Klassennamen und Verweise müssen existieren.

Aufruf:
  python3 tools/doku_pruefen.py [--namen]
      Prüft die Dokumente aus DOKUMENTE und die Diagrammquellen docs/diagrams/03 bis 12.
      --namen  listet zusätzlich jeden geprüften Klassennamen mit der Zahl seiner Nennungen

Geprüft wird:
  Klassennamen   In Markdown jeder Name in Code-Schreibweise (`Name`), der wie ein Java-Typ
                 geschrieben ist (beginnt gross, enthält Kleinbuchstaben, kein Unterstrich).
                 Nicht geprüft werden Befehlszeilen (`./gradlew …`, `python3 …`), Schalter
                 (`-Pname`), Platzhalter (`<Name>`) und Namen von Ordnern und Dateien.
                 In einer .puml-Datei jeder Name an der Stelle eines Typs: nach class, interface,
                 enum und participant, in Aufzählungen wie class "A, B" as X, als Typ eines
                 Attributs oder einer Rückgabe, als Ende einer Beziehung; dazu überall jeder Name
                 mit Binnenmajuskel (`GameRun`). Einfache Wörter in Beschriftungen und Notizen
                 (`Combat`, `Figur`) prüft das Werkzeug nicht, weil sie sich dort nicht von
                 Substantiven unterscheiden lassen.
                 Der Name muss ein Typ unter src/main, src/test oder src/qa sein (auch ein
                 innerer) oder in einer der Ausnahmelisten unten stehen.
  Verweise       Jeder relative Markdown-Verweis [Text](Ziel) und jedes Bild zeigt auf eine
                 vorhandene Datei; Sprungmarken (#…) innerhalb einer Datei werden nicht geprüft.
  Pfade          Jeder Pfad in Code-Schreibweise, der auf .java endet oder mit src/, tools/ oder
                 docs/ beginnt, zeigt auf eine vorhandene Datei oder einen vorhandenen Ordner.
                 Java-Pfade dürfen relativ zu src/main/java/ch/zhaw/abyss/ stehen.

Ausgabe: je Fund eine Zeile `Datei:Zeile: Meldung`, am Ende `ERGEBNIS: SAUBER` oder
`ERGEBNIS: FUNDE (n)`. Rückgabewert 0 nur bei SAUBER. Nur Standardbibliothek.
"""
import glob
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

DOKUMENTE = [
    "README.md",
    "docs/README.md",
    "docs/ARCHITEKTUR.md",
    "docs/ENTWURFSENTSCHEIDE.md",
    "docs/ARCHITEKTUR_ANALYSE.md",
    "docs/TESTSTRATEGIE.md",
    "docs/GLOSSAR.md",
    "docs/m3-prototyp/TECHNISCHER_BERICHT_II.md",
]
DIAGRAMME = "docs/diagrams/%02d-*.puml"
DIAGRAMM_NUMMERN = range(3, 13)
QUELLORDNER = ["src/main", "src/test", "src/qa"]
JAVA_WURZELN = ["", "src/main/java/ch/zhaw/abyss", "src/test/java/ch/zhaw/abyss", "src/qa/java/ch/zhaw/abyss"]
PFAD_ANFAENGE = ("src/", "tools/", "docs/")

# Typen der Java-Klassenbibliothek, die die Dokumente nennen.
JDK = {"List", "Optional", "EnumMap", "Collections", "SourceDataLine"}

# Typen und Namen aus JavaFX und anderen Bibliotheken.
BIBLIOTHEKEN = {"JavaFX", "WritableImage", "AudioClip"}

# Klassen, die es nicht (mehr) gibt und die ein Dokument ausdrücklich als früheren Stand oder als
# damaligen Plan nennt: die Ausgangslage eines Entwurfsentscheids und die Analyse vom Oktober.
FRUEHER = {"Behaviors", "MenuScreens", "RunScreens", "Physics", "CombatContext"}

AUSNAHMEN = JDK | BIBLIOTHEKEN | FRUEHER

# --------------------------------------------------------------------------------------------
# Typen im Code
# --------------------------------------------------------------------------------------------

TYP_DEKLARATION = re.compile(r"(?<![\w.])(?:class|interface|enum|record)\s+([A-Z]\w*)")
KOMMENTAR = re.compile(r"/\*.*?\*/|//[^\n]*", re.S)
ZEICHENKETTE = re.compile(r'"""(?:.|\n)*?"""|"(?:\\.|[^"\\\n])*"')


def typen_im_code():
    """Namen aller Typen unter den Quellordnern, auch der inneren."""
    namen = set()
    for ordner in QUELLORDNER:
        for pfad in glob.glob(os.path.join(ROOT, ordner, "**", "*.java"), recursive=True):
            namen.add(os.path.basename(pfad)[:-len(".java")])
            code = open(pfad, encoding="utf-8").read()
            code = ZEICHENKETTE.sub('""', KOMMENTAR.sub(" ", code))
            namen.update(TYP_DEKLARATION.findall(code))
    return namen


# --------------------------------------------------------------------------------------------
# Namen und Verweise in den Dokumenten
# --------------------------------------------------------------------------------------------

WORT = re.compile(r"[A-Za-z_][A-Za-z0-9_]*")
CODE_SPANNE = re.compile(r"`([^`\n]+)`")
VERWEIS = re.compile(r"!?\[[^\]\n]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
PFAD = re.compile(r"[\w.-]+(?:/[\w.-]+)+/?|[\w-]+\.java")
DATEIENDUNG = re.compile(r"\.(?!java\b)[a-z][a-z0-9]{1,4}\b")
BEFEHL = re.compile(r"(?:\./|~/|/|--?\w|(?:python3|git|plantuml|java|brew)\s)")


def wie_ein_typ(wort):
    """Beginnt gross, enthält einen Kleinbuchstaben, kein Unterstrich: Schreibweise eines Typs."""
    return wort[0].isupper() and "_" not in wort and any(c.islower() for c in wort)


def mit_binnenmajuskel(wort):
    return wie_ein_typ(wort) and any(c.isupper() for c in wort[1:])


def namen_in_spanne(spanne):
    """Typnamen einer Code-Spanne; Befehle, Schalter, Platzhalter, Ordner und Dateien zählen nicht."""
    if BEFEHL.match(spanne):
        return
    for m in WORT.finditer(spanne):
        wort, davor, danach = m.group(0), spanne[:m.start()], spanne[m.end():]
        if not wie_ein_typ(wort):
            continue
        if danach.startswith("/") or DATEIENDUNG.match(danach):
            continue  # Ordner oder Datei wie README.md
        if davor.endswith("-"):
            continue  # Schalter wie -Pname oder zusammengesetztes Wort
        if danach.startswith(">") and re.search(r"(?<!\w)<$", davor):
            continue  # Platzhalter wie <Name>
        yield wort


def markdown_pruefen(rel, typen, gezaehlt):
    funde = []
    ordner = os.path.dirname(os.path.join(ROOT, rel))
    im_block = False
    for nr, zeile in enumerate(open(os.path.join(ROOT, rel), encoding="utf-8"), 1):
        if zeile.lstrip().startswith("```"):
            im_block = not im_block
            continue
        if im_block:
            continue  # Befehlsblöcke enthalten keine Klassennamen
        for spanne in CODE_SPANNE.findall(zeile):
            for name in namen_in_spanne(spanne):
                gezaehlt[name] = gezaehlt.get(name, 0) + 1
                if name not in typen and name not in AUSNAHMEN:
                    funde.append((rel, nr, "Klasse `%s` gibt es im Code nicht" % name))
            for pfad in PFAD.findall(spanne):
                if not pfad_vorhanden(pfad):
                    funde.append((rel, nr, "Pfad `%s` gibt es nicht" % pfad))
        for ziel in VERWEIS.findall(CODE_SPANNE.sub("", zeile)):
            if re.match(r"[a-z][a-z0-9+.-]*:", ziel) or ziel.startswith("#"):
                continue  # Webadresse oder Sprungmarke in derselben Datei
            datei = ziel.split("#")[0]
            if not os.path.exists(os.path.join(ordner, datei)):
                funde.append((rel, nr, "Verweis auf %s: Datei fehlt" % ziel))
    return funde


def pfad_vorhanden(pfad):
    """Prüft Pfade, die auf .java enden oder an der Wurzel des Repositorys beginnen; andere gelten."""
    if any(zeichen in pfad for zeichen in "<>*…") or "..." in pfad:
        return True  # Platzhalter
    if pfad.endswith(".java"):
        if os.path.basename(pfad)[:-len(".java")] in FRUEHER:
            return True
        return any(os.path.exists(os.path.join(ROOT, wurzel, pfad)) for wurzel in JAVA_WURZELN)
    if pfad.startswith(PFAD_ANFAENGE):
        return os.path.exists(os.path.join(ROOT, pfad))
    return True


# --------------------------------------------------------------------------------------------
# Diagrammquellen
# --------------------------------------------------------------------------------------------

ALIAS = re.compile(r"\bas\s+(\w+)")
DEKLARATION = re.compile(r"^\s*(?:abstract\s+)?(?:class|interface|enum)\s+(\w+)")
SAMMELKLASSE = re.compile(r"^\s*(?:abstract\s+)?class\s+\"([^\"]*)\"")
TEILNEHMER = re.compile(r"^\s*participant\s+\"?:?(\w+)(?=[\"\\\s]|$)")
MITGLIED = re.compile(r"^\s*[+~#-]\s.*:\s*([^:{}]+?)\s*(?:\{[^}]*\})?\s*…?\s*$")
BEZIEHUNG = re.compile(r"^\s*(\w+)\s+(?:\"[^\"]*\"\s+)?[<|.o*]*[-.]+[\w.|>*o-]*\s+(?:\"[^\"]*\"\s+)?(\w+)\s*(?::.*)?$")
OHNE_NAMEN = ("skinparam", "@startuml", "@enduml", "hide ", "allowmixing")


def typstellen(zeile):
    """Einfache Namen, die in dieser Zeile an der Stelle eines Typs stehen."""
    m = DEKLARATION.match(zeile)
    if m:
        yield m.group(1)
    m = SAMMELKLASSE.match(zeile)
    if m:
        for teil in re.split(r",|\\n|…", m.group(1)):
            if WORT.fullmatch(teil.strip()):
                yield teil.strip()
    m = TEILNEHMER.match(zeile)
    if m:
        yield m.group(1)
    m = MITGLIED.match(zeile)
    if m:
        yield from WORT.findall(m.group(1))
    m = BEZIEHUNG.match(zeile)
    if m:
        yield m.group(1)
        yield m.group(2)


def diagramm_pruefen(rel, typen, gezaehlt):
    funde = []
    zeilen = open(os.path.join(ROOT, rel), encoding="utf-8").read().split("\n")
    aliase = set(ALIAS.findall("\n".join(zeilen)))
    for nr, zeile in enumerate(zeilen, 1):
        if zeile.strip().startswith(OHNE_NAMEN):
            continue
        ohne_alias = ALIAS.sub("", zeile)
        namen = {w for w in WORT.findall(ohne_alias) if mit_binnenmajuskel(w)}
        namen |= {w for w in typstellen(zeile) if wie_ein_typ(w)}
        for name in sorted(namen - aliase):
            gezaehlt[name] = gezaehlt.get(name, 0) + 1
            if name not in typen and name not in AUSNAHMEN:
                funde.append((rel, nr, "Typ %s gibt es im Code nicht" % name))
    return funde


# --------------------------------------------------------------------------------------------


def main(argv):
    if len(argv) > 1 and argv[1] in ("-h", "--help"):
        print(__doc__)
        return 0
    typen = typen_im_code()
    funde, gezaehlt, geprueft = [], {}, 0
    for rel in DOKUMENTE:
        if not os.path.exists(os.path.join(ROOT, rel)):
            funde.append((rel, 0, "Dokument fehlt"))
            continue
        funde += markdown_pruefen(rel, typen, gezaehlt)
        geprueft += 1
    for nummer in DIAGRAMM_NUMMERN:
        quellen = sorted(glob.glob(os.path.join(ROOT, DIAGRAMME % nummer)))
        if not quellen:
            funde.append((DIAGRAMME % nummer, 0, "Diagrammquelle fehlt"))
        for pfad in quellen:
            funde += diagramm_pruefen(os.path.relpath(pfad, ROOT).replace(os.sep, "/"), typen, gezaehlt)
            geprueft += 1
    if "--namen" in argv:
        for name in sorted(gezaehlt):
            art = "Code" if name in typen else "Ausnahme" if name in AUSNAHMEN else "FEHLT"
            print("%4d  %-28s %s" % (gezaehlt[name], name, art))
    for rel, nr, meldung in funde:
        print("%s:%d: %s" % (rel, nr, meldung))
    print("%d Dokumente und Diagramme geprüft, %d verschiedene Klassennamen, %d Typen im Code"
          % (geprueft, len(gezaehlt), len(typen)))
    print("ERGEBNIS: SAUBER" if not funde else "ERGEBNIS: FUNDE (%d)" % len(funde))
    return 0 if not funde else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
