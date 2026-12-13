"""Writes the console commands that build the Lazy Villager showcase trading hall (26.4 syntax)."""
import sys

Y = -60            # standing height in a default flat world
F = Y - 1          # floor
TOP = Y + 5        # ceiling
TRADES = [
    ("Mending", "mending", 1, "plains"),
    ("Silk Touch", "silk_touch", 1, "taiga"),
    ("Efficiency V", "efficiency", 5, "plains"),
    ("Unbreaking III", "unbreaking", 3, "savanna"),
    ("Protection IV", "protection", 4, "plains"),
    ("Feather Falling IV", "feather_falling", 4, "snow"),
    ("Sharpness V", "sharpness", 5, "plains"),
    ("Looting III", "looting", 3, "taiga"),
    ("Fortune III", "fortune", 3, "plains"),
    ("Power V", "power", 5, "desert"),
    ("Respiration III", "respiration", 3, "plains"),
    ("Aqua Affinity", "aqua_affinity", 1, "swamp"),
]
N = len(TRADES)
X0, X1 = -3, 2 * N + 1       # hall walls
Z0, Z1 = -2, 9

c = []
add = c.append
# clear the space and build the shell
add("kill @e[type=villager]")
add(f"fill {X0} {F} {Z0} {X1} {TOP + 1} {Z1} minecraft:air")
add(f"fill {X0} {F} {Z0} {X1} {F} {Z1} minecraft:polished_andesite")
add(f"fill {X0} {TOP} {Z0} {X1} {TOP} {Z1} minecraft:spruce_planks")
add(f"fill {X0} {Y} {Z0} {X0} {TOP} {Z1} minecraft:calcite")
add(f"fill {X1} {Y} {Z0} {X1} {TOP} {Z1} minecraft:calcite")
add(f"fill {X0} {Y} {Z1} {X1} {TOP} {Z1} minecraft:calcite")
add(f"fill {X0} {Y} {Z0} {X1} {TOP} {Z0} minecraft:stone_bricks")
# a wooden walkway in front of the counters
add(f"fill {X0 + 1} {F} 2 {X1 - 1} {F} 3 minecraft:spruce_planks")
add(f"fill {X0 + 1} {F} 4 {X1 - 1} {F} 4 minecraft:stripped_spruce_log[axis=x]")
# back wall: bookshelves behind the librarians, planks above
add(f"fill {X0 + 1} {Y} -1 {X1 - 1} {Y + 1} -1 minecraft:bookshelf")
add(f"fill {X0 + 1} {Y + 2} -1 {X1 - 1} {TOP - 1} -1 minecraft:calcite")
# the counter row: solid above every cell, logs between cells
add(f"fill {X0 + 1} {Y} 0 {X1 - 1} {TOP - 1} 0 minecraft:calcite")
add(f"fill {X0 + 1} {Y} 1 {X1 - 1} {Y + 1} 1 minecraft:polished_deepslate")
add(f"fill {X0 + 1} {Y + 2} 1 {X1 - 1} {Y + 2} 1 minecraft:dark_oak_slab[type=bottom]")
add(f"fill {X0 + 1} {Y + 4} 1 {X1 - 1} {Y + 4} 1 minecraft:dark_oak_planks")
for i in range(N + 1):
    px = 2 * i - 1
    add(f"fill {px} {Y} 0 {px} {TOP - 1} 0 minecraft:stripped_dark_oak_log[axis=y]")
    add(f"setblock {px} {Y + 1} 1 minecraft:dark_oak_fence")
    # ceiling beams going across the hall
    add(f"fill {px} {TOP - 1} 2 {px} {TOP - 1} {Z1 - 1} minecraft:stripped_dark_oak_log[axis=z]")
for i, (label, ench, lvl, vtype) in enumerate(TRADES):
    x = 2 * i
    add(f"fill {x} {Y} 0 {x} {Y + 1} 0 minecraft:air")          # the villager's 1x1 spot
    add(f"setblock {x} {Y} 1 minecraft:lectern[facing=south]")    # its job site, in front
    add(f"setblock {x} {Y + 1} 1 minecraft:light[level=15]")      # window to trade through (invisible light)
    add(f"setblock {x} {Y + 2} 1 minecraft:spruce_trapdoor[half=bottom,facing=south]")
    add(f"setblock {x} {Y + 3} 1 minecraft:air")
    words = label.split(" ")
    lines = ["", label, "", ""] if len(label) <= 13 else ["", " ".join(words[:-1]), words[-1], ""]
    msgs = ",".join(f'"{t}"' for t in lines)
    add(f"setblock {x} {Y + 3} 1 minecraft:spruce_wall_sign[facing=south]{{front_text:{{messages:[{msgs}]}}}}")
    book = (f'{{id:"minecraft:enchanted_book",count:1,components:{{"minecraft:stored_enchantments":'
            f'{{"minecraft:{ench}":{lvl}}}}}}}')
    offers = ("{Recipes:["
              '{buy:{id:"minecraft:paper",count:24},sell:{id:"minecraft:emerald",count:1},maxUses:16,xp:2},'
              f'{{buy:{{id:"minecraft:emerald",count:{8 + 3 * lvl + (10 if ench == "mending" else 0)}}},'
              f'buyB:{{id:"minecraft:book",count:1}},sell:{book},maxUses:12,xp:10}},'
              '{buy:{id:"minecraft:emerald",count:9},sell:{id:"minecraft:bookshelf",count:1},maxUses:12,xp:5}'
              "]}")
    add(f"summon minecraft:villager {x + 0.5} {Y} 0.5 {{Rotation:[0f,0f],PersistenceRequired:1b,"
        f'VillagerData:{{profession:"minecraft:librarian",level:5,type:"minecraft:{vtype}"}},'
        f'Xp:250,Offers:{offers},Tags:["lv_show{i}"]}}')
# lighting: hanging lanterns and invisible light blocks so faces are not dark
for i in range(0, N + 1, 2):
    add(f"setblock {2 * i - 1} {TOP - 2} 3 minecraft:lantern[hanging=true]")
    add(f"setblock {2 * i - 1} {TOP - 2} 7 minecraft:lantern[hanging=true]")
for x in range(X0 + 1, X1, 3):
    add(f"setblock {x} {Y + 2} 4 minecraft:light[level=15]")
# a few props on the south wall side
add(f"fill {X0 + 1} {Y} {Z1 - 1} {X1 - 1} {Y} {Z1 - 1} minecraft:barrel[facing=up]")
add(f"setblock {X0 + 1} {Y} {Z1 - 2} minecraft:chest[facing=east]")
print("\n".join(c))
