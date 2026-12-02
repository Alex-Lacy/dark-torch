---
title: Trading
group: Economy
summary: Swap goods safely with a trading post, and see what's been trading lately on the market board.
---
## Trading post

Craft a {{item dominion:trading_post}} from a chest, a barrel and paper, and set it anywhere in your land.

{{recipe dominion:trading_post}}

How a trade works:

1. The post has **two sides of 18 slots**: the owner's on top, the visitor's below.
2. Each of you puts goods **on your own side only**.
3. Both press **Accept**. When both have accepted, the sides swap and each takes the new goods out.

It's built so nobody can cheat:

- Any change to either side takes **both** accepts back.
- An accept pressed within a second of a change doesn't count, so nobody can swap something in at the last moment.
- One owner and one visitor at a time. The visitor side stays that visitor's until they empty it.
- Each side shows what it's **worth**, on the same scale as claim prices (a first bought claim costs about 4), so you can both see whether the swap is even. Goods the economy doesn't price show as "+ N other".

Only you or an ally can break the post, and never while it's open. If it's broken, the owner's side drops, and the visitor's goods go back to the visitor (straight away, or when they next log in).

> **Server:** Some servers set `tradingPostOnBorder = true`, which means the post must be within 2 blocks of the edge of your land.

## Market board

Craft a {{item dominion:market_board}} from a sign, paper and an ink sac. Right-click it to see **the last 10 trades made at any trading post**: what went for what, and when. Names aren't shown.

{{recipe dominion:market_board}}

> **Tip:** Use the market board to see what things are going for before you name a price.

## Why you'll need to trade

From your third claim, part of every price is foreign goods: something you can't make on your land and another player can. The weekly [altar offering](#dominion-victory) asks for them too, even after the land runs out. Crops, animals and ore all have home regions (see [Where things come from](#dominion-scarcity)), and a full diet needs food from several of them (see [Food and diet](#dominion-food)).
