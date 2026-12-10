# Changelog

## 1.0.3
- Requires ArchaicLib 1.63.1+. Also contains 1.0.1-1.0.2: tools/swords held like tools, original wand vis dial, off-hand Thaumometer fix, correct metal-device item models, Outer Lands arrival beside the portal and FPS fixes.
- Fix: aura nodes now render after translucent blocks (taint fibres no longer show through nodes)
- Fix: goggle aspect tags no longer turn grey (lightmap reset)
- Fix: Arcane Alembic item no longer sits too low in the inventory
- Fix: Traveling Trunk item was invisible (item renderer was not ported)
- Infernal Furnace: wand click now explains why it failed (not enough vis / structure not recognised)

## 1.0.2
- Requires ArchaicLib 1.63.1+ (tools/swords really held like tools in third person now - the 1.0.1 fix did not reach meta-baked item models)
- Aura nodes: the strips spin flat towards the camera (they tilted into a squashed ellipse when not looked at dead centre); the lightmap is restored after a node is drawn
- Metal device items: alembic, lamps, alchemical construct and pedestal no longer show the vis relay model; relay item scaled like TC4
- Outer Lands: arriving puts you beside the portal inside the maze (the portal search ran before the maze chunks were populated, so you landed on top of or under the structure)
- Outer Lands FPS: void blocks no longer draw the tunnel effect on faces between two void blocks (TC4 treated them as opaque)

## 1.0.1
- Requires ArchaicLib 1.63.0+
- Thaumometer in the off hand: text is no longer mirrored and the extra third arm is gone
- Wand vis dial is now the original TC4 dial (tubes on an arc, focus icon, cooldown, sneak shows amounts) instead of a custom bar list
- Swords, axes, pickaxes, shovels, hoes, the bone bow and the Primal Crusher are held like tools again (Sword of the Zephyr was held like a flat item)
- Outer Lands: exposed void faces draw the full 16-layer tunnel only within 10 blocks (was 22) - big FPS gain

## 1.0.0
- First public release of the 1.12.2 (Cleanroom) port of Thaumcraft 4.2.3.5 by Azanor. Requires ArchaicLib 1.62.0+ and Baubles; the original 1.7.10 jar is downloaded automatically by ArchaicLib (textures, sounds, models) - nothing of the original is bundled.
- Whole mod ported from the original: aspects and research, Thaumonomicon, research table, wands/staffs/sceptres with all foci, nodes and vis, crucible, arcane workbench, infusion, essentia tubes and devices, golems, taint, eldritch Outer Lands with bosses, mobs, armor, tools, baubles and warding.
- JEI shows arcane, crucible and infusion recipes with vis/essentia cost; HWYLA/Waila shows aspects and node info.
- Client side has had less testing than the server side - report bugs and suggestions on the Discord.

## 0.0.111
- Fix arcane door blockstate missing powered property (model load errors)

## 0.0.110
- HWYLA plugin: container/node aspects with Goggles of Revealing (15.1)

## 0.0.109
- Audit: TESR/entity renderer coverage (14.1/14.2), lang keys check (15.4)

## 0.0.108
- FIX: lumberjack golem crashed the server (fake player has no connection in ToolUtils.harvest)
- test: /tc4research fake arcane golem <gather|harvest|lumber|butcher|fill> [check] (11.5)

## 0.0.107
- JEI: vis / essentia / instability cost shown under Arcane, Crucible and Infusion recipes (7.5); ArchaicLib 1.62.0

## 0.0.106
- Fix dedicated-server crash from 0.0.105 (ItemCompassStone: @SideOnly field initialised in constructor)

## 0.0.105
- Six TC4 objects that were silently missing (their recipes/research icons were skipped): Arcane Door Keys (iron/gold), Resonator, Sanity Checker, Sinister Stone, Primal Arrows (6 metas), Bucket of Liquid Death; Arcane Levitator (block + TileLifter, plain cube model)
- Item aspects of ~50 TC4 objects (armour, goggles, foci, baubles, arrows...) that were left commented out in ConfigAspects are now registered

## 0.0.104
- 14.4: goggles show the note of a note block (Note: n) above it

## 0.0.103
- 14.4: golem marker overlay (client/lib/MarkerOverlay): marked block faces, air-block cube, golem home, golem->marker lines while holding a golem bell

## 0.0.102
- 14.3: infusion matrix sparkles (FXBoreSparkle), crucible bubbles/drops (FXBubble/FXDrop on the TC4 particle sheet), smoke spiral particle

## 0.0.101
- Wand excavation beam + Arcane Bore beams (TC4Beam, textured scrolling quads, client hooks)

## 0.0.100
- 14.4: wand vis HUD (6 primal bars while a wand is held; client/lib/WandHud)
- 14.3: runic shield bubble FX (MsgShieldFx, spark sphere around the shielded entity)

## 0.0.99
- 14.4: architect overlay (blocks affected by Trade/Warding focus with architect upgrade, elemental shovel glow as translucent pulsing faces; client/lib/ArchitectOverlay)

## 0.0.98
- 14.4: Goggles of Revealing show the aspects of the looked-at container (jar, crucible, alembic, pedestal...) as floating tags (client/lib/GoggleTags)

## 0.0.97
- 14.3: particle FX layer on the TC4 particle sheets (client/fx/TC4Particles): FXWisp (types 0-7, to point / entity), FXSparkle, FXSpark (particles2.png), FXBurst (nodes.png); wired into nodes/nitor/glimmering wisps/field sparks, crystals, silverwood leaves, shimmerleaf/vishroom, magical log/node burst, block sparkle packet, mob wisps/bursts

## 0.0.96
- 10.4: Focus Pouch (belt bauble, 18 focus slots, GUI 5); foci in pouches take part in the focus wheel / F-key swapping

## 0.0.95
- 10.2: Thaumostatic Harness (jar GUI 17, hover flight with potentia fuel, H key, HUD, haste enchant, 5x break speed while hovering, no flying in the Outer Lands; model without the lightning-ring FX)
- Keys: F focus wheel (hold, hover a focus + release/click; sneak+F removes the focus; golem bell reset), G architect area / shovel orientation, H hover; WandManager.changeFocus/toggleMisc + network messages (focus switching was missing until now)
- test cmds: arcane harness, arcane focuskey

## 0.0.94
- 8.5: Flux Scrubber (stone device 14): eats flux goo/gas in 16 blocks using Aura vis, outputs Magic essentia to tubes, facing placement, TESR cap; test cmd `arcane scrubber`

## 0.0.93
- 9.1: Arcane Bore + Bore Base (dig spiral, focus+pickaxe GUI, output inventory, lamp light, vis/entropy speed, repair), special mining (clusters via elemental pickaxe/crusher/dowsing/bore)

## 0.0.92
- 9.3: banners (wooden device 8): colour, aspect emblem, wall/pole placement, TESR

## 0.0.91
- 9.1: Arcane Spa (stone device 12): tank + bath salts, GUI, bucket interaction, pure fluid sources

## 0.0.90
- 9.1: Hungry Chest (27 slots, eats item entities, lid animation TESR + inventory render)

## 0.0.89
- 10.6 relics: Sanity Soap, Bath Salts, Triple Meat Treat.

## 0.0.88
- mirror renderer: plane orientation fix, flat gui icon

## 0.0.87
- mirror test: pending counter

## 0.0.86
- test cmd /tc4research <p> arcane mirrors [check]

## 0.0.85
- 9.2 mirrors: Magic Mirror (item) + Essentia Mirror (linked pairs, instability, hopper input), Hand Mirror + GUI, animated tunnel pane renderer (MirrorPlanes via conv_planes.py)

## 0.0.84
- Focal manipulator: finish logic as in TC4 (two independent checks)

## 0.0.83
- tc4research arcane focal test command

## 0.0.82
- 9.4 Focal Manipulator (stone device 13): tile, container, GUI, TESR, focus upgrade flow (vis + XP)

## 0.0.81
- Fix wand focus render: ornament/depth icons were name-only lib icons (UV 0..1 = whole atlas); now resolved from the atlas and stitched

## 0.0.80
- Warding focus + BlockWarded mimic block (client model draws mimic + rune border) + TileWarded

## 0.0.79
- Equal Trade focus + block swapper (events/BlockSwapEvents)

## 0.0.78
- Portable Hole focus + BlockHole/TileHole/TileMemory

## 0.0.77
- Excavation focus (channelled mining, silk touch/fortune/enlarge)

## 0.0.76
- Wand foci: Fire (stream/fireball/beam), Frost, Pech, Primal, Shock (bolt/chain/earthshock), Hellbat

## 0.0.75
- Stage 11: golems — EntityGolemBase (8 materials, upgrades, decorations, 12 cores), all golem AI tasks, bell markers, sorting, home
- Golem GUI, golem/trunk/bobber renderers and models (client untested)
- Traveling Trunk (follows owner, teleports, follows through dimensions, 6 upgrades) and Golem Bobber (fishing core, 1.12 fishing loot tables)

## 0.0.74
- Stage 4.7: mob spawns (brainy zombies, pechs, wisps, fire bats, taintacles, eerie/eldritch biome lists)

## 0.0.73
- Eldritch obelisk: tunnel planes on all 4 sides (north/west planes were drawn on the far face, causing one-sided shader and bleed-through)

## 0.0.72
- FX: vis net drain sparkles, essentia drain trails, thaumometer scan runes and hungry node block bits (own particle pool on the original particle sheet)
- Arcane doors (owner/access list, wand pick-up), warding stone + warding fence (fence open when the stone is powered), Ethereal Bloom (cleans taint/eerie/magical biomes, animated TESR)

## 0.0.71
- Eldritch obelisk, locking mechanism and void border blocks use the original GL texgen parallax tunnel (16 layers) instead of the flat approximation
- Aura nodes visibly fight again: the discharge lightning bolt (FXLightningBolt fractal port) is wired to the node transfer
- Essentia reservoir: correct name, glass body, inventory model, tube face points at the clicked block
- Eldritch portal is drawn again (quad was back-face culled in 1.12; texture is white-tinted like the original)
- Outer Lands void blocks no longer let light propagate through them (block-break freeze in the dimension)
- Mod entities use the modid-prefixed entity name, so champion/eldritch mob name tags are localized

## 0.0.70
- Aura nodes: thaumometer shows the node name, type and the real scan aspects (was '?'); breaking a node drops wisp essences again
- Cultists and the leader render their armor
- Eldritch rings start their Outer Lands labyrinth again; the portal teleporter loads the chunks around to find the destination portal (no more void)

## 0.0.69
- Essentia phials: fill from jars and alembics, pour into jars; phial recipes are back
- Crafting warping items gives sticky warp again

## 0.0.68
- Robes and void robes can be dyed again (TC4 robe dye recipe)

## 0.0.67
- Brain in a Jar (eats XP orbs, gives XP back on click, enchanting bonus) and jarred aura nodes (node in a jar item, wand release)
- Aura node items render as animated nodes

## 0.0.66
- Wand Recharge Pedestal + Vis Charge Focus (charges wands and vis amulets from nearby aura nodes, focus breaks compound aspects into primals)

## 0.0.65
- Sceptre research page now shows the three TC4 sceptre arcane recipes (was empty)
- Runic augmentation infusion lookup without indirection

## 0.0.64
- Node Stabilizer, Advanced Node Stabilizer and Node Transducer (energized nodes now stay stable only on a stabilizer under a transducer, like TC4)
- Node tiles are recreated when a node turns energized/back (1.7 tile refresh rule)

## 0.0.63
- Fortress helm Goggles mask dampens warp events (TC4); Oculus (eldritch altar -> portal) wand trigger works; removed dead aspect hook

## 0.0.62
- Removed stage-ordering hooks: flux goo slimes/taint, table/airy/cosmetic/log tiles, wand triggers, eldritch ring etc. are now direct calls
- Flux goo now really spawns and feeds thaumic slimes (hook was never wired)
- Champion mobs: Outer Lands dangerous maze cells (TC4 isDangerousLocation) wired

## 0.0.61
- 10.3 runic shielding (RunicEvents: armour+bauble charge, aer/terra recharge, kinetic/regen/emergency upgrades, fortress masks, HUD bar, runic augmentation infusion)
- 10.4 baubles: blanks + primal rings, vis amulets (wand feed, relay charge), runic ring/amulet/girdle, girdle of featherfall

## 0.0.60
- 10.1 tools: Thaumium, Void (self-repair, weakness), Elemental (3x3 shovel/placing, tree-felling axe, updraft sword, growth hoe, core pick), Crimson Blade, Primal Crusher (3x3), Bone Bow
- 10.2 armor: Thaumium, Void, Robes (dyeable), Goggles of Revealing, Boots of the Traveller, Fortress, Void Robe, Cultist robe/plate/leader/boots with the TC4 3D armor models (ArchaicLib 1.61.0 LegacyArmor)

## 0.0.59
- 9.1: Arcane Lamp, Lamp of Growth, Lamp of Fertility (BlockMetalDevice 7/8/13, essentia from tubes, CropUtils); nozzle TESR waits for the Arcane Bore

## 0.0.58
- 9.1a: Arcane Ear (note block listener, redstone 10 ticks, tone by block below, bell model) and Arcane Pressure Plate (owner, 3 trigger modes, warded unbreakable per config), wooden device meta 1/2/3 baked models with world render keys

## 0.0.57
- Stage 13.5 bosses: EntityThaumcraftBoss base (aggro table, multiplayer buffs, damage cap/enrage, boss bar), Eldritch Warden (shield + field frenzy), Eldritch Golem (headless phase), Crimson Praetor + Cultist Portal, Taintacle Giant; renders; Outer Lands boss rooms now spawn them

## 0.0.56
- 13.4: Outer Lands dimension (WorldProviderOuter, empty ChunkProviderOuter, id -42), labyrinth (MazeGenerator/MazeThread/MazeHandler saved to labyrinth.dat), rooms (portal, boss, key, nest, library, passages) generated via the world generator, boss room builders, TeleporterThaumcraft, /tc4gen maze|outer

## 0.0.55
- 13.3: eldritch blocks/tiles (altar, obelisk, cap, lock, crab spawner, trap, portal, void), ItemEldritchObject, eldritch ring worldgen; Outer Lands/boss hooks in world.dim.MazeHooks

## 0.0.54
- 13.2: post-shaders (death gaze desaturation, blurred vision, unnatural hunger, sun scorned) via vanilla programs + warp vignette

## 0.0.53
- 13.1: warp events (WarpEvents: 2000-tick roll, 20 effects, mist + guardians, mind spiders, Death Gaze), IWarpingGear, MsgMiscEvent + client mist fog, warp counter, /tc4research <p> warpevent [n]

## 0.0.52
- Bottled Taint item (throwable) added; the thrown bottle is now rendered as the item instead of being invisible.

## 0.0.51
- 12.5: projectiles (alumentum, bottle taint, shock/explosive/primal orbs, ember, frost shard, primal arrow, dart, aspect orb) + hooks; 12.6: projectile renders

## 0.0.50
- 12.4: champion mobs (13 modifiers, roll on spawn, effects, loot bag, whitelist, /tc4gen champion)

## 0.0.49
- 12.3: Eldritch Guardian, Watcher, Mind Spider, Crimson Knight/Cleric, Eldritch + Golem orbs, renders

## 0.0.48
- 12.1: Wisp (aspect zaps, wisp essence), Firebat, Pech (3 types, trade GUI, ranged/magic), Thaumic Slime, Angry/Furious Zombie (zombie brain), Shambling Husk + Eldritch Crab
- 12.2: tainted chicken/cow/pig/sheep/creeper/villager, tainted crawler, taintacle + tendril, taint spore + swarmer, taint swarm; spore hooks of 4.6 wired
- entity names in lang; spawn eggs with TC4 colours; TC4 sprite FX as vanilla particles (14.3)

## 0.0.47
- 8.4c Infernal Furnace (blockArcaneFurnace: connected-texture shell, lava centre with smelting + bonus drops, bars side, fire-essentia nozzles, Blaze on break); ThaumcraftApi.getSmeltingBonus
- Wand trigger accepts flowing lava (level 0) as the furnace lava

## 0.0.46
- 8.4b Alchemical Construct (blockAlchemyFurnace: centre tile with heat/entropy/water vis, nozzle with essentia output, collapse back to plain blocks, adv_alch_furnace.obj TESR)

## 0.0.45
- 8.4a Deconstruction table (blockTable 14: tile, container, GUI, TESR) and Arcane Bellows (wooden device 0: oriented TileBellows, pumping TESR, redstone off, vanilla furnace boost)
- Bellows counted by crucible-independent machines now only if the nozzle faces them and they are unpowered

## 0.0.44
- Fix: wand on the arcane workbench was ~2.4x too large (1.7 in-frame EntityItem path: bob 0.1, scale 0.5, IItemRenderer ENTITY)

## 0.0.43
- Fix: crucible / alchemical furnace / jar item models were shifted out of the slot/hand (1.12 renderBlockBrightness adds its own 90 deg rotation)

## 0.0.42
- 8.3f Essentia crystalliser (tube meta 7) + ItemCrystalEssence

## 0.0.41
- 8.3e Thaumatorium (+top, metal device 9/10/11): recipe-picking GUI (id 3), tube-fed crucible recipes, output into inventories; brain-in-a-box upgrades hook

## 0.0.40
- 8.3d Essentia reservoir: 256 essentia, tube face turned by wand, TESR (reservoir.obj + liquid), flux burst when broken

## 0.0.39
- 8.3c Essentia centrifuge (tube meta 2): splits a compound aspect into one of its components

## 0.0.38
- 8.3b Alchemical furnace (stone device 0): burns items to essentia, feeds alembics above, GUI + container

## 0.0.37
- 8.3a Alembic (metal device 1): essentia storage, label filter, jar bottling, wand facing, TESR (alembic.obj + bore nozzles)

## 0.0.36
- 8.2 Essentia tubes: tube, valve, filter, buffer, restrictor, one-way valve (suction flow, venting, wand toggling of sides)

## 0.0.35
- 8.1 Warded Jar + Void Jar (essentia storage, labels), filled-jar item, jar TESR (liquid, label)

## 0.0.34
- 7.5 JEI categories: Arcane Crafting, Crucible, Infusion Altar (ArchaicJei grid categories)

## 0.0.33
- 7.3 Infusion Altar: stone device (pedestal, infusion matrix, altar pillars), EssentiaHandler, instability events, FX

## 0.0.32
- Vis network: vis relays (shards or a wand click set the attunement colour), energized nodes as sources, drainVis for machines; relays link to the closest node in range with line of sight and show a beam to their parent.
- Wand Recharge Pedestal: a relay on top of an arcane workbench charges the wand lying in it.

## 0.0.31
- Crucible: the blockMetalDevice block with the TC4 crucible - fill with water, heat it with lava/fire/nitor (+bellows), toss items in to dissolve them into aspects, finish crucible recipes (27 of the original ones are available now), flux gas/goo spill when it holds over 100 aspects, wand + sneak empties it, comparator output.
- Crucible water surface is tinted by the aspects inside.

## 0.0.30
- Arcane Workbench: wand on a table (or the Arcane Worktable) opens the TC4 GUI with vis cost per primal, wand slot, result dimmed when the wand lacks vis; the wand lies on the table.
- All TC4 recipes (normal, arcane, crucible, infusion, infusion enchantment, smelting, wand and sceptre crafting) are converted from the original; recipes whose items are not added yet appear automatically as those items arrive.
- Smelting bonus registry (API), `/tc4research <p> arcane list|craft <item>` test command.

## 0.0.29
- Fixed the Research Table made with scribing tools: the table no longer turns invisible on the client and works right away (opening the GUI, keeping the scribing tools) without relogging.

## 0.0.28
- Wand transformations: right-click a bookshelf with a wand (no focus) to turn it into a floating Thaumonomicon with TC4's light rays. The other TC4 transformations (crucible, infernal furnace, infusion altar, node in a jar, thaumatorium, advanced alchemical furnace, eldritch portal, arcane workbench) are wired in and start working as soon as their blocks are added.
- `/tc4research <player> wand click x y z [side]` right-clicks a block with a wand (testing).

## 0.0.27
- Internal test build of 0.0.28.

## 0.0.26
- Drawing vis from aura nodes: hold right-click with a wand on a node to pull its primal vis into the wand (Node Tapper I/II speed it up, Node Preservation keeps 1 of each aspect unless sneaking), with TC4's wispy beam from the wand to the node.
- Fixed for 1.12: channeling no longer restarts every time the wand's vis changes.
- `/tc4research <player> wand <cap> <rod> [sceptre] [empty]` can give an empty wand.

## 0.0.25
- Wands, sceptres and staves are drawn in 3D like in TC4: rod and caps with their textures, glowing blaze rods, sceptre rune ring, primal staff runes, focus gem (when foci arrive), and the wave animation while channeling.

## 0.0.24
- Wands: wand caps (iron, gold, thaumium, void, plus copper/silver when another mod adds the ingot), wand rods and staff cores, and the wand/sceptre/staff item with TC4's vis storage (6 primal aspects, cost modifiers from caps, sceptres, gear and Vis Exhaust). Obsidian/blaze/ice/quartz/bone/reed rods and the primal staff slowly recharge their aspect. Wands are not drawn yet (3D model comes next).
- Repairing enchantment now draws vis from wands in the inventory.
- Test command `/tc4research <player> wand test | info | <cap> <rod> [sceptre]`.

## 0.0.23
- Research clues: scanning an item, creature or aspect that hints at a hidden or forbidden (lost) research gives you its clue, so the research shows up in the Thaumonomicon and research notes can be written for it.
- TC4 notifications: the bottom-right messages for gained research points, discovered aspects, clues and warp, aspect orbs flying to the book icon, and the "Research Completed!" popup (also shown over the Research Table). Thaumometer messages use the same list.
- Test command `/tc4research <player> clue item <id> [meta] | entity <name> | aspect <tag>`.

## 0.0.22
- Research Table: use Scribing Tools on a Table standing next to another Table. The hex-grid research minigame: drag aspects from your pool onto the notes, connect all research aspects with linked aspects, click a placed aspect to erase it (ink is used for every change). Combine two aspects into a new one, page through known aspects, bonus aspects gathered from the surroundings, Researcher I/II perks (component tooltip, shift-click split, refunds) and copying discoveries (Research Duplication).
- Scribing Tools, Research Notes, Discoveries (right-click to learn) and unknown notes. Writing a research note from the Thaumonomicon (scribing tools + paper) works.
- The server checks every grid change (no overwriting research hexes, no aspects you do not have).
- Test command `/tc4research <player> table x y z make|note <key>|place|erase|combine|solve|show|take`.
- Fixed: a dedicated server crashed on start since 0.0.21 (book-opening message loaded a client class).
- Recipes of the table and the scribing tools come with the recipe stage; the Arcane Worktable and Deconstruction Table come with their stages.

## 0.0.21
- Thaumonomicon pages: clicking a completed research opens its pages - text with pictures and separators, the aspect pages of the Aspects entry (hover an aspect to see the scanned items that hold it), and workbench/arcane/crucible/infusion/infusion enchantment/smelting/construct recipe pages (filled once the recipes are ported); ingredient tooltips link to their research, with a return button. Concealed pages show up when their research is known.
- Test command `/tc4research <player> book <key> [page]`.

## 0.0.20
- Thaumonomicon (and the cheat sheet, config `allow_cheat_sheet`): research map with category tabs, dragging, parent/sibling lines, locked/unlockable/hidden/concealed states, warp aura, tooltips with research point costs; buying secondary research with the aspect pool works. Book pages (5.4) and research notes (5.5) follow.

## 0.0.19
- All Thaumcraft 4 research registered (Basics, Thaumaturgy, Alchemy, Artifice, Golemancy, Eldritch); auto-unlock research is granted on login. Icons and recipe pages of not-yet-ported objects stay empty until their stage.
- `/tc4research`: recursive give (with requisites), give all, aspect all, list, stats; reset re-grants auto-unlock research.

## 0.0.18
- Research and recipe API (no content yet): research categories/items/pages, shaped and shapeless arcane recipes, crucible, infusion and infusion enchantment recipes, recipe and warp registries, the item-to-Thaumonomicon-page lookup.

## 0.0.17
- Taint: crusted taint (falls and slides off ledges as a falling block, turns into flux goo when surrounded or outside the taint biome), tainted soil (biome-tinted, reverts to dirt outside the biome), block of flesh (drops 9 rotten flesh); fibrous taint (film on solid neighbours with glowing nodules, taint grass, spore stalks) that spreads in the taint biome, converts logs/gourds/cacti into crusted taint and dirt/sand/clay into tainted soil, and spreads the taint biome itself (config `biome_taint_spread`). Taint poison on contact.
- Hooked up: flux goo now taints the land, tainted nodes spread fibres (hard mode), the Tainted Land biome places taint blobs and fibres.
- Fix: candle wax drips were never drawn.
- Test command `/tc4gen taint <x> <z> <radius> <ticks>`.

## 0.0.16
- Structures: barrow mounds (crypt with skeleton/zombie spawners, a chest - sometimes trapped over TNT - and two loot urns/crates, dark node on top), hilltop stones (obsidian ring above y 85 with a dungeon chest over a wisp spawner, dark node) and obsidian totems with a node. Generated inside the populated area (no cascading chunk loads). The eldritch ring comes with the Outer Lands (stage 13).
- Loot urns and crates (common/uncommon/rare) and loot bags with the TC4 loot tables (gold nuggets, gems, pearls, potions, enchanted books, random gear); TC4 items join vanilla dungeon/temple/mineshaft/stronghold chests. Items of later stages are added to the tables once they exist.
- Greatwood and silverwood trees and cinderpearls now also generate outside the TC4 biomes (as in TC4).
- Test commands `/tc4gen mound|hilltop|totem <x y z> [seed]`, `structstats <chunkX> <chunkZ> <r>`, `loot <rarity> <n>`.

## 0.0.15
- Aura nodes: TileNode (recharge, discharge into weaker nodes, decay, modifiers bright/pale/fading, hungry/tainted/dark/pure/unstable behaviour, hard-mode effects), node API (INode, NodeType, NodeModifier, IRevealer).
- Node generation: wild nodes (1 per node_rarity chunks, overworld + nether), nodes above temples, silverwood knots, placed node items.
- Node renderer (nodes.png strips), visible with Goggles or a held Thaumometer; thaumometer can scan nodes.
- Test commands `/tc4gen node|nodeinfo|nodetick <x y z>`, `nodestats <cx> <cz> <r>`.

## 0.0.14
- Biomes: Magical Forest (big magic oaks, greatwood and silverwood trees, red flowers, mossy boulders, huge mushrooms, mana pods, vishrooms by the trees; config weight, blue variant option) and Tainted Land (taint-coloured, no animals; taint blobs and fibres come with the taint blocks) in the warm and cool overworld lists; Eerie (spreads from dark nodes later) and Eldritch (Outer Lands) registered. BiomeDictionary types as in TC4.
- Biome changes (taint, nodes) are sent to nearby players.
- Test commands `/tc4gen bigtree <x y z>`, `findbiome <biome> <radius>`, `biomestats <chunkX> <chunkZ> <r>`, `setbiome <biome> <x> <z>`.

## 0.0.13
- World generation: cinnabar (18 tries per chunk below y 51), amber (20 tries up to 25 below the surface) and infused stone veins (8 per chunk, a third of them matching the biome's aspect). Overworld-type dimensions only, TC4 config switches, dimension/biome blacklist API.
- Biome aspect table (BiomeHandler) for BiomeDictionary types.
- Test command `/tc4gen orestats <chunkX> <chunkZ> <radius>`.

## 0.0.12
- Thaumometer: hold right click on a block, item, mob or (later) node for about a second to scan it; the server checks it (held thaumometer, target nearby), discovers new aspects and adds research points with the TC4 soft cap. Unknown parent aspects or untagged objects show a hint above the hotbar.
- Thaumometer model held in both hands with its glowing screen showing the target name and, once scanned, its aspects.
- Scan API (ScanResult, IScanEventHandler) and ScanManager (1.7 entity names matched, wither skeleton/zombie villager mapped to the 1.7 mobs).
- Test commands: `/tc4research <player|fake> scanblock <x y z>` and `scanentity <selector>`.

## 0.0.11
- Crystal clusters: six primal + mixed clusters (glowing tilted crystals, attached to the side they were placed on, fall off without support, drop 6 shards, stabilise infusion) and Strange Crystals (eldritch OBJ model, drops a balanced shard). Item renders use the cluster renderer. Spark FX comes with stage 14.3.
- Requires ArchaicLib 1.60.0 (OBJ models).

## 0.0.10
- Fluids: flux goo (slows and vis-exhausts, evaporates into flux gas; slimes and taint come with their stages), flux gas (rises, nausea or vis exhaustion), purifying fluid (Warp Ward from a source block, scaled by permanent warp), liquid death (dissolves the living). Flux goo/gas items place full blocks.
- Exploding energized nodes now spill flux, Thaumarhia leaves flux goo.

## 0.0.9
- Tallow candles in 16 colours (wax drips placed by position, untinted wick, smoke and flame; stabilise infusion).
- Airy block: nitor light placed from the Nitor item (light 15, drops the nitor), arcane lamp/glimmering lights, warding fence, energy and eldritch fields (damage/weakness, fade), barrier. Nitor sparkles, node and warding tiles come with their stages.
- Infusion stabiliser and eldritch mob API interfaces.

## 0.0.8
- Mana bean (always edible, random potion, 25% to add its aspect to the pool, tinted by its aspect) and mana pods: hang under a log in a magical biome, grow 0-7 (light = growth), mix aspects with neighbouring pods, drop beans; pod renderer.
- Shimmerleaf, cinderpearl (desert soil, smoke/flame), vishroom (nausea on touch) placeable with TC4 soil rules. Ethereal bloom waits for its tile.
- Item models for the wooden stairs and slabs.

## 0.0.7
- Greatwood and silverwood: logs (rotatable; silverwood knot glows and will hold a node), leaves (decay, shears, biome/fixed colour, fast/fancy), saplings that grow the TC4 trees (greatwood: double big-oak crown on a 2x2 trunk; silverwood: rooted trunk, round crown, knot), planks, stairs, slabs; ore dictionary logWood/plankWood/slabWood/treeSapling.
- Greatwood worldgen variant with the cave spider spawner, dungeon chest and webs; silverwood worldgen with shimmerleaf around.
- `/tc4gen <greatwood|greatwood_spiders|silverwood|sapling> x y z [seed]` test command.
- Aspects of the new blocks enabled from the TC4 table.
- ArchaicLib 1.59.0.

## 0.0.6
- Cosmetic blocks: obsidian tile/totem (stacked totem textures), paving stones of travel (speed + jump) and warding, thaumium/tallow/arcane stone blocks, arcane bricks, golem fetter (toggles with redstone), eldritch stone variants, crusted stone; amber block/bricks, warded glass (connected texture, owner, unbreakable unless disabled in config).
- Arcane stone and eldritch stairs, arcane/eldritch stone slabs (double slabs).
- ArchaicLib 1.58.0.

## 0.0.5
- Ores: cinnabar, six infused stones (tinted overlay), amber; drops shards/amber with fortune and XP as in TC4.
- Resources (alumentum, nitor, thaumium/void ingots, quicksilver, tallow, amber, fabric, filter, knowledge fragment, mirrored glass, taint goo/tendril, label, salis mundus, primal charm, void seed, coin), 7 shards, nuggets and native clusters, edible meat nuggets; ore dictionary names of TC4; TC4 creative tab.
- Knowledge fragment adds primal aspects to the pool; taint goo/tendril poison the holder; primal charm.
- Aspects of these objects enabled from the TC4 table.

## 0.0.4
- Object aspects: TC4 registry (exact meta / meta groups / wildcard / ore dictionary / complex tags) and the vanilla + ore-dictionary part of the TC4 table (tools/conv_aspects.py); entity aspect tags. TC4 item entries follow with their items.
- Aspect generation from crafting recipes for untagged items (lazy, recipe index by output), potion/gear/enchantment bonuses, 6-aspect cull; `/tc4aspects <item> [meta]`.
- Player knowledge capability (research, aspects + pools, scans, warp) in the TC4 .thaum NBT layout; network channel `thaumcraft4` with full/incremental sync; `/tc4research <player> show|give|aspect|warp|scan|reset`.
- 9 potions (Taint Poison, Vis Exhaust, Infectious Vis Exhaust, Unnatural Hunger, Warp Ward, Death Gaze, Blurred Vision, Sun Scorned, Thaumarhia) with original icons; TC4 damage sources.
- Enchantments Haste (boots speed) and Repair.
- Aspect icons over the hovered slot for scanned items (Shift, or always with display_aspects).
- ArchaicLib 1.57.0. JEI is compile-only in dev for now (the HEI dev jar crashes runClient).

## 0.0.3
- API: 48 aspects (tags, colours, components, blends of TC4), AspectList (TC4 NBT format), aspect container/essentia transport interfaces.

## 0.0.2
- Sounds: 66 events from a converted 1.12 sounds.json (tools/convsounds.py), oggs served from the original jar.
- Config: config/thaumcraft4.cfg with the original options (no IDs).

## 0.0.1
- Project skeleton: modid thaumcraft4, ArchaicLib 1.55.0, Baubles, JEI; original jar manifest (CF 2227552, sha256 verified), asset domain thaumcraft -> thaumcraft4.
