# Lazy Villager benchmark results

Date: 2026-12-13 · Minecraft 26.4 (plus one 1.21.1 run) · Fabric Loader 0.20.1 / NeoForge 26.4.0.25-beta · Java 25 (Java 21 on 1.21.1)

**Setup:** automated game test (`LazyVillagerBenchmark`). Librarians, each in its own 1x1 cell with a
lectern (a typical trading hall). The server's tick time (MSPT, milliseconds per tick) is measured over
1 minute of game time per phase: mod OFF → mod ON → mod OFF again, in the same world.
The second OFF phase checks that the gain isn't the JVM warming up.

Lower is better. A server lags when MSPT goes above 50.

| Villagers | Loader | Mod off (avg of both off phases) | Mod on | Saved |
|---:|---|---:|---:|---:|
| 100 | Fabric | 1.73 ms | 0.43 ms | 75% |
| 200 | Fabric | 4.69 ms | 0.71 ms | 85% |
| 200 | NeoForge | 4.92 ms | 0.81 ms | 84% |
| 400 | Fabric | 10.12 ms | 1.46 ms | 86% |
| 200 | Fabric, Minecraft 1.21.1 | 5.49 ms | 0.99 ms | 82% |

All villagers became lazy in every "mod on" phase (100/100, 200/200, 400/400).

The "mod on" numbers include everything else the server does (the world, entity physics), so the
villager AI itself costs even less than this. Raw samples: the `*.json` files in this folder.

Re-run: `./gradlew :fabric:runGameTest -Pbenchmark -Pvillagers=200`
or `./gradlew :neoforge:runGameTestServer -Pbenchmark`. Add `-Pmc=1.21.1` (or another version) for an older Minecraft.
