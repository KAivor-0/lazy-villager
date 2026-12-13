# Lazy Villager: Project Plan

Name: **Lazy Villager** (mod id `lazyvillager`, package `com.lazyvillager`)
Started: 2026-12-13

## 1. Goal

Villagers trapped in trading-hall cells stop running their AI, so big trading halls no longer lag
worlds and servers. Trading, restocking, leveling and curing discounts still work as in vanilla.

Pitch: *"Build trading halls as big as you want without lagging your world or your server."*

Server-side only. Works in singleplayer (the integrated server) and on dedicated servers. Players
joining a server do not need to install it.

## 2. Versions and loaders

State of the game (Dec 2026):
- Latest stable Java release: **26.4** (Dec 2026). NeoForge for 26.4 is still beta.
- 26.x servers: ~47% of servers; 1.21.x: ~42% (1.21.11 alone ~26%).
- **1.21.1 NeoForge** is the biggest modpack version in 2026.
- Since 26.1 the game ships **unobfuscated**: no Yarn, Mojang names only, Java 25, new Loom plugin.

### Targets

| Priority | Minecraft | Loaders | Why |
|---|---|---|---|
| 1 (main dev) | **26.4** | Fabric, NeoForge (beta) | Latest stable, easiest code (unobfuscated) |
| 2 | **26.3** | Fabric, NeoForge | Previous release, still widely used |
| 3 | **1.21.11** | Fabric, NeoForge | Last 1.21 release, still ~26% of servers |
| 4 | **1.21.1** | NeoForge, Fabric | Biggest modpack version (ATM10, etc.) |
| Later / maybe | 1.20.1 | Forge, Fabric | Older packs (ATM9). Only if people ask |

Skipped: 1.21.2 to 1.21.10 (few users, people moved to 1.21.11 or 26.x).

### Toolchain

- **Mojang names everywhere.** On 1.21.x we use official Mojang mappings too, so the same code
  works on every version with few changes.
- Project layout: `common` (shared code, compiled into each jar) + `fabric` + `neoforge`.
- Multi-version (no Stonecutter needed, the differences turned out small): one build, one version at a time
  with `-Pmc=<version>` (default 26.4). Per-version loader versions in `versions/<mc>.properties`.
  - Shared code is written for 26.x. Older versions get it copied with a few text renames (`build.gradle`).
  - Code that really differs: `common/src/<era>/java` (`Compat`, save mixin), `common/src/<era>-gametest/java`
    (`TestCompat`), `common/src/versions/<mc>/java` (single files), `<loader>/src/gametest-<era>/java`
    (1.21.1's old game test system).
  - `build-all.ps1` / `build-all.sh` build every version into `dist/`.
- Java 25 for 26.x builds, Java 21 for 1.21.x builds. Gradle 9.9.4, Loom 1.20.2 (`fabric-loom-remap` +
  Mojang mappings on 1.21.x), ModDevGradle 2.0.150.
- No dependencies besides Fabric API on Fabric. Config is our own small JSON file.
- This PC: Avast scans HTTPS, so Java needs `-Djavax.net.ssl.trustStoreType=Windows-ROOT`
  (already in `gradle.properties` and the dev run configs; set `JAVA_OPTS` to the same for `gradlew`).

## 3. How it works

### 3.1 Which villagers become lazy

A villager becomes lazy only if **all** of these are true:
1. It is **trapped**: it can't step into any of the 4 neighbouring blocks (walls 2 high, or
   anything taller than a step; wooden doors count as open), or it sits in a boat or minecart.
2. It **has a job site** that still exists (so unemployed villagers and nitwits keep their AI).
3. It is **not a baby**, not sleeping, not recently hurt.
4. It has **no bed within 8 blocks** (iron farms keep beds right next to their villagers).
5. It is not kept awake by an admin, and the mod is enabled in the config.

Each villager is checked every 5 seconds (configurable), spread out by entity id.

### 3.2 What stops

The brain tick: sensors, pathfinding, schedules, looking for jobs/beds, wandering, panicking,
gossiping. This is where almost all villager lag comes from.

### 3.3 What keeps working (matches vanilla)

- Trading, prices, curing discounts, reputation, gossip decay.
- Leveling up (instant on trade in 26.4, no brain needed).
- Restocking: done by our lazy tick with vanilla's own rules (see section 8).
- Looking at the player who is trading.
- Damage, death, lightning, zombie conversion, saving and loading.

### 3.4 Waking up

Immediately when: hurt (then stays awake 30 s), moved/pushed, gets in or out of a vehicle,
falls asleep. At the next check when: the cell is opened, the job site block is gone, a bed is
placed nearby, or the config/admin says so. Its brain memories are kept, so it continues normally.

### 3.5 Player and admin controls

- Config file `config/lazyvillager.json` (created on first start, `/lazyvillager reload` to apply):
  `enabled`, `checkIntervalTicks` (100), `farmBedDistance` (8.0, 0 = off), `lazyInVehicles`,
  `restock`, `workSounds`, `hurtCooldownTicks` (600).
- Commands (operators only):
  - `/lazyvillager stats`: how many villagers are lazy, per dimension.
  - `/lazyvillager why [villager]`: is it lazy, and if not, why not.
  - `/lazyvillager keepawake [villager]`: this villager always keeps its AI (saved with it). Run again to undo.
  - `/lazyvillager reload`: re-read the config.
  - Without a target, `why` and `keepawake` use the villager you are looking at (8 blocks).

## 4. Risks

| Risk | Status |
|---|---|
| Restocking breaks | Covered by a game test on both loaders |
| Iron farms or breeders stop | Bed rule + job rule; game tests cover both. Still test 2 real iron farm designs |
| Conflicts with Lithium, ServerCore, C2ME, "Let Me Get Out", other villager mods | Lithium, ServerCore, C2ME: none (tested). Villager mods to test |
| Vanilla code differs between 1.21.1, 1.21.11 and 26.x | Done: small Compat classes per era, all tests pass on every version |
| Villager looks "frozen" in a weird pose | Looks at its customer; check visually in a real client |

## 5. Work phases

1. **Setup** (DONE): common + fabric + neoforge project, builds for 26.4, both load in dev.
2. **Read vanilla code** (DONE): see section 8.
3. **Core** (DONE): trap detection + skipping the brain tick.
4. **Restock** without the brain (DONE).
5. **Wake-up rules, config file, commands** (DONE).
6. **NeoForge** (DONE): the same 10 shared game tests pass on Fabric and NeoForge
   (`./gradlew :fabric:runGameTest` and `./gradlew :neoforge:runGameTestServer`).
7. **Testing**:
   - Game tests (DONE): trapped vs. free villager, wake on open, unemployed, bed rule, boat,
     restock, keep-awake, keep-awake saved, commands.
   - Manual (TODO): real trading hall in a client, iron farm, breeder, minecarts.
   - Real servers (DONE): all 8 release jars pass 11 checks on real servers (`docs/REAL-SERVER-TESTS.md`),
     26.4 also looked at in the game window.
   - Compatibility (DONE): Lithium alone, and Lithium + ServerCore + C2ME together: all 8 builds pass.
8. **Benchmark** (DONE): automated, see `benchmarks/RESULTS.md`. 200 villagers: 4.69 -> 0.71 ms/tick
   (-85%), 400 villagers: 10.12 -> 1.46 ms/tick (-86%), same on NeoForge.
   Re-run: `./gradlew :fabric:runGameTest -Pbenchmark -Pvillagers=200`.
9. **Backports** (DONE): 26.3, 1.21.11 and 1.21.1, Fabric + NeoForge. All game tests pass on all 8
   builds. 1.21.1 benchmark: 200 villagers 5.49 -> 0.99 ms/tick (-82%).
10. **Release**: Modrinth + CurseForge pages, icon, benchmark chart, FAQ ("does it break iron
    farms?"), source on GitHub.

## 6. Done means

- A 200-villager hall costs close to nothing in MSPT. (Met: -85%.)
- Trading, restock, leveling and curing behave like vanilla in side-by-side tests.
- Iron farms and breeders work unchanged.
- Builds for 26.4 and 26.3 (Fabric + NeoForge), 1.21.11 and 1.21.1, published. (Built and tested; not published yet.)

## 7. Open questions

- ~~Final mod name~~ -> Lazy Villager.
- Which loader and template MobLOD used (to reuse its setup).
- Do we want 1.20.1 Forge at all?
- License (currently "All Rights Reserved").

## 8. Vanilla 26.4 findings (phase 2)

Class: `net.minecraft.world.entity.npc.villager.Villager` (moved from `npc` in 1.21.11+).
NeoForge's patches to this class don't touch anything we hook.

### Where the lag is
`Villager.customServerAiStep(ServerLevel)` calls `this.getBrain().tick(level, this)`.
`Brain.tick` = forget expired memories -> run 9 sensors (nearest entities, players, items, beds,
hostiles, babies, secondary POIs, golems, hurt-by) -> start/tick behaviors (pathfinding, POI search,
wandering, gossiping...). This is the expensive part, and the **only** thing we skip.

**Hook:** `VillagerMixin` wraps the `Brain.tick` call (MixinExtras `@WrapOperation`). If the villager
is lazy, the brain tick is skipped and `LazyLogic` runs a cheap "lazy tick" instead. Everything else in
that method keeps running (trade reputation event + happy particles, raid splash, stop trading if no
offers). The mixin also saves the keep-awake flag.

### What works without the brain (no extra code)
- Trading: `mobInteract` -> `startTrading`.
- Level-up: instant inside `rewardTradeXp()` (no timer in 26.4). Regeneration effect too.
- Trade reputation: posted in `customServerAiStep` after the brain tick.
- Curing discounts, hurt/killed reputation: `onReputationEventFrom`.
- Gossip decay: `Villager.tick()`.
- Lightning -> witch, zombie conversion, saving/loading.

### What needs our code
1. **Restocking.** Vanilla only restocks in the `WorkAtPoi` behavior: during the WORK activity, every
   300 ticks with a 50% chance, within 1.73 blocks of the `JOB_SITE`; then sets `LAST_WORKED_AT_POI`,
   plays the work sound, `if (shouldRestock(level)) restock();`. Our lazy tick does the same, with the
   activity read from `EnvironmentAttributes.VILLAGER_ACTIVITY`. `shouldRestock` keeps vanilla's
   2-per-day limit, cooldown and new-day reset.
2. **Looking at the trading player.** `getLookControl().setLookAt(customer)`; `lookControl.tick()`
   still runs in `Mob.serverAiStep`.
3. **Losing the job when the workstation is broken.** We wake the villager when its job site POI is
   gone; vanilla's `ValidateNearbyPoi` + `ResetProfession` handle the rest.

### Gotchas found while testing
- A newly placed workstation is registered as a POI one tick later.
- The brain is built around the profession at the time it's created; vanilla calls
  `refreshBrain` when a villager gets a job. Tests must do the same.

### Accepted differences from vanilla
- Lazy villagers don't gossip with neighbours, so trading halls spawn fewer iron golems. FAQ item.
- Memories with a timer (e.g. `GOLEM_DETECTED_RECENTLY`) pause while lazy and continue on wake.
