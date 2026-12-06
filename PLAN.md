# Thaumcraft 4 → 1.12.2 (Cleanroom) — план ARR-порта

Источник: `C:\Users\ElectrifiedDed\Downloads\Thaumcraft-1.7.10-4.2.3.5.jar` (Azanor, ARR, 17.9 МБ, 2136 файлов).
Метод: ARR — декомпиляция только как справочник, **своя реимплементация**, 0 оригинальных ассетов в jar,
ассеты (текстуры/звуки/obj/lang/шейдеры) — через `archaic_originals` (автозагрузка оригинального jar, lib 1.42.0+).
Лицензия порта: HE-RSAL. ArchaicLib — обязательная зависимость, всё переиспользуемое выносим в либу.
Правило версий: любая правка → новый `mod_version` + CHANGELOG + toml.

Закрываем **по одному пункту**: отметка `[x]` + дата + версия, в которой пункт вошёл.

---

## Инвентарь оригинала (для оценки)

| Область | Классов | Примечание |
|---|---|---|
| `api/*` | ~70 | aspects, research, crafting, wands, nodes, visnet, potions, entities, damagesource, internal |
| `common/blocks` | 71 | метаблоки (BlockMetalDevice, BlockWoodenDevice, BlockStoneDevice, BlockJar, BlockCosmeticSolid, …) |
| `common/tiles` | 80 | алтарь инфузии, тигель, трубы эссенции, алхимфурнас, деконструктор, мирроры, узлы… |
| `common/items` (+armor/baubles/equipment/relics/wands/foci) | ~84 | палочки/скипетры/посохи, фокусы, броня, бaублы, тауметр |
| `common/entities` (+ai/golems/monster/boss/mods/projectile) | ~150 | ~25 мобов, 5 боссов, champion-моды, големы + 45 AI-задач |
| `common/lib/world` (+biomes/dim) | ~40 | ауры/узлы, руда, деревья, Magical Forest, Tainted Land, Eerie, измерение Outer Lands (лабиринт) |
| `common/lib/network` | ~40 | FX-пакеты, playerdata (research/aspects/warp/scan) |
| `client/renderers` | ~170 | block ISBRH 23, tile TESR 52, entity 42, item 5, модели 48 |
| `client/fx` | ~45 | частицы, лучи, молнии (bolt), wisp, essentia trail |
| `client/gui` | 24 | Thaumonomicon, Research Table, Arcane Workbench, Golem, Thaumatorium, … |
| `codechicken/*` (шейднутый CCL) + `truetyper` | ~110 | **не портируем** — заменяем на ArchaicLib/ваниль |
| Ассеты | — | 945 текстур, 111 ogg, 16 obj, 22 lang, 3+7+4 шейдера (post/program), coremod DepLoader |

Coremod (`FMLCorePlugin: DepLoader`) — только загрузчик зависимостей (Baubles); не портируем.

---

## Решения, которые надо зафиксировать ДО кода (этап 0)

- [x] **0.1 modid/пакет — ПОДТВЕРЖДЕНО (2026-12-05): свой modid, чтобы TC4-порт и TC6 можно было поставить ОДНОВРЕМЕННО (рофл-сборки с двумя Таумкрафтами).** Требования к уживанию: свой modid `thaumcraft4`, свой пакет, свой ресурсный домен, уникальные registry-имена блоков/предметов/сущностей/звуков/зелий/зачарований/биомов/измерения, свои ID измерения и пакетов сети, свои команды, отдельные конфиг-файл и NBT-ключи игрока (не читать и не затирать данные TC6), без общих ключей капабилити. Отдельный пункт теста: 15.2 — сервер и клиент с обоими модами. На 1.12.2 существует Thaumcraft 6 (modid `thaumcraft`, API `thaumcraft.api`). Нельзя конфликтовать:
  modid `thaumcraft4` (имя «Thaumcraft 4 Legacy»/подобное), пакет `com.electrifiedded.thaumcraft4`, своё API в `...thaumcraft4.api`.
  Решить: совместимость с TC6 в одной сборке (по умолчанию — да, должны уживаться), и ресурсный домен (`thaumcraft4`, ассеты из оригинала ремапятся из домена `thaumcraft`).
- [x] **0.2 Имя/CF.** РЕШЕНО 2026-12-05: «Thaumcraft 4 Legacy» (запасное «Arcane Legacy (TC4 port)»); ARR-метод, лицензия HE-RSAL. Проверить, допустит ли CF название с «Thaumcraft» (ARR + известный бренд → риск отклонения). Подготовить запасное название.
- [x] **0.3 Baubles.** РЕШЕНО 2026-12-05: Baubles API 1.12.2 (Baubles 1.5.2 или полностью совместимый форк Bubbles) — зависимость. На 1.12.2 есть Baubles 1.5.2 (Azanor) — делаем **опциональную** зависимость; без Baubles амулеты/кольца/пояса работают как предметы в инвентаре (или собственный мини-слот — решить).
- [x] **0.4 Совместимость API.** РЕШЕНО 2026-12-05: шима нет, ФУЛЛ порт из декомпа со своим API. Нужен ли шим старого TC4-API для аддонов? По умолчанию — НЕТ (аддоны 1.7.10 всё равно не грузятся), только своё API.
- [x] **0.5 Объём релизов.** РЕШЕНО 2026-12-05: цель — полный мод; внутренние версии поэтапно, публикация — по готовности (решаем на 15.6). Мод выходит поэтапно: 0.1 (аспекты+руды+мир) → 0.2 (палочки+крафт) → … → 1.0 (всё + Outer Lands). Публикация на CF — с какой версии.
- [x] **0.6 JEI/HWYLA/TOP.** РЕШЕНО 2026-12-05: JEI обязателен. JEI — обязательно (категории крафтов через `ArchaicJei`), аспекты в тултипах; WAILA/TOP — опционально.

## Этап 1 — подготовка

- [x] 1.1 (2026-12-05, без версии: кода ещё нет) Декомпиляция: 859 классов / 142k строк, 0 ошибок VF, 117 SRG-id остались без маппинга (нет в csv). Vineflower + MCP 1.7.10 csv → `_decomp/thaumcraft4/` (см. workflow), индекс классов в `_decomp/thaumcraft4/INDEX.md`.
- [x] 1.2 (2026-12-05) → `_decomp/thaumcraft4/DEPS.md` (ядро: Thaumcraft/ConfigBlocks/Aspect/AspectList/UtilsFX/ConfigItems/Config; CCL нужен лишь 6 классам). Карта зависимостей классов (кто кого тянет) — порядок портирования, выявить «ядро».
- [x] 1.3 (2026-12-05, 0.0.1; Baubles curse.maven 227083:2518667 compileOnly+runtimeOnly, JEI 4.35.0) Скелет проекта из шаблона `CleanroomModTemplate-mixin.zip`: `Thaumcraft4/`, gradle, mcmod, HE-RSAL, ArchaicLib dep, Baubles optional dep.
- [x] 1.4 (2026-12-05, 0.0.1; CF 2227552, sha256 сверен, автозагрузка проверена на сервере, в jar 0 оригинальных ассетов) `archaic_originals.json` (источник jar: CF/зеркала, sha1), ремап домена `thaumcraft` → `thaumcraft4`, проверка что jar содержит 0 оригинальных ассетов.
- [~] 1.5 (2026-12-05: lang отдаёт lib из оригинала без учёта регистра, отдельный код не нужен; проверка в клиенте осталась) Lang: генерация `en_us.lang` из оригинала на лету (LegacyV2Adapter) — проверить 22 языка, ключи `tile.*`/`item.*`/`tc.research*`.
- [x] 1.6 (2026-12-05, 0.0.2; tools/convsounds.py → 66 событий, все ogg есть, LegacyModSounds.autoRegister) Sounds: `sounds.json` 1.7 → 1.12 конвертер (111 ogg, категории), регистрация `SoundEvent`.
- [x] 1.7 (2026-12-05, 0.0.2; config/thaumcraft4.cfg, Forge Configuration с оригинальными ключами; @Config не взят, чтобы сохранить ключи) Конфиг (`common/config/Config`): перенести опции (worldgen, aura, warp, golems, IDs не нужны), Forge `@Config`.
- [~] 1.8 (2026-12-05: tools/tc4test/smoke.sh, RCON 25591, сервер стартует; ShotBot-сцена — когда будет что снимать) Тестовый стенд: RCON-сервер + скрипт смоук-теста `tools/tc4test` (summon/give/setblock каждого объекта), ShotBot сцена.

## Этап 2 — ядро API и данные игрока

- [x] 2.1 (2026-12-05, 0.0.3; 48 аспектов сверены скриптом с оригиналом: теги/цвета/компоненты/blend) `Aspect` (48 аспектов, цвета, композиции, текстуры aspects/*.png), `AspectList`.
- [x] 2.2 (2026-12-05, 0.0.4; lib 1.56.0 LegacyItems17; tools/conv_aspects.py генерит config/ConfigAspects из декомпа, записи TC4-предметов закомментированы маркером //[stage3] — включить `--all` на этапе 3; 223 объекта + 116 entity-тегов за 18 мс) Регистр аспектов объектов
- [x] 2.3 (2026-12-05, 0.0.4; crafting/AspectGenerator: лениво + индекс рецептов по выходу, точки подключения SOURCES для crucible/arcane/infusion и STACK_BONUS для палочек; бонусы зелий/брони/зачарований/cullTags; проверка `/tc4aspects`) Генерация аспектов для незарегистрированных предметов по рецептам (`ThaumcraftCraftingManager.generateTags`) — с кэшем, без лагов при старте.
- [x] 2.4 (2026-12-05, 0.0.4; research/PlayerKnowledge + KnowledgeCap `thaumcraft4:knowledge`, NBT как .thaum TC4; копируется при смерти, синк при входе/респауне/смене измерения; клиент-тест: сохранение после перезапуска OK) Capability игрока: research, aspect pool, scanned objects/entities/phenomena, warp (perm/sticky/temp), counters → NBT + синк-пакеты.
- [x] 2.5 (2026-12-05, 0.0.4; канал `thaumcraft4`: MsgSyncKnowledge (полный) + MsgKnowledgeUpdate (research/aspect pool/discovery/warp/scan) с LISTENERS для попапов этапа 5. FX/misc/ToServer пакеты переносятся вместе со своими фичами — Runic→10.3, FX→по месту, research table→5.5, фокусы→10.5) Сетевой слой.
- [x] 2.6 (2026-12-05, 0.0.4; lib 1.57.0 LegacySheetPotion — иконки из misc/potions.png через Forge-хуки, проверено в инвентаре и HUD; 9 зелий thaumcraft4:*, эффекты 1:1; Thaumarhia ждёт Flux Goo (3.6, TC4Potions.fluxGoo); DamageSourceThaumcraft taint/tentacle/swarm/dissolve. Замечание: Forge выдал Taint Poison числовой id 0) DamageSources, кастомные потионы.
- [x] 2.7 (2026-12-05, 0.0.4; в 4.2.3.5 регистрируются только Haste и Repair — Frugal/Potency/WandFortune мёртвый код, фокусы используют focus upgrades; Haste-скорость портирована, Repair-тик есть, трата виса подключится в 6.x через EnchantmentEvents.consumeVisFromInventory) Зачарования.
- [~] 2.8 (2026-12-05, 0.0.4; client/AspectTooltipRenderer + AspectRender.drawTag + ScanManager.generateItemHash, только для отсканированных (как TC4), Shift xor display_aspects; `/tc4research <p> scan <item>` для тестов. В клиенте не увиден: ShotBot hover не двигает мышь — проверить руками) Тултип аспектов (Shift) на всех предметах — клиент.

## Этап 3 — базовые блоки и предметы (без машин)

- [x] 3.1 (2026-12-05, 0.0.5; blockCustomOre 0-7 + ItemResource/Shard/Nugget/съедобные наггеты + OreDict + вкладка; Infused Stone = база + тинт-оверлей (render parts), без «свечения» оверлея (TC4 brightness≥160) и hit-искр (FX→14.3); хуки на будущее: Nitor→BlockAiry (3.5), Alumentum (12.5), aspect orb у Primal charm; аспекты включаются генератором автоматически по портированным полям ConfigItems/ConfigBlocks; сервер: дропы OK, клиент: скриншот OK. **Кластеры кристаллов (BlockCrystal+TileCrystal TESR) перенесены в 3.7**) Руды: Cinnabar, Amber, 6 Infused Stone (анимированные .mcmeta), кластеры; ресурсы (Quicksilver, Amber, Shards, Nuggets, Thaumium, Void metal, Salis Mundus, Alumentum, Nitor, Tallow, Knowledge fragment, Zombie brain, Tainted goo/tendril…) — `ItemResource` мета.
- [x] 3.2 (2026-12-05, 0.0.6; lib 1.58.0 — world-aware 1.7 иконки в baked-моделях (тотемы, eldritch-плитки, соединяющийся warded glass); Solid 0-15 (+fetter от редстоуна, paving speed, hardness/resist по мете), Opaque 0-2 (+TileOwned, TileThaumcraft), лестницы arcane/eldritch и каменные плиты — ванильные классы + JSON из tools/gen_models.py (eldritch-лестница/плита с текстурой es_1, без рандома); тайлы меты 3 (warding stone, 9.1) и 8 (node, 4.3) — хук BlockCosmeticSolid.tiles; деревянные лестницы/плиты → 3.3 вместе с досками; сервер OK, клиент скрин OK) `BlockCosmeticSolid/Opaque` (арканный камень, кирпичи, обсидиан-тотем, табула…), лестницы/плиты.
- [x] 3.3 (2026-12-05, 0.0.7; lib 1.59.0 LegacyBlockLeaves + LegacyTreeGen; blockMagicalLog/Leaves, саженцы в blockCustomPlant 0/1, доски = blockWoodenDevice 6/7 (остальные меты устройств — этап 9, сейчас скрыты), деревянные лестницы/плиты; WorldGenGreatwoodTrees (+пауки/сундук/паутина) и WorldGenSilverwoodTrees (+шиммерлиф, узел через хук nodeMaker → 4.3); тайл узла в сучке — хук BlockMagicalLog.knotTile/knotHarvest (4.3); FX искр листвы/burst сучка → 14.3; `/tc4gen` для теста; сервер: рост саженцев/генерация OK; клиент: скрин OK. Заметка: иконки fast/fancy листвы берутся при запекании модели, смена графики без F3+T их не переключит; рецепты досок → 7.4) Деревья: Greatwood, Silverwood (бревна/листья/саженцы/доски) + генераторы.
- [x] 3.4 (2026-12-05, 0.0.8; BlockCustomPlant 2/3/5 с правилами почвы TC4 (тип растения на мету), BlockManaPod + TileManaPod (смешение аспектов) + ItemManaBean + TESR стручка, WorldGenManaPods (подключить в 4.2); FXWisp у шиммерлифа/вишрума → 14.3; Ethereal bloom (мета 4, TileEtherealBloom) → 9.x, скрыт из вкладки; клиент: бобы OK, стручок рисуется, но без MAGICAL-биома отпадает — досмотреть в 4.2) Растения: Shimmerleaf, Cinderpearl, Vishroom, Mana Bean.
- [x] 3.5 (2026-12-05, 0.0.9; BlockCandle: запечённая модель из частей (тело+потёки по позиционному варианту render key = meta+16*variant, 8 вариантов вместо Random(x+y*z), фитиль без тинта), IInfusionStabiliser; BlockAiry все меты (MaterialAiry), Nitor ставится предметом через ItemResource.airyBlock; хуки: BlockAiry.tiles (0 TileNode 4.3, 1 TileNitor-FX 14.3, 4 fence 9.1, 5 energized 6.5), energizedCheck/fenceCheck, fluxGoo/fluxGas (3.6); ThaumcraftWorldGenerator.createRandomNodeAt — общий хук узлов; Amber-блоки уже в 3.2, Tallow — предмет 3.1; **Flesh block = BlockTaint мета 2 → перенесён в 4.6**; клиент: свечи скрин OK, нитор невидим до FX) Свечи (16 цветов), Nitor-свет, Amber-блоки, Flesh block, Tallow.
- [x] 3.6 (2026-12-05, 0.0.10; Forge-жидкости fluxgoo/fluxgas/fluidpure/fluiddeath через LegacyFluids + forge:fluid, текстуры TC4 как still/flow; MaterialTaint (FLUX_GOO, TAINT для 4.6); goo: замедление+Vis Exhaust, испарение в газ, хуки slimeSpawner/slimeFeeder/isThaumicSlime (4.7) и tainter (4.6); gas: поднимается, тошнота/Vis Exhaust; pure: Warp Ward по perm-варпу; death: урон dissolve; подключены хуки BlockAiry.fluxGoo/fluxGas и TC4Potions.fluxGoo (Thaumarhia); пузыри FX → 14.3; кастомный BlockGasRenderer заменён forge:fluid (газ вверх ногами); сервер: течение/подъём/урон OK; клиент: скрин OK, сцена shots_fluids.txt) Жидкости: Fluid Death, Fluid Pure, Flux Goo, Flux Gas (Forge Fluids, анимированные текстуры).
- [x] 3.7 (2026-12-05, 0.0.11; lib 1.60.0 `client.model.LegacyObjModel` (1.7 IModelCustom/OBJ); BlockCrystal 0-7 + BlockCrystalItem (ориентация = кликнутая сторона) + TileCrystal/TileEldritchCrystal, TESR кластеров (ModelCrystal, сид meta+x+y*z) и vcrystal.obj, предметы через IItemRenderer; FXSpark → хук BlockCrystal.sparkFx (14.3); сервер: отваливание без опоры OK, клиент: скрин OK, сцена shots_crystals.txt. **Решение по ISBRH: каждый переносится в этап своего блока** — уже сделаны: Candle 3.5, CustomOre 3.1, CosmeticOpaque 3.2, Gas 3.6 (forge:fluid), Crystal 3.7; дальше: LootCrate/LootUrn → 4.5, Taint/TaintFibre → 4.6, Table → 5.5/9.3, MetalDevice (тигель и пр.) → 7.2/9.x, StoneDevice → 7.3/9.3, Jar → 8.1, Tube → 8.2, EssentiaReservoir → 8.3, ArcaneFurnace → 8.4, ChestHungry/Warded/Lifter → 9.1, WoodenDevice → 9.3, Eldritch → 9.5; базовый BlockRenderer — хелперы по месту) Блок-модели: метаблоки → `LegacyMetaBlock` + перенос ISBRH-рендеров в baked/TESR.
- [x] 3.8 (2026-12-05, 0.0.12; lib 1.60.0 + фикс LegacyItemIcons (полный IItemRenderer → builtin-модель); ScanResult/IScanEventHandler API, ScanManager целиком (хэши, валидность @/#, completeScan, мягкий кап очков, 1.7-имена мобов через LegacyEntityNames, wither skeleton/zombie villager → 1.7), MsgScannedToServer (в отличие от TC4: отправитель = сканирующий, нужен тауметр в руке, сущность ≤16 блоков), ItemThaumometer (25 тиков, cameraticks), рендер scanner.obj в обеих руках + экран с именем и аспектами; хуки: ScanManager.nodeAspects + ItemThaumometer.nodeId (4.3), clueHook/aspectHook (этап 5), runesFx (14.3), ENTITY_HASH (голем, 11), notifier = action bar вместо PlayerNotifications (этап 5); тест: `/tc4research fake scanblock|scanentity`; сервер OK, клиент: скрины OK, сцена shots_thaumometer.txt) Тауметр (Thaumometer): скан блоков/мобов/предметов, scanscreen-рендер, начисление аспектов.

## Этап 4 — мир

- [x] 4.1 (2026-12-05, 0.0.13; ThaumcraftWorldGenerator теперь IWorldGenerator (вес 0): руды как в TC4 — киноварь 18 попыток y<51, янтарь 20 попыток до 25 под поверхностью, Infused Stone 8 жил по 6 (WorldGenMinable 1.12, позиции локальные для чанка → без каскада), 1/3 жил по аспекту биома; BiomeHandler (таблица типов BiomeDictionary → аура/аспект/шанс greatwood, FROZEN/DESERT 1.7 → SNOWY/HOT+DRY+SANDY); чёрные списки dim/biome API; **regen (regenKey, ретроген по чанкам) не портирован — сделать вместе с 4.3/4.5**; тест `/tc4gen orestats cx cz r` (в главном потоке; dev-сервер FLAT — тест во временном мире level-type=DEFAULT): ~15 киновари, ~14 янтаря/чанк на суше, без cascading-предупреждений) Генерация руд (Cinnabar, Amber, Infused) — оптимизированно (опыт PoorOres).
- [x] 4.2 (2026-12-05, 0.0.14; server: findbiome/biomestats OK, MF ~16% / taint ~6% колонок; цвета травы/неба в клиенте не видены; мобы биомов через TC4Biomes.addModSpawns на 4.7; taint blobs/fibres — хуки BiomeGenTaint.blobs/fibres на 4.6) Биомы: Magical Forest, Tainted Land, Eerie, Eldritch (dim) → `LegacyBiomes`/`LegacyBiome`; декораторы; вес биомов в конфиге.
- [x] 4.3 (2026-12-05, 0.0.15; сервер OK: создание, перекачка между узлами, нестабильный теряет вис, генерация ~1 узел на 48 чанков (FLAT); хуки: lockCheck 9.x, orbSpawner 12.5, darkNodeMob 12.1, fibreSpreader 4.6, zapFx/hungryFx 14.3, knotHarvest ждёт ItemWispEssence, тап палочкой TileNode.tap → 6.x) Узлы ауры (`api/nodes`, `TileNode`): типы (normal/unstable/dark/hungry/pure/tainted), модификаторы, генерация в мире, рост/таяние, взаимодействие узлов.
- [~] 4.4 (0.0.15; TileNodeRenderer написан, в клиенте не проверен; ItemNodeRenderer и луч палочки — нет) Рендер узлов (nodes.png анимация, видимость через Goggles/тауметр) — клиент.
- [x] 4.5 (2026-12-05, 0.0.16; курган WorldGenMound — 2441 setBlock TC4 вынесены в данные assets/thaumcraft4/structures/mound.txt (tools/conv_mound.py), сундук/ловушка с TNT, спавнеры скелет/зомби, урны/ящики; WorldGenHilltopStones (y≥85, спавнер thaumcraft4:wisp — моб в 12.1); тотемы (обсидиан + узел); BlockLoot урна/ящик (baked parts) + ItemLootBag + TC4Loot (таблицы лута по имени предмета: предметы поздних этапов подхватятся сами, сундуки ванили через LegacyChestGenHooks); **Eldritch ring + лабиринт → 13.3/13.4** (хук ThaumcraftWorldGenerator.eldritchRing); заодно доделан пропущенный в 4.2 generateVegetation (greatwood/silverwood/cinderpearl вне биомов TC4) — деревья только если чанки в радиусе 16 загружены (иначе cascading); ChunkStagedGen не понадобился (всё внутри 2x2 populate); сервер: курган/тотем по команде OK, 1681 чанк без cascading; клиент не смотрел) Структуры: Totems (Eldritch obelisks), Mound/Barrow, Hilltop stones, Wisp nests, Ruined towers(?) — через `ChunkStagedGen`, без лагов.
- [x] 4.6 (2026-12-05, 0.0.17; BlockTaint 0-2 (crust/soil/flesh, бэйк-модель + наросты taint_over по позиции) и BlockTaintFibres 0-4 (плёнка на твёрдых соседях + наросты, трава со смещением по хэшу позиции, стебли спор; ключ рендера = мета+маска+наросты+смещение), EntityFallingTaint + рендер через baked-модель (первая сущность порта, config/ConfigEntities); хуки подключены: BlockFluxGoo.tainter, TileNode.fibreSpreader, BiomeGenTaint.blobs/fibres; споры → хуки BlockTaint.swarmerSpawner, BlockTaintFibres.sporeSpawner/hasSpore (12.2); FX капель/всплеска → 14.3; отклонение: crust→goo ставит уровень 7 (TC4 мета 8 = за пределом шкалы 1.12); **фикс 3.5: getArchaicBaseKey должен возвращать полный ключ — lib отдаёт в getArchaicRenderParts БАЗОВЫЙ ключ, потёки свечей не рисовались**; тест `/tc4gen taint x z r ticks` (сервер: волокна/goo/падение OK), клиент: скрины OK, сцена shots_taint.txt) Taint-распространение (блоки Taint/Fibrous taint/Crust/Soil), ограничение тиков.
- [ ] 4.7 Оверворлд-мобы спавн (Wisp, Firebat, Pech, Brainy Zombie, Taint-мобы в taint-биоме, Eldritch crab...).

## Этап 5 — исследования (крупнейшая часть)

- [x] 5.1 (2026-12-06, 0.0.18; api/research ResearchCategories/Item/Page + api/crafting Shaped/ShapelessArcane, Crucible, Infusion, InfusionEnchantment + ThaumcraftApiHelper; реестр рецептов/warp/getCraftingRecipeKey в ThaumcraftApi; ore-входы = List<ItemStack> (NonNullList), research по EntityPlayer; только сборка, контента нет) Модель данных `ResearchItem`/`ResearchCategories`/`ResearchPage` (text, crafting, arcane, crucible, infusion, enchantment, aspects) — API.
- [x] 5.2 (2026-12-06, 0.0.19; генератор tools/conv_research.py -> config/ConfigResearch.java, 191 исследование (+10 условных по руде меди/олова/серебра/свинца), висячих ссылок 0 (`/tc4research - stats`); объекты по имени поля ConfigItems/ConfigBlocks через research/ResearchStacks (AIR до своего этапа, подхватятся сами); recipes-карта пустая до 7.4 — страницы без рецепта `ResearchPage.isMissingRecipe()` книга должна пропускать; хуки ResearchStacks.sceptreRecipes (6.1) и runicAugment (7.3); entity-триггеры остались строками TC4 `Thaumcraft.Firebat` — сопоставить в 5.6) Перенос **всех** исследований (`ConfigResearch`): категории Basics, Thaumaturgy, Alchemy, Artifice, Golemancy, Eldritch + скрытые/автоматические (warp-triggered).
- [x] 5.3 (2026-12-06, 0.0.20; ItemThaumonomicon (+cheat 42) + client/gui/GuiResearchBrowser (карта, вкладки, линии, состояния, warp-аура, тултипы, покупка за RP) + MsgPlayerCompleteToServer (тип 0 покупка — сервер проверяет пул; тип 1 заметка → хук createNote для 5.5); хуки GuiResearchBrowser.openRecipe (5.4), hasScribeStuff/researchSlot (5.5); тест `/tc4research <p> buy <key>`, сцена shots_book.txt (скрин OK); заблокированные иконки-предметы — тёмный оверлей вместо renderWithColor) Thaumonomicon GUI: карта категорий, перетаскивание, зависимости (линии), состояния (locked/secret/virtual/stub).
- [x] 5.4 (2026-12-06, 0.0.21; client/gui/GuiResearchRecipe: текст TC4 (<BR>/<LINE>/<IMG>, домен thaumcraft→thaumcraft4) ванильным FontRenderer в unicode-режиме, как TCFontRenderer(unicode=true) — truetyper не нужен; страницы аспектов (ASPECTS, предметы отсканированного по хэшу, кэш хэш→стак из всех саб-предметов), workbench (IShapedRecipe/Ingredient), arcane, crucible, infusion (+NBT-выход), infusion enchant, smelting, compound; тултипы + переход к исследованию ингредиента (history/return), звук page; страницы без рецепта пропускаются; тест `/tc4research <p> book <key> [page]` (MsgOpenBook), сцена shots_pages.txt — текст/картинки/аспекты скрины OK; **рецептурные страницы не видены — рецептов нет до 7.4**) Страницы книги: рендер текста (замена `truetyper` на ванильный/своий шрифт с переносом), рендер рецептов всех типов, анимация перелистывания.
- [x] 5.5 (2026-12-06, 0.0.22; BlockTable (метa 0/1 стол, 2-9 стол исследований, 14/15 — хуки extraTiles/extraGuis для 6.x/7.x) + TileTable/TileResearchTable (TESR из ModelTable/ModelResearchTable, предмет через IItemRenderer), ItemInkwell (сборка стола), ItemResearchNotes (24/42/64 модели вручную после bakeAll), research/HexUtils+ResearchNotes (createNote/check/ink), ContainerResearchTable + TC4GuiHandler (id 10), MsgResearchTable (place/erase/combine, сервер проверяет гекс/наличие аспекта), GuiResearchTable целиком; хуки книги hasScribeStuff/researchSlot/createNote подключены; тест `/tc4research <p> table x y z make|note|place|erase|combine|solve|open|show|take` (~ координаты), сцена shots_table.txt — сервер: 3 заметки решены solve, клиент: GUI/линии/руны скрины OK; рецепты стола/чернильницы → 7.4; попутно фикс краша выделенного сервера от MsgOpenBook (0.0.21)) Research Table + Scribing Tools + Research Notes: мини-игра гексагональной сетки аспектов, проверка связности, комбинирование аспектов.
- [x] 5.6 (2026-12-06, 0.0.23; фрагменты знаний уже были в ItemResource мета 9 (3.1); research/ResearchClues = TC4 createClue через ScanManager.clueHook: item/entity/aspect-триггеры скрытых/lost исследований → «@KEY», имена мобов «Thaumcraft.X» ≡ «thaumcraft4.X» без регистра; aspectHook (completeAspect) не нужен — пул уже пишет Knowledge.addAspectPool; клиент: client/lib PlayerNotifications + NotifyHud (уведомления справа внизу, летящие аспекты к иконке книги, также поверх стола исследований) + GuiResearchPopup (фон — 1.12 toasts.png, achievement_background в 1.12 нет) + ClientNotifications (слушатель MsgKnowledgeUpdate: research/@clue/пул/открытие аспекта/warp; ScanManager.notifier → список уведомлений); полная синхронизация (give) попапов не даёт — только покупка/одиночное completeResearch; тест `/tc4research <p> clue item <id> [meta]|entity <name>|aspect <tag>`, сервер: все 3 вида триггеров OK, клиент: скрины уведомлений и попапа OK, сцена shots_notify.txt) Knowledge fragments, research points, «discover» по скану, ivorious researches.
- [x] 5.7 (2026-12-06, 0.0.19; /tc4research <p> give <key> рекурсивно как TC4 | give all | aspect all <n> | reset + авто-исследования; /tc4research - list|stats; авто-исследования выдаются при входе) Команда `/tc4research` (give/all/reset) для тестов и админов.

## Этап 6 — палочки и вис

- [x] 6.1 (2026-12-06, 0.0.24; api/wands WandRod/WandCap/StaffRod/IWandRodOnUpdate/IWandable/IWandTriggerManager/WandTriggerRegistry/ItemFocusBasic/FocusUpgradeType + api IArchitect (BlockPos)/IVisDiscountGear; items/wands ItemWandCasting (NBT как TC4: rod/cap/sceptre/центивис по тегу аспекта/focus; +6 урона посоха через getAttributeModifiers вместо NBT), ItemWandRod (0-7/50-57/100), ItemWandCap (0-8), WandRodPrimalOnUpdate, WandManager (скидка виса из Baubles/брони/Vis Exhaust, consumeVisFromInventory → подключён к EnchantmentEvents, кулдауны фокусов, area-NBT); ConfigItems WAND_*/STAFF_* + postInit медь/серебро (до ConfigResearch); снятие warded stone владельцем; хуки WandManager.isVisAmulet/amuletConsume (10.3), ItemWandCasting.arcaneDoor (9.1); triggers/мультиблоки → 6.4, смена фокусов → 9.4/10.5; тест `/tc4research <p> wand test|info|<cap> <rod> [sceptre]` — сервер OK; палочка в руке пока невидима (иконка blank, рендер 6.2), клиент не смотрел) Wand: стержни (wood/greatwood/silverwood/obsidian/blaze/ice/quartz/bone/reed/primal…), колпачки (iron/gold/thaumium/void/silver/copper), сборка, NBT вис 6 первичных.
- [x] 6.2 (2026-12-06, 0.0.25; client/item ModelWand + ItemWandRenderer через lib IItemRenderer (как термометр), одна модель на все меты (setCustomMeshDefinition); стержень/колпачки/скипетр (кольцо рун)/посох (руны primal), светящийся blaze, фокус-куб/орнамент/depth-слой готовы к 10.5 (орнамент — плоский спрайт без рёбер), анимация wave/charge при использовании; Halloween-текстура не перенесена; скрины FP/TP/инвентарь/на земле OK, сцена shots_wands.txt) Скипетры, посохи (Staff), Primal staff; рендер ItemRenderer → `TEISR` (wand рендерится 3D).
- [x] 6.3 (2026-12-06, 0.0.26; TileNode implements IWandable: ПКМ в воздухе по узлу → setObjectInUse + setActiveHand, onUsingWandTick = TC4 (луч взгляда, каждые 5 тиков tap 1-3 по NODETAPPER1/2, NODEPRESERVE), onWandStoppedUsing; луч = TC4 UtilsFX.drawFloatyLine (wispy.png, качество 16) в TileNodeRenderer; **1.12-фикс: ItemWandCasting.canContinueUsing → true для палочки, иначе каждая смена NBT виса сбрасывала активную руку на клиенте**; тест: сцена shots_nodetap.txt (узел 951 11 -586 в dev-мире, игрок 951.5 10 -589.5 — иначе луч взгляда мимо бокса 0.3-0.7), палочка `wand gold greatwood empty` набрала aer/terra/aqua, луч на скрине OK; хуки zap/hungry FX узла остаются на 14.3) Заряд от узлов (луч из узла в палочку), FX-лучи.
- [x] 6.4 (2026-12-06, 0.0.28; items/wands/WandTriggers = TC4 performTrigger + все create*/fit*/replace* (0 книга, 1 тигель, 2 Infernal Furnace, 3 Infusion Altar, 4 Node Jar, 5 Thaumatorium, 6 Oculus/портал, 7 Adv. Alchemical Furnace); блоки поздних этапов ищутся по реестру thaumcraft4:<tc4name> при срабатывании (нет блока → ничего), триггеры регистрируются в postInit после ConfigResearch (blockStoneDevice/blockMetalDevice/blockEldritch — только если уже есть → перерегистрация не нужна, но эти триггеры появятся лишь когда блоки будут в реестре на момент postInit); хуки тайлов WandTriggers.isPedestal/infusionPillar/infusionMatrix (7.3), thaumatoriumFacing (8.x), isJarNode/jarNode (9.x), oculusReady/oculusOpen (13.x); BlockTable IWandable → хук BlockTable.arcaneWorkbenchTile (7.1); EntitySpecialItem + RenderSpecialItem (лучи); MsgBlockSparkle (пока reddust, TC4-спрайт → 14.3); тест `/tc4research <p> wand click x y z [side]`; сервер: полка→книга OK, котёл/стол PASS; клиент: скрин парящей книги с лучами OK, сцена shots_trigger.txt; страница рецепта "Thaumonomicon" в ConfigResearch.recipes → 7.4) Wand-трансформации ПКМ: Bookshelf→Thaumonomicon, Cauldron→Crucible, Table→Arcane Workbench, Research Table, Infusion Altar multiblock, Thaumatorium, Infernal Furnace multiblock, Eldritch portal key.
- [~] 6.5 (2026-12-06, 0.0.32; api/visnet VisNetHandler/TileVisNode (сеть деревом, радиус 8, видимость луча, аттюнемент), TileVisRelay (BlockMetalDevice 14, ориентация по стороне клика, цвет осколком/палочкой, пульсы, nearbyPlayers для амулета 10.4), TileNodeEnergized (BlockAiry 5); сервер: цепочка узел→реле→реле, родители связываются, заряд идёт; рендер obj+луч-линия клиентом не смотрен; НЕ СДЕЛАНО: Node Stabilizer/Transducer (BlockStoneDevice, этап 9.x) — до них energizedCheck всегда false (энергизированный узел взрывается при соседнем апдейте), TileNodeConverter) Vis Relay / VisNet (`api/visnet`): энергосеть, Vis Charge Relay, Node Stabilizer, Node Transducer, Energized Node.
- [~] 6.6 (2026-12-06, 0.0.32; TileMagicWorkbenchCharger (BlockMetalDevice 2) над верстаком заряжает палочку из сети (5 за тик на аспект), сервер OK; Wand Charging focus → 10.5) Wand Recharge Pedestal, Wand Charging focus etc.

## Этап 7 — крафт-системы

- [x] 7.1 (2026-12-06, 0.0.30; container/GUI/TESR/TileArcaneWorkbench как TC4 (слоты 0 результат, 1 палочка, сетка, цена виса, затемнённый результат); ArcaneWandRecipes (палочки/скипетры); тест `arcane craft <item>` на сервере: выдаёт результат, тратит вис и по 1 ингредиенту; клиент не смотрел) Arcane Workbench (`RecipeGrid`/ghost + стоимость виса, контейнер, GUI) + JEI.
- [x] 7.2 (2026-12-06, 0.0.31; BlockMetalDevice (пока мета 0; остальные меты — свои стадии) + TileCrucible (нагрев/пузыри/растворение/flux/ejectItem/бутылки воды через FluidUtil) + CrucibleCrafting + TESR воды + запечённая модель; сервер: заполнение, нагрев, растворение предмета в аспекты OK (тест `arcane crucible`); клиент не смотрел, FX — ваниль-частицы (TC4-частицы → 14.3), страницы книги с рецептами тигля теперь видны) Crucible: кипение, растворение предметов в аспекты, рецепты алхимии, flux при переполнении, рендер жидкости.
- [~] 7.3 (2026-12-06, 0.0.33; stone device meta 1 pedestal / 2 infusion matrix / 3+4 pillars, EssentiaHandler (util), instability events, essentia drain from IAspectSource; server test 'arcane infusion' (stick+2 cobble -> diamond in 13 cycles) OK; client render + FX (vanilla particles) not seen; NOT done: runic augment recipe (10.3 hook TileInfusionMatrix.runicAugment), mirror special case, wand pedestal metas 5/8 -> 9.x) Infusion Altar: пьедесталы, стабильность, нестабильность-события, анимация предметов/эссенции (FX), Infusion Enchantment.
- [~] 7.4 (2026-12-06, 0.0.30; tools/conv_recipes.py → config/ConfigRecipes (84 arcane, 63 infusion, 49 crucible, 24 enchant, smelting, normal); рецепты с ещё не портированными предметами пропускаются (ThaumcraftApi.missing/TC4Recipes) и появятся сами; ПОВТОР после новых стадий: сверить, что все рецепты вошли; runic augment (7.3) и robe dyes (10.2) не перенесены) Перенос всех рецептов (`ConfigRecipes`): normal/arcane/crucible/infusion/infusion-enchant — привязка к research-ключам.
- [~] 7.5 (2026-12-06, 0.0.34; ArchaicJei grid categories arcane/crucible/infusion (no vis/essentia cost display: lib has no extra text — TODO lib); server boots, JEI window itself unseen) JEI категории: Arcane, Crucible, Infusion, Aspects-of-item (через `ArchaicJei`) + transfer.

## Этап 8 — алхимия и трубы эссенции

- [~] 8.1 (2026-12-06, 0.0.35; BlockJar metas 0 warded / 3 void (TileJarFillable[Void], IAspectSource+IEssentiaTransport, labels, ItemJarFilled, TESR liquid+label, baked glass); server test: infusion drains 3 essentia from a jar via EssentiaHandler OK; client render unseen; NOT done: meta 1 brain jar + meta 2 node jar (9.x), jar of infinite essentia n/a) Warded Jars (normal/void), Labels, Brain-in-a-jar, Jar of Infinite Essentia(?) + рендер жидкости-эссенции.
- [~] 8.2 (2026-12-06, 0.0.36; BlockTube metas 0 tube/1 valve/3 filter/4 buffer/5 restrictor/6 one-way (centrifuge 2 + crystalliser 7 -> 8.3); suction flow, venting, wand side toggling via util/TubeHit (no CCL), model = render key from connections; server test 'arcane tubes': 30 essentia jar A -> 5 tubes incl. valve -> labelled jar B OK; client render/TESR unseen; resonator + highlight not ported) Essentia Tubes (normal/valve/filtered/buffer/restricted/oneway), всасывание (suction) — `IEssentiaTransport`.
- [x] 8.3 (2026-12-06, 0.0.42; all of 8.3 ported: alembic, furnace (GUI 9), centrifuge, reservoir, thaumatorium+top (GUI 3), crystalliser + ItemCrystalEssence; server tests OK for all but crystalliser (boots OK); brain-in-a-box hook open (9.x); client rendering unseen) (2026-12-06, 0.0.41; done: alembic, furnace, centrifuge, reservoir, thaumatorium(+top, GUI 3; server test: alembic essentia -> recipe completed, catalyst consumed); pending: crystalliser (tube 7), brain-in-a-box hook (9.x); client unseen) (2026-12-06, 0.0.40; done: alembic, furnace (GUI 9), centrifuge, reservoir (test: alembic->reservoir 5 OK); pending: thaumatorium(+top), crystalliser; client unseen) (2026-12-06, 0.0.39; done: alembic, alchemical furnace (GUI 9), centrifuge (tube meta 2; test METAL->vitreus OK); pending: thaumatorium(+top), reservoir, crystalliser; client unseen) (2026-12-06, 0.0.38; a Alembic + b Alchemical furnace (stone 0, GUI id 9) done, server test 'arcane furnace': iron -> metallum, alembic fed; pending: centrifuge, thaumatorium(+top), reservoir, crystalliser; client unseen) (2026-12-06, 0.0.37; part a: Alembic (metal 1) done; furnace/centrifuge/thaumatorium/reservoir/crystalliser pending) Alchemical Furnace + Alembic, Centrifuge, Thaumatorium (+Mnemonic matrix), Crystallizer(?), Essentia Reservoir, Arcane Alembic.
- [ ] 8.4 Деконструктор, Arcane Bellows, Infernal Furnace (мультиблок), Alchemical construct.
- [ ] 8.5 Flux: Flux goo/gas, Taint от алхимии.

## Этап 9 — артефакты (Artifice/Thaumaturgy устройства)

- [ ] 9.1 Arcane Lamp (light/growth/fertility), Arcane Bore + base, Arcane Ear, Arcane Pressure Plate, Warding (Arcane Door/Locks/Warded Glass/Owners), Hungry Chest, Arcane Spa.
- [ ] 9.2 Mirrors (item/essentia) + Hand mirror — межмировая телепортация предметов.
- [ ] 9.3 Banners (культистские + цветные), Tables, Pedestal, Lamp of Growth и т.п. мелочь из `BlockWoodenDevice/StoneDevice/MetalDevice`.
- [ ] 9.4 Focal Manipulator, Wand Focus upgrades (focus upgrade tree, XP-стоимость).
- [ ] 9.5 Eldritch Altar / obelisk / portal / lock (часть этапа 13).

## Этап 10 — снаряжение

- [ ] 10.1 Инструменты/оружие: Thaumium, Void metal (саморемонт, warp), Elemental (axe/pick/shovel/hoe/sword), Crimson blade, Primal crusher, Bone bow.
- [ ] 10.2 Броня: Thaumium, Void, Robes (dyeable), Goggles of Revealing, Boots of the Traveller, Fortress armor (+маски), Void robe, Cultist armor, Crimson plate — модели брони (`models/gear`).
- [ ] 10.3 Runic Shielding: щит, перезарядка, эффекты (amulet/ring/girdle emergency/kinetic/regen/charged), HUD-полоска.
- [ ] 10.4 Baubles: Vis amulet, Runic*, Ring of …, Amulet of Vis Storage — через Baubles API 1.12 (optional).
- [ ] 10.5 Фокусы (~13): Fire, Frost, Shock, Excavation, Equal Trade, Portable Hole, Warding, Primal, Hellbat, Pech, Treasure(?), … + лучи/снаряды/FX.
- [ ] 10.6 Relics: Hand Mirror, Thaumostatic harness(?), Sanity soap, Bath salts, Crimson rites, Eldritch eye, Primordial pearl, Loot bags (уже есть, 0.0.16), Triple treat.

## Этап 11 — големы

- [ ] 11.1 EntityGolemBase: материалы (straw/wood/tallow/clay/flesh/stone/iron/thaumium), апгрейды, декорации (шляпы, усы, очки…), ядра (14 cores).
- [ ] 11.2 45 AI-задач (inventory/fluid/combat/interact/misc) → 1.12 AI; маркеры (Golemancer's Bell), сортировка, home.
- [ ] 11.3 GUI голема + Golem Core GUI, рендер голема (model + декорации), анимации.
- [ ] 11.4 Traveling Trunk (+inventory, follow), Golem Bobber (рыбалка).
- [ ] 11.5 Регресс-тесты големов (как hvtest): gather/harvest/lumber/fill/empty/liquid/essentia/guard/butcher/fish/sorting/use.

## Этап 12 — мобы (кроме боссов)

- [ ] 12.1 Wisp (аспектный), Firebat, Pech (торговля, 3 типа, AI), Thaumic Slime, Brainy Zombie + Giant, Inhabited zombie.
- [ ] 12.2 Taint-мобы: Taint Chicken/Cow/Pig/Sheep/Creeper/Villager/Spider, Taintacle (+small), Taint Spore/Swarmer, Taint Swarm.
- [ ] 12.3 Eldritch: Eldritch Crab, Eldritch Guardian, Mind Spider, Watcher, Cultists (cleric/knight) + культистский портал-событие.
- [ ] 12.4 Champion mods (16 `monster/mods`): усиленные мобы с аурами/иконками.
- [ ] 12.5 Снаряды (12): Pech blast, Frost shard, Shock orb, Explosive orb, Golem orb, Bottle taint, Alumentum, Eldritch orb, Emitter…
- [ ] 12.6 Модели/рендеры всех мобов (15 моделей + obj) — `ModelAnim`/`LegacyTechneTESR`.

## Этап 13 — Warp и Eldritch

- [ ] 13.1 Warp-события (`WarpEvents`): шепоты, тени, слепота, Unnatural hunger, Death gaze, Mind spiders, порталы культистов, eldritch-ресёрчи.
- [ ] 13.2 Пост-шейдеры (blurtc/desaturatetc/hunger/sunscorned + bloom2/bloomColor/color_convolve2) — 1.12 `ShaderGroup`; vignette/HUD-эффекты.
- [ ] 13.3 (+ из 4.5: WorldGenEldritchRing через хук ThaumcraftWorldGenerator.eldritchRing, шанс 1/66 после кургана) Eldritch Obelisk / Altar / Eye / Eldritch Lock / Eldritch Portal.
- [ ] 13.4 Измерение **Outer Lands**: `WorldProviderOuter`, `ChunkProviderOuter`, лабиринт (`MazeGenerator`/`MazeThread`/`MazeHandler`/`MapBossData`), комнаты (2x2, Boss, Key, Library, Nest, Passage, Portal), телепорт, сейв карты лабиринта.
- [ ] 13.5 Боссы: Eldritch Warden, Eldritch Golem, Crimson Cultist Leader (+Cultist Portal), Taintacle Giant; `EntityThaumcraftBoss` — боссбар 1.12, фазы, лут, ключи.

## Этап 14 — клиент-рендер (собрать хвосты)

- [ ] 14.1 52 TESR тайлов — пройтись списком, отметить каждый.
- [ ] 14.2 42 entity-рендера — пройтись списком.
- [ ] 14.3 Частицы/FX (~45): wisp, sparkle, essentia trail, bolt-молнии, beams (wand/infusion/node), smoke, slime — пул частиц (без лагов!).
- [ ] 14.4 HUD: вис палочки, runic shield, warp-оверлей, Goggles (аспекты узлов/банок).
- [ ] 14.5 OBJ-модели (16) — загрузка через Forge OBJ / свой парсер (замена CCL).
- [ ] 14.6 Шейдер `assets/thaumcraft/shader` (fsh/vsh) — сверить, где используется (rune/node), перенести под 1.12 GL.

## Этап 15 — интеграции и полировка

- [ ] 15.1 JEI полностью (аспекты как ингредиенты?), HWYLA/TOP аспекты/узлы.
- [ ] 15.2 Ore Dictionary (cinnabar, amber, quicksilver, thaumium, nuggets), совместимость с TC6 в одной сборке (проверить коллизии сущностей/звуков/рецептов).
- [ ] 15.3 Производительность: профилирование (ShotBot jfr), узлы/taint/големы/трубы.
- [ ] 15.4 Локализация 22 языков, проверка всех ключей research-текста.
- [ ] 15.5 Полный смоук-тест сервер + клиент (Freesm instance), скриншоты.
- [ ] 15.6 Логотип (brick+chud), описание CF (ссылки, Discord, original-download инфо), GitHub, CF загрузка (allowDistribution, комментарии вкл.).

---

## Риски

- **Объём** — самая большая цель за всю историю портов (≈940 классов без CCL). Реально: десятки сессий; держать релизы поэтапными.
- **Конфликт с TC6** — modid/пакеты/домен ресурсов/имена сущностей.
- **Бренд «Thaumcraft»** на CF.
- **Thaumonomicon + Research Table** — много GUI-кода без аналогов в lib.
- **Outer Lands** — многопоточная генерация лабиринта (`MazeThread`) → переделать на безопасный staged-gen.
- **Шейдеры/FX** — 1.12 GL-контекст, клиент не тестируется автоматически → нужен ручной прогон.

## Кандидаты в ArchaicLib (выносить по мере появления)

Aspect-подобная «система тегов» не уходит в lib (специфична). В lib: OBJ-загрузчик без CCL, post-shader helper,
пул частиц/лучей/молний (bolt), multiblock-формирование по клику, generic мета-TESR, boss-bar helper (если ещё нет),
GUI-книга с картой узлов и страницами (пригодится другим портам), фоновые maze/staged генераторы измерений.
