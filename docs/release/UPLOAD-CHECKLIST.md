# Publishing Lazy Villager 0.1.0

Everything to paste or upload is in this folder:

| File | Use it for |
|---|---|
| `DESCRIPTION.md` | The page description (both sites accept Markdown) |
| `VERSIONS.md` | Settings and changelog for each of the 8 files |
| `CHANGELOG.md` | The project-wide changelog |
| `images/icon-512.png` | Project icon |
| `images/showcase-hall.png` | Gallery image 1 (set as featured) |
| `images/showcase-trading.png`, `images/showcase-row.png` | Gallery images 2 and 3 |
| `images/benchmark-chart.png` | Gallery image 4 |
| `images/benchmark-chart-800.png` | The chart inside the CurseForge description (800 px wide) |
| `images/logo.png`, `images/logo-original.png` | Banner / anything else (your original design is kept) |
| `../../dist/*.jar` | The 8 files to upload |

## Before you start

- [x] **License: MIT.** The jars and the `LICENSE` file already say MIT; pick MIT on both sites.
- [ ] **Bug report link.** Replace `PASTE-ISSUES-LINK-HERE` at the end of `DESCRIPTION.md`
      (a GitHub repository's Issues page, or a Discord). You can also delete that line.

## Shared page details

- **Name:** Lazy Villager
- **Summary** (Modrinth max 256 characters, also fine for CurseForge):
  > Villagers trapped in trading halls pause their AI, cutting trading hall lag by up to 85%.
  > Trading, restocking and leveling still work like vanilla. Server-side.
- **Gallery captions:**
  1. A trading hall where all 12 librarians are lazy
  2. A lazy librarian still trades like vanilla
  3. Works on any trading hall design
  4. Server time per tick in a trading hall, vanilla vs Lazy Villager

## Modrinth

1. Create a project: type **Mod**, name, summary, visibility **Draft** until everything is filled in.
2. **Icon:** `images/icon-512.png`.
3. **Gallery:** upload the 4 images with the captions above; mark the trading hall shot as featured.
4. **Description:** paste `DESCRIPTION.md`. Then open the chart in the gallery, copy its image link
   and put it in place of `PASTE-CHART-IMAGE-URL-HERE`; do the same for the trading hall shot
   (`PASTE-HALL-IMAGE-URL-HERE`).
5. **Tags:** Optimization, Mobs (and Utility if you want a third).
6. **Environment:** server-side, works in singleplayer. If asked per side: **Client: optional**,
   **Server: required**.
7. **License:** MIT.
8. **Monetization:** in your account settings, set up payouts so you get the creator revenue.
9. **Versions:** create one version per jar (8 in total):

| Jar | Version number | Loaders | Game versions | Dependency |
|---|---|---|---|---|
| `lazyvillager-0.1.0+26.4-fabric.jar` | `0.1.0+26.4-fabric` | Fabric | 26.4 | Fabric API (required) |
| `lazyvillager-0.1.0+26.4-neoforge.jar` | `0.1.0+26.4-neoforge` | NeoForge | 26.4 | none |
| `lazyvillager-0.1.0+26.3-fabric.jar` | `0.1.0+26.3-fabric` | Fabric | 26.3 | Fabric API (required) |
| `lazyvillager-0.1.0+26.3-neoforge.jar` | `0.1.0+26.3-neoforge` | NeoForge | 26.3 | none |
| `lazyvillager-0.1.0+1.21.11-fabric.jar` | `0.1.0+1.21.11-fabric` | Fabric | 1.21.11 | Fabric API (required) |
| `lazyvillager-0.1.0+1.21.11-neoforge.jar` | `0.1.0+1.21.11-neoforge` | NeoForge | 1.21.11 | none |
| `lazyvillager-0.1.0+1.21.1-fabric.jar` | `0.1.0+1.21.1-fabric` | Fabric | 1.21.1 | Fabric API (required) |
| `lazyvillager-0.1.0+1.21.1-neoforge.jar` | `0.1.0+1.21.1-neoforge` | NeoForge | 1.21.1 | none |

   - Version name and changelog: copy them from that file's section in `VERSIONS.md`.
   - Release channel: **Beta** is the honest choice for a first version (it passed every automated
     and real-server test, but nobody has played with it in survival yet). Switch to Release later.
10. Submit for review. Modrinth reviews new projects by hand, usually within a few days.

## CurseForge

1. Create a project (Minecraft → Mods): name, summary, icon (`images/icon-512.png`).
2. **Categories:** Performance if offered, plus Server Utility and Mobs.
3. **Description:** switch the editor to Markdown and paste `DESCRIPTION.md`. Use the chart's link
   from the Images tab in place of `PASTE-CHART-IMAGE-URL-HERE` (upload `benchmark-chart-800.png`
   for this, since the full-size chart is too wide for the description), and the trading hall shot's link in
   place of `PASTE-HALL-IMAGE-URL-HERE`.
4. **Images:** upload the 4 gallery images.
5. **License:** MIT.
6. **Rewards:** join the CurseForge rewards program in your author settings.
7. **Files:** upload the 8 jars. For each one:
   - Display name: e.g. `Lazy Villager 0.1.0 (26.4 Fabric)`
   - Release type: **Beta** (same reason as above)
   - Game version + mod loader: as in the Modrinth table
   - Java version: **Java 25** for 26.x, **Java 21** for 1.21.x
   - Environment: **Server** (and Client, since it also works in singleplayer)
   - Relations (Fabric files only): **Fabric API**, required dependency
   - Changelog: from that file's section in `VERSIONS.md`
8. Submit. CurseForge also reviews new projects first.

## After publishing

- [ ] Download one jar from each site and start a game with it, to make sure the right file is in the
      right slot.
- [ ] Put the two project links in the description of the other site and in your MobLOD pages.
