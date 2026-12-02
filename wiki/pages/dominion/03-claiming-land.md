---
title: Claiming land
group: Land
summary: How cells are priced, how to pay for them, and how to see borders.
---
## Cells

Land is a grid of cells. The cell size is set when the world is made so that an equal share is about **100 cells per player**. In a default world that's 4 × 4 chunks, or 64 × 64 blocks.

New land must **share an edge** with land you already own, except with a deed (see [Land deeds](#dominion-deeds)) or an [outpost](#dominion-outposts).

## What a cell costs

- Prices are paid in **goods from your own biomes**. A forest owner pays in logs, a desert owner in sand and cactus, and so on.
- Prices **rise as you grow**, counting every cell you've ever bought. Selling land doesn't make the next one cheaper.
- From your **third claim**, part of the price is **foreign goods**: something you can't make on your own land but another player can. That's when trading starts to matter.
- Foreign goods are asked from **each other player in turn**, so everyone's goods get wanted about equally. If nobody can supply anything yet, the whole price is in your own goods, so you're never stuck.
- A cell's price is fixed. It never rerolls, so there's no point checking again later for a cheaper one.
- **Shape counts.** A cell with 3 of its 4 sides already yours is **20% off** (filling in a gap). A cell that touches only one of your cells, corners included, costs **10% more** (a narrow spur).
- **Villagers** help: each villager living in one of your cells takes **2% off** the cells around it (the 8 next to it), up to 5%. Villagers with a **bed and a workstation** take 2% each again, up to 10% more. The claim table shows the discount on each cell, so villages are worth having, and worth housing.

> **Tip:** `/claim` in any cell tells you who owns it, or what it costs you.

## Claim table

The {{item dominion:claim_table}} is in your settler's supplies. Craft more from a cartography table and a compass.

{{recipe dominion:claim_table}}

Set it down and right-click it to see a map of the cells around it: your land, other players' land, open cells with their prices, wilderness and sea. Cells are tinted by biome. The arrows pan across the whole continent, and `-` and `+` (the buttons, the keys or the mouse wheel) zoom from 9 × 9 to 27 × 27 cells. Click a cell for details, and **pay for any open cell on the map** while you stand at the table.

The table takes the goods **from your pack first, then from chests and barrels within 4 blocks of it** in your own land. Stockpile a big price in chests beside it and pay in one go.

## Paying without a table

- `/claim map` shows the same map anywhere, but you can only pay for the cell you're standing in.
- `/claim pay` takes the goods and the cell you're standing in. The deed goes into your pack.
- `/claim info` sums up your territory.

## Your colour and your borders

- Each player has a territory colour, used on maps and borders. There are no blues, since they read as water on the map. `/claim colour` shows yours, and `/claim colour <name>` picks another free one.
- Borders near you show as a **glowing wall about 2.5 blocks tall with a line on the ground** in the owner's colour, within 64 blocks. `/claim outline` hides or shows it for you.
- With **F3+G** (chunk borders) on, claim cell borders near you show as dark see-through walls.
- With a shader pack (Iris or Oculus), borders also show as coloured dust. In `dominion-client.toml`, `borderStyle` picks WALL, PARTICLES, BOTH or AUTO.

## Claiming the sea

Open sea far from land can be claimed too, cell by cell outward from your land. It's how you get to mine ocean monuments and ruins.

## Optional map mods

JourneyMap on your client shows territories on its minimap. If the server runs BlueMap, its web map shows them too.
