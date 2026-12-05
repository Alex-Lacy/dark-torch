---
title: Crucibles, smelter and forge
group: Making metal
summary: Melt small batches in a crucible, bulk ore in a fire brick smelter you build, and keep work hot at the forge hearth.
---
## The crucible

{{recipe wrought:crucible wrought:small_crucible}}

The {{item wrought:crucible}} holds 9 ingots of metal and dross together. **Set it on a heat source**, then right-click it with metal or just toss metal in.

| Heat source | About |
| --- | --- |
| Lava | 1,120 C |
| Soul fire | 850 C |
| Fire, lit soul campfire | 800 C |
| Lit campfire | 750 C |
| Magma block | 550 C |

Copper (1,085 C) and gold (1,064 C) need lava; most copper-gold and gold-silver mixes melt a little lower. Iron needs the forge hearth below.

- Metal goes in from your **main hand** (the off hand never adds anything), or toss it in. If the pot is full, tossed metal tips back out.
- An **empty hand** reads it: what's in it, how hot, and how much dross. Sneaking with anything but a shovel reads it too.
- **Sneak with an empty hand** to pour.
- **Sneak with a shovel** to skim the dross off as slag. A little metal clings to slag, so it can be remelted later.
- Raw ore goes in too, but it's mostly rock: a crucible keeps a third of its metal. Use a smelter for ore.

The **small crucible** holds 3 ingots (one small head). It heats faster and **keeps its contents as an item**, so you can fill it, carry it to the mould and pour. What's inside keeps cooling as you carry it, about half a minute before it sets.

## The forge

{{recipe wrought:hearth wrought:bellows wrought:forge_shelf}}

Three blocks that work together:

- The {{item wrought:hearth}} burns charcoal or coal. Add fuel by hand and light it with flint and steel. It idles around 850 C.
- A {{item wrought:bellows}} set against it blows it towards 1,600 C. Hold use to keep pumping (a redstone pulse works too). Fuel burns up to three times as fast.
- A {{item wrought:forge_shelf}} set against the hearth holds two pieces. The spot nearest the hearth is **in the fire**, the other is a **warm ledge** (about 200 C at idle, 350 C at full blast), just right for tempering.

A crucible set on top of the hearth melts iron, once there's carbon in it. See [Quench and temper](#wrought-heat-treatment).

## The smelter

The smelter is the bulk route for ore. It gets all the metal, runs the rock off as slag, burns off sulfur, and holds far more than a crucible.

{{recipe wrought:unfired_fire_brick wrought:fire_bricks wrought:smelter}}

Fire unfired fire bricks in a furnace to get fire bricks.

### Building it

1. Place the {{item wrought:smelter}} base with its taps facing you. It's one corner of a two-by-two square.
2. Finish the square with three fire brick blocks.
3. Stack one to five two-by-two layers of fire bricks on top. Once complete, the shaft hollows out.
4. Use an empty hand on the base to read it. It tells you if the shaft isn't complete.

| Layers | Holds | Full blast |
| --- | --- | --- |
| 1 | 16 ingots | about 1,100 C |
| 2 | 32 | 1,200 C |
| 3 | 48 | 1,300 C |
| 4 | 64 | 1,400 C |
| 5 | 80 | 1,550 C |

> **Heads up:** Leave the top **open to the sky**. Under a roof the smoke fills the room, and thick smoke poisons whoever stands in it. A really big hall counts as open air.

### Running it

1. **Charge it:** toss charcoal and ore onto the top, use them on the base, or feed it from a hopper above the shaft. Ingots, old tools and metal-bearing slag go in too.
2. **Light** the base with flint and steel. On its own it idles too cool to melt much.
3. Set **one bellows against the tuyere**, the outer side of the base block, away from the shaft, and pump. A bellows anywhere else does nothing (it tells you so). A taller shaft burns more fuel.
4. **Tap the slag:** sneak-use the upper half of the base with an empty hand. The slag runs out in front.
5. **Tap the metal:** put a crucible or mould in front and sneak-use the lower half. The tap plugs itself when what's in front is full.

Things to know:

- Tap the metal with slag still in the shaft and some follows it in as dross.
- Open the tap with nothing in front and the metal runs onto the ground as cakes.
- Something in the shaft that won't melt? **Use a shovel on the top** to rake the last unmelted piece back out, as it went in.
- The smelter's screen lists everything in the melt, largest share first, and what hasn't melted yet with the heat it needs.
- **Iron soaks up carbon from the fuel**, so it always comes out as cast iron. Fine it to steel in a crucible on the hearth.
- **Don't run it hotter than you need.** Far above the metal's melting point, metal burns away into the slag, and very hot iron picks up silicon and turns brittle.
- The **lining wears** while it runs hot. Read the base to see how it's doing, and use a clay ball on it to patch it. A breached lining leaks molten metal.

> **Tip:** Coal works as fuel, but its sulfur ends up in iron. Charcoal is clean. A fire burning mostly coal shows it: yellow puffs in the smoke.
