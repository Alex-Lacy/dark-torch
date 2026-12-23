"""Packs what the Book of Raziel knows into one searchable file, at build time.

python3 tools/pack_raziel.py OUT_DIR GENERATED_DIR   (run by gradle/raziel.gradle, from the repository's root)

Reads the mod's own Java, data files, game text and the wiki, and writes OUT_DIR/darktorch_raziel/book.json:
  passages: [{kind, mod, path, from, to, text, about}]   kind is ledger, card, code, data or wiki; about is the one
                                                  thing a card or ledger describes, by name
  contents: {mod: text}                           a short table of contents for the prompt
Because the build that makes the jar makes this, it can't drift from the code. Nothing in it is written by hand except
the wiki. Searching happens in darktorch.raziel.core.Book.
"""
import json, os, pathlib, re, sys

# Not in the Book: tests, and the Book's own workings (he is never given his own instructions, limits or costs).
SKIP_CODE = re.compile(r"/(gametest|raziel|sweep)/")
MAX_TEXT = 2600                       # the longest passage, in characters
CODE_LINES = 30


def read(p):
    return p.read_text(encoding="utf-8", errors="replace")


def windows(lines, size):
    """Fixed windows, nudged to end on a blank line so that methods mostly stay whole."""
    i = 0
    while i < len(lines):
        j = min(len(lines), i + size)
        for k in range(j, min(len(lines), j + 10)):
            if not lines[k - 1].strip():
                j = k
                break
        yield i + 1, j, "\n".join(lines[i:j])
        i = j


def fit(first, last, text):
    """Splits a passage that is too long to be handed over whole, so nothing is ever cut off unseen."""
    if len(text) <= MAX_TEXT:
        yield first, last, text
        return
    lines, start, cur, size = text.split("\n"), 0, [], 0
    for i, line in enumerate(lines):
        while len(line) > MAX_TEXT:            # one enormous line: cut it at a space
            cut = line.rfind(" ", 1, MAX_TEXT)
            cut = MAX_TEXT if cut < 1 else cut
            if cur:
                yield min(last, first + start), min(last, first + i), "\n".join(cur)
                cur, size = [], 0
            yield min(last, first + i), min(last, first + i), line[:cut]
            line, start = line[cut:], i
        if cur and size + len(line) + 1 > MAX_TEXT:
            yield min(last, first + start), min(last, first + i - 1), "\n".join(cur)
            cur, start, size = [], i, 0
        cur.append(line)
        size += len(line) + 1
    if cur:
        yield min(last, first + start), last, "\n".join(cur)


def ledger(name, rel, text):
    """Every fixed number or text in a class, with the comment above it: the Book's own table of measures."""
    rows, comment = [], []
    for line in text.split("\n"):
        t = line.strip()
        if t.startswith(("/**", "*", "//")):
            comment.append(t.strip("/* "))
            continue
        if re.search(r"static final [\w.<>\[\]]+ \w+ *=.*[\d\"]", t) and "DeferredItem" not in t and "EntityDataAccessor" not in t:
            note = " ".join(c for c in comment if c)[:400]
            rows.append((f"  // {note}\n" if note else "") + "  " + re.sub(r"^(public |private |protected )?static final ", "", t))
        comment = []
    return f"Measures of {name} (every fixed number in {rel})\n" + "\n".join(rows) if rows else None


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
            yield rel, name, (f"The attributes the game registers for {name} (its health, armour and the like; armour reduces every "
                        "blow that lands):\n" + "\n".join(f"  {k} = {v}" for k, v in found.items())
                        + (f"\n  anything not listed is as for {base.group(1)}" if base else ""))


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


def main(out_dir, generated):
    repo, passages, contents = pathlib.Path("."), [], {}

    def add(kind, mod, path, first, last, text, about=""):
        for a, b, t in fit(first, last, text):
            if t.strip():
                passages.append({"kind": kind, "mod": mod, "path": path, "from": a, "to": b, "text": t, "about": about})

    # The code, and the tables made from it.
    root = repo / "src/main/java"
    sources = [(p.relative_to(root).as_posix(), read(p)) for p in sorted(root.rglob("*.java"))]
    sources = [(rel, body) for rel, body in sources if not SKIP_CODE.search("/" + rel) and not rel.endswith("package-info.java")]
    for rel, body in sources:
        name = rel.rsplit("/", 1)[-1][:-5]
        table = ledger(name, rel, body)
        if table:
            add("ledger", "darktorch", rel, 1, 1, table, name)
        for a, b, text in windows(body.split("\n"), CODE_LINES):
            add("code", "darktorch", rel, a, b, text)
    for rel, name, text in attribute_cards(sources):
        add("card", "darktorch", rel, 1, 1, text, name)

    # Data files, ours and those the build made. Tags and the recipe-book advancements say nothing worth asking.
    for base in (repo / "src/main/resources/data", pathlib.Path(generated) / "data"):
        for p in sorted(base.glob("darktorch*/**/*.json")):
            rel = p.relative_to(base).as_posix()
            if re.search(r"/advancement/recipes/|/tags/|/loot_table/blocks/|/worldgen/", rel):
                continue
            body = read(p)
            card = recipe_card(p.stem, body) if "/recipe/" in rel else None
            if card:
                add("card", "darktorch", "data/" + rel, 1, 1, card, p.stem.replace("_", " "))
            else:
                for a, b, text in windows(body.split("\n"), 80):
                    add("data", "darktorch", "data/" + rel, a, b, text)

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
        add("card", "darktorch", "game text", 1, 1, f"What the game itself shows for {thing.replace('_', ' ')}:\n" + "\n".join(rows), thing.replace("_", " "))

    # The wiki, one passage per section, with the page's title kept on each.
    pages = {}
    for p in sorted((repo / "wiki/pages").glob("*/*.md")):
        mod, body = p.parent.name.replace("-", ""), read(p)
        title = (re.search(r"^title: (.*)$", body, re.M) or [None, p.stem])[1]
        summary = (re.search(r"^summary: (.*)$", body, re.M) or [None, ""])[1]
        pages.setdefault(mod, []).append(f"{title}" + (f": {summary[:90]}" if summary else ""))
        lines, start = body.split("\n"), 0
        for i in list(range(1, len(lines))) + [len(lines)]:
            if i == len(lines) or lines[i].startswith("## "):
                add("wiki", mod, f"wiki/{p.parent.name}/{p.name}", start + 1, i, f"(from the page: {title})\n" + "\n".join(lines[start:i]))
                start = i

    names = sorted({rel.replace("darktorch/", "", 1)[:-5] for rel, _ in sources if "/mixin/" not in rel})
    for mod, titles in pages.items():
        contents[mod] = f"Pages on {mod}:\n" + "\n".join("- " + t for t in titles)
    contents["darktorch"] = contents.get("darktorch", "") + "\nWritings of darktorch: " + ", ".join(names)

    out = pathlib.Path(out_dir) / "darktorch_raziel"
    out.mkdir(parents=True, exist_ok=True)
    (out / "book.json").write_text(json.dumps({"passages": passages, "contents": contents}, ensure_ascii=False, sort_keys=True), encoding="utf-8")
    print(f"Book of Raziel: {len(passages)} passages, {sum(len(p['text']) for p in passages) // 1000} KB of text")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
