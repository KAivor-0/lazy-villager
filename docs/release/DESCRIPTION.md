Build your trading hall as big as you like without it lagging your world or your server.

A villager locked in a trading cell still runs its full AI every tick. It keeps looking for a bed,
a job, a path and other villagers, even though it can't go anywhere. Lazy Villager spots villagers
that are trapped with their job site and pauses that AI. You can still trade with them, and they
still restock and level up like in vanilla.

![A trading hall where every librarian is lazy](PASTE-HALL-IMAGE-URL-HERE)

![Benchmark chart](PASTE-CHART-IMAGE-URL-HERE)

| Trading hall | Vanilla | With Lazy Villager |
|---|---|---|
| 100 villagers | 1.73 ms per tick | 0.43 ms (-75%) |
| 200 villagers | 4.69 ms per tick | 0.71 ms (-85%) |
| 400 villagers | 10.12 ms per tick | 1.46 ms (-86%) |

*Server time per tick in an automated benchmark (Fabric, Minecraft 26.4). A server starts lagging
once a tick takes more than 50 ms, and the time saved here goes to everything else in your world.*

## Features

- Trading halls and villager storage cost far less server time (see the table above).
- Players won't notice a difference. Prices, restocking (twice a day at the workstation, as in
  vanilla), leveling up, curing discounts and reputation all work as before.
- It only has to be installed on the server, so players can join without it. It works in
  singleplayer too.
- A villager wakes up right away if it gets hurt or pushed, gets into or out of a boat or minecart,
  or goes to sleep.
- Admin commands show which villagers are lazy and why, and a small config file lets you tune it.
- Tested with Lithium, ServerCore and C2ME on every supported version.

## Which villagers become lazy?

A villager only becomes lazy when all of these are true:

1. It can't walk out of its spot, or it's sitting in a boat or minecart.
2. It has a job, and its workstation is still there.
3. It's an adult, it isn't sleeping, and nothing has hurt it in the last 30 seconds.
4. There's no bed within 8 blocks, so iron farms and breeders keep working.
5. No admin has marked it to stay awake.

As soon as one of these stops being true (you open its cell, break its workstation or place a bed
nearby), it wakes up within a few seconds and goes back to being a normal villager.

## Commands (operators only)

| Command | What it does |
|---|---|
| `/lazyvillager stats` | How many villagers are lazy, per dimension |
| `/lazyvillager why` | Whether the villager you're looking at is lazy, and if not, why |
| `/lazyvillager keepawake` | This villager always keeps its AI (saved with the world). Run it again to undo |
| `/lazyvillager reload` | Reloads the config file |

`why` and `keepawake` act on the villager you're looking at. You can also give them a target, such as
`@e[type=villager,limit=1,sort=nearest]`.

## Config

The mod creates `config/lazyvillager.json` the first time it starts:

| Option | Default | What it does |
|---|---|---|
| `enabled` | `true` | Turns the mod on or off without removing it |
| `checkIntervalTicks` | `100` | How often each villager is checked (100 ticks = 5 seconds) |
| `farmBedDistance` | `8.0` | Villagers with a bed this close keep their AI. `0` turns this check off |
| `lazyInVehicles` | `true` | Lets villagers in boats and minecarts become lazy |
| `restock` | `true` | Lazy villagers restock at their workstation |
| `workSounds` | `true` | Plays the work sound when they restock |
| `hurtCooldownTicks` | `600` | How long a hurt villager stays awake (600 ticks = 30 seconds) |

## FAQ

### Will it break my iron farm?

No. Villagers with a bed within 8 blocks keep their full AI, and iron farms keep their beds right
next to the villagers. If your farm is built differently, raise `farmBedDistance` or run
`/lazyvillager keepawake` on its villagers.

### Do I need it on the client?

Only in singleplayer. On a server, only the server needs it.

### Does it increase FPS?

It cuts server lag: ticks take less time and the server holds 20 TPS, so you don't get
rubber-banding or slow block updates near big trading halls. It doesn't change how villagers are
drawn, so your FPS stays the same.

### Is anything different from vanilla?

Lazy villagers don't gossip with each other, so a hall full of them spawns fewer iron golems. Most
people don't want golems wandering around their trading hall anyway.

### Why does `/lazyvillager stats` show 0 villagers right after a restart?

With C2ME installed, chunks load in the background, so villagers show up a few seconds after the
server starts. Run the command again after about 10 seconds.

### Can I remove the mod?

Yes, and your villagers go straight back to normal. The only thing the mod saves is the keep-awake
mark on villagers you flagged, and vanilla ignores it.

## Supported versions

| Minecraft | Fabric | NeoForge |
|---|---|---|
| 26.4 | Yes (needs Fabric API) | Yes |
| 26.3 | Yes (needs Fabric API) | Yes |
| 1.21.11 | Yes (needs Fabric API) | Yes |
| 1.21.1 | Yes (needs Fabric API) | Yes |

If you find a bug or a villager that doesn't behave, please report it here with the output of
`/lazyvillager why` and your `logs/latest.log`: https://github.com/KAivor-0/lazy-villager/issues

Lazy Villager is open source under the MIT license.
