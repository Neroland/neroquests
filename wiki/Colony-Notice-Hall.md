# Colony Notice Hall

The **Notice Hall** is a building for [NeroColonies](https://www.curseforge.com/minecraft/mc-mods/nerocolonies). Its
Clerk puts up what the Nerans ask for, new every day, and you get a reward for bringing it. It needs NeroColonies
1.15.0 or later. Without NeroColonies nothing changes: the building is only data, and NeroQuests gets no new block or
item from it.

![The three levels of the Notice Hall](https://raw.githubusercontent.com/Neroland/neroquests/main/art/colony/neroquests_notice_hall.png)

## The building

| Level | Size (W x D x H) | Colony stage | Notices a day | What is new |
| --- | --- | --- | --- | --- |
| Notice Hall I | 15 x 9 x 18 | Settled | 2 | A hall with a clock tower over the door, notice boards, a desk for the Clerk and a [Signal Relay](Signal-Relay.md) |
| Notice Hall II | 17 x 13 x 23 | Growing | 3 | A deeper hall with dormer windows, more boards, benches and a taller tower |
| Notice Hall III | 21 x 19 x 29 | Thriving | 4 | The tallest tower, two corner pavilions and room for a whole town meeting |

![Inside the Notice Hall](https://raw.githubusercontent.com/Neroland/neroquests/main/art/colony/neroquests_notice_hall_inside.png)

The colony builds it when everything on the bill is in storage: Neroland Core's metals and glass, a Signal Relay and
Answering Lights, which you craft. A colony can have one Notice Hall.

## Doing a notice

1. `/nerocolonies jobs notices` lists the notices of the day. You can also right-click the Clerk.
2. Hold what is asked for and right-click the Clerk, or use `/nerocolonies jobs deliver <number>`.
3. The goods go to the colony's storage and the reward goes to you.

Every member of the colony can do a notice, and each can be done once a day.

## What the Nerans ask for

| You bring | You get |
| --- | --- |
| 32 Oak Logs | 2 Emeralds |
| 32 Spruce Logs | 2 Emeralds |
| 64 Cobblestone | 1 Emerald, 16 Torches |
| 32 Glass | 3 Emeralds |
| 16 Bricks (blocks) | 3 Emeralds |
| 32 Clay Balls | 2 Emeralds |
| 32 Coal | 3 Emeralds |
| 16 Iron Ingots | 4 Emeralds |
| 24 Copper Ingots | 2 Emeralds, 4 Ferronickel Nuggets |
| 8 Gold Ingots | 5 Emeralds |
| 32 Redstone Dust | 3 Emeralds |
| 16 Lapis Lazuli | 2 Emeralds, 4 Bottles o' Enchanting |
| 16 Bread | 3 Emeralds |
| 16 Cooked Cod | 3 Emeralds |
| 24 Baked Potatoes | 2 Emeralds |
| 6 Pumpkin Pies | 3 Emeralds, 1 Honey Bottle |
| 1 Cake | 4 Emeralds, 2 Bottles o' Enchanting |
| 4 Honey Bottles | 4 Emeralds |
| 16 White Wool | 3 Emeralds |
| 12 Leather | 3 Emeralds |
| 24 String | 2 Emeralds, 16 Arrows |
| 32 Bone Meal | 2 Emeralds |
| 12 Gunpowder | 3 Emeralds, 8 Firework Rockets |
| 24 Paper | 2 Emeralds |
| 6 Books | 3 Emeralds, 3 Bottles o' Enchanting |
| 2 Compasses | 4 Emeralds, 2 Empty Maps |
| 8 Lanterns | 2 Emeralds |
| 16 Amethyst Shards | 3 Emeralds, 1 Answering Light |
| 12 Poppies | 1 Emerald, 1 Honey Bottle |
| 8 Ferronickel Ingots | 4 Emeralds, 3 Iridium Nuggets |
| 4 Nero Alloy Ingots | 4 Emeralds, 3 Starsteel Nuggets |

## Good to know

- Notices are not quests. They need no quest book and change no quest progress. For contracts that pay credits see
  [Daily contracts](Daily-Contracts.md).
- The Signal Relay in the hall is an ordinary one. It shows your world's progress in [The Long
  Signal](The-Long-Signal.md) and you can use it like any other.
- The owner can switch the job off with `/nerocolonies jobs switch notices off`.
- The colony remembers that a notice was done and never by whom. NeroQuests stores nothing for it.

## For pack makers

The files are in `data/neroquests/nerocolonies/blueprints/` and
`data/neroquests/nerocolonies/duties/notice_hall.json`. A data pack can replace any of them, for example to put up
notices of your own.
