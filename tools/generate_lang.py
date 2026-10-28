"""
Nyelvi fájlok generálása (magyar + angol), és a nyelvkényszerítő beépített resource packok.
Futtatás a projekt gyökeréből: python3 tools/generate_lang.py
"""
import json
import os

NS = "herobrine_visszateres"
X = NS

# kulcs: (magyar, angol)
L = {
    # --- Entitások ---
    f"entity.{X}.herobrine": ("Herobrine", "Herobrine"),
    f"entity.{X}.herobrine_boss": ("Herobrine", "Herobrine"),
    f"entity.{X}.cultist": ("Herobrine híve", "Herobrine Cultist"),
    f"entity.{X}.shade": ("Árnyék", "Shade"),
    f"entity.{X}.crawler": ("Kúszó", "Crawler"),
    f"entity.{X}.haunted_miner": ("Kísértet bányász", "Haunted Miner"),
    f"entity.{X}.knight": ("Herobrine lovagja", "Herobrine's Knight"),
    f"entity.{X}.executioner": ("A Hóhér", "The Executioner"),
    f"entity.{X}.stalker": ("Bámuló", "Stalker"),
    f"entity.{X}.lost_soul": ("Elveszett lélek", "Lost Soul"),
    f"entity.{X}.lost_soul.freed": ("A lélek megszabadult. Kicsit könnyebb a szíved.", "The soul is free. Your heart feels a little lighter."),
    f"entity.{X}.holy_water": ("Szentelt víz", "Holy Water"),
    # --- Idézőtojások ---
    f"item.{X}.cultist_spawn_egg": ("Herobrine híve idézőtojás", "Herobrine Cultist Spawn Egg"),
    f"item.{X}.shade_spawn_egg": ("Árnyék idézőtojás", "Shade Spawn Egg"),
    f"item.{X}.crawler_spawn_egg": ("Kúszó idézőtojás", "Crawler Spawn Egg"),
    f"item.{X}.haunted_miner_spawn_egg": ("Kísértet bányász idézőtojás", "Haunted Miner Spawn Egg"),
    f"item.{X}.knight_spawn_egg": ("Herobrine lovagja idézőtojás", "Herobrine's Knight Spawn Egg"),
    f"item.{X}.executioner_spawn_egg": ("Hóhér idézőtojás", "Executioner Spawn Egg"),
    f"item.{X}.stalker_spawn_egg": ("Bámuló idézőtojás", "Stalker Spawn Egg"),
    f"item.{X}.lost_soul_spawn_egg": ("Elveszett lélek idézőtojás", "Lost Soul Spawn Egg"),
    # --- Tárgyak, blokkok ---
    f"itemGroup.{X}": ("Herobrine: Visszatérés", "Herobrine: The Return"),
    f"block.{X}.ward_torch": ("Őrző fáklya", "Ward Torch"),
    f"block.{X}.herobrine_relic": ("Herobrine-relikvia", "Herobrine Relic"),
    f"item.{X}.purity_amulet": ("Tiszta amulett", "Amulet of Purity"),
    f"item.{X}.purity_amulet.desc": ("Amíg nálad van, Herobrine nehezebben talál rád.", "While you carry it, Herobrine finds you less easily."),
    f"item.{X}.holy_water": ("Szentelt víz", "Holy Water"),
    f"item.{X}.journal": ("Herobrine-napló", "Herobrine Journal"),
    f"item.{X}.shadow_compass": ("Árnyék-iránytű", "Shadow Compass"),
    f"item.{X}.forgotten_map": ("Elfeledett térkép", "Forgotten Map"),
    f"item.{X}.forgotten_map.desc": ("Jobb klikk a Netherben: kibontod, és megmutatja Herobrine kastélyát.", "Right-click in the Nether to unfold it and reveal Herobrine's Castle."),
    f"item.{X}.forgotten_map.filled": ("Herobrine kastélyának térképe", "Map to Herobrine's Castle"),
    f"item.{X}.forgotten_map.lore": ("A vörös szem jelöli a helyet.", "The red eye marks the place."),
    f"item.{X}.shadow_blade": ("Árnyékpenge", "Shadow Blade"),
    f"item.{X}.shadow_blade.desc": ("Sorvaszt, és sötétséget borít arra, akit megsebez.", "Withers and blinds whoever it wounds."),
    f"item.{X}.thunder_staff": ("Villámhívó", "Thunder Staff"),
    f"item.{X}.thunder_staff.desc": ("Oda csap le a villám, ahová nézel.", "Lightning strikes wherever you look."),
    f"item.{X}.white_eye": ("Fehér Szem", "White Eye"),
    f"item.{X}.white_eye.desc": ("Egy percre az ő szemével látsz: minden élőlény felvillan.", "For a minute you see through his eyes: every living thing is revealed."),
    f"item.{X}.herobrine_heart": ("Herobrine szíve", "Heart of Herobrine"),
    f"item.{X}.herobrine_heart.desc": ("Elfogyasztva véglegesen +2 szív. Csak egyszer hat.", "Consume for a permanent +2 hearts. Works only once."),
    f"item.{X}.herobrine_heart.used": ("Herobrine ereje egy része most már a tiéd.", "A part of Herobrine's power is now yours."),
    f"item.{X}.herobrine_heart.already": ("Már egyszer magadba fogadtad.", "You have already taken it in once."),
    # --- Hangfeliratok ---
    f"subtitles.{X}.ambient.drone": ("Valami zúg a mélyben", "Something hums in the deep"),
    f"subtitles.{X}.ambient.whisper": ("Suttogás", "Whispering"),
    f"subtitles.{X}.ambient.heartbeat": ("Szívverés", "Heartbeat"),
    f"subtitles.{X}.ambient.breath": ("Lélegzet a hátad mögött", "Breathing behind you"),
    f"subtitles.{X}.ambient.knock": ("Kopogás", "Knocking"),
    f"subtitles.{X}.ambient.rumble": ("Moraj", "Rumbling"),
    f"subtitles.{X}.ambient.chime": ("Távoli harangszó", "Distant bell"),
    f"subtitles.{X}.ambient.static": ("Recsegés", "Static"),
    f"subtitles.{X}.herobrine.appear": ("Valami megjelent", "Something appeared"),
    f"subtitles.{X}.herobrine.vanish": ("Valami eltűnt", "Something vanished"),
    f"subtitles.{X}.herobrine.stinger": ("???", "???"),
    f"subtitles.{X}.herobrine.attack": ("Herobrine támad", "Herobrine attacks"),
    f"subtitles.{X}.altar.ignite": ("Az oltár lángra kap", "The altar ignites"),
    f"subtitles.{X}.boss.theme": ("Baljós zene", "Ominous music"),
    f"subtitles.{X}.boss.death": ("Herobrine elbukik", "Herobrine falls"),
    f"subtitles.{X}.boss.growl": ("Herobrine morog", "Herobrine growls"),
    f"subtitles.{X}.boss.hurt": ("Herobrine felüvölt", "Herobrine shrieks"),
    f"subtitles.{X}.boss.laugh": ("Herobrine nevet", "Herobrine laughs"),
    f"subtitles.{X}.boss.roar": ("Herobrine üvölt", "Herobrine roars"),
    # --- Fázisok ---
    f"phase.{X}.none": ("Nyugalom", "Calm"),
    f"phase.{X}.watching": ("1. fázis – Figyelés", "Phase 1 – Watching"),
    f"phase.{X}.mischief": ("2. fázis – Csínytevés", "Phase 2 – Mischief"),
    f"phase.{X}.hostile": ("3. fázis – Ellenségesség", "Phase 3 – Hostility"),
    f"phase.{X}.hunt": ("4. fázis – Vadászat", "Phase 4 – The Hunt"),
    # --- Parancsok ---
    f"commands.{X}.level": ("%s kísértés-szintje: %s/100 (%s, %s)", "%s haunt level: %s/100 (%s, %s)"),
    f"commands.{X}.angry": ("bosszús", "angry"),
    f"commands.{X}.calm": ("nem bosszús", "not angry"),
    f"commands.{X}.summoned": ("Herobrine megjelent %s közelében", "Herobrine appeared near %s"),
    f"commands.{X}.no_place": ("Nem találtam helyet a megjelenéshez", "No place found for him to appear"),
    f"commands.{X}.unknown_oddity": ("Ismeretlen jelenség: %s", "Unknown phenomenon: %s"),
    f"commands.{X}.oddity_ok": ("Jelenség elindítva: %s", "Phenomenon started: %s"),
    f"commands.{X}.oddity_failed": ("Ez a jelenség itt most nem lehetséges: %s", "This phenomenon is not possible here right now: %s"),
    f"commands.{X}.vanished": ("Herobrine eltűnt", "Herobrine vanished"),
    f"commands.{X}.none_active": ("Herobrine most nincs a világban", "Herobrine is not in the world right now"),
    f"commands.{X}.minions": ("%s fehér szemű csatlós jelent meg", "%s white-eyed minions appeared"),
    f"commands.{X}.built": ("Felépült: %s", "Built: %s"),
    f"commands.{X}.build_failed": ("Itt nem lehet felépíteni: %s", "Cannot build here: %s"),
    f"commands.{X}.arena_nether": ("Az arénát csak a Netherben lehet felépíteni", "The arena can only be built in the Nether"),
    f"commands.{X}.arena_built": ("Herobrine szentélye felépült. Gyújtsd meg a középső oltárt.", "Herobrine's Sanctum has been built. Light the central altar."),
    # --- Napló ---
    f"journal.{X}.title": ("— Herobrine-napló —", "— Herobrine Journal —"),
    f"journal.{X}.stats": ("Megjelenések: %s · Láttad: %s alkalommal", "Appearances: %s · Seen by you: %s times"),
    f"journal.{X}.angry": ("Bosszús rád, mert megidézted.", "He is angry with you for summoning him."),
    f"journal.{X}.hint.none": ("Csend van. Egyelőre.", "It is quiet. For now."),
    f"journal.{X}.hint.watching": ("Valaki figyel a távolból. Ha odanézel, eltűnik.", "Someone watches from afar. Look at him and he vanishes."),
    f"journal.{X}.hint.mischief": ("Egyre közelebb jön. Az aranyba dobott kincsek talán lecsillapítják.", "He is getting closer. Treasures cast into gold might calm him."),
    f"journal.{X}.hint.hostile": ("Már nem csak figyel. Az őrző fáklya fénye megvédhet.", "He no longer just watches. The light of a Ward Torch may protect you."),
    f"journal.{X}.hint.hunt": ("Vadászik rád. A szentelt víz elűzheti egy időre.", "He is hunting you. Holy Water can drive him away for a while."),
    f"journal.{X}.appeased": ("Kiengesztelted. Most barátként tekint rád.", "You have appeased him. He sees you as a friend now."),
    # --- Iránytű ---
    f"compass.{X}.found": ("Herobrine: %s blokk, %s", "Herobrine: %s blocks, %s"),
    f"compass.{X}.watching": ("A tű remeg… valaki figyel.", "The needle trembles… someone is watching."),
    f"compass.{X}.quiet": ("A tű nyugodt.", "The needle is still."),
    f"compass.{X}.dir.north": ("északra", "north"),
    f"compass.{X}.dir.northeast": ("északkeletre", "northeast"),
    f"compass.{X}.dir.east": ("keletre", "east"),
    f"compass.{X}.dir.southeast": ("délkeletre", "southeast"),
    f"compass.{X}.dir.south": ("délre", "south"),
    f"compass.{X}.dir.southwest": ("délnyugatra", "southwest"),
    f"compass.{X}.dir.west": ("nyugatra", "west"),
    f"compass.{X}.dir.northwest": ("északnyugatra", "northwest"),
    # --- Áldozat, kiengesztelés, fosztogatás ---
    f"offering.{X}.accepted": ("Herobrine elfogadta az áldozatot.", "Herobrine accepted the offering."),
    f"offering.{X}.pleased": ("Herobrine elégedett. Egy időre lecsillapodik.", "Herobrine is pleased. He calms down for a while."),
    f"offering.{X}.forgiven": ("Herobrine megbocsátotta az oltárt.", "Herobrine has forgiven the altar."),
    f"offering.{X}.insult": ("Herobrine sértésnek veszi a szemetet.", "Herobrine takes the junk as an insult."),
    f"appease.{X}.title": ("Kiengesztelve", "Appeased"),
    f"appease.{X}.subtitle": ("Herobrine mostantól barátként tekint rád.", "From now on, Herobrine sees you as a friend."),
    f"appease.{X}.warning": ("Herobrine figyel… ne feszítsd túl a húrt (%s/%s)", "Herobrine is watching… don't push your luck (%s/%s)"),
    f"appease.{X}.broken": ("Elárultad", "You betrayed him"),
    f"appease.{X}.broken_sub": ("A béke véget ért.", "The peace is over."),
    f"hud.{X}.appeased": ("Kiengesztelve", "Appeased"),
    f"hud.{X}.chosen": ("Kiválasztott", "Chosen"),
    f"memory.{X}.visited": ("Valaki járt itt, amíg távol voltál.", "Someone was here while you were away."),
    f"chat.{X}.herobrine.0": ("mögötted vagyok", "i'm behind you"),
    f"chat.{X}.herobrine.1": ("miért ásol ilyen mélyre?", "why are you digging so deep?"),
    f"chat.{X}.herobrine.2": ("láttam a házad", "i saw your house"),
    f"chat.{X}.herobrine.3": ("ne nézz hátra", "don't look back"),
    f"chat.{X}.herobrine.4": ("aludj csak", "go to sleep"),
    f"chat.{X}.herobrine.5": ("már nem vagy egyedül", "you're not alone anymore"),
    f"chat.{X}.herobrine.6": ("tetszik a ládád tartalma", "i like what's in your chest"),
    f"chat.{X}.herobrine.7": ("tudom, hol alszol", "i know where you sleep"),
    f"chat.{X}.friend.0": ("ki volt az a fehér szemű?", "who was that with the white eyes?"),
    f"chat.{X}.friend.1": ("te is hallod a lépteket?", "do you hear the footsteps too?"),
    f"chat.{X}.friend.2": ("hol vagy? nem látlak sehol", "where are you? i can't see you anywhere"),
    f"chat.{X}.friend.3": ("eltűntek a cuccaim a ládából", "my stuff disappeared from my chest"),
    f"chat.{X}.friend.4": ("valaki áll a házad előtt", "someone is standing in front of your house"),
    f"chat.{X}.friend.5": ("ne gyere ide", "don't come here"),
    f"social.{X}.chosen": ("Herobrine ma éjjel %s játékost választotta. Védjétek meg!", "Tonight Herobrine has chosen %s. Protect them!"),
    f"social.{X}.chosen_you": ("Ma éjjel téged választott.", "Tonight, he has chosen you."),
    f"social.{X}.survived": ("%s túlélte az éjszakát.", "%s survived the night."),
    f"social.{X}.taken": ("Herobrine elvitte %s játékost.", "Herobrine took %s."),
    f"social.{X}.betray_done": ("Herobrine elfogadta az ajánlatod: %s", "Herobrine accepted your offer: %s"),
    f"social.{X}.betray_refused": ("Herobrine nem adja fel a barátját, %s játékost. Te viszont felbosszantottad.", "Herobrine won't give up his friend %s. But you made him angry."),
    f"social.{X}.betray_wait": ("Herobrine ma már nem köt több alkut veled.", "Herobrine won't make another deal with you today."),
    f"social.{X}.betrayed": ("Valaki eladott téged Herobrine-nak.", "Someone sold you to Herobrine."),
    f"social.{X}.coop": ("Közös áldozat! Herobrine elfogadta a szövetséget.", "Joint offering! Herobrine accepts the alliance."),
    f"friend.{X}.guard": ("Herobrine megvédett.", "Herobrine protected you."),
    f"friend.{X}.hint": ("Herobrine mutat valamit… kövesd a fényt.", "Herobrine shows you something… follow the light."),
    f"friend.{X}.companion": ("Herobrine veled tart a sötétben.", "Herobrine walks with you in the dark."),
    f"friend.{X}.danger": ("Herobrine suttog: veszély van a közelben!", "Herobrine whispers: danger is near!"),
    f"friend.{X}.trade_hint": ("Herobrine aranyat vár… (4 aranyrúd)", "Herobrine expects gold… (4 gold ingots)"),
    f"friend.{X}.trade_done": ("Herobrine elfogadta a cserét.", "Herobrine accepted the trade."),
    f"friend.{X}.warning": ("Még egyszer megütsz, és vége a barátságnak.", "Hit me again and our friendship is over."),
    f"nightmare.{X}.moved": ("Nem ott ébredtél, ahol elaludtál.", "You didn't wake up where you fell asleep."),
    f"nightmare.{X}.beside": ("Valaki melletted aludt.", "Someone slept beside you."),
    f"nightmare.{X}.vision": ("Láttad őt álmodban.", "You saw him in your dream."),
    f"loot.{X}.taken": ("Valaki figyelte, ahogy elveszed.", "Someone watched you take it."),
    # --- Térkép, boss ---
    f"map.{X}.only_nether": ("A térkép üres… csak a tűz birodalmában bontható ki.", "The map is blank… it can only be unfolded in the realm of fire."),
    f"map.{X}.revealed": ("A térkép kibomlik a kezedben. Herobrine kastélya vár.", "The map unfolds in your hands. Herobrine's Castle awaits."),
    f"map.{X}.direction": ("Herobrine kastélya: %s blokk, %s", "Herobrine's Castle: %s blocks, %s"),
    f"map.{X}.coords": ("A kastély a Netherben van: X %s, Z %s", "The Castle lies in the Nether: X %s, Z %s"),
    f"boss.{X}.title": ("HEROBRINE", "HEROBRINE"),
    f"boss.{X}.subtitle": ("Végre szemtől szemben.", "Face to face at last."),
    f"boss.{X}.stage2": ("Nem csak egy vagyok.", "I am not just one."),
    f"boss.{X}.stage3": ("Most dühös.", "Now he is furious."),
    f"boss.{X}.defeated": ("Herobrine legyőzve", "Herobrine defeated"),
    f"boss.{X}.defeated_sub": ("…egyelőre. Az arany és a tűz bármikor visszahozhatja.", "…for now. Gold and fire can bring him back at any time."),
    # --- Táblák ---
    f"sign.{X}.see": ("LÁTLAK", "I SEE YOU"),
    f"sign.{X}.eyes.1": ("NE NÉZZ", "DON'T LOOK"),
    f"sign.{X}.eyes.2": ("A SZEMEMBE", "INTO MY EYES"),
    f"sign.{X}.land.1": ("EZ AZ ÉN", "THIS IS"),
    f"sign.{X}.land.2": ("FÖLDEM", "MY LAND"),
    f"sign.{X}.back.1": ("FORDULJ", "TURN"),
    f"sign.{X}.back.2": ("VISSZA", "BACK"),
    f"sign.{X}.grave.1": ("ITT NYUGSZIK", "HERE LIES"),
    f"sign.{X}.grave.2": ("AKI", "ONE WHO"),
    f"sign.{X}.grave.3": ("VISSZANÉZETT", "LOOKED BACK"),
    f"sign.{X}.gold.1": ("ARANY", "GOLD"),
    f"sign.{X}.gold.2": ("ÉS TŰZ", "AND FIRE"),
    f"sign.{X}.waited": ("MÁR VÁRTALAK", "I WAS WAITING"),
    f"sign.{X}.alone.1": ("NEM VAGY", "YOU ARE NOT"),
    f"sign.{X}.alone.2": ("EGYEDÜL", "ALONE"),
    f"sign.{X}.guard.1": ("ŐRZÖM", "I GUARD"),
    f"sign.{X}.guard.2": ("A FÖLDET", "THE LAND"),
    f"sign.{X}.deep.1": ("MÉLYEN", "YOU ARE"),
    f"sign.{X}.deep.2": ("VAGY", "DEEP NOW"),
    f"sign.{X}.village.1": ("ÜDVÖZÖL", "THE VILLAGE"),
    f"sign.{X}.village.2": ("A FALU", "WELCOMES YOU"),
    f"sign.{X}.arena.1": ("GYÚJTSD MEG,", "LIGHT IT,"),
    f"sign.{X}.arena.2": ("HA MERED", "IF YOU DARE"),
    f"sign.{X}.dig.1": ("NE ÁSS", "DON'T DIG"),
    f"sign.{X}.dig.2": ("TOVÁBB", "ANY DEEPER"),
    f"sign.{X}.obelisk.1": ("AZ Ő", "HIS"),
    f"sign.{X}.obelisk.2": ("EMLÉKMŰVE", "MONUMENT"),
    f"sign.{X}.graveyard.1": ("PIHENJ", "REST"),
    f"sign.{X}.graveyard.2": ("ÖRÖKRE", "FOREVER"),
    f"item.{X}.herobrine_mask": ("Herobrine maszk", "Herobrine Mask"),
    f"item.{X}.herobrine_mask.desc": ("Viseld, és a szolgái nem támadnak rád. Ő viszont dühösebb lesz.", "Wear it and his servants won't attack you. He, however, grows angrier."),
    f"item.{X}.blessed_bell": ("Áldott harang", "Blessed Bell"),
    f"item.{X}.blessed_bell.desc": ("Megkongatva elűzi Herobrine-t, és visszaveri a teremtményeit.", "Ring it to drive Herobrine away and repel his creatures."),
    f"item.{X}.soul_trap": ("Lélekcsapda", "Soul Trap"),
    f"item.{X}.soul_trap.desc": ("Jobb klikk egy elveszett lélekre: befogja.", "Right-click a Lost Soul to catch it."),
    f"item.{X}.filled_soul_trap": ("Teli lélekcsapda", "Filled Soul Trap"),
    f"item.{X}.filled_soul_trap.desc": ("Alapanyag. Jobb klikk: szabadon engeded a lelket.", "A crafting ingredient. Right-click to set the soul free."),
    f"item.{X}.soul_elixir": ("Lélekelixír", "Soul Elixir"),
    f"item.{X}.soul_elixir.desc": ("Csillapítja Herobrine haragját és gyógyít.", "Calms Herobrine's wrath and heals."),
    f"entity.{X}.hero_wolf": ("Herobrine kutyája", "Herobrine's Hound"),
    f"entity.{X}.gate_warden": ("Kapuőr", "Gate Warden"),
    f"entity.{X}.null": ("null", "null"),
    f"entity.{X}.glitch": ("Hiba", "Glitch"),
    f"entity.{X}.void_walker": ("Űrjáró", "Void Walker"),
    f"entity.{X}.fragment": ("Töredék", "Fragment"),
    f"entity.{X}.null_sentinel": ("Null-őrszem", "Null Sentinel"),
    f"item.{X}.glitch_spawn_egg": ("Hiba idézőtojás", "Glitch Spawn Egg"),
    f"item.{X}.void_walker_spawn_egg": ("Űrjáró idézőtojás", "Void Walker Spawn Egg"),
    f"item.{X}.fragment_spawn_egg": ("Töredék idézőtojás", "Fragment Spawn Egg"),
    f"item.{X}.null_sentinel_spawn_egg": ("Null-őrszem idézőtojás", "Null Sentinel Spawn Egg"),
    f"null.{X}.awakened": ("Valami felébredt az Endben.", "Something has awakened in the End."),
    f"entity.{X}.null_boss": ("Null", "Null"),
    f"item.{X}.null_shard": ("Null-szilánk", "Null Shard"),
    f"block.{X}.nullite_ore": ('Nullitérc', 'Nullite Ore'),
    f"block.{X}.nullite_block": ('Nullitblokk', 'Block of Nullite'),
    f"item.{X}.raw_nullite": ('Nyers nullit', 'Raw Nullite'),
    f"item.{X}.nullite_ingot": ('Nullitrúd', 'Nullite Ingot'),
    f"item.{X}.nullite_upgrade_smithing_template": ('Kovácssablon', 'Smithing Template'),
    f"item.{X}.nullite_sword": ('Nullitkard', 'Nullite Sword'),
    f"item.{X}.nullite_pickaxe": ('Nullitcsákány', 'Nullite Pickaxe'),
    f"item.{X}.nullite_axe": ('Nullitbalta', 'Nullite Axe'),
    f"item.{X}.nullite_shovel": ('Nullitásó', 'Nullite Shovel'),
    f"item.{X}.nullite_hoe": ('Nullitkapa', 'Nullite Hoe'),
    f"item.{X}.nullite.pickaxe.desc": ('3×3-as területen bányászik. A felvett tapasztalat javítja. Nem bűvölhető.', 'Mines a 3×3 area. Repaired by collected experience. Cannot be enchanted.'),
    f"item.{X}.nullite.axe.desc": ('Az egész fát kivágja (legfeljebb 30 rönk). A felvett tapasztalat javítja. Nem bűvölhető.', 'Fells the whole tree (up to 30 logs). Repaired by collected experience. Cannot be enchanted.'),
    f"item.{X}.nullite.shovel.desc": ('Törhetetlen. Amit kiás, azt kiolvasztva adja (homok → üveg…). Nem bűvölhető.', 'Unbreakable. Smelts what it digs (sand → glass…). Cannot be enchanted.'),
    f"item.{X}.nullite.hoe.desc": ('Törhetetlen. Jobb klikk az érett növényre: learatja és visszaülteti. Nem bűvölhető.', 'Unbreakable. Right-click a ripe crop: harvests and replants it. Cannot be enchanted.'),
    f"item.{X}.nullite.sword.desc": ('Életlopás: a sebzés egy részét visszakapod életként. Nem bűvölhető.', 'Lifesteal: part of the damage heals you. Cannot be enchanted.'),
    f"item.{X}.nullite.template.desc": ('Nullit fejlesztés: netherite eszköz + nullitrúd a kovácsasztalon.', 'Nullite upgrade: netherite tool + nullite ingot at a smithing table.'),
    f"biome.{X}.white_forest": ('Fehér erdő', 'White Forest'),
    f"biome.{X}.ash_wastes": ('Hamupuszta', 'Ash Wastes'),
    f"biome.{X}.null_wastes": ('Null-puszta', 'Null Wastes'),
    f"config.{X}.whiteForestBiome": ('Fehér erdő biom', 'White Forest biome'),
    f"config.{X}.bloodMoon": ('Vérhold', 'Blood Moon'),
    f"entity.{X}.shadow_crow": ('Árnyékvarjú', 'Shadow Crow'),
    f"item.{X}.shadow_crow_spawn_egg": ('Árnyékvarjú idézőtojás', 'Shadow Crow Spawn Egg'),
    f"entity.{X}.soul_companion": ('Lélektárs', 'Soul Companion'),
    f"entity.{X}.soul_companion.stay": ('A lélektárs itt marad.', 'Your soul companion stays here.'),
    f"entity.{X}.soul_companion.follow": ('A lélektárs követ.', 'Your soul companion follows you.'),
    f"bloodmoon.{X}.title": ('Vérhold', 'Blood Moon'),
    f"bloodmoon.{X}.subtitle": ('Ma éjjel ők is felébrednek.', 'Tonight, they wake as well.'),
    f"bloodmoon.{X}.end": ('Megérted a reggelt. A Vérhold lenyugodott.', 'You saw the morning. The Blood Moon has set.'),
    f"advancement.{X}.soul_bond.title": ('Lélekkötelék', 'Soul Bond'),
    f"advancement.{X}.soul_bond.desc": ('Szabadíts ki egy lelket, hogy melléd szegődjön.', 'Free a soul so it joins you.'),
    f"advancement.{X}.blood_moon.title": ('Vérvörös hajnal', 'Crimson Dawn'),
    f"advancement.{X}.blood_moon.desc": ('Éld túl a Vérholdat.', 'Survive the Blood Moon.'),
    f"block.{X}.blessed_candle": ('Áldott gyertya', 'Blessed Candle'),
    f"block.{X}.ritual_table": ('Rituális asztal', 'Ritual Table'),
    f"block.{X}.herobrine_statue": ('Herobrine-szobor', 'Herobrine Statue'),
    f"ritual.{X}.nothing": ('A szertartás nem sikerült. Nem a megfelelő tárgyak vannak az asztalon. (Guggolva, üres kézzel kattints a listáért.)', 'The ritual failed: the right items are not on the table. (Sneak and click with an empty hand for the list.)'),
    f"ritual.{X}.list": ('Szertartások – dobd az asztalra a hozzávalókat, majd kattints rá egy lélekkristállyal:', 'Rituals – drop the ingredients on the table, then click it with a soul crystal:'),
    f"ritual.{X}.recipe.holy_arrows": ('16 nyílvessző → 16 szent nyílvessző', '16 arrows → 16 holy arrows'),
    f"ritual.{X}.recipe.soul_elixir": ('3 üvegpalack + 1 izzókőpor → 3 lélekelixír', '3 glass bottles + 1 glowstone dust → 3 soul elixirs'),
    f"ritual.{X}.recipe.blessed_sword": ('vaskard + 2 aranyrúd → áldott kard', 'iron sword + 2 gold ingots → blessed sword'),
    f"ritual.{X}.recipe.blessed_candles": ('4 gyertya → 4 áldott gyertya', '4 candles → 4 blessed candles'),
    f"ritual.{X}.recipe.purify": ('16 rothadt hús → 2 lélekkristály (megtisztítás)', '16 rotten flesh → 2 soul crystals (purification)'),
    f"ritual.{X}.recipe.soul_companion": ('teli lélekcsapda + 4 csont → lélektárs', 'filled soul trap + 4 bones → soul companion'),
    f"ritual.{X}.holy_arrows": ('A nyílvesszők megszentelődnek...', 'The arrows are sanctified...'),
    f"ritual.{X}.soul_elixir": ('A palackok megtelnek fénnyel...', 'The bottles fill with light...'),
    f"ritual.{X}.blessed_sword": ('A penge megáldódik...', 'The blade is blessed...'),
    f"ritual.{X}.blessed_candles": ('A gyertyák kéken lobbannak fel...', 'The candles flare up in blue...'),
    f"ritual.{X}.purify": ('A romlott hús kristállyá tisztul...', 'The rotten flesh is purified into crystal...'),
    f"ritual.{X}.soul_companion": ('A lélek kiszabadul, és melléd szegődik...', 'The soul breaks free and joins you...'),
    f"advancement.{X}.ritualist.title": ('Szertartásmester', 'Ritualist'),
    f"advancement.{X}.ritualist.desc": ('Végezz el egy szertartást a rituális asztalon.', 'Perform a ritual at the ritual table.'),
    f"painting.{X}.the_watcher.title": ('A figyelő', 'The Watcher'),
    f"painting.{X}.white_eyes.title": ('Fehér szemek', 'White Eyes'),
    f"painting.{X}.the_mine.title": ('Az elhagyott bánya', 'The Abandoned Mine'),
    f"painting.{X}.null_canvas.title": ('null', 'null'),
    f"painting.{X}.the_last_village.title": ('Az utolsó falu', 'The Last Village'),
    f"painting.{X}.the_watcher.author": ('Ismeretlen', 'Unknown'),
    f"painting.{X}.white_eyes.author": ('Ismeretlen', 'Unknown'),
    f"painting.{X}.the_mine.author": ('Ismeretlen', 'Unknown'),
    f"painting.{X}.null_canvas.author": ('Ismeretlen', 'Unknown'),
    f"painting.{X}.the_last_village.author": ('Ismeretlen', 'Unknown'),
    f"item.{X}.shadowite_sword": ('Árnyitkard', 'Shadowite Sword'),
    f"item.{X}.shadowite_pickaxe": ('Árnyitcsákány', 'Shadowite Pickaxe'),
    f"item.{X}.shadowite_axe": ('Árnyitbalta', 'Shadowite Axe'),
    f"item.{X}.shadowite_shovel": ('Árnyitásó', 'Shadowite Shovel'),
    f"item.{X}.shadowite_hoe": ('Árnyitkapa', 'Shadowite Hoe'),
    f"item.{X}.shadowite_helmet": ('Árnyitsisak', 'Shadowite Helmet'),
    f"item.{X}.shadowite_chestplate": ('Árnyitmellvért', 'Shadowite Chestplate'),
    f"item.{X}.shadowite_leggings": ('Árnyitlábvért', 'Shadowite Leggings'),
    f"item.{X}.shadowite_boots": ('Árnyitcsizma', 'Shadowite Boots'),
    f"item.{X}.blessed_sword": ('Áldott kard', 'Blessed Sword'),
    f"item.{X}.blessed_sword.desc": ('Herobrine teremtményei és a fehér szemű lények ellen sokkal erősebb.', "Far stronger against Herobrine's creatures and white-eyed beings."),
    f"item.{X}.soul_scythe": ('Lélekkasza', 'Soul Scythe'),
    f"item.{X}.soul_scythe.desc": ('Suhintással a közeli ellenfeleket is eltalálja, és begyűjti a megöltek lelkét. Jobb klikk: elengedi őket.', 'Its sweep hits nearby foes too and gathers the souls of the slain. Right-click: release them.'),
    f"item.{X}.soul_scythe.souls": ('Lelkek: %s / %s', 'Souls: %s / %s'),
    f"item.{X}.soul_scythe.released": ('%s lélek szabadult el.', '%s souls released.'),
    f"item.{X}.null_dagger": ('Null-tőr', 'Null Dagger'),
    f"item.{X}.null_dagger.desc": ('Találat után a célpont háta mögé villansz.', 'After a hit, you blink behind your target.'),
    f"item.{X}.holy_arrow": ('Szent nyílvessző', 'Holy Arrow'),
    f"entity.{X}.holy_arrow": ('Szent nyílvessző', 'Holy Arrow'),
    f"block.{X}.shadowite_ore": ('Árnyitérc', 'Shadowite Ore'),
    f"block.{X}.shadowite_block": ('Árnyitblokk', 'Block of Shadowite'),
    f"item.{X}.shadowite_shard": ('Árnyitszilánk', 'Shadowite Shard'),
    f"block.{X}.soul_crystal_ore": ('Lélekkristály-érc', 'Soul Crystal Ore'),
    f"block.{X}.soul_crystal_block": ('Lélekkristály-blokk', 'Block of Soul Crystal'),
    f"item.{X}.soul_crystal": ('Lélekkristály', 'Soul Crystal'),
    f"block.{X}.null_shard_ore": ('Null-szilánk érc', 'Null Shard Ore'),
    f"null.{X}.summoned": ("Te hívtál.", "You called."),
    f"null.{X}.only_end": ("Az oltár néma. Ez a hely nem az övé.", "The altar is silent. This place is not his."),
    f"null.{X}.asleep": ("Az oltár néma. Ami itt alszik, még nem ébredt fel.", "The altar is silent. What sleeps here has not yet woken."),
    f"null.{X}.spat_out": ("A semmi visszaköpött.", "The void spat you back out."),
    f"null.{X}.stage2": ("Az aréna szétesik...", "The arena is falling apart..."),
    f"null.{X}.stage3": ("null null null null", "null null null null"),
    f"null.{X}.defeated": ("NULL", "NULL"),
    f"null.{X}.defeated_sub": ("Csend lett az Endben.", "The End falls silent."),
    f"block.{X}.herobrine_head": ("Herobrine feje", "Head of Herobrine"),
    f"siege.{X}.bar": ("Ostrom", "Siege"),
    f"config.{X}.title": ("Herobrine: Visszatérés – beállítások", "Herobrine: The Return – Settings"),
    f"config.{X}.button": ("Herobrine…", "Herobrine…"),
    f"config.{X}.naturalHaunting": ("Magától kísért", "Natural haunting"),
    f"config.{X}.worldChanges": ("Világ-változások", "World changes"),
    f"config.{X}.jumpscares": ("Ijesztések", "Jumpscares"),
    f"config.{X}.corruption": ("Megszállás", "Possession"),
    f"config.{X}.hauntMusic": ("Kísértés-zene", "Haunt music"),
    f"config.{X}.screenEffects": ("Képernyő-effektek", "Screen effects"),
    f"config.{X}.fluctuation": ("Napi ingadozás", "Daily fluctuation"),
    f"config.{X}.hudMode": ("Mérő", "Meter"),
    f"config.{X}.hudMode.always": ("mindig", "always"),
    f"config.{X}.hudMode.journal": ("naplóval", "with journal"),
    f"config.{X}.hudMode.off": ("ki", "off"),
    f"config.{X}.appearanceMultiplier": ("Megjelenések", "Appearances"),
    f"config.{X}.oddityMultiplier": ("Furcsaságok", "Oddities"),
    f"config.{X}.dailyGrowth": ("Napi növekedés", "Daily growth"),
    f"config.{X}.structureFrequency": ("Struktúrák", "Structures"),
    f"config.{X}.netherMultiplier": ("Nether-szorzó", "Nether multiplier"),
    f"config.{X}.screenEffectStrength": ("Effekt-erősség", "Effect strength"),
    f"siege.{X}.title": ("OSTROM", "SIEGE"),
    f"siege.{X}.subtitle": ("Herobrine a seregét küldte az otthonodra.", "Herobrine has sent his army against your home."),
    f"siege.{X}.wave": ("Ostrom: %s/%s. hullám", "Siege: wave %s/%s"),
    f"siege.{X}.won": ("Kitartottál", "You held out"),
    f"siege.{X}.won_sub": ("Herobrine serege visszavonult.", "Herobrine's army has withdrawn."),
    f"siege.{X}.fled": ("Elmenekültél. Az otthonod az övé.", "You fled. Your home is his."),
    f"siege.{X}.fallen": ("Az otthonod elesett.", "Your home has fallen."),
    f"hud.{X}.friend": ("Barát %s", "Friend %s"),
    f"journal.{X}.bond": ("Barátság: %s. szint (%s/300)", "Friendship: level %s (%s/300)"),
    f"journal.{X}.betrayed": ("Elárultad. Csak egy próba hozhatja vissza a bizalmát: éjjel egy Nether-csillag az áldozógödörbe.", "You betrayed him. Only a trial can win back his trust: a Nether Star in the offering pit, at night."),
    f"friend.{X}.wolf": ("Herobrine neked adta a kutyáját. Vigyázz rá.", "Herobrine gave you his hound. Take care of it."),
    f"friend.{X}.favor": ("Herobrine kegye veled van.", "Herobrine's favor is with you."),
    f"quest.{X}.new": ("Herobrine kérni szeretne tőled valamit…", "Herobrine wants to ask something of you…"),
    f"quest.{X}.slay": ("Kérés: tisztítsd meg a vidéket a szörnyektől (%s/%s)", "Request: clear the land of monsters (%s/%s)"),
    f"quest.{X}.cultists": ("Kérés: az elfajult hívek ellene fordultak, végezz velük (%s/%s)", "Request: his corrupted followers turned on him, end them (%s/%s)"),
    f"quest.{X}.bring": ("Kérés: dobd az áldozógödörbe: %s (%s/%s)", "Request: throw into the offering pit: %s (%s/%s)"),
    f"quest.{X}.temple": ("Kérés: zarándokolj el a templomába.", "Request: make a pilgrimage to his temple."),
    f"quest.{X}.done": ("Kérés teljesítve", "Request fulfilled"),
    f"quest.{X}.done_sub": ("Herobrine hálás. A barátság mélyül.", "Herobrine is grateful. The friendship deepens."),
    f"quest.{X}.failed": ("Herobrine csalódott benned.", "Herobrine is disappointed in you."),
    f"forgive.{X}.refused": ("Herobrine nem fogadja el. Elárultad.", "Herobrine refuses it. You betrayed him."),
    f"forgive.{X}.night": ("Csak éjjel. A sötétben.", "Only at night. In the dark."),
    f"forgive.{X}.trial": ("A próba", "The Trial"),
    f"forgive.{X}.trial_sub": ("Éld túl, és talán megbocsát.", "Survive, and he might forgive you."),
    f"forgive.{X}.wave": ("A próba hulláma: %s/%s", "Trial wave: %s/%s"),
    f"forgive.{X}.done": ("Megbocsátott", "Forgiven"),
    f"forgive.{X}.done_sub": ("Herobrine újra barátként tekint rád.", "Herobrine sees you as a friend again."),
    f"forgive.{X}.failed": ("Elbuktál a próbán. Herobrine nem bocsát meg… még.", "You failed the trial. Herobrine does not forgive… yet."),
    f"relic.{X}.bell": ("A harang hangja visszhangzik. Egy ideig nem jön a közeledbe.", "The bell echoes. He won't come near you for a while."),
    f"relic.{X}.bell_banished": ("A harang elűzte Herobrine-t!", "The bell drove Herobrine away!"),
    f"relic.{X}.trapped": ("Egy elveszett lélek a csapdába került.", "A lost soul is caught in the trap."),
    f"relic.{X}.released": ("A lélek szabad. Hálás érte.", "The soul is free. It is grateful."),
    f"relic.{X}.elixir": ("A lélekelixír lecsillapítja a haragját.", "The soul elixir calms his wrath."),
    f"sign.{X}.camp.1": ("NE MENJ", "DON'T GO"),
    f"sign.{X}.camp.2": ("AZ ERDŐBE", "INTO THE WOODS"),
    f"sign.{X}.well.1": ("DOBJ BELE", "DROP"),
    f"sign.{X}.well.2": ("VALAMIT", "SOMETHING IN"),
    f"well.{X}.swallowed": ("A kút elnyelte. Valami lent megmozdult.", "The well swallowed it. Something moved down there."),
    f"well.{X}.changed": ("A kút valami mást dobott vissza.", "The well threw something else back."),
    f"well.{X}.returned": ("A kút nem kérte.", "The well didn't want it."),
    f"well.{X}.doubled": ("A kút kétszer annyit adott vissza…", "The well gave back twice as much…"),
    f"diary.{X}.0.1": ("1. nap.\n\nFelvertem a sátrat a fák között. Éjjel valaki állt a tisztás szélén.\n\nFehér volt a szeme.", "Day 1.\n\nI pitched my tent among the trees. At night someone stood at the edge of the clearing.\n\nHis eyes were white."),
    f"diary.{X}.0.2": ("3. nap.\n\nKövettem a nyomokat. Egy temetőhöz vezettek. A mauzóleumból lépcső visz le a csontok közé.\n\nNe menj le.", "Day 3.\n\nI followed the tracks. They led to a graveyard. Stairs in the mausoleum lead down among the bones.\n\nDon't go down."),
    f"diary.{X}.0.3": ("Ha ezt olvasod:\n\narannyal és tűzzel hívják,\náldozattal csillapítják.\n\nÉn egyiket sem tettem.", "If you are reading this:\n\nhe is summoned with gold and fire,\nand calmed with offerings.\n\nI did neither."),
    f"diary.{X}.1.1": ("Láttam egy kutat a mezőn, tetővel, mélyebbet, mint bármi.\n\nBedobtam egy aranyat.\n\nValami mást dobott vissza.", "I saw a well in the field, with a roof, deeper than anything.\n\nI threw in a gold ingot.\n\nIt threw something else back."),
    f"diary.{X}.1.2": ("Az erdő kifehéredett. Nincsenek madarak, nincsenek állatok.\n\nCsak a fák csontjai, és egy tó a közepén.", "The forest turned white. No birds, no animals.\n\nOnly the bones of the trees, and a pond in the middle."),
    f"diary.{X}.1.3": ("Ma éjjel nem alszom.\n\nHa elalszom, máshol ébredek. Vagy ő áll az ágyam mellett.", "I won't sleep tonight.\n\nIf I fall asleep, I wake up somewhere else. Or he stands next to my bed."),
    f"diary.{X}.2.1": ("A falu üres, de a kútban még ég a tűz.\n\nA csarnokban valaki friss gyertyákat gyújtott.", "The village is empty, but the fire in the well still burns.\n\nSomeone lit fresh candles in the hall."),
    f"diary.{X}.2.2": ("Mélyen a kő alatt van egy terem, bejárat nélkül.\n\nÁttörtem a falat. Láttam az arcát a falon.", "Deep under the stone there is a room with no entrance.\n\nI broke through the wall. I saw his face on the wall."),
    f"diary.{X}.2.3": ("A tenger alatt is épített magának.\n\nA szemei ott is világítanak.\n\nNe ússz arra.", "He built under the sea too.\n\nHis eyes glow there as well.\n\nDon't swim that way."),
}

ODDITY_SIGNS = [
    ("LÁTLAK", "I SEE YOU"), ("MÖGÖTTED", "BEHIND YOU"), ("FORDULJ MEG", "TURN AROUND"),
    ("NE ÁSS MÉLYRE", "DON'T DIG DEEP"), ("NEM VAGY EGYEDÜL", "NOT ALONE"), ("A FÉNY NEM VÉD", "LIGHT WON'T SAVE"),
    ("MIÉRT JÖTTÉL?", "WHY DID YOU COME?"), ("MÁR ITT VAGYOK", "I AM ALREADY HERE"),
    ("SZÁMOLOM A NAPJAID", "COUNTING YOUR DAYS"), ("ARANY ÉS TŰZ", "GOLD AND FIRE"),
]
for i, (hu, en) in enumerate(ODDITY_SIGNS):
    L[f"sign.{X}.oddity.{i}"] = (hu, en)

EPITAPHS = [
    ("Steve? Nem.", "Steve? No."), ("Túl mélyre ásott", "Dug too deep"), ("Visszanézett", "Looked back"),
    ("Aranyat hozott", "Brought gold"), ("Nem aludt", "Never slept"), ("Ő is látta", "He saw him too"),
    ("Egyedül bányászott", "Mined alone"), ("Kioltotta a fényt", "Put out the light"), ("Hitt a fáklyában", "Trusted the torch"),
    ("Megidézte", "Summoned him"), ("Nem fordult meg", "Didn't turn around"), ("Névtelen", "Nameless"),
]
for i, (hu, en) in enumerate(EPITAPHS):
    L[f"epitaph.{X}.{i}"] = (hu, en)

BOOKS = [
    (("Már az első éjszakán láttalak, %s.", "Te nem láttál engem.\n\nEgyelőre."),
     ("I saw you on the very first night, %s.", "You did not see me.\n\nNot yet.")),
    (("Ne nézz a fák felé, ha ködös az este.", "A levelek nem maguktól hullanak le."),
     ("Don't look toward the trees on a foggy evening.", "The leaves do not fall on their own.")),
    (("Nyolc arany. Egy darab a Netherből. Négy vörös fény.", "Aki meggyújtja, az hív engem.\n\nÉs én mindig eljövök."),
     ("Eight gold. One piece of the Nether. Four red lights.", "Whoever lights it calls me.\n\nAnd I always come.")),
    (("Minél mélyebbre ásol, annál közelebb vagyok.", "A sötétben csak a szemem látod.\n\nDe én látlak téged."),
     ("The deeper you dig, the closer I am.", "In the dark you only see my eyes.\n\nBut I see you.")),
    (("A tűz birodalmában járj.", "Ott, ahol az én tornyaim állnak, talán megtalálod az utat hozzám.\n\nTalán."),
     ("Walk the realm of fire.", "Where my towers stand, you might find the way to me.\n\nMight.")),
    (("Van egy hely, ahová nem követlek.", "Ahol a sárkány alszik, ott csend van.\n\nDe nem maradhatsz ott örökké."),
     ("There is one place I will not follow you.", "Where the dragon sleeps, there is silence.\n\nBut you cannot stay there forever.")),
    (("Egy nap.\nKét nap.\nHárom nap.", "Te is számolod?\n\nÉn igen."),
     ("One day.\nTwo days.\nThree days.", "Are you counting too?\n\nI am.")),
    (("Ne gyújts fáklyát.", "Úgyis megtalállak."),
     ("Don't light a torch.", "I will find you anyway.")),
    (("Hallottad a lépteket?", "Azok nem a te lépteid voltak, %s."),
     ("Did you hear the footsteps?", "Those were not your footsteps, %s.")),
    (("Az aranyba dobott kincs elcsitít.", "A legfényesebb alma pedig örökre megbékít.\n\nTalán."),
     ("Treasure cast into gold quiets me.", "And the brightest apple makes peace forever.\n\nPerhaps.")),
    (("A Hóhér a kripták mélyén alszik.", "Ne ébreszd fel.\n\nVagy ha mégis, hozz sok fényt."),
     ("The Executioner sleeps deep in the crypts.", "Do not wake him.\n\nOr if you do, bring plenty of light.")),
    (("A lelkek, akiket elvettem, még itt bolyonganak.", "Egy aranyrög. Ennyi kell, hogy elengedd őket."),
     ("The souls I took still wander here.", "One gold nugget. That is all it takes to set them free.")),
]
for i, (hu_pages, en_pages) in enumerate(BOOKS):
    for p, (hu, en) in enumerate(zip(hu_pages, en_pages), start=1):
        L[f"book.{X}.{i}.{p}"] = (hu, en)


ADVANCEMENTS = {
    "root": (("Herobrine: Visszatérés", "Valami figyel a ködből."), ("Herobrine: The Return", "Something is watching from the fog.")),
    "seen": (("Csak a szél volt…", "Pillantsd meg Herobrine-t."), ("Just the Wind…", "Catch a glimpse of Herobrine.")),
    "eyes_in_dark": (("Két fehér pont", "Láss meg a sötétben csak két világító szemet."), ("Two White Dots", "See nothing but two glowing eyes in the dark.")),
    "the_hunt": (("A vadászat", "Érd el a kísértés 4. fázisát."), ("The Hunt", "Reach the fourth phase of the haunting.")),
    "gold_and_fire": (("Arany és tűz", "Gyújts meg egy idéző oltárt."), ("Gold and Fire", "Light a summoning altar.")),
    "eternal_return": (("Örök visszatérés", "Hozd vissza Herobrine-t, miután legyőzték."), ("Eternal Return", "Bring Herobrine back after he was defeated.")),
    "ward": (("Fény a sötétben", "Készíts őrző fáklyát."), ("A Light in the Dark", "Craft a Ward Torch.")),
    "begone": (("Távozz!", "Űzd el Herobrine-t szentelt vízzel."), ("Begone!", "Banish Herobrine with Holy Water.")),
    "offering": (("Az áldozat", "Ajánlj fel értékes kincset az áldozati kútban."), ("The Offering", "Offer a worthy treasure in an offering pit.")),
    "peace": (("Békekötés", "Engeszteld ki Herobrine-t egy enchantolt aranyalmával."), ("Peace Treaty", "Appease Herobrine with an Enchanted Golden Apple.")),
    "traitor": (("Áruló", "Törd meg a békét."), ("Traitor", "Break the peace.")),
    "exorcism": (("Kiűzés", "Ölj meg egy megszállt mobot."), ("Exorcism", "Kill a possessed mob.")),
    "redemption": (("Megváltás", "Szabadíts fel egy elveszett lelket."), ("Redemption", "Set a Lost Soul free.")),
    "grave_robber": (("Sírrabló", "Foszd ki Herobrine egyik ládáját."), ("Grave Robber", "Loot one of Herobrine's chests.")),
    "joust": (("Lovagi torna", "Győzd le Herobrine egyik lovagját."), ("Joust", "Defeat one of Herobrine's Knights.")),
    "executioner": (("Le a fejjel!", "Győzd le a Hóhért."), ("Off With His Head", "Defeat the Executioner.")),
    "forgotten_path": (("Az elfeledett út", "Szerezz egy Elfeledett térképet."), ("The Forgotten Path", "Obtain a Forgotten Map.")),
    "sanctum": (("A kastély", "Találd meg Herobrine felemelkedett kastélyát a Netherben."), ("The Castle", "Find Herobrine's risen castle in the Nether.")),
    "end_of_legend": (("A legenda vége", "Győzd le Herobrine-t."), ("End of the Legend", "Defeat Herobrine.")),
    "heart": (("A sötétség szíve", "Fogadd magadba Herobrine szívét."), ("Heart of Darkness", "Consume the Heart of Herobrine.")),
    "quest": (("Szívesség", "Teljesítsd Herobrine egy kérését."), ("A Favor", "Fulfill one of Herobrine's requests.")),
    "hero_wolf": (("Hűséges társ", "Kapd meg Herobrine kutyáját."), ("Loyal Companion", "Receive Herobrine's hound.")),
    "forgiven": (("Második esély", "Nyerd vissza Herobrine bizalmát a próbával."), ("Second Chance", "Win back Herobrine's trust through the trial.")),
    "siege": (("Ostromlott otthon", "Tarts ki Herobrine ostroma alatt."), ("Under Siege", "Hold out against Herobrine's siege.")),
    "wishing_well": (("Kívánságkút", "Dobj valamit Herobrine kútjába."), ("Wishing Well", "Drop something into Herobrine's well.")),
    "white_silence": (("Fehér csend", "Lépj be a Fehér erdőbe."), ("White Silence", "Step into the White Forest.")),
    "null_and_void": (("Null és üresség", "Győzd le Nullt a lebegő arénában."), ("Null and Void", "Defeat Null in the floating arena.")),
    "his_face": (("Az ő arca", "Viseld Herobrine maszkját."), ("His Face", "Wear the Herobrine Mask.")),
    "gatebreaker": (("Kapunyitás", "Győzd le a Kapuőrt."), ("Gatebreaker", "Defeat the Gate Warden.")),
    "reflection": (("Tükörkép", "Lásd meg a saját fehér szemű hasonmásodat."), ("Reflection", "See your own white-eyed double.")),
    "bad_dream": (("Rossz álom", "Ébredj fel egy rémálomból."), ("Bad Dream", "Wake up from a nightmare.")),
    "his_song": (("Az ő dala", "Játszd le a Herobrine lemezt."), ("His Song", "Play the Herobrine disc.")),
}
for name, ((hu_t, hu_d), (en_t, en_d)) in ADVANCEMENTS.items():
    L[f"advancement.{X}.{name}.title"] = (hu_t, en_t)
    L[f"advancement.{X}.{name}.desc"] = (hu_d, en_d)


LORE = [
    ("A Fehér Szemű\n\nŐ volt az első, aki a világ legmélyére ásott. Azt mondják, ott talált valamit, ami visszanézett rá.\n\nAmikor feljött, a szeme már fehér volt.",
     "The White-Eyed\n\nHe was the first to dig to the very bottom of the world. They say he found something there that looked back at him.\n\nWhen he came up, his eyes were white."),
    ("Nem beszél. Nem eszik. Nem alszik.\n\nCsak figyel: a ködből, a fák közül, a bánya sötétjéből. Ha visszanézel rá, eltűnik. Egy ideig.",
     "He does not speak. He does not eat. He does not sleep.\n\nHe only watches: from the fog, from the trees, from the dark of the mines. Look back at him and he is gone. For a while."),
    ("Haragja nem jön a semmiből. Minden nap nő egy kicsit, és nő minden tettel, ami sérti: ha kincsét elveszed, ha szolgáit megölöd, ha arannyal és tűzzel hívod.",
     "His wrath does not come from nowhere. It grows a little every day, and it grows with every deed that insults him: taking his treasure, killing his servants, calling him with gold and fire."),
    ("De a harag csillapítható.\n\nAz aranyba vájt kút elnyeli a kincset, és vele a dühét is. Az elengedett lelkek könnyítenek a terhen. A szentelt víz elűzi, a fáklya fénye távol tartja.",
     "But his wrath can be eased.\n\nThe well carved into gold swallows treasure, and his anger with it. Freed souls lighten the burden. Holy water drives him away, the light of the ward keeps him at bay."),
    ("Ezt a templomot azok emelték, akik túlélték.\n\nAz oltár köve szent. Ahol a fénye elér, ott ő nem árthat, és a haragja lassan elcsitul. Pihenj itt, vándor.",
     "This temple was raised by those who survived.\n\nThe stone of the altar is holy. Where its light reaches, he cannot harm you, and his wrath slowly fades. Rest here, traveller."),
    ("Kétféle vég létezik.\n\nVagy megbékíted: a legfényesebb almával, amit ember valaha talált. Vagy szembenézel vele a tűz birodalmában, ahová csak egy elfeledett térkép vezet.",
     "There are two endings.\n\nEither you make peace with him: with the brightest apple ever found. Or you face him in the realm of fire, where only a forgotten map leads."),
    ("De bármelyiket választod, ne feledd:\n\nArany és tűz bármikor visszahívhatja.\n\nÉs ő mindig eljön.",
     "But whichever you choose, remember:\n\nGold and fire can call him back at any time.\n\nAnd he always comes."),
]
for i, (hu, en) in enumerate(LORE, start=1):
    L[f"lore.{X}.{i}"] = (hu, en)
# ---- 1.8: Nether-kastély, új boss harc ----
for key, hu_name, en_name in (("cinder_wraith", "Hamvadt lélek", "Cinder Wraith"), ("ash_crawler", "Hamu-mászó", "Ash Crawler"),
                              ("bone_rider", "Csontlovas", "Bone Rider"), ("basalt_golem", "Bazaltkolosszus", "Basalt Colossus")):
    L[f"entity.{X}.{key}"] = (hu_name, en_name)
    L[f"item.{X}.{key}_spawn_egg"] = (f"{hu_name} idézőtojás", f"{en_name} Spawn Egg")
L[f"castle.{X}.collapse"] = ("A kastély összeomlik!", "The castle is collapsing!")
L[f"boss.{X}.shield"] = ("Herobrine összeroppantotta a pajzsodat!", "Herobrine crushed your shield!")
L[f"boss.{X}.fled"] = ("Elmenekültél.", "You fled.")
L[f"boss.{X}.fled_sub"] = ("Most teljes erejével vadászik rád.", "Now he hunts you with all his power.")
L[f"commands.{X}.no_castle"] = ("Nincs felépült kastély (használd: /herobrine arena a Netherben)", "No castle has been built (use /herobrine arena in the Nether)")
L[f"commands.{X}.boss_started"] = ("Herobrine felébredt a trónteremben.", "Herobrine has awakened in the throne room.")
L[f"item.{X}.herobrine_disc"] = ("Zenelemez", "Music Disc")
L[f"jukebox_song.{X}.herobrine"] = ("Herobrine – Visszatérés", "Herobrine – The Return")
L[f"disc.{X}.army"] = ("A lemez szavára a holtak felkelnek...", "At the song's call, the dead rise...")
L[f"disc.{X}.rising"] = ("A dal felkorbácsolja a haragját.", "The song stirs his wrath.")
L[f"desecrate.{X}.temple"] = ("Megszentségtelenítetted a templomát.", "You have desecrated his temple.")
L[f"desecrate.{X}.obelisk"] = ("Az obeliszk megremeg. Ezt nem kellett volna.", "The obelisk trembles. You should not have done that.")
L[f"sign.{X}.name"] = ("LÁTLAK", "I SEE YOU")
L[f"subtitles.{X}.children"] = ("Gyerekek dúdolnak", "Children humming")
L[f"subtitles.{X}.scratch"] = ("Karcolás a falban", "Scratching in the wall")
L[f"subtitles.{X}.creak"] = ("Valami nyikorog", "Something creaks")
L[f"subtitles.{X}.scream"] = ("Távoli sikoly", "Distant scream")
L[f"hud.{X}.silent"] = ("Csend", "Silence")
L[f"hud.{X}.hunted"] = ("Vadászat!", "Hunted!")
L[f"commands.{X}.arena_built"] = ("Herobrine kastélya épül. A trónterem oltárát gyújtsd meg.", "Herobrine's castle is rising. Light the altar in the throne room.")
L[f"block.{X}.sanctity_stone"] = ("A szentség köve", "Stone of Sanctity")
L[f"journal.{X}.sacred"] = ("Szent földön állsz. Itt nem árthat, és a haragja csillapodik.", "You stand on holy ground. He cannot harm you here, and his wrath fades.")


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=2, sort_keys=True)


root = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")

# A resource pack formátuma verziónként más (1.21.1: pack_format, 26.x: min/max_format).
_props = open(os.path.join(os.path.dirname(__file__), "..", "gradle.properties"), encoding="utf-8").read()
if "minecraft_version=26" in _props:
    PACK_META = lambda desc: {"description": desc, "min_format": 97, "max_format": 99}
else:
    PACK_META = lambda desc: {"description": desc, "pack_format": 34}
hu = {k: v[0] for k, v in L.items()}
en = {k: v[1] for k, v in L.items()}
write(os.path.join(root, f"assets/{NS}/lang/hu_hu.json"), hu)
write(os.path.join(root, f"assets/{NS}/lang/en_us.json"), en)

# Német fordítás (tools/lang_de.py); a hiányzó kulcsok angolul maradnak.
import importlib.util
_spec = importlib.util.spec_from_file_location("lang_de", os.path.join(os.path.dirname(__file__), "lang_de.py"))
_de_mod = importlib.util.module_from_spec(_spec); _spec.loader.exec_module(_de_mod)
de = {k: _de_mod.DE.get(k, en[k]) for k in en}
_missing = [k for k in en if k not in _de_mod.DE]
for code in ("de_de", "de_at", "de_ch"):
    write(os.path.join(root, f"assets/{NS}/lang/{code}.json"), de)
if _missing:
    print(f"Német: {len(_missing)} hiányzó kulcs (angolul marad): " + ", ".join(_missing[:10]))

# Beépített resource packok a nyelv kikényszerítéséhez, a játék nyelvétől függetlenül.
# "Herobrine – Magyar": minden nyelven magyar. "Herobrine – English": minden nyelven angol.
LANGS = ["en_us", "en_gb", "hu_hu", "de_de", "fr_fr", "es_es", "it_it", "pl_pl", "ro_ro", "sk_sk", "cs_cz", "ru_ru", "uk_ua"]
for pack, data, desc in (("force_hungarian", hu, "Herobrine: Visszatérés – mindig magyar"),
                         ("force_english", en, "Herobrine: The Return – always English")):
    base = os.path.join(root, "resourcepacks", pack)
    write(os.path.join(base, "pack.mcmeta"), {"pack": PACK_META(desc)})
    for code in LANGS:
        write(os.path.join(base, f"assets/{NS}/lang/{code}.json"), data)

print(f"{len(L)} kulcs kiírva")
