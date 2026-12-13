"""
Real-server test for Lazy Villager release jars.

Starts a real (production) Minecraft server with the jar from dist/, builds a trading hall through
console commands and checks the mod's behaviour, the way an admin would on a real server:

  1. 200 librarians in 1x1 cells + 1 free villager: all 200 go lazy, the free one keeps its AI
  2. /lazyvillager why on a lazy and a free villager
  3. Tick time (MSPT) with the mod on, off (config + /lazyvillager reload) and on again
  4. keepawake on one villager, open one cell: both wake up
  5. Server restart: villagers go lazy again, keep-awake is remembered
  6. The log has no errors from the mod or its mixins

Usage: python tools/server_test.py <server dir> <minecraft version> <fabric|neoforge>
The server dir must already contain the loader (see the Fabric/NeoForge server installers).
Writes <server dir>/lazyvillager-server-test.json and prints PASS/FAIL per check.
"""
import json
import os
import queue
import re
import shutil
import subprocess
import sys
import threading
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
JAVA = {
    "25": r"C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot\bin\java.exe",
    "21": r"C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin\java.exe",
}
TRUST = "-Djavax.net.ssl.trustStoreType=Windows-ROOT"

ROWS, PER_ROW = 2, 100           # 200 cells
Y = -60                          # standing height in a default flat world
CONTROL = (-10.5, Y, 12.5)       # free villager, not in a cell (inside the force-loaded area)


def cell(i):
    """Interior block of cell i: (x, z). Cells are 2 apart in x (shared glass walls), rows 6 apart in z."""
    return 2 * (i % PER_ROW), 6 * (i // PER_ROW)


def tagged(tag):
    """A villager by the tag it was summoned with (it may have walked away from its spot)."""
    return f"@e[type=minecraft:villager,tag={tag},limit=1]"


def at(x, z, radius=0.9):
    return f"@e[type=minecraft:villager,x={x + 0.5},y={Y},z={z + 0.5},distance=..{radius},limit=1]"


class Server:
    def __init__(self, folder: Path, mc: str, loader: str):
        self.folder, self.mc, self.loader = folder, mc, loader
        self.lines: "queue.Queue[str]" = queue.Queue()
        self.log = []
        self.proc = None

    def command_line(self):
        java = JAVA["25" if self.mc.startswith("26") else "21"]
        if self.loader == "fabric":
            return [java, "-Xmx4G", TRUST, "-jar", "server.jar", "nogui"]
        nf = next((self.folder / "libraries/net/neoforged/neoforge").iterdir()).name
        return [java, "-Xmx4G", TRUST, f"@libraries/net/neoforged/neoforge/{nf}/win_args.txt", "nogui"]

    def start(self):
        self.proc = subprocess.Popen(self.command_line(), cwd=self.folder, stdin=subprocess.PIPE,
                                     stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                                     encoding="utf-8", errors="replace", bufsize=1)
        threading.Thread(target=self._read, daemon=True).start()
        self.wait_for(r"Done \(", 600)

    def _read(self):
        for line in self.proc.stdout:
            line = line.rstrip("\n")
            self.log.append(line)
            self.lines.put(line)

    def send(self, cmd):
        self.proc.stdin.write(cmd + "\n")
        self.proc.stdin.flush()

    def drain(self):
        while not self.lines.empty():
            self.lines.get_nowait()

    def wait_for(self, pattern, timeout=60):
        regex = re.compile(pattern)
        end = time.time() + timeout
        while time.time() < end:
            try:
                line = self.lines.get(timeout=1)
            except queue.Empty:
                if self.proc.poll() is not None:  # the server stopped: don't wait for the timeout
                    tail = " | ".join(self.log[-3:])
                    raise RuntimeError(f"server exited (code {self.proc.returncode}) while waiting for /{pattern}/: {tail}")
                continue
            m = regex.search(line)
            if m:
                return m
        raise TimeoutError(f"waiting for /{pattern}/")

    def ask(self, cmd, pattern, timeout=30):
        self.drain()
        self.send(cmd)
        return self.wait_for(pattern, timeout)

    def run_ticks(self, ticks):
        """Fast-forwards the game by the given number of ticks."""
        self.ask(f"tick sprint {ticks}", r"Sprint completed", 300)

    def stop(self):
        self.send("stop")
        try:
            self.proc.wait(120)
        except subprocess.TimeoutExpired:
            self.proc.kill()


def prepare(folder: Path, mc: str, loader: str):
    mods = folder / "mods"
    mods.mkdir(exist_ok=True)
    for old in mods.glob("lazyvillager-*.jar"):
        old.unlink()
    jar = ROOT / "dist" / f"lazyvillager-0.1.0+{mc}-{loader}.jar"
    shutil.copy(jar, mods / jar.name)
    for d in ("world", "config", "logs"):
        shutil.rmtree(folder / d, ignore_errors=True)
    # The user accepted the Minecraft EULA for these local test servers.
    (folder / "eula.txt").write_text("eula=true\n", encoding="utf-8")
    (folder / "server.properties").write_text("\n".join([
        "level-type=minecraft\\:flat", "generate-structures=false", "spawn-monsters=false",
        "spawn-animals=false", "online-mode=false", "server-port=25565", "view-distance=6",
        "simulation-distance=6", "spawn-protection=0", "motd=Lazy Villager test", "difficulty=peaceful",
    ]) + "\n", encoding="utf-8")
    return jar.name


def set_enabled(folder: Path, enabled: bool):
    path = folder / "config" / "lazyvillager.json"
    cfg = json.loads(path.read_text(encoding="utf-8"))
    cfg["enabled"] = enabled
    path.write_text(json.dumps(cfg, indent=2), encoding="utf-8")


def mspt(server: Server, samples=3):
    values = []
    for _ in range(samples):
        time.sleep(2)
        m = server.ask("tick query", r"Average time per tick: ([\d.]+) ?ms")
        values.append(float(m.group(1)))
    return round(sum(values) / len(values), 2)


def main():
    folder, mc, loader = Path(os.path.abspath(sys.argv[1])), sys.argv[2], sys.argv[3]  # keep a short link short (no resolve)
    checks = []

    def check(name, ok, detail=""):
        checks.append({"check": name, "ok": bool(ok), "detail": detail})
        print(f"  {'PASS' if ok else 'FAIL'}  {name}  {detail}", flush=True)

    jar = prepare(folder, mc, loader)
    others = sorted(j.name for j in (folder / "mods").glob("*.jar") if not j.name.startswith(("lazyvillager-", "fabric-api-")))
    print(f"== {mc} {loader}: {jar}" + (f" + {', '.join(others)}" if others else ""), flush=True)
    s = Server(folder, mc, loader)
    result = {"minecraft": mc, "loader": loader, "jar": jar, "other_mods": others, "checks": checks}
    try:
        s.start()
        check("server starts with the mod", any("Lazy Villager" in l and "loaded on" in l for l in s.log),
              next((l.split("] ")[-1] for l in s.log if "loaded on" in l), "no load message"))

        # --- build the hall
        s.send("forceload add -48 -32 223 47")
        s.send("time set 1000")
        s.send("weather clear")
        for row in range(ROWS):
            z0 = 6 * row
            s.send(f"fill -1 {Y} {z0 - 2} {2 * PER_ROW - 1} {Y + 1} {z0 + 1} minecraft:glass")
        for i in range(ROWS * PER_ROW):
            x, z = cell(i)
            s.send(f"fill {x} {Y} {z} {x} {Y + 1} {z} minecraft:air")
            s.send(f"setblock {x} {Y} {z - 1} minecraft:lectern")
            s.send(f"summon minecraft:villager {x + 0.5} {Y} {z + 0.5} {{Tags:[\"lv_cell{i}\"]}}")
        cx, _, cz = CONTROL
        s.send(f"setblock {int(cx) + 1} {Y} {int(cz)} minecraft:lectern")
        s.send(f"summon minecraft:villager {cx} {Y} {cz} {{Tags:[\"lv_free\"]}}")
        time.sleep(3)
        s.run_ticks(2400)  # 2 minutes of game time: villagers claim their lecterns, then go lazy

        m = s.ask("lazyvillager stats", r"Total: (\d+) / (\d+)")
        lazy, total = int(m.group(1)), int(m.group(2))
        result["lazy_after_build"] = [lazy, total]
        check("200 trapped villagers go lazy", lazy == 200 and total == 201, f"{lazy} / {total} lazy")

        m = s.ask(f"lazyvillager why {at(0, 0)}", r"(is lazy|keeps its AI|can be lazy|not a villager|No entity)")
        check("/why on a cell villager says lazy", m.group(1) == "is lazy", m.string.split("] ")[-1])
        m = s.ask(f"lazyvillager why {tagged('lv_free')}", r"(is lazy|keeps its AI.*|can be lazy|No entity)")
        check("/why on the free villager says it keeps its AI", m.group(1).startswith("keeps its AI"), m.string.split("] ")[-1])

        # --- performance: on / off / on
        time.sleep(8)
        on = mspt(s)
        set_enabled(folder, False)
        s.ask("lazyvillager reload", r"config reloaded")
        time.sleep(10)
        off = mspt(s)
        m = s.ask("lazyvillager stats", r"Total: (\d+) / (\d+)")
        check("disabling in the config wakes everyone", int(m.group(1)) == 0, f"{m.group(1)} lazy while disabled")
        set_enabled(folder, True)
        s.ask("lazyvillager reload", r"config reloaded")
        s.run_ticks(200)
        time.sleep(8)
        on2 = mspt(s)
        result["mspt"] = {"on": on, "off": off, "on_again": on2}
        check("tick time is lower with the mod on", on < off and on2 < off,
              f"on {on} ms, off {off} ms, on again {on2} ms")

        # --- keep awake + open cell
        m = s.ask(f"lazyvillager keepawake {at(0, 0)}", r"will always keep its AI")
        x4, z4 = cell(2)
        s.send(f"fill {x4} {Y} {z4 + 1} {x4} {Y + 1} {z4 + 1} minecraft:air")  # open the south wall of cell 2
        s.run_ticks(300)
        m = s.ask("lazyvillager stats", r"Total: (\d+) / (\d+)")
        check("keepawake + opened cell wake 2 villagers", int(m.group(1)) == 198, f"{m.group(1)} / {m.group(2)} lazy")
        m = s.ask(f"lazyvillager why {tagged('lv_cell2')}", r"(is lazy|keeps its AI.*|can be lazy|No entity)")
        check("/why on the opened cell says it can walk", "can walk" in m.group(1), m.string.split("] ")[-1])

        # --- restart
        s.stop()
        s = Server(folder, mc, loader)
        s.start()
        # Mods like C2ME load chunks (and their entities) in the background, a few seconds after "Done":
        # wait until the villagers are back before checking them.
        for _ in range(60):
            m = s.ask("lazyvillager stats", r"Total: (\d+) / (\d+)")
            if int(m.group(2)) >= 201:
                break
            time.sleep(1)
        s.run_ticks(300)
        m = s.ask("lazyvillager stats", r"Total: (\d+) / (\d+)")
        check("after restart the hall is lazy again", int(m.group(1)) == 198 and int(m.group(2)) == 201,
              f"{m.group(1)} / {m.group(2)} lazy")
        m = s.ask(f"lazyvillager why {at(0, 0)}", r"(is lazy|keeps its AI.*|can be lazy|No entity)")
        check("keep-awake survives a restart", "kept awake" in m.group(1), m.string.split("] ")[-1])
        s.stop()
    except Exception as e:  # report and still scan the log
        check("test ran to the end", False, f"{type(e).__name__}: {e}")
        if s.proc and s.proc.poll() is None:
            s.proc.kill()

    log = (folder / "logs" / "latest.log")
    text = log.read_text(encoding="utf-8", errors="replace") if log.exists() else "\n".join(s.log)
    lines = text.splitlines()
    # Ours: anything that names the mod, and any mixin error (a failed mixin can be caused by a conflict with us)
    bad = [l for l in lines
           if (re.search(r"lazyvillager|LazyVillager|Lazy Villager", l) and re.search(r"ERROR|WARN|Exception|failed", l, re.I))
           or (re.search(r"Mixin", l) and re.search(r"ERROR|Exception|apply failed|InvalidInjection", l))]
    check("no errors or warnings from the mod in the log", not bad, "; ".join(bad[:3]))
    # Other mods' own mixin warnings (e.g. optional integrations with mods that aren't installed): listed, not failed
    result["other_mod_warnings"] = [l.split("]: ", 1)[-1][:200] for l in lines if "WARN" in l and "Mixin" in l][:10]

    result["passed"] = all(c["ok"] for c in checks)
    (folder / ("lazyvillager-server-test" + ("-with-" + "-".join(o.split("-")[0] for o in others) if others else "") + ".json")).write_text(json.dumps(result, indent=2), encoding="utf-8")
    print(f"== {mc} {loader}: {'ALL PASSED' if result['passed'] else 'FAILED'}", flush=True)
    sys.exit(0 if result["passed"] else 1)


if __name__ == "__main__":
    main()
