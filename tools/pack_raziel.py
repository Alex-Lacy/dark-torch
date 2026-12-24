"""Packs what the Book of Raziel knows into one searchable file, at build time.

python3 tools/pack_raziel.py OUT_DIR GENERATED_DIR [--release]   (run by gradle/raziel.gradle, from the repository's root)

Reads the mod's own Java, data files, game text and the wiki, and writes OUT_DIR/darktorch_raziel/book.json:
  passages: [{kind, mod, path, from, to, text, about, held}]   kind is ledger, card, code, data or wiki; about is the
                                                  one thing a card or ledger describes, by name; held says which lines of
                                                  text an entry of the list covers, {entry id: [line, ...]}, counted from
                                                  0, and [] for the whole passage and its name
  contents: {mod: [[text, [entry ids]], ...]}     a short table of contents for the prompt, in pieces
  list: oracle/seals.json, without what only this script needs

oracle/seals.json is the designer's list of what he keeps back (locks, hints and seals). Lines are marked here, and struck
out for each player in darktorch.raziel.core.Reading. The build fails if a listed value can still be read with everything
shut, or is in what the machine says instead (machine_says), or if a pattern on the list no longer matches anything. oracle/scope.json names the packages whose things have to be
marked, on the list or in oracle/free.json: unmarked ones are printed, and stop a release (--release).

Because the build that makes the jar makes this, it can't drift from the code. Nothing in it is written by hand except
the wiki. Searching happens in darktorch.raziel.core.Book.
"""
import fnmatch, json, os, pathlib, re, sys

# Not in the Book: tests, and the Book's own workings (he is never given his own instructions, limits or costs).
SKIP_CODE = re.compile(r"/(gametest|raziel|claude|sweep)/|(GameTests|SelfTest)\.java$")
MAX_TEXT = 2600                       # the longest passage, in characters
CODE_LINES = 30


def read(p):
    return p.read_text(encoding="utf-8", errors="replace")


def windows(lines, size):
    """Fixed windows (first, end), nudged to end on a blank line so that methods mostly stay whole."""
    i = 0
    while i < len(lines):
        j = min(len(lines), i + size)
        for k in range(j, min(len(lines), j + 10)):
            if not lines[k - 1].strip():
                j = k
                break
        yield i, j
        i = j


def fit(first, last, lines):
    """Splits a passage that is too long to be handed over whole, so nothing is ever cut off unseen. Yields its first and
    last line in the file, and the lines themselves as (index in the whole passage, text)."""
    cur, size, start = [], 0, 0
    for i, line in enumerate(lines):
        while len(line) > MAX_TEXT:            # one enormous line: cut it at a space
            cut = line.rfind(" ", 1, MAX_TEXT)
            cut = MAX_TEXT if cut < 1 else cut
            if cur:
                yield min(last, first + start), min(last, first + i), cur
                cur, size = [], 0
            yield min(last, first + i), min(last, first + i), [(i, line[:cut])]
            line, start = line[cut:], i
        if cur and size + len(line) + 1 > MAX_TEXT:
            yield min(last, first + start), min(last, first + i - 1), cur
            cur, start, size = [], i, 0
        cur.append((i, line))
        size += len(line) + 1
    if cur:
        yield min(last, first + start), last, cur


def comment(line):
    return line.strip().startswith(("/*", "*", "//"))


class Covers:
    """What the list covers, and whether every pattern on it still finds something."""

    def __init__(self, entries):
        self.entries = entries
        self.unused = {(e["id"], kind, p) for e in entries for kind in ("lines", "ids", "scope") for p in self.of(e, kind)}

    @staticmethod
    def of(entry, kind):
        v = entry["covers"].get(kind, [])
        return [v] if isinstance(v, str) else v

    def _matches(self, entry, kind, test):
        hit = [p for p in self.of(entry, kind) if test(p)]
        self.unused -= {(entry["id"], kind, p) for p in hit}
        return bool(hit)

    def whole(self, path):
        """The entries that hide this file altogether, its name with it."""
        return [e["id"] for e in self.entries if self._matches(e, "scope", path.startswith)]

    def named(self, thing):
        """The entries that cover a registry id, or one attribute of a creature ("entity darktorch:x armor")."""
        return [e["id"] for e in self.entries if self._matches(e, "ids", thing.__eq__)]

    def lines(self, path, lines):
        """{line index: {entry id}}: each line a pattern matches, with the comment it sits in or under."""
        out = {}
        for e in self.entries:
            if not re.search(e["covers"].get("in", "$^"), path):
                continue
            for i, line in enumerate(lines):
                if not self._matches(e, "lines", lambda p: re.search(p, line)):
                    continue
                struck, up = [i], i - 1
                while up >= 0 and (comment(lines[up]) or lines[up].strip().startswith("@")):
                    struck.append(up)
                    up -= 1
                down = i + 1
                while comment(line) and down < len(lines) and comment(lines[down]):
                    struck.append(down)
                    down += 1
                for k in struck:
                    out.setdefault(k, set()).add(e["id"])
        return out


def ledger(name, rel, lines, struck):
    """Every fixed number or text in a class, with the comment above it: the Book's own table of measures. With it, which of
    its lines are covered."""
    rows, held, note, under = [f"Measures of {name} (every fixed number in {rel})"], {}, [], set()
    for i, line in enumerate(lines):
        t = line.strip()
        if t.startswith(("/**", "*", "//")):
            note.append(t.strip("/* "))
            under |= struck.get(i, set())
            continue
        if re.search(r"static final [\w.<>\[\]]+ \w+ *=.*[\d\"]", t) and "DeferredItem" not in t and "EntityDataAccessor" not in t:
            said, first = " ".join(c for c in note if c)[:400], len(rows)
            if said:
                rows.append(f"  // {said}")
            rows.append("  " + re.sub(r"^(public |private |protected )?static final ", "", t))
            if under | struck.get(i, set()):
                held.update({k: under | struck.get(i, set()) for k in range(first, len(rows))})
        note, under = [], set()
    return (rows, held) if len(rows) > 1 else (None, None)


def attribute_cards(sources):
    """One card per creature: its health, armour and the rest side by side, with named constants resolved. Each goes by the
    name it is registered under (war_creeper), since the constant holding it may just say CREEPER, as a dozen others do."""
    by_class = {rel.rsplit("/", 1)[-1][:-5]: body for rel, body in sources}

    def constant(match, body):
        v = re.search(r"\b" + match.group(2) + r" *= *([-\d.]+)", by_class.get(match.group(1), "") if match.group(1) else body)
        return v and v.group(1)

    def rows(expr, body):
        # Helpers in the same file that add to every creature passed through them, such as heavy(...).
        for helper in re.findall(r"(?<![\w.])([a-z]\w*)\(", expr):
            m = re.search(r"\bBuilder " + helper + r"\([^)]*\) *\{(.*?)\n    \}", body, re.S)
            if m:
                yield from rows(m.group(1), body)
        for attr, val in re.findall(r"\.add\(Attributes\.(\w+),\s*([^)]+)\)", expr):
            val, named = val.strip(), r"(?:(\w+)\.)?\b([A-Z][A-Z_0-9]*)\b"
            whole = re.fullmatch(named, val)
            if whole:
                v = constant(whole, body)
                val = f"{v} ({val})" if v else val
            else:
                known = [f"{m.group(2)} = {constant(m, body)}" for m in re.finditer(named, val) if constant(m, body)]
                val += f" (where {', '.join(known)})" if known else ""
            yield attr.lower().replace("_", " "), val

    for rel, body in sources:
        for m in re.finditer(r"event\.put\((?:[\w.]+\.)?(\w+)\.get\(\),(.*?)\.build\(\)\)", body, re.S):
            found = dict(rows(m.group(2), body))        # what is added last wins, as in the game
            if not found:
                continue
            registered = re.search(r"\b" + m.group(1) + r" *=[^;\"]*\"(\w+)\"", body)
            name = (registered or m).group(1).replace("_", " ").title()
            base = re.search(r"(\w+)\.create\w*Attributes\(", m.group(2))
            yield (rel, name, [f"The attributes the game registers for {name} (its health, armour and the like; its armour reduces every blow that lands on it, and none that it deals):"]
                   + [f"  {k} = {v}" for k, v in found.items()] + ([f"  anything not listed is as for {base.group(1)}"] if base else []),
                   [None] + [f"entity darktorch:{(registered or m).group(1).lower()} {k.replace(' ', '_')}" for k in found])


def recipe_card(name, body):
    """A crafting recipe in words, since its file shows only letters in a grid."""
    r = json.loads(body)
    result = r.get("result")
    if not isinstance(result, dict) or "id" not in result:
        return None
    say = lambda x: " or ".join(map(say, x)) if isinstance(x, list) else str(x).replace("minecraft:", "").replace("darktorch:", "").replace("_", " ")
    head = f"Recipe for {say(result['id'])}" + (f" (makes {result['count']})" if result.get("count", 1) > 1 else "")
    kind = r.get("type", "").split(":")[-1].replace("_", " ")
    if "pattern" in r and "key" in r:
        cells = "".join(r["pattern"])
        parts = ", ".join(f"{cells.count(k)} {say(v)}" for k, v in r["key"].items())
        rows = " / ".join(" + ".join(say(r["key"][c]) if c in r["key"] else "empty" for c in row) for row in r["pattern"])
        return f"{head}: {kind}, needs {parts}. Rows from top to bottom: {rows}."
    if "ingredients" in r and all(isinstance(i, dict) and "ingredient" in i for i in r["ingredients"]):   # our own kinds, with counts
        return f"{head}: {kind}, needs " + ", ".join(f"{i.get('count', 1)} {say(i['ingredient'])}" for i in r["ingredients"]) + "."
    if "ingredients" in r and all(isinstance(i, (str, list)) for i in r["ingredients"]):
        names = [say(i) for i in r["ingredients"]]
        parts = ", ".join(f"{names.count(n)} {n}" for n in dict.fromkeys(names))
        return f"{head}: {kind}, needs {parts}" + (", in any arrangement." if "shapeless" in kind else ".")
    return None


def unmarked(sources, scope, free, covers):
    """Things registered in the named packages, and files there that hold a constant, that nobody has marked."""
    found = []
    for rel, body in sources:
        if not rel.startswith(tuple(scope)):
            continue
        listed = any(re.search(e["covers"].get("in", "$^"), rel) or rel.startswith(tuple(covers.of(e, "scope"))) for e in covers.entries if covers.of(e, "scope") or "in" in e["covers"])
        ids = re.findall(r"\bDeferred\w*(?:<[^=;]*>)?\s+\w+\s*=[^;\"]*\"([a-z0-9_]+)\"|\.register\w*\(\s*\"([a-z0-9_]+)\"", body)
        found += [f"darktorch:{a or b}" for a, b in ids if not any(f"darktorch:{a or b}" in x.split() for e in covers.entries for x in covers.of(e, "ids"))]
        if re.search(r"static final [\w.<>\[\]]+ \w+ *=.*\d", body) and not listed:
            found.append(rel.removeprefix("darktorch/"))
    return [t for t in dict.fromkeys(found) if not any(fnmatch.fnmatchcase(t, f) for f in free)]


def without(passage):
    """What can still be read of it with everything on the list shut."""
    gone = set()
    for lines in passage["held"].values():
        if not lines:
            return []
        gone.update(lines)
    return [t for i, t in enumerate(passage["text"].split("\n")) if i not in gone]


def faults(entries, covers, passages, contents):
    """Everything about the list that has to stop the build."""
    for id_, kind, p in sorted(covers.unused):
        yield f"{id_}: nothing matches {kind} \"{p}\" any more, so whatever it hid may be readable"
    for e in entries:
        # Only where the thing itself is spoken of: a bare number is a leak there and means nothing elsewhere.
        thing = e.get("about", "").split(":")[-1].replace("_", " ")
        speaking = [p for p in passages if thing in f"{p['path']} {p['text']}".replace("_", " ").lower()]
        for value in e.get("values", []):
            for p in speaking:
                for t in without(p):
                    if re.search(value, t, re.I):
                        yield f"{e['id']}: \"{value}\" can be read in {p['path']} ({p['kind']}, lines {p['from']}-{p['to']}): {t.strip()[:160]}"
            for pieces in contents.values():
                for t, held in pieces:
                    if not held and re.search(value, t, re.I):
                        yield f"{e['id']}: \"{value}\" can be read in the table of contents: {t.strip()[:160]}"
        for value in e.get("values", []):
            if re.search(value, e.get("hides", ""), re.I):
                yield f"{e['id']}: its hides gives the truth away: \"{value}\""
            if re.search(value, e.get("machine_says", ""), re.I):
                yield f"{e['id']}: its machine_says gives the truth away: \"{value}\""
        covered = "\n".join(t for p in passages if e["id"] in p["held"] for i, t in enumerate(p["text"].split("\n")) if not p["held"][e["id"]] or i in p["held"][e["id"]])
        for n in re.findall(r"\d+(?:\.\d+)?", e.get("revelation", "")):
            if not re.search(rf"(?<![\d.]){re.escape(n)}(?![\d]|\.[1-9])", covered):
                yield f"{e['id']}: its revelation says {n}, which is nowhere in what it covers"


def main(out_dir, generated, release=False):
    repo, passages, contents = pathlib.Path("."), [], {}
    entries, scope, free = (json.loads(read(repo / "oracle" / f"{n}.json")) for n in ("seals", "scope", "free"))
    covers = Covers(entries)

    def add(kind, mod, path, first, last, lines, about="", held=None, whole=()):
        """held: {index in lines: {entry id}}. whole: entries that cover all of it, and its name."""
        for a, b, part in fit(first, last, lines):
            if not any(t.strip() for _, t in part):
                continue
            by = {id_: [] for id_ in whole}
            for k, (i, _) in enumerate(part):
                for id_ in sorted((held or {}).get(i, ())):
                    if id_ not in whole:
                        by.setdefault(id_, []).append(k)
            passages.append({"kind": kind, "mod": mod, "path": path, "from": a, "to": b, "text": "\n".join(t for _, t in part), "about": about, "held": by})

    def add_file(kind, mod, path, lines, spans, about="", head=()):
        """A file in stretches (first, end), each with head put before it."""
        struck, whole = covers.lines(path, lines), covers.whole(path)
        for a, b in spans:
            add(kind, mod, path, a + 1, b, [*head, *lines[a:b]], about, {i - a + len(head): v for i, v in struck.items() if a <= i < b}, whole)

    def every(lines, ids):
        return {i: set(ids) for i in range(len(lines))} if ids else {}

    # The code, and the tables made from it.
    root = repo / "src/main/java"
    sources = [(p.relative_to(root).as_posix(), read(p)) for p in sorted(root.rglob("*.java"))]
    sources = [(rel, body) for rel, body in sources if not SKIP_CODE.search("/" + rel) and not rel.endswith("package-info.java")]
    for rel, body in sources:
        name = rel.rsplit("/", 1)[-1][:-5]
        lines = body.split("\n")
        table, held = ledger(name, rel, lines, covers.lines(rel, lines))
        if table:
            add("ledger", "darktorch", rel, 1, 1, table, name, held, covers.whole(rel))
        add_file("code", "darktorch", rel, lines, windows(lines, CODE_LINES))
    for rel, name, lines, ids in attribute_cards(sources):
        add("card", "darktorch", rel, 1, 1, lines, name, {i: set(covers.named(id_)) for i, id_ in enumerate(ids) if id_}, covers.whole(rel))

    # Data files, ours and those the build made. Tags and the recipe-book advancements say nothing worth asking.
    for base in (repo / "src/main/resources/data", pathlib.Path(generated) / "data"):
        for p in sorted(base.glob("darktorch*/**/*.json")):
            rel = p.relative_to(base).as_posix()
            if re.search(r"/advancement/recipes/|/tags/|/loot_table/blocks/|/worldgen/", rel):
                continue
            body = read(p)
            card = recipe_card(p.stem, body) if "/recipe/" in rel else None
            if card:
                add("card", "darktorch", "data/" + rel, 1, 1, [card], p.stem.replace("_", " "), every([card], covers.named("darktorch:" + p.stem)), covers.whole("data/" + rel))
            else:
                add_file("data", "darktorch", "data/" + rel, body.split("\n"), windows(body.split("\n"), 80))

    # What the game itself shows: one card per named thing.
    things = {}
    for p in sorted((repo / "src/main/resources/assets").glob("darktorch*/lang/en_us.json")):
        if p.parts[-3] == "darktorch_raziel":
            continue
        for key, val in json.loads(read(p)).items():
            parts = key.split(".")
            thing = parts[2] if len(parts) > 2 and parts[1] == "darktorch" else parts[-1]
            things.setdefault(thing, []).append(f"  {key} = {val}")
    for thing, rows in things.items():
        if len(rows) < 2:      # a bare name tells him nothing, and would crowd out what does
            continue
        lines = [f"What the game itself shows for {thing.replace('_', ' ')}:", *rows]
        add("card", "darktorch", "game text", 1, 1, lines, thing.replace("_", " "), every(lines, covers.named("darktorch:" + thing)))

    # The wiki, one passage per section, with the page's title kept on each.
    pages = {}
    for p in sorted((repo / "wiki/pages").glob("*/*.md")):
        mod, body = p.parent.name.replace("-", ""), read(p)
        title = (re.search(r"^title: (.*)$", body, re.M) or [None, p.stem])[1]
        summary = (re.search(r"^summary: (.*)$", body, re.M) or [None, ""])[1]
        path, lines = f"wiki/{p.parent.name}/{p.name}", body.split("\n")
        pages.setdefault(mod, []).append([f"- {title}" + (f": {summary[:90]}" if summary else "") + "\n", covers.whole(path)])
        starts = [0] + [i for i in range(1, len(lines)) if lines[i].startswith("## ")] + [len(lines)]
        add_file("wiki", mod, path, lines, zip(starts, starts[1:]), head=[f"(from the page: {title})"])

    for mod, titles in pages.items():
        contents[mod] = [[f"Pages on {mod}:\n", []], *titles]
    contents.setdefault("darktorch", []).append(["Writings of darktorch:", []])
    contents["darktorch"] += [[f" {rel.replace('darktorch/', '', 1)[:-5]}", covers.whole(rel)] for rel, _ in sources if "/mixin/" not in rel]

    wrong = list(faults(entries, covers, passages, contents))
    if wrong:
        sys.exit("Book of Raziel: the list in oracle/seals.json does not hold:\n  " + "\n  ".join(wrong))
    loose = unmarked(sources, scope, free, covers)
    if loose:
        print("Book of Raziel: told freely, though nobody has marked them (oracle/free.json, or the list): " + ", ".join(loose))
        if release:
            sys.exit("Book of Raziel: a release needs every one of them marked, or -PoracleAllowUnmarked.")

    out = pathlib.Path(out_dir) / "darktorch_raziel"
    out.mkdir(parents=True, exist_ok=True)
    (out / "book.json").write_text(json.dumps({"passages": passages, "contents": contents, "list": [{k: v for k, v in e.items() if k != "covers"} for e in entries]}, ensure_ascii=False, sort_keys=True), encoding="utf-8")
    print(f"Book of Raziel: {len(passages)} passages, {sum(len(p['text']) for p in passages) // 1000} KB of text, {sum(1 for p in passages if p['held'])} of them touched by the list")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], "--release" in sys.argv)
