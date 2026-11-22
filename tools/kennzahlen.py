#!/usr/bin/env python3
"""Kennzahlen des Produktionscodes: Dateigrössen, Methodenlängen, Zahlen im Klartext, Konstanten.

Aufruf:
  python3 tools/kennzahlen.py [WURZEL] [--json] [--top N]
      WURZEL   Wurzel eines Arbeitsbaums; gemessen wird WURZEL/src/main/java.
               Vorgabe ist das Repository, in dem dieses Skript liegt.
      --json   gibt alle Zahlen und Listen maschinenlesbar aus statt als Tabelle
      --top N  Länge der Ranglisten in der Tabelle (Vorgabe 20)

Das Werkzeug zählt heuristisch: Es liest den Quelltext ohne Java-Parser, entfernt Kommentare und
Zeichenketten und ordnet jeden geschweiften Block über seinen Kopf ein. Die Zahlen taugen für den
Vergleich zweier Stände mit demselben Werkzeug, nicht als exakte Messung.

Was gezählt wird:
  Zeilen einer Datei   Zeilenumbrüche, wie `wc -l`; Kommentare und Leerzeilen zählen mit.
  Methode              Methoden und Konstruktoren mit Rumpf, auch in inneren und anonymen Klassen.
                       Länge: von der Zeile der öffnenden bis zur Zeile der schliessenden Klammer;
                       Annotationen und ein umbrochener Kopf davor zählen nicht mit
                       (`tools/pruefen.py masse` zählt sie mit und misst deshalb etwas mehr).
                       Keine Methoden sind: der Kopf eines Typs (Klasse, Schnittstelle, Aufzählung,
                       Record, anonyme Klasse, Rumpf einer Enum-Konstante), kompakte Konstruktoren
                       eines Records, Initialisierer-Blöcke und Lambdas. Kompakte Konstruktoren
                       stehen als eigene Zahl in der Ausgabe.
  Benannte Konstante   Deklaration mit `static final` und Zuweisung. Konstanten einer Schnittstelle
                       ohne diese Wörter und Enum-Konstanten zählen nicht.
  Zahl im Klartext     Jedes Zahlliteral (ganz, gebrochen, hexadezimal) ausserhalb einer
                       `static final`-Deklaration, dessen Wert nicht 0, 1, 2, 0.5 oder 100 ist.
                       Damit zählen auch Daten mit: Argumente von Enum-Konstanten, Koordinaten und
                       Farben der Zeichnungen, Tabellen in lokalen Feldern. Ob eine Zahl einen
                       Namen verdient hätte, entscheidet das Werkzeug nicht.

Nur Standardbibliothek.
"""
import argparse
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
QUELLEN = os.path.join("src", "main", "java")
GROSSE_DATEI = 300
SEHR_GROSSE_DATEI = 500
LANGE_METHODE = 40
SEHR_LANGE_METHODE = 80
TRIVIALE_WERTE = {0.0, 1.0, 2.0, 0.5, 100.0}

# --------------------------------------------------------------------------------------------
# Quelltext vorbereiten
# --------------------------------------------------------------------------------------------


def ohne_kommentare(code):
    """Entfernt Kommentare und den Inhalt von Zeichenketten; Zeilenumbrüche bleiben erhalten."""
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


# --------------------------------------------------------------------------------------------
# Blöcke einordnen und Methoden finden
# --------------------------------------------------------------------------------------------

TYP_KOPF = re.compile(r"(?<![\w.@])(class|interface|enum|record)\s+(\w+)")
ANONYME_KLASSE = re.compile(r"(?<![\w.])new\s+(?:@[\w.]+\s+)*[\w.]+\s*(?:<[^;{}()]*>)?\s*$")
ANNOTATION = re.compile(r"@(?!interface\b)[\w.]+")
MODIFIZIERER = re.compile(r"\b(?:public|protected|private|static|final|abstract|synchronized|default|native|strictfp)\b")
NAME_VOR_KLAMMER = re.compile(r"(\w+)\s*$")
TYP_ARTEN = ("klasse", "enum")


class Block:
    """Ein offener geschweifter Block beim Durchlaufen des Quelltexts."""

    def __init__(self, art, name=None, auf=0, zeile=0, namenszeile=0):
        self.art, self.name, self.auf = art, name, auf
        self.zeile = zeile  # Zeile der öffnenden Klammer
        self.namenszeile = namenszeile  # Zeile, in der der Name der Methode steht
        self.klammern = 0  # offene runde Klammern in diesem Block
        self.anweisung_ab = auf + 1  # Beginn des Kopfs der nächsten Anweisung
        self.konstanten_offen = art == "enum"  # im Enum: Konstantenliste noch nicht mit ; beendet


def oeffnende_klammer(code, zu):
    """Stelle der runden Klammer, die zu der schliessenden an Stelle zu gehört (oder -1)."""
    tiefe, i = 0, zu
    while i >= 0:
        if code[i] == ")":
            tiefe += 1
        elif code[i] == "(":
            tiefe -= 1
            if tiefe == 0:
                return i
        i -= 1
    return -1


def ohne_annotationen(kopf):
    """Entfernt Annotationen samt ihren Argumenten aus einem Kopf."""
    out, i = [], 0
    while True:
        m = ANNOTATION.search(kopf, i)
        if not m:
            return "".join(out) + kopf[i:]
        out.append(kopf[i:m.start()])
        i = m.end()
        j = i
        while j < len(kopf) and kopf[j].isspace():
            j += 1
        if j < len(kopf) and kopf[j] == "(":
            tiefe = 0
            while j < len(kopf):
                tiefe += (kopf[j] == "(") - (kopf[j] == ")")
                j += 1
                if tiefe == 0:
                    break
            i = j


def ohne_klammerinhalt(kopf):
    """Ersetzt den Inhalt runder Klammern durch nichts, damit nur die oberste Ebene bleibt."""
    out, tiefe = [], 0
    for c in kopf:
        if c == "(":
            tiefe += 1
            if tiefe == 1:
                out.append("(")
        elif c == ")":
            tiefe -= 1
            if tiefe == 0:
                out.append(")")
        elif tiefe == 0:
            out.append(c)
    return "".join(out)


def einordnen(code, auf, eltern):
    """Ordnet den Block ein, der an der Stelle auf beginnt: (Art, Name, Stelle des Namens)."""
    j = auf - 1
    while j >= 0 and code[j].isspace():
        j -= 1
    if j >= 1 and code[j - 1:j + 1] == "->":
        return "lambda", None, auf
    if j >= 0 and code[j] == ")":
        k = oeffnende_klammer(code, j)
        if k > 0 and ANONYME_KLASSE.search(code, max(0, k - 300), k):
            return "klasse", None, auf
    if eltern.klammern > 0:
        return "sonst", None, auf
    kopf_ab = eltern.anweisung_ab
    kopf = ohne_annotationen(code[kopf_ab:auf])
    flach = ohne_klammerinhalt(kopf)
    typ = TYP_KOPF.search(flach)
    if typ:
        stelle = kopf_ab + code[kopf_ab:auf].find(typ.group(2))
        return ("enum" if typ.group(1) == "enum" else "klasse"), typ.group(2), stelle
    if eltern.art not in TYP_ARTEN:
        return "sonst", None, auf
    if eltern.konstanten_offen:
        return "klasse", None, auf  # Rumpf einer Enum-Konstante
    if "=" in flach:
        return "sonst", None, auf  # Feld mit Anfangswert (Tabelle, switch-Ausdruck)
    if "(" in kopf:
        name = NAME_VOR_KLAMMER.search(kopf[:kopf.index("(")])
        if name:
            roh = code[kopf_ab:auf]
            stelle = kopf_ab + max(0, roh.find(name.group(1) + "("), roh.find(name.group(1)))
            return "methode", name.group(1), stelle
        return "sonst", None, auf
    rest = MODIFIZIERER.sub("", flach).strip()
    if rest and rest == eltern.name:
        return "kompakt", rest, auf
    if not rest:
        return "initialisierer", None, auf
    return "sonst", None, auf


def bloecke(code):
    """Liefert je Methode und je kompaktem Konstruktor (Art, Name, Zeile, Zeilenzahl)."""
    result = []
    stapel = [Block("datei", auf=-1)]
    zeile = 1
    for i, c in enumerate(code):
        oben = stapel[-1]
        if c == "\n":
            zeile += 1
        elif c == "(":
            oben.klammern += 1
        elif c == ")":
            oben.klammern -= 1
        elif c == ";" and oben.klammern == 0:
            oben.anweisung_ab = i + 1
            oben.konstanten_offen = False
        elif c == "{":
            art, name, stelle = einordnen(code, i, oben)
            stapel.append(Block(art, name, i, zeile, zeile - code.count("\n", stelle, i)))
        elif c == "}" and len(stapel) > 1:
            fertig = stapel.pop()
            stapel[-1].anweisung_ab = i + 1
            if fertig.art in ("methode", "kompakt"):
                result.append((fertig.art, fertig.name, fertig.namenszeile, zeile - fertig.zeile + 1))
    return result


# --------------------------------------------------------------------------------------------
# Zahlen im Klartext und Konstanten
# --------------------------------------------------------------------------------------------

ZAHL = re.compile(r"(?<![\w.])(?:0[xX][0-9a-fA-F_]+[lL]?|(?:\d[\d_]*\.?[\d_]*|\.\d[\d_]*)(?:[eE][+-]?\d+)?[fFdDlL]?)(?![\w.])")
KONSTANTE = re.compile(r"\b(?:static\s+final|final\s+static)\b[^;=]*=[^;]*;", re.S)


def wert(literal):
    """Zahlwert eines Java-Literals; None, wenn es sich nicht lesen lässt."""
    text = literal.replace("_", "")
    try:
        if text[:2].lower() == "0x":
            return float(int(text.rstrip("lL"), 16))
        return float(text.rstrip("fFdDlL"))
    except ValueError:
        return None


def klartextzahlen(code):
    """Zahlliterale ausserhalb von static-final-Deklarationen, ohne die trivialen Werte."""
    rumpf = KONSTANTE.sub(lambda m: "\n" * m.group(0).count("\n"), code)
    return [z.group(0) for z in ZAHL.finditer(rumpf) if wert(z.group(0)) not in TRIVIALE_WERTE]


# --------------------------------------------------------------------------------------------
# Messen
# --------------------------------------------------------------------------------------------


def paket_von(rel):
    """Paketpfad einer Datei ohne das gemeinsame Präfix ch/zhaw/abyss; '.' für dessen Wurzel."""
    teile = rel.split("/")[:-1]
    if teile[:3] == ["ch", "zhaw", "abyss"]:
        teile = teile[3:]
    return "/".join(teile) or "."


def messen(wurzel):
    quellen = os.path.join(wurzel, QUELLEN)
    if not os.path.isdir(quellen):
        raise SystemExit("Kein Quellordner: " + quellen)
    dateien, methoden, kompakte = [], [], []
    for ordner, unterordner, namen in os.walk(quellen):
        unterordner.sort()
        for name in sorted(namen):
            if not name.endswith(".java"):
                continue
            pfad = os.path.join(ordner, name)
            rel = os.path.relpath(pfad, quellen).replace(os.sep, "/")
            roh = open(pfad, encoding="utf-8").read()
            code = ohne_kommentare(roh)
            for art, methode, zeile, laenge in bloecke(code):
                eintrag = dict(zeilen=laenge, datei=rel, zeile=zeile, name=methode)
                (methoden if art == "methode" else kompakte).append(eintrag)
            dateien.append(dict(datei=rel, paket=paket_von(rel), zeilen=roh.count("\n"),
                                klartextzahlen=len(klartextzahlen(code)), konstanten=len(KONSTANTE.findall(code))))
    dateien.sort(key=lambda d: (-d["zeilen"], d["datei"]))
    methoden.sort(key=lambda m: (-m["zeilen"], m["datei"], m["zeile"]))
    kompakte.sort(key=lambda m: (-m["zeilen"], m["datei"], m["zeile"]))
    pakete = {}
    for d in dateien:
        p = pakete.setdefault(d["paket"], dict(dateien=0, zeilen=0, dateien_ueber_300=0, methoden_ueber_40=0,
                                               klartextzahlen=0, konstanten=0))
        p["dateien"] += 1
        p["zeilen"] += d["zeilen"]
        p["dateien_ueber_300"] += d["zeilen"] > GROSSE_DATEI
        p["klartextzahlen"] += d["klartextzahlen"]
        p["konstanten"] += d["konstanten"]
    for m in methoden:
        pakete[paket_von(m["datei"])]["methoden_ueber_40"] += m["zeilen"] > LANGE_METHODE
    gesamt = dict(
        dateien=len(dateien),
        zeilen=sum(d["zeilen"] for d in dateien),
        dateien_ueber_300=sum(d["zeilen"] > GROSSE_DATEI for d in dateien),
        dateien_ueber_500=sum(d["zeilen"] > SEHR_GROSSE_DATEI for d in dateien),
        methoden=len(methoden),
        methoden_ueber_40=sum(m["zeilen"] > LANGE_METHODE for m in methoden),
        methoden_ueber_80=sum(m["zeilen"] > SEHR_LANGE_METHODE for m in methoden),
        laengste_methode=methoden[0]["zeilen"] if methoden else 0,
        kompakte_konstruktoren=len(kompakte),
        laengster_kompakter_konstruktor=kompakte[0]["zeilen"] if kompakte else 0,
        klartextzahlen=sum(d["klartextzahlen"] for d in dateien),
        konstanten=sum(d["konstanten"] for d in dateien),
    )
    return dict(gesamt=gesamt, pakete=pakete, dateien=dateien, methoden=methoden, kompakte_konstruktoren=kompakte)


# --------------------------------------------------------------------------------------------
# Ausgabe
# --------------------------------------------------------------------------------------------


def als_json(m):
    lang = [x for x in m["methoden"] if x["zeilen"] > LANGE_METHODE]
    return json.dumps(dict(
        gesamt=m["gesamt"],
        pakete=m["pakete"],
        dateien_ueber_300=[d for d in m["dateien"] if d["zeilen"] > GROSSE_DATEI],
        methoden_ueber_40=lang,
        laengste_methoden=m["methoden"][:50],
        kompakte_konstruktoren=m["kompakte_konstruktoren"],
        dateien=m["dateien"],
    ), indent=1, ensure_ascii=False)


def methodenzeile(x):
    return "  %5d  %s:%d  %s" % (x["zeilen"], x["datei"], x["zeile"], x["name"])


def als_tabelle(m, top):
    g = m["gesamt"]
    z = ["KENNZAHLEN (heuristisch gezählt, siehe Kopf von tools/kennzahlen.py)", ""]
    for text, schluessel in (
            ("Produktionsdateien", "dateien"), ("Zeilen", "zeilen"),
            ("Dateien über %d Zeilen" % GROSSE_DATEI, "dateien_ueber_300"),
            ("Dateien über %d Zeilen" % SEHR_GROSSE_DATEI, "dateien_ueber_500"),
            ("Methoden und Konstruktoren", "methoden"),
            ("Methoden über %d Zeilen" % LANGE_METHODE, "methoden_ueber_40"),
            ("Methoden über %d Zeilen" % SEHR_LANGE_METHODE, "methoden_ueber_80"),
            ("Längste Methode (Zeilen)", "laengste_methode"),
            ("Kompakte Konstruktoren (keine Methoden)", "kompakte_konstruktoren"),
            ("Längster kompakter Konstruktor (Zeilen)", "laengster_kompakter_konstruktor"),
            ("Zahlen im Klartext", "klartextzahlen"), ("Benannte Konstanten", "konstanten")):
        z.append("%-42s %7d" % (text, g[schluessel]))
    z += ["", "JE PAKET                  Dateien  Zeilen  >%dZ  Meth>%d  Klartextzahlen  Konstanten"
          % (GROSSE_DATEI, LANGE_METHODE)]
    for name, p in sorted(m["pakete"].items(), key=lambda kv: (-kv[1]["zeilen"], kv[0])):
        z.append("%-25s %7d %7d %6d %8d %15d %11d" % (name, p["dateien"], p["zeilen"], p["dateien_ueber_300"],
                                                      p["methoden_ueber_40"], p["klartextzahlen"], p["konstanten"]))
    z += ["", "DATEIEN ÜBER %d ZEILEN (%d, davon %d über %d)"
          % (GROSSE_DATEI, g["dateien_ueber_300"], g["dateien_ueber_500"], SEHR_GROSSE_DATEI)]
    z += ["  %5d  %s" % (d["zeilen"], d["datei"]) for d in m["dateien"] if d["zeilen"] > GROSSE_DATEI]
    z += ["", "METHODEN ÜBER %d ZEILEN (%d, davon %d über %d)"
          % (LANGE_METHODE, g["methoden_ueber_40"], g["methoden_ueber_80"], SEHR_LANGE_METHODE)]
    z += [methodenzeile(x) for x in m["methoden"] if x["zeilen"] > LANGE_METHODE]
    z += ["", "LÄNGSTE METHODEN (die ersten %d)" % top]
    z += [methodenzeile(x) for x in m["methoden"][:top]]
    z += ["", "MEISTE ZAHLEN IM KLARTEXT (die ersten %d Dateien)" % top]
    for d in sorted(m["dateien"], key=lambda d: (-d["klartextzahlen"], d["datei"]))[:top]:
        z.append("  %5d  %s  (%d Zeilen, %d Konstanten)" % (d["klartextzahlen"], d["datei"], d["zeilen"], d["konstanten"]))
    return "\n".join(z)


def main(argv):
    parser = argparse.ArgumentParser(description="Kennzahlen des Produktionscodes (heuristisch gezählt).")
    parser.add_argument("wurzel", nargs="?", default=ROOT, help="Wurzel des Arbeitsbaums (Vorgabe: dieses Repository)")
    parser.add_argument("--json", action="store_true", help="maschinenlesbare Ausgabe")
    parser.add_argument("--top", type=int, default=20, help="Länge der Ranglisten (Vorgabe 20)")
    args = parser.parse_args(argv[1:])
    messung = messen(args.wurzel)
    print(als_json(messung) if args.json else als_tabelle(messung, args.top))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
