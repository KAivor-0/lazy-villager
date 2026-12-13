# Upload settings and changelog for each file

There are 8 files, one per Minecraft version and loader. Each section below has everything one upload
needs: the settings for Modrinth and CurseForge, and a changelog to paste into the changelog box.
All 8 are version 0.1.0 and go up as **Beta** (every automated and real-server test passed, but
nobody has played with it in survival yet).

## Quick table

| File | Minecraft | Loader | Java | Needs |
|---|---|---|---|---|
| `lazyvillager-0.1.0+26.4-fabric.jar` | 26.4 | Fabric | 25 | Fabric API |
| `lazyvillager-0.1.0+26.4-neoforge.jar` | 26.4 | NeoForge | 25 | nothing else |
| `lazyvillager-0.1.0+26.3-fabric.jar` | 26.3 | Fabric | 25 | Fabric API |
| `lazyvillager-0.1.0+26.3-neoforge.jar` | 26.3 | NeoForge | 25 | nothing else |
| `lazyvillager-0.1.0+1.21.11-fabric.jar` | 1.21.11 | Fabric | 21 | Fabric API |
| `lazyvillager-0.1.0+1.21.11-neoforge.jar` | 1.21.11 | NeoForge | 21 | nothing else |
| `lazyvillager-0.1.0+1.21.1-fabric.jar` | 1.21.1 | Fabric | 21 | Fabric API |
| `lazyvillager-0.1.0+1.21.1-neoforge.jar` | 1.21.1 | NeoForge | 21 | nothing else |

## Minecraft 26.4, Fabric

File: `lazyvillager-0.1.0+26.4-fabric.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (26.4 Fabric) |
| Version number | `0.1.0+26.4-fabric` |
| Release channel | Beta |
| Loaders | Fabric |
| Game versions | 26.4 |
| Dependencies | Fabric API (required) |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (26.4 Fabric) |
| Release type | Beta |
| Game version | 26.4 |
| Mod loader | Fabric |
| Java | Java 25 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | Fabric API: Required Dependency |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 26.4 (Fabric)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 25, Fabric Loader 0.15 or newer, and Fabric API.
Tested on Fabric Loader 0.20.1 with Fabric API 0.169.4+26.4, alone and alongside Lithium 0.27.0, ServerCore 1.6.0 and C2ME 0.4.2-alpha.0.159.
```

## Minecraft 26.4, NeoForge

File: `lazyvillager-0.1.0+26.4-neoforge.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (26.4 NeoForge) |
| Version number | `0.1.0+26.4-neoforge` |
| Release channel | Beta |
| Loaders | NeoForge |
| Game versions | 26.4 |
| Dependencies | none |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (26.4 NeoForge) |
| Release type | Beta |
| Game version | 26.4 |
| Mod loader | NeoForge |
| Java | Java 25 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | none |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 26.4 (NeoForge)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 25 and any NeoForge build for Minecraft 26.4.
Tested on NeoForge 26.4.0.25-beta, alone and alongside Lithium 0.27.0, ServerCore 1.6.0 and C2ME 0.4.2-alpha.0.115.
```

## Minecraft 26.3, Fabric

File: `lazyvillager-0.1.0+26.3-fabric.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (26.3 Fabric) |
| Version number | `0.1.0+26.3-fabric` |
| Release channel | Beta |
| Loaders | Fabric |
| Game versions | 26.3 |
| Dependencies | Fabric API (required) |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (26.3 Fabric) |
| Release type | Beta |
| Game version | 26.3 |
| Mod loader | Fabric |
| Java | Java 25 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | Fabric API: Required Dependency |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 26.3 (Fabric)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 25, Fabric Loader 0.15 or newer, and Fabric API.
Tested on Fabric Loader 0.20.1 with Fabric API 0.169.4+26.3, alone and alongside Lithium 0.26.6, ServerCore 1.5.21 and C2ME 0.4.2-alpha.0.126.
```

## Minecraft 26.3, NeoForge

File: `lazyvillager-0.1.0+26.3-neoforge.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (26.3 NeoForge) |
| Version number | `0.1.0+26.3-neoforge` |
| Release channel | Beta |
| Loaders | NeoForge |
| Game versions | 26.3 |
| Dependencies | none |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (26.3 NeoForge) |
| Release type | Beta |
| Game version | 26.3 |
| Mod loader | NeoForge |
| Java | Java 25 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | none |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 26.3 (NeoForge)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 25 and any NeoForge build for Minecraft 26.3.
Tested on NeoForge 26.3.0.119, alone and alongside Lithium 0.26.6, ServerCore 1.5.21 and C2ME 0.4.2-alpha.0.110.
```

## Minecraft 1.21.11, Fabric

File: `lazyvillager-0.1.0+1.21.11-fabric.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (1.21.11 Fabric) |
| Version number | `0.1.0+1.21.11-fabric` |
| Release channel | Beta |
| Loaders | Fabric |
| Game versions | 1.21.11 |
| Dependencies | Fabric API (required) |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (1.21.11 Fabric) |
| Release type | Beta |
| Game version | 1.21.11 |
| Mod loader | Fabric |
| Java | Java 21 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | Fabric API: Required Dependency |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 1.21.11 (Fabric)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 21, Fabric Loader 0.15 or newer, and Fabric API.
Tested on Fabric Loader 0.20.1 with Fabric API 0.141.7+1.21.11, alone and alongside Lithium 0.21.4, ServerCore 1.5.15 and C2ME 0.4.0-alpha.0.28.
```

## Minecraft 1.21.11, NeoForge

File: `lazyvillager-0.1.0+1.21.11-neoforge.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (1.21.11 NeoForge) |
| Version number | `0.1.0+1.21.11-neoforge` |
| Release channel | Beta |
| Loaders | NeoForge |
| Game versions | 1.21.11 |
| Dependencies | none |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (1.21.11 NeoForge) |
| Release type | Beta |
| Game version | 1.21.11 |
| Mod loader | NeoForge |
| Java | Java 21 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | none |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 1.21.11 (NeoForge)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 21 and any NeoForge build for Minecraft 1.21.11.
Tested on NeoForge 21.11.48, alone and alongside Lithium 0.21.4, ServerCore 1.5.15 and C2ME 0.3.6+alpha.0.80.
```

## Minecraft 1.21.1, Fabric

File: `lazyvillager-0.1.0+1.21.1-fabric.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (1.21.1 Fabric) |
| Version number | `0.1.0+1.21.1-fabric` |
| Release channel | Beta |
| Loaders | Fabric |
| Game versions | 1.21.1 |
| Dependencies | Fabric API (required) |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (1.21.1 Fabric) |
| Release type | Beta |
| Game version | 1.21.1 |
| Mod loader | Fabric |
| Java | Java 21 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | Fabric API: Required Dependency |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 1.21.1 (Fabric)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 21, Fabric Loader 0.15 or newer, and Fabric API.
Tested on Fabric Loader 0.20.1 and 0.16.14 with Fabric API 0.116.19+1.21.1, alone and alongside Lithium 0.15.4, ServerCore 1.5.19 and C2ME 0.4.0-alpha.0.30.
```

## Minecraft 1.21.1, NeoForge

File: `lazyvillager-0.1.0+1.21.1-neoforge.jar`

**Modrinth**

| Field | Value |
|---|---|
| Version name | Lazy Villager 0.1.0 (1.21.1 NeoForge) |
| Version number | `0.1.0+1.21.1-neoforge` |
| Release channel | Beta |
| Loaders | NeoForge |
| Game versions | 1.21.1 |
| Dependencies | none |

**CurseForge**

| Field | Value |
|---|---|
| Display name | Lazy Villager 0.1.0 (1.21.1 NeoForge) |
| Release type | Beta |
| Game version | 1.21.1 |
| Mod loader | NeoForge |
| Java | Java 21 |
| Environment | Server and Client (it also works in singleplayer) |
| Relations | none |

**Changelog**

```markdown
## Lazy Villager 0.1.0 for Minecraft 1.21.1 (NeoForge)

First release.

- Villagers trapped in a trading-hall cell with their workstation pause their AI. Trading,
  restocking, leveling and curing discounts keep working like vanilla.
- Villagers keep their AI if they can walk free, have no job, are babies, are sleeping, were
  hurt recently, have a bed within 8 blocks (iron farms) or were kept awake by an admin.
- Commands: `/lazyvillager stats`, `why`, `keepawake`, `reload`.
- Config file: `config/lazyvillager.json`.

Requires Java 21 and any NeoForge build for Minecraft 1.21.1.
Tested on NeoForge 21.1.268 and 21.1.100, alone and alongside Lithium 0.15.4, ServerCore 1.5.19 and C2ME 0.4.0-alpha.0.124.
```
