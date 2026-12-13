**Build trading halls as big as you want, without lagging your world or your server.**

Villagers locked in trading-hall cells still run their full AI every tick: looking for beds, jobs,
paths and each other, even though they can't move. Lazy Villager notices when a villager is trapped
with its job site and pauses that AI. Trading, restocking and leveling keep working like vanilla.

![A trading hall where every librarian is lazy](PASTE-HALL-IMAGE-URL-HERE)

![Benchmark chart](PASTE-CHART-IMAGE-URL-HERE)

| Trading hall | Vanilla | With Lazy Villager |
|---|---|---|
| 100 villagers | 1.73 ms per tick | 0.43 ms (**-75%**) |
| 200 villagers | 4.69 ms per tick | 0.71 ms (**-85%**) |
| 400 villagers | 10.12 ms per tick | 1.46 ms (**-86%**) |

*Server time per tick in an automated benchmark (Fabric, Minecraft 26.4). A server starts to lag
above 50 ms per tick, so this is room for everything else your world does.*

## Features

- **Big lag reduction** for trading halls and villager storage.
- **Nothing changes for players:** trading, prices, restocking (twice a day at the workstation,
  like vanilla), leveling up, curing discounts and reputation all keep working.
- **Server-side only.** Players joining your server don't need it. It also works in singleplayer.
- **Safe by default:** villagers that could need their AI keep it (see below).
- **Wakes up instantly** when it matters: when a villager is hurt or pushed, gets into or out of a
  boat or minecart, or goes to sleep.
- **Admin commands** to see what's happening, and a simple config file.
- **Works with Lithium, ServerCore and C2ME**, tested on every supported version.

## Which villagers become lazy?

A villager only becomes lazy if **all** of these are true:

1. It's **trapped**: it can't walk out of its spot (or it's sitting in a boat or minecart).
2. It **has a job** and its workstation is still there.
3. It's an **adult**, not sleeping, and wasn't hurt in the last 30 seconds.
4. There is **no bed within 8 blocks**, so iron farms and breeders keep working.
5. An admin didn't mark it to stay awake.

If any of this changes (you open its cell, break its workstation, place a bed nearby), it wakes up
within a few seconds and carries on as a normal villager.

## Commands (operators only)

| Command | What it does |
|---|---|
| `/lazyvillager stats` | How many villagers are lazy, per dimension |
| `/lazyvillager why` | Is the villager you're looking at lazy? If not, why not |
| `/lazyvillager keepawake` | This villager always keeps its AI (saved). Run again to undo |
| `/lazyvillager reload` | Reload the config file |

`why` and `keepawake` use the villager you're looking at, or take a target like
`@e[type=villager,limit=1,sort=nearest]`.

## Config

`config/lazyvillager.json`, created on first start:

| Option | Default | What it does |
|---|---|---|
| `enabled` | `true` | Turn the mod on or off without removing it |
| `checkIntervalTicks` | `100` | How often each villager is checked (100 ticks = 5 seconds) |
| `farmBedDistance` | `8.0` | Villagers with a bed this close keep their AI. `0` turns this off |
| `lazyInVehicles` | `true` | Villagers in boats and minecarts can be lazy |
| `restock` | `true` | Lazy villagers restock at their workstation |
| `workSounds` | `true` | Play the work sound when they restock |
| `hurtCooldownTicks` | `600` | How long a hurt villager stays awake (600 = 30 seconds) |

## FAQ

**Will it break my iron farm?**
No. Villagers with a bed within 8 blocks keep their full AI, and iron farms keep beds right next to
their villagers. If you have an unusual design, raise `farmBedDistance` or use `/lazyvillager keepawake`.

**Do I need it on the client?**
Only for singleplayer. On a server, only the server needs it.

**Does it increase FPS?**
It reduces server lag (lower ms per tick, steady 20 TPS), which means no rubber-banding or delayed
blocks near big trading halls. It doesn't change how villagers are drawn, so it isn't an FPS mod.

**Is anything different from vanilla?**
Lazy villagers don't gossip with each other, so a trading hall full of lazy villagers spawns fewer
iron golems. That's usually what you want in a trading hall anyway.

**My villagers show 0 in `/lazyvillager stats` right after a restart.**
With C2ME, chunks load in the background, so villagers appear a few seconds after the server starts.
Run the command again after about 10 seconds.

**Can I remove the mod?**
Yes. Your villagers simply go back to normal. The only thing it saves is the keep-awake flag on
villagers you marked, which vanilla ignores.

## Supported versions

| Minecraft | Fabric | NeoForge |
|---|---|---|
| 26.4 | ✅ (needs Fabric API) | ✅ |
| 26.3 | ✅ (needs Fabric API) | ✅ |
| 1.21.11 | ✅ (needs Fabric API) | ✅ |
| 1.21.1 | ✅ (needs Fabric API) | ✅ |

Found a bug or a villager that doesn't behave? Please report it with `/lazyvillager why` output and
your `logs/latest.log`: PASTE-ISSUES-LINK-HERE

Lazy Villager is open source under the MIT license.
