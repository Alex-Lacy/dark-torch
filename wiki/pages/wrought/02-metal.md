---
title: Mixing metal
group: Making metal
summary: Metal is a mix, not a label. What goes into the pot decides how hard, tough, heavy and pretty the result is.
---
## One pot, any mix

There are no alloy recipes. Toss anything meltable into a crucible and it mixes, and the game works out the result from real metallurgy. The rules of thumb from real life hold:

- **Gold and copper** mix happily. About three parts gold to one copper hammers up to iron level.
- **Carbon makes steel.** A little carbon in iron makes it harder, best around 0.8%. Past about 2% it's cast iron, which pours easily but cracks under the hammer.
- **Careless mixes make bad metal.** A third each of iron, gold and copper looks lovely and makes a poor tool.

There are no alloy names in game, only the mix. A piece is named for what it is and how it was made (a cast or forged pickaxe head), and the tooltip tells you what's in it.

## What the metal gives your tool

| Tool stat | Comes from |
| --- | --- |
| Mining level | Hardness, with a toughness floor, so hard but brittle metal can fall short. Shown as a number from 1 to 7; Shift shows the vanilla tier it matches |
| Durability | Mostly toughness, plus a little from hardness |
| Speed | Hardness and weight: heavy gold is slow, light copper is quick |
| Damage | Hardness and weight |

Rough guide (placeholders): cast copper mines like wood, hammered copper like stone, hammered arsenical copper like copper, hammered gold with a quarter copper and good steel like iron. The top levels are for the special metals: **level 7** sits above netherite, and no ordinary metal reaches it.

## Ore remembers where it's from

Raw iron, copper and gold carry a **signature**: traces from the biome where they were mined. Most biomes share their climate's ore, but some have their own, and the tooltip tells you what's in it.

A few worth knowing about:

| Where | Ore | Why you'd want it |
| --- | --- | --- |
| Windswept hills | Iron | A touch of manganese: clean, deep-hardening steel |
| Mushroom fields | Iron | Lots of nickel, like sky iron: naturally tough |
| Deep dark | Iron | The trace that makes the best patterned steel |
| Stony peaks | Copper | Arsenic: a harder copper |
| Dripstone caves | Copper | Tin: the only natural tin, and much harder copper |
| Jagged peaks | Gold | A quarter silver: pale and soft |
| Wooded badlands | Gold | Copper: redder, and harder than pure gold |

Some are worse, too: swamp iron carries phosphorus (brittle in the cold), and the sulfur caves' ore is dirty enough that only a smelter handles it well.

> **Tip:** A vanilla furnace still gives you plain vanilla ingots at full yield, with no traces. That's fine for copper and gold you don't care about, and the crucible takes vanilla ingots, nuggets and blocks at full value.

## Testing a mix

You don't have to guess. Two tests cost nothing:

- **Spark test:** sneak-use a piece on a grindstone (just a tap: holding it polishes, see [Moulds and the anvil](#wrought-shaping)). Plain iron throws long streaks, more carbon makes them burst, cast iron gives short dull red sparks, and other metals give none.
- **Touchstone:** stonecut one from blackstone or basalt. Hold it and use it with metal in your other hand: the streak's colour tells you roughly how much gold and silver are in it.

## Parting gold from silver

Gold and silver mix in every proportion, so melting never separates them. A {{item wrought:cementation_pot}} does:

1. Hold the empty pot and use it with clean metal in your other hand, with sand and a clay ball in your pack.
2. Bake the packed pot on a [forge shelf](#wrought-smelting) at 700 C or hotter, but below the metal's melting point.
3. Use it again to open it. The metal comes back with half its silver gone, plus spent cement that melts down to that silver.

Repeat for purer gold.

## Additives

Some things you toss into molten metal aren't metal at all. Each one counts as a nugget's worth, dissolves into the mix, and stays with it through pouring and remelting.

- Effects grow with the additive's **share** of the metal: level 1 at 1%, about 3 at 5%, 5 at 10%, no cap.
- **Every additive costs toughness**, and the first percent costs the most. Hard steels hit the brittle floor first.

| Additive | Effect per level |
| --- | --- |
| Redstone | Mines 8% faster |
| Lapis lazuli | Fortune and looting, one level per two additive levels (up to 3) |
| Glowstone dust | The tool lights up the space around you |
| Diamond, armadillo or turtle scute | Unbreaking |
| Prismarine crystals | Mines faster underwater |
| Nautilus shell | A little faster on foot, and swims more easily |
| Blaze powder or rod | A bit more damage, and fire hurts you less |
| Flint, nether quartz, obsidian, crying obsidian | More damage; the obsidians swing slower and knock back |
| Pointed dripstone | Ignores some armour |
| Spider eye | More damage to spiders and other arthropods |
| Echo shard | More damage to the warden |
| Ominous bottle | More damage to illagers |
| Slime ball | Hits slow the target |
| Sculk vein | A little lifesteal |
| Emerald | Villagers ask less while it's in your pack |
| Gilded blackstone | Any amount: piglins leave you alone unless struck |
| Netherite scrap | Any amount: won't burn in fire. At 10%, survives lava too |
| Gunpowder | Volatile: a chance each hit sets off a small blast. Costs twice the toughness |
| Bone or bone meal | Replanted crops sometimes get a pinch of bone meal |
| Phosphophyllite | Mends itself, slowly |
| World or universal essence (Dark Torch) | A flux: the other additives cost less toughness |
| Grove or terra essence (Dark Torch) | Wood, or soft blocks, break faster |

Two real metals act the same way: **silver** smites the undead, and **gold** slowly mends a tool wherever it's carried.

> **Tip:** Every additive also leaves a pattern in the metal. A heavily speckled tool is one that's close to brittle.
