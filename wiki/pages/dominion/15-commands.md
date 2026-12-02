---
title: Commands
group: Reference
summary: Every command a player can use, and the operator tools.
---
## Player commands

| Command | What it does |
| --- | --- |
| `/claim` | Shows the cell you're in: who owns it, or what it costs. Before founding, also what grows, breeds and lies underground there. |
| `/claim map` | The claims map with prices for the cells around you. Same as the inventory's Map button. |
| `/claim pay` | Pays for the cell you're standing in. The deed goes in your pack. |
| `/claim info` | Sums up your territory. |
| `/claim score` | Your victory points and your progress toward each one. |
| `/claim offering` | This week's altar offering, from anywhere. |
| `/claim colour` | Shows your territory colour. |
| `/claim colour <name>` | Picks another free colour. |
| `/claim outline` | Hides or shows the border walls for you. |
| `/claim start` | Opens the start map, until you've founded. |
| `/treaty` | Lists your treaties. |
| `/treaty end <player>` | Ends any treaty between you and that player. |
| `/diet` | Shows your diet: each food group and what's in it. |

## Operator commands

These need operator permissions.

| Command | What it does |
| --- | --- |
| `/dominion where` | Which region you're in, its climate band and centre |
| `/dominion regions` | Every region with its centre, north to south |
| `/dominion tp <biome>` | Teleport to the centre of that biome's region |
| `/dominion vein <ore> [n]` | Teleport above the n-th vein of that ore and print its depth |
| `/dominion refound <player>` | Turn all of that player's land back into wilderness and give them a new Founding Stone |
| `/dominion map` | Write `dominion-map.png` into the world folder |
| `/dominion pregen` | Generate the whole continent in the background. Also `pregen status` and `pregen stop` |
| `/dominion lag` | Tick time and the 5 chunks with the most entities |
| `/dominion flyspeed <x>` | Flying speed multiplier |
| `/dominion nightvision` | Night vision on or off |
| `/dominion light <radius>` | Fill the air around you with light blocks (`light clear <radius>` removes them) |
| `/dominion strip <radius>` | Remove every non-ore block in the radius, so veins hang in the air. Can't be undone |
| `/dominion siege advance <minutes>` | Run the nearest siege camp on |
| `/dominion siege reset` | Clear every siege cooldown |
| `/dominion keepers` | Show or set the Keeper of the Sea's kill count and cooldown |
