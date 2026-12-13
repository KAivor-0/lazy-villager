# Real-server tests, 0.1.0

Date: 2026-12-13. Each release jar from `dist/` was run on a real (production) server: Fabric server
launcher + Fabric API, or the NeoForge server installer. The test drives the server console the way
an admin would (`tools/server_test.py`):

1. Builds a hall of 200 librarians in 1x1 glass cells, each with its own lectern, plus 1 free villager.
2. Fast-forwards 2 minutes of game time, then checks `/lazyvillager stats` and `/lazyvillager why`.
3. Measures tick time with the mod on, off (config + `/lazyvillager reload`) and on again.
4. Uses `keepawake` on one villager and opens one cell: both must wake up.
5. Restarts the server: the hall must go lazy again, and keep-awake must be remembered.
6. Searches the log for errors or warnings from the mod or its mixins.

## Results: 8 / 8 builds pass all 11 checks

| Build | Checks | Lazy villagers | Tick time, mod off → on |
|---|---|---|---|
| 26.4 Fabric | 11/11 | 200 / 201 | 6.03 → 1.83 ms |
| 26.4 NeoForge | 11/11 | 200 / 201 | 8.77 → 3.50 ms |
| 26.3 Fabric | 11/11 | 200 / 201 | 9.20 → 3.40 ms |
| 26.3 NeoForge | 11/11 | 200 / 201 | 9.53 → 3.40 ms |
| 1.21.11 Fabric | 11/11 | 200 / 201 | 9.67 → 3.73 ms |
| 1.21.11 NeoForge | 11/11 | 200 / 201 | 9.57 → 3.57 ms |
| 1.21.1 Fabric | 11/11 | 200 / 201 | 7.73 → 3.23 ms |
| 1.21.1 NeoForge | 11/11 | 200 / 201 | 8.47 → 3.57 ms |

The free villager (the 201st) correctly keeps its AI everywhere. These servers do more than the
benchmark's test world (a real world, saving, a free villager), so absolute numbers are higher;
the mod still removes about 60-70% of the whole server's tick time.

## In the game window (26.4 Fabric)

A 26.4 client joined the 26.4 Fabric test server as a player. Villagers stand normally in their
cells (no frozen or odd poses), and with a player online the server reported 198 / 201 lazy
(the free one, the kept-awake one and the opened cell keep their AI) at 2.6 ms per tick.

![Trading hall overview](screenshots/26.4-hall-overview.jpg)
![Close-up of lazy librarians](screenshots/26.4-hall-closeup.jpg)

Not covered yet: trading through the trade screen by hand, iron farms and breeders in survival,
Lithium, ServerCore and C2ME: tested, see below.

## With Lithium: 8 / 8 builds pass all 11 checks

Same test with the official Lithium release for each build (from Modrinth, checksums verified).
Lithium loaded with all its options on in every run, and the logs show no mixin conflicts.

| Build | Lithium | Checks | Tick time, mod off → on |
|---|---|---|---|
| 26.4 Fabric | 0.27.0 | 11/11 | 6.07 → 1.90 ms |
| 26.4 NeoForge | 0.27.0 | 11/11 | 5.87 → 2.20 ms |
| 26.3 Fabric | 0.26.6 | 11/11 | 6.17 → 2.43 ms |
| 26.3 NeoForge | 0.26.6 | 11/11 | 6.17 → 2.50 ms |
| 1.21.11 Fabric | 0.21.4 | 11/11 | 6.23 → 3.13 ms |
| 1.21.11 NeoForge | 0.21.4 | 11/11 | 5.90 → 2.67 ms |
| 1.21.1 Fabric | 0.15.4 | 11/11 | 4.87 → 2.80 ms |
| 1.21.1 NeoForge | 0.15.4 | 11/11 | 6.07 → 3.50 ms |

Lithium alone already makes the hall cheaper (the "off" column is lower than without Lithium), and
Lazy Villager still removes about half to two thirds of what is left: the two stack.

## With Lithium + ServerCore + C2ME: 8 / 8 builds pass all 11 checks

The same test with a typical performance server stack: Lithium, ServerCore and C2ME together
(official Modrinth releases, checksums verified; C2ME only publishes alpha builds).

| Build | ServerCore | C2ME | Checks | Tick time, mod off → on |
|---|---|---|---|---|
| 26.4 Fabric | 1.6.0 | 0.4.2-alpha.0.159 | 11/11 | 7.93 → 2.70 ms |
| 26.4 NeoForge | 1.6.0 | 0.4.2-alpha.0.115 | 11/11 | 6.23 → 2.13 ms |
| 26.3 Fabric | 1.5.21 | 0.4.2-alpha.0.126 | 11/11 | 6.20 → 2.43 ms |
| 26.3 NeoForge | 1.5.21 | 0.4.2-alpha.0.110 | 11/11 | 6.27 → 2.40 ms |
| 1.21.11 Fabric | 1.5.15 | 0.4.0-alpha.0.28 | 11/11 | 6.13 → 3.00 ms |
| 1.21.11 NeoForge | 1.5.15 | 0.3.6+alpha.0.80 | 11/11 | 6.43 → 2.80 ms |
| 1.21.1 Fabric | 1.5.19 | 0.4.0-alpha.0.30 | 11/11 | 5.93 → 2.93 ms |
| 1.21.1 NeoForge | 1.5.19 | 0.4.0-alpha.0.124 | 11/11 | 5.40 → 2.73 ms |

Notes:
- With C2ME, chunks and their entities load in the background a few seconds after the server
  says "Done". Right after a restart `/lazyvillager stats` can briefly show 0 villagers; about
  10 seconds later all 201 are back, lazy, with keep-awake remembered. Nothing is lost. (FAQ item.)
- C2ME logs a mixin warning about its optional ScalableLux support when ScalableLux isn't
  installed. That is C2ME's own message, unrelated to Lazy Villager.
- No mixin errors or conflicts with Lazy Villager on any build.

## Older loader builds

The jars accept any NeoForge build of their Minecraft version and Fabric Loader 0.15 or newer.
Checked on 1.21.1 with Fabric Loader 0.16.14 and NeoForge 21.1.100: both pass all 11 checks.

## Re-run

```
python tools/server_test.py <server folder> <minecraft version> <fabric|neoforge>
```

The server folder must already hold the loader. On Windows, keep its path short (NeoForge's
libraries go past the 260-character path limit in deep folders).
