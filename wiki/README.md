# Server player wiki (Dominion, Dark Torch, Wrought)

A one-page website for players: a homepage to pick a mod, then each mod's pages (items, recipes,
commands, mechanics), with search across all of them.

The site is published with GitHub Pages from `docs/index.html` in the Dark Torch repo
(Settings > Pages > Deploy from a branch > `main`, folder `/docs`), at
https://alex-lacy.github.io/dark-torch/
Merging a change that only touches `wiki/` or `docs/` publishes the site without building or releasing Dark Torch.

## Rebuild after the mods change

From the Dark Torch repo root:

    python3 wiki/build.py --fetch

This uses this Dark Torch checkout, pulls Dominion and Wrought (private, so it uses your git login) and the
vanilla 26.x assets into `wiki/.repos/`, and writes `docs/index.html`. Commit and push that file and
the site updates a minute later. Already have a Dominion checkout? Add `--dominion ../dominion`.

Outside the repo (for example the copy in the Claude project's files), the same command writes
`dist/index.html` instead.

## What updates itself and what doesn't

Filled in from the repos on every build:

- every crafting recipe (`data/<mod>/recipe/*.json`, plus Dark Torch's generated dark/abyssal block recipes from `tools/twins.txt`)
- item names (the mods' `en_us.json`) and item icons (the mods' own textures)
- the token mob list and their stats (`token_mobs.txt`), with pictures from `assets/token-mobs/`
- where things grow, breed and lie (`economy/scarcity.txt`, `economy.txt`)
- the food groups (`diet/food_groups.txt`)
- the list of dark and abyssal twins
- the commit each mod was built from (shown in the footer)

Written by hand (edit when a mechanic changes): the pages in `pages/dominion/`, `pages/dark-torch/` and
`pages/wrought/`.

Wrought is built from its repo like the other two (its default branch). Its pages carry a "Beta" label
while its numbers are placeholders (the `dev` entry in `MODS` in `build.py`).

## Pictures and spoilers

`{{img file.png Caption}}` puts a picture from `assets/pictures/` on a page (several files before the caption sit
side by side). The Wrought tool renders there come from the mod's own sprites, tinted as in game.

The wiki guides players without giving away the secrets: secret recipes and items, and how the bosses fight, are
only hinted at, in a friendly nudge-in-the-right-direction voice. Keep it that way when editing.

## Page format

Each page is a Markdown file. The number in front of the file name sets the order; the rest is the
page's address (`10-scarcity.md` in Dominion is `#dominion-scarcity`; `01-index.md` is the mod's front page).

    ---
    title: Where things come from
    group: Economy              (heading it sits under in the page list)
    summary: One or two sentences shown under the title.
    ---
    ## A section          (sections become the chips at the top of the page and are searchable)
    Normal text, **bold**, *italic*, `code`, [links](#dominion-deeds), lists, and | tables |.
    > **Tip:** a green box.   (**Note:**, **Heads up:** (orange) and **Server:** (grey) work too)

Tags filled in from the repos:

| Tag | Shows |
| --- | --- |
| `{{recipe ns:item ns:item ...}}` | Crafting grids for those items (`darktorch:darken_armor` for the armor recipe) |
| `{{item ns:item}}` | An item's icon and name, inside a sentence |
| `{{token-mobs}}` | All token mobs with filters |
| `{{homes}}` | The where-things-come-from tables with a filter |
| `{{regions}}` | The climate bands and their regions |
| `{{food-groups}}` | Foods by group |
| `{{light-twins}}` | Every light source with its dark and abyssal twin |

The look and the search live in `template.html`; `pages/home.md` holds the homepage's common questions.
