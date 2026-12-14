<p align="center"><img src="docs/release/images/icon-256.png" width="160" alt="Lazy Villager"></p>

# Lazy Villager

A server-side Minecraft mod that pauses the AI of villagers trapped in trading-hall cells. You can
still trade with them, and they still restock and level up like in vanilla, but a big trading hall
stops lagging your server.

![A trading hall where every librarian is lazy](docs/release/images/showcase-hall.png)

| Trading hall | Vanilla | With Lazy Villager |
|---|---|---|
| 100 villagers | 1.73 ms per tick | 0.43 ms (-75%) |
| 200 villagers | 4.69 ms per tick | 0.71 ms (-85%) |
| 400 villagers | 10.12 ms per tick | 1.46 ms (-86%) |

Download it from Modrinth or CurseForge (search for "Lazy Villager"). The full description,
commands and config are in [docs/release/DESCRIPTION.md](docs/release/DESCRIPTION.md).

## Supported versions

Minecraft 26.4, 26.3, 1.21.11 and 1.21.1, on Fabric (with Fabric API) and NeoForge.

## Reporting a bug

Open an issue with the **Bug report** form. The most useful things to include are the output of
`/lazyvillager why` while looking at the villager, and your `logs/latest.log`.

## Building

You need JDK 25 (for 26.x) and JDK 21 (for 1.21.x).

```sh
./gradlew -Pmc=26.4 build          # one version, both loaders
./build-all.sh                     # every version, jars end up in dist/
```

Pick the Minecraft version with `-Pmc=`; each version's settings live in `versions/`.
Test results are in [docs/REAL-SERVER-TESTS.md](docs/REAL-SERVER-TESTS.md) and
[benchmarks/RESULTS.md](benchmarks/RESULTS.md).

## License

MIT
