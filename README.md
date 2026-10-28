# Herobrine: The Return

![Herobrine: The Return](docs/gallery/1_banner.png)

![Minecraft 1.21.1 | 26.3](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%2026.3-green) ![Fabric](https://img.shields.io/badge/loader-Fabric-blue) ![Languages](https://img.shields.io/badge/lang-EN%20%7C%20HU%20%7C%20DE-red)

**He was removed. He came back.**

Herobrine: The Return is a survival horror mod for **Fabric** (Minecraft **1.21.1** and **26.3**) built around the old legend. It starts quiet: a figure on the edge of the fog, a missing patch of leaves, a 2×2 tunnel that wasn't there yesterday. Leave it alone and it slowly gets worse, until you are being hunted by Herobrine and an entire hierarchy of his servants. Fight back with wards and holy water, buy peace with offerings, or follow a forgotten map deep into the Nether and face him in his risen castle.

> 🌍 **Languages:** English, Hungarian (Magyar) and German (Deutsch). The mod follows your game language, and two built-in resource packs let you force either one.


---

## 📥 Installation

There are two builds with the same features. Pick the one that matches your game:

| Minecraft | Mod file | Fabric Loader | Fabric API | Java | Source branch |
|---|---|---|---|---|---|
| **1.21.1** | `herobrine-the-return-1.11.0.jar` | 0.16+ | any for 1.21.1 | 21 | `main` |
| **26.3** | `herobrine-the-return-1.11.0+26.3.jar` | 0.19.3+ | 0.165.0+26.3 or newer | 25 | `26.x` |

1. Install **Fabric Loader** for your Minecraft version.
2. Put **Fabric API** and the matching **Herobrine: The Return** `.jar` into your `mods` folder.
3. For multiplayer, install it on the **server and on every client**.
4. Start the game. The config file appears at `config/herobrine.json`.

### Quick start

| You want to… | Do this |
|---|---|
| Start the haunting right away | Build the [summoning altar](#the-summoning-altar) and light it |
| Know where you stand | Craft a **Herobrine Journal** and right-click it |
| Feel safe at home | Place **Ward Torches** around your base |
| Get rid of him for a while | Throw **Holy Water** at him |
| Calm him down | Throw valuables into an [offering pit](#the-offering-pit), or rest in Herobrine's Temple |
| Make peace | Offer an **Enchanted Golden Apple** or a **Totem of Undying** |
| End it | Find a **Forgotten Map** in the Nether and [defeat the boss](#-the-final-boss) |
| Test things (operator) | Use the [commands](#commands-operators). They are **optional**: the whole mod works in survival without them |

---

## ✨ Highlights

- **A haunting that evolves.** Every player has their own *haunt level* (0–100) that rises and falls predictably based on time and your actions. Four phases take you from distant sightings to a full-blown hunt.
- **The classic summoning altar.** Gold, netherrack, redstone torches and fire. Light it and he arrives with lightning, angrier than ever.
- **Legend-accurate phenomena.** Leafless trees, 2×2 tunnels, sand pyramids in the ocean, cryptic signs, books left in your chests, footsteps behind you, doors opening by themselves, lightning from a clear sky… and many more.
- **Only his eyes in the dark.** Meet him in a cave and all you will see are two glowing white eyes.
- **Possession and white-eyed creatures.** He can slip into nearby mobs for a short time. Every white-eyed creature is hostile, even cows.
- **A ladder of servants.** Nineteen new creatures, each with its own detailed model and animations, from weak Shades to the Executioner and the Gate Warden, four of them found only in the Nether and four only in the End, plus creatures that won't attack you unless provoked, shadow crows and a soul companion.
- **21 hand-detailed structures** across the Overworld, the oceans, the underground, the Nether and the End: a graveyard with a mausoleum and an ossuary, a cult village, a sealed chamber with his face on the wall, an abandoned camp, a white forest, a well that throws things back, a sunken shrine, a giant bone skull, and broken pieces of reality floating in the End.
- **Tools to fight back.** Ward Torches, Blessed Candles, Holy Water, an Amulet of Purity, a Blessed Bell, a Soul Trap and Soul Elixir, a self-filling Journal and a Shadow Compass. Or wear his mask, and his servants leave you alone.
- **Offerings and appeasement.** Throw valuables into an offering pit to calm him. Offer an enchanted golden apple or a totem of undying and he becomes *friendly*: he guards you, shows you treasure, trades with you and walks with you in dark caves… for as long as you don't betray him.
- **The Nether is his realm.** He is stronger there than anywhere else: he appears more often, stays longer and his wrath grows twice as fast.
- **He is watching, he learns, and he reacts.** He learns where your home is, copies your crouching, steps closer when you blink, takes your shape, writes in the chat, appears on the player list, mimics everyday sounds, visits your dreams, and at the height of his wrath besieges your home.
- **A friendship that grows.** Once appeased, your bond deepens over time: he asks favors, trades, gives you his loyal hound, and after a betrayal only a hard trial wins him back.
- **Null awakens in the End** after Herobrine's first death, with his own creatures and structures.
- **A real final boss.** A three-phase, animated fight in a huge castle risen above a lava sea, full of traps and his servants. It scales with the number of players and has unique, non-craftable rewards.
- **Null, the second boss**, in a huge floating arena above the void that falls apart under your feet. In the End, Herobrine's meter becomes **Null's meter**: rotten to the core, he never calms below 20.
- **New ores, weapons and armor** (Shadowite, Soul Crystal, Null Shard; Blessed Sword, Soul Scythe, Null Dagger, Holy Arrow), a **Ritual Table**, a **statue** that watches you, **cursed paintings**, **Shadow Crows**, a **Soul Companion** and the **Blood Moon**.
- **Nullite**, the rarest ore, with super-powered tools (3×3 pickaxe, tree-felling axe and more), and a **self-filling journal**.
- **The Darkness**, a whole new dimension: nine biomes, a darkness meter, seventeen creatures, eight guardians with shrines, giant monuments and **the Darkness itself** as the final boss, fought in the citadel's throne room. There is no haunt meter there, only a constant struggle to survive.
- **Twelve new biomes** in total, with full **/locate** support for every structure and biome.
- **70 advancements** in their own tab.
- **30+ original sound effects, haunt music that grows more distorted with his wrath, a boss theme and a music disc** with a mind of its own, plus **original music and ambience for the Darkness** with a guardian battle theme and three final-fight tracks.
- **In-game settings screen**, gentle optional screen effects, and English, Hungarian and German translations.

---

## 🕯️ How it works

### The haunt level and phases

Each player has their own haunt level (0–100). It is **predictable**: it grows slowly with time and changes by fixed amounts when you do certain things. Natural haunting starts on day 3, or immediately if you light the altar.

| Raises his wrath | Amount |
|---|---|
| Time passing | +4 per in-game day (×1.5 if he is angry at you, ×1.5 in the Nether, ×0.5 with the Amulet of Purity) |
| Lighting a summoning altar | +35 (and he becomes angry at you); +10 to everyone nearby |
| Looting one of his chests | +3 (+6 in the Nether, crypts and prisons) |
| Seeing him / hitting him / being hit by him | +1 / +2 / +0.5 |
| Killing one of his servants or white-eyed creatures | +1 |
| Throwing junk into the offering pit | +0.5 |

| Calms his wrath | Amount |
|---|---|
| Standing in **Herobrine's Temple** (sacred ground) | −6 per minute |
| Staying in the End | −8 per in-game day |
| Offering valuables in the offering pit | up to −25 per throw, based on value |
| Freeing a Lost Soul | −3 |
| Killing a possessed mob (exorcism) | −2 |
| Banishing him with Holy Water | −1 |
| An Enchanted Golden Apple offering | resets to 0 and appeases him |
| Defeating the boss | resets everyone to 0 |

The on-screen meter shows a red ▲ while the level is rising and a green ▼ while it is falling. (Random daily swings can be switched back on with `fluctuation` in the config.)

| Level | Phase | What happens |
|---|---|---|
| 1–29 | **Watching** | He watches from far away and always vanishes when you look at him. Only sounds and small signs. |
| 30–59 | **Mischief** | He creeps closer when you look away. The world starts changing: tunnels, pyramids, signs, books, possessions. |
| 60–89 | **Hostility** | He attacks, doesn't always vanish, wakes you from sleep, summons white-eyed minions, uses special attacks. Shades crawl out of the dark. Jumpscares. |
| 90–100 | **The Hunt** | He comes back again and again and rarely disappears. Telegraphed lightning, pulling you in, launching you, setting you on fire, clone ambushes, Shades from the dark, sieges of white-eyed minions at night, total blackouts, rings of redstone torches around you. |

The **End is a clean zone** for Herobrine: he cannot follow you there, and your haunt level calms down while you stay. But after his first death, something else wakes up there (see *Null*).

### The haunt meter

A small meter in the top-left corner shows Herobrine's wrath (0–100), your current phase and whether he is angry at you (**!**) or appeased. Set `hudMode` in the config to `always` (default), `journal` (only while you carry a Herobrine Journal) or `off`, and move it with `hudX` / `hudY`.

### The summoning altar

Place **8 gold blocks** in a 3×3 ring around **1 netherrack** (all on the same level). Put a **redstone torch** on each of the 4 sides, either on top of the middle gold block of that side or on the ground right next to it. Light the netherrack with flint and steel or a fire charge.

Lightning strikes and he appears. Whoever lit it gets **+35 haunt** and Herobrine is **angry** at them: his haunting grows faster and calms down less often. Rebuilding the altar is also how you bring him back after defeating the boss.

### Protection

- Herobrine **never alters player-built areas.** Within 16 blocks of beds, chests, furnaces and other containers, and around respawn points, he won't dig, build or strip trees. The only thing he leaves in your chests is a book.
- Player-placed leaves are never touched. Tunnels only go through natural blocks.

---

## 👁️ Servants of Herobrine

Natural spawns are **tied to the haunt phase** of the nearest player, so a fresh world stays clean until the haunting begins. In the Nether, the weaker servants are always around.

| Mob | Strength | Behaviour |
|---|---|---|
| **Shade** | Weak | Small, fast, lives only in darkness and dissolves in light. |
| **Crawler** | Weak–medium | Crawls on all fours through caves. Its claws slow you down. |
| **Haunted Miner** | Medium | Translucent miner deep underground. Hits with a pickaxe and causes Mining Fatigue. |
| **Herobrine Cultist** | Medium | Hooded, white-eyed follower. Casts a darkness curse on its target. |
| **Herobrine's Knight** | Strong | Heavily armored, charges at you, causes Weakness. Fire-immune. |
| **The Executioner** | Mini-boss | 250 HP, boss bar, a ground slam that launches players, summons Shades, enrages at low health. Sleeps in crypts. |
| **Herobrine** | Final boss | See below. |

**Nether only** (his realm, stronger and nastier):

| Mob | Strength | Behaviour |
|---|---|---|
| **Cinder Wraith** | Medium | A burning, flying spirit that keeps its distance and shoots fireballs. |
| **Ash Crawler** | Medium | Climbs walls and drops on you from above. Its bite blinds you. |
| **Bone Rider** | Strong | A white-eyed skeleton rider on a skeleton horse. Appears from phase 2. |
| **Basalt Golem** | Very strong | A slow, heavy brute that slams the ground and launches you. Appears from phase 3. |

**The Gate Warden** guards the gate of his castle: a 450 HP mini-boss that pulls you in with a chain, sets a ring of fire around itself and calls Knights when half dead.

**End only** (after Null awakens, on the outer End islands):

| Mob | Strength | Behaviour |
|---|---|---|
| **Glitch** | Weak | Small and jittery, blinks around you; its hits cause nausea, blindness or a sudden jump in space. |
| **Void Walker** | Strong | A tall faceless figure, invisible while you are not looking. Turn away and it appears behind you. |
| **Fragment** | Medium | A floating, stuttering piece of nothing that keeps its distance and fires levitating void bolts. |
| **Null Sentinel** | Very strong | A heavy guard: its void slam weakens and darkens, its shield pulse throws you back. |

**Non-hostile:**
- **Stalker**: a tall, thin black figure that only stares. Stare back for too long and it screams, blinds you and vanishes. Hit it and it fights back.
- **Lost Soul**: a peaceful, floating spirit in graveyards and Soul Sand Valleys. Give it a **gold nugget** to set it free: you get XP and your haunt level drops.

---

## 🏚️ Structures

All structures are generated in code and placed in **every biome tagged as Overworld, Nether or ocean, and on the outer End islands**, including biomes from other mods. Every structure is detailed with stairs, slabs, lanterns, candles, banners, skulls and weathered materials. They are **uncommon** (about 1.5× more frequent than before 1.8, but still something you have to go looking for) and never generate within 600 blocks of the world spawn.

**Herobrine's Temple** (rare, can appear anywhere, even near spawn): a grand deepslate-and-quartz church with twin towers, a rose window, pews and black candles, and a giant pair of glowing white eyes staring down from the back wall. There is **no loot**, only a lectern with a lore book about Herobrine. The **Stone of Sanctity** on its altar makes the area within 48 blocks **holy ground**: Herobrine cannot appear or cause phenomena there, his creatures will not attack you, his servants do not spawn, and your haunt level slowly fades. The stone cannot be broken or taken.

**Overworld:** Shrine · Grave Cross · Watchtower · **Herobrine Village** (a paved plaza with a roofed golden well, gabled cottages, a cult hall with pews and an altar, gallows and a carved-pumpkin patch) · **Graveyard** (iron fence and gate, five kinds of graves, dead trees with lanterns, a mausoleum whose stairs lead down to an ossuary with a Shade spawner, two chests and a guard) · Black Obelisk · **Hidden Chamber** (sealed, deep underground: a huge pixel-art Herobrine face with glowing eyes, a throne, a hidden chest under the altar and the remains of an adventurer) · **Haunted Mine** (beams with lanterns, exposed ore, a collapsed section and a shaft down to the miner's last room) · **Abandoned Camp** (a torn tent, the previous victim's diary with clues, and a blood trail into the woods) · **White Forest** (leafless, bleached ground and bone-white trees; animals vanish there) · **Herobrine's Well** (an endless shaft: drop something in and it may throw something else back)

**Oceans:** **Sunken Shrine** (prismarine ruins on the sea floor, his face in sea lanterns, a conduit, magma traps and white-eyed Drowned)

**Nether:** Herobrine Tower (a spiral staircase past a map room and a dormitory whose beds explode) · Altar Ruins (a tiered dais) · Sacrifice Circle (a ring of menhirs) · Soul Prison (a cell block with Lost Souls, guarded by Knights) · **The Skull** (a huge bone skull with burning eye sockets; you enter through its mouth. It holds small treasures, but robbing it angers him more than any other chest)

**End (outer islands):** **Null Monolith** (a glitched black pillar with a hidden Glitch spawner) · **Broken Chunk** (a floating piece of the Overworld torn out of reality) · **Void Temple** (an upside-down pyramid over a hole into the void, guarded by a Null Sentinel)

**His chests have better loot, but looting them makes him angry.** You gain haunt, and for the next 10 minutes he appears three times as often. He also shows up more often near his followers.

**Desecration counts too.** Breaking blocks of Herobrine's Temple or of an obelisk raises your haunt level, and wrecking the temple makes him angry.

---

## 🌒 He is watching

**Interactive Herobrine.** When he stalks you, he reacts: he crouches when you crouch, steps closer whenever you look away, and turns his back when you stare for too long.

**New phenomena:** your own reflection that isn't yours, phantom figures at the edge of your vision, blood-red rain, sudden silence, sounds that don't belong to the place, children laughing in a cave, scratching inside the walls, creaking floors, a distant scream, items swapped in your hotbar, phantom pain, torches going out one by one, a sign with your name on it, animals that vanish… and **the Doppelgänger**, a figure wearing *your* skin with white eyes, staring at you from a distance.

**Nightmares.** From phase 2, sleeping isn't always safe. You may hear whispers and a heartbeat in your sleep, and wake up somewhere else, with him standing beside your bed, or with the memory of what you saw.

**He learns.** He remembers where you spend your time. At home he appears more often, and if you were away for a while, you may find signs that someone was there.

**He talks.** Lines from him (or from a "friend") appear in the chat, his name shows up on the player list for half a minute, and familiar sounds come from where nothing is: a door, a chest, footsteps that echo yours.

**The siege.** When his wrath is at its peak (90+), at night, at your home, he may send his whole army: four waves under a red boss bar, the Executioner in the last one, while he watches from afar. Hold out and his army withdraws, his wrath drops and he leaves a reward behind. Die or flee and your home falls.

**Multiplayer.** Some nights he chooses one player and hunts only them; the others can protect them. A name tag renamed to another player's name, thrown into the offering pit, sells that player out to him (and he may refuse). Offering together at the same pit makes it stronger.

**The Nether is his realm.** Everything is stronger there: he counts as one phase higher, appears more often, stays 1.5× longer, and your haunt level grows twice as fast.

### The Herobrine disc

A rare music disc found in his castle and in the Skull. Put it in a jukebox and wait… what happens depends on **how angry he already is**:
- **Appeased:** he accepts the song and becomes friendly (more likely when your haunt level is low).
- **Rising wrath:** your haunt level starts climbing, steadily, all the way to 100.
- **An army:** a small army of white-eyed creatures comes for you (more likely when he is already angry).

The disc can only provoke him once every 15 minutes.

---

## 🛡️ Fighting back

| Item | Recipe | Effect |
|---|---|---|
| **Ward Torch** ×4 | Amethyst Shard / Gold Ingot / Stick (vertical) | Within 24 blocks he can't appear or cause phenomena, and he vanishes if he steps in. Burns out in about 3 in-game days. |
| **Amulet of Purity** | Chain on top, Gold–Diamond–Gold in the middle, Gold Ingot below | While carried: haunting grows at half speed, calms more often, he appears less. Wears out after 30 days. |
| **Holy Water** ×3 | 3 Glass Bottles + Water Bucket + Gold Nugget + Glowstone Dust (shapeless) | Throwable. Banishes Herobrine instantly and keeps him away from you for a few minutes. Purifies possessed and white-eyed mobs. Damages Cultists. |
| **Herobrine Journal** | Book + Redstone + Gold Nugget + Ink Sac (shapeless) | A book that fills itself: your status, the creatures you've seen, the places you've found, rituals and lore. |
| **Shadow Compass** | Compass in the center, Gold Ingots on the sides, Redstone in the corners | While held, shows the direction and distance to Herobrine. |
| **Blessed Bell** | Gold Ingots around a Bell, Amethyst Shard below | Ring it: Herobrine vanishes if he is near, keeps away for a while, and his creatures are slowed, weakened and pushed back. 90 s cooldown. |
| **Herobrine Mask** | Leather, Black Dye and White Dye | Wear it: his servants won't attack you, but his wrath grows faster and he looks for you more often. |
| **Soul Trap** | Iron Ingots, Glass Panes and Soul Sand | Right-click a Lost Soul to catch it. A filled trap can set the soul free (XP, less wrath), or be crafted into a **Soul Elixir** (calms his wrath, heals), 8 Ward Torches or 4 Holy Water. |

### The offering pit

Dig a **2×2 hole** and surround it with **12 gold blocks** (raw gold blocks and gilded blackstone also work). Whatever you throw in, Herobrine takes:

- The more valuable the offering (diamonds, netherite, enchanted gear, totems, Nether stars…), the more his haunting calms down.
- One throw is worth up to about 25 levels, with diminishing returns if you have offered a lot recently.
- If he is angry at you, offerings work less well, but a truly valuable one can earn his forgiveness.
- **Junk insults him.**

### Appeasement

Throw an **Enchanted Golden Apple** or a **Totem of Undying** into the offering pit and Herobrine becomes **friendly**:
- your haunt level resets and stops growing,
- his own creatures (cultists, servants, possessed and white-eyed mobs) won't attack you, and his servants won't spawn around you,
- he sometimes visits, waves, and leaves a **gift**.

He is not your bodyguard, and he is not always there, but now and then he helps:
- **Guardian:** sometimes, when a monster attacks you, lightning strikes it.
- **Treasure hint:** a trail of light leads to a hidden spot, marked by a redstone torch.
- **Gifts:** sometimes you find something extra in your chest.
- **Companion:** in dark caves he may walk with you for a while: you get night vision, nearby monsters glow, and he warns you about creepers.
- **Trader:** right-click him with **4 gold ingots** and he gives you something in return (at most 3 trades per visit).

**Your bond grows.** While appeased, your friendship deepens over time (levels I–III, shown on the meter and in the Journal). Higher levels mean more help, better trades, and at level III he sometimes grants his favor (luck and regeneration).
- **Requests:** on a friendly visit he may ask a favor: clear the land of monsters, end his corrupted cultists, bring an item to the offering pit, or make a pilgrimage to his temple. Fulfilling it deepens the bond and pays well.
- **His hound:** from level II he gives you a loyal, white-eyed wolf, stronger than a normal one.

**Careful with your sword.** If you hit him by accident, he only **warns** you the first time. Hit him again and the peace is over (and the *betrayal* advancement is yours). The peace also breaks if you light an altar, or after **3 offenses**: killing his servants, looting his chests, or throwing junk into the pit. Then he is angry again, and your haunt level jumps.

**Forgiveness.** After a betrayal, apples and totems no longer work. The only way back is the **trial**: at night, throw a **Nether Star** into the offering pit and survive 90 seconds and three waves of his creatures while he watches.

---

## 🔥 The final boss

1. **Find a Forgotten Map.** It is very rare: in Herobrine Tower and Soul Prison chests, dropped by the Executioner, or rarely by Cultists killed in the Nether.
2. **Unfold it in the Nether** (right-click). It turns into a real explorer map, just like the ones leading to outposts and mansions, with **Herobrine's Castle** marked by a red eye 500–900 blocks away.
3. **Approach the Castle.** When you arrive, a huge cavern opens over a lava sea and the castle **rises** from it: a floating island with walls, four towers, a long bridge and a three-storey keep. It is **full of his servants, spawners and traps**: collapsing pits, arrow walls, flame jets, soul-fire, ambushes and a bridge that breaks under your feet. The castle chests hold good loot (and anger him).
4. **Reach the throne room at the top of the keep and light the altar.**

**Herobrine's true form:** player-sized, armored, with a distorted, inhuman voice and his own animations: he rises from the altar in a storm of lightning, slams the ground, floats between phases, points at his victims and casts with raised arms. Three phases:
- **Phase 1:** melee with Wither, teleport dashes, telegraphed lightning strikes, wither skull volleys, soul chains that hold you in place, waves of white-eyed minions.
- **Phase 2 (below 66%):** he floats up and the east wall opens, pouring lava into the trench. He splits into clones and hides among them (while two or more are alive he takes half damage), sends waves of darkness and brings down the ceiling.
- **Phase 3 (below 33%):** enraged. Black rain falls, he burns lines of fire across the floor, slams the ground, shatters the floor beneath you and launches players with shockwaves.

**He can crush your shield.** His heavy blows can break the shield right out of your hand (rarely in phase 1, often later), so don't rely on it alone.

**Difficulty scales with the number of players.** With 600 HP as the base (the Ender Dragon has 200), a solo player faces about 65% of it and takes less damage; every extra player adds 30%, up to 220%.

He is immune to lightning, fire, explosions, drowning and falling. Projectiles deal half damage, and no single hit can deal more than 40.

**Don't run.** If you flee the fight, he comes after you **with all his power**: your haunt level jumps to 100 and he hunts you for 8 minutes (the HUD shows *Hunt!*). If everyone leaves for 25 seconds, he withdraws and the altar can be relit. **Dying is different:** if you die in the fight, your haunt level drops to about 20.

**Rewards (not craftable):**
- **Heart of Herobrine**: permanently +2 hearts (once per player)
- **Shadow Blade**: stronger than netherite; withers, blinds and slows
- **Thunder Staff**: calls lightning wherever you look
- **White Eye**: reveals every living thing within 48 blocks for a minute
- **Herobrine Relic**: a glowing decorative block
- 2 Nether Stars, Enchanted Golden Apples and a lot of XP

After the boss falls, the **castle collapses** into the lava, layer by layer. Everyone's haunt level resets and there is **silence** (the HUD shows *Silence*): the meter doesn't move at all until someone builds and lights a summoning altar again. For a rematch you need a new Forgotten Map: it leads to **another castle**.

---

## 🌌 Null, the second boss

Herobrine's first death wakes **Null** in the End. To face him, build a **reverse altar** anywhere in the End: **8 obsidian** around a **crying obsidian**, a **soul torch** on each of the four sides, then place **Herobrine's Head** on the center.

High above the void a **huge floating arena** appears (a checkered disc with pillars, terraces and stairs, islands above and a broken ring below, eight satellite islands with bridges) and nearby players are pulled up onto it. Blocks flicker and glitch the whole time, and the arena **falls apart** as the fight goes on:
- **Phase 1:** blink strikes with darkness, void bolts, the ground under you gets "deleted" (magenta-black warning first), glitches.
- **Phase 2 (66%):** the bridges and islands crumble; one-hit clones; reality tears that pull you in and throw you out.
- **Phase 3 (33%):** the edge of the disc falls; marked columns strike; levitation; void walkers.
- New tricks in every phase: **mirror images**, **splitting into clones** and forced levitation. His health grows with every extra player.

### Null's meter
In the End, Herobrine's meter turns into **Null's meter**. It never drops below **20**: he is rotten to the core and easy to anger. Opening End chests and killing his creatures feed it. As it rises he sends glitches and void walkers, deletes the ground under you, tears reality open, and at the top **attacks you in person**. Beating Null calms it again.

Fall off and the void spits you back, with damage. Win, and Null vanishes: **the End falls silent** until someone summons him again. Rewards: **Null Shards**, the **Null Dagger** and the *Null and Void* challenge.

## 🌑 The Darkness

After Null has been beaten or banished, an **ancient gate** in the End can be opened with the **Darkness Key**. Behind it lies a dimension without sun or moon.

- **Nine biomes:** Ashen Plain, Shadow Forest, Field of Eyes, Glass Spikes, Heartbeat Swamp, Ruin City, Bone Desert, Black Ocean and the Silence Zone. Each has its own music, ambient sound and creatures.
- **The darkness meter:** staying in the dark slows you down, then starts to hurt. Light, **Nightstone armor**, the **Inner Light** enchantment and the **Soul-Light Lantern** keep it back.
- **No haunt meter, only a struggle to survive.** A higher power sometimes looks at you (the screen fades, nearby lights die), you get hungry faster and **don't regenerate naturally** (only the Darkness's own food restarts healing), and heavy thoughts and blurred memories of the surface weigh on you.
- **Only the Darkness's own lights burn here.** Ordinary torches go out. Use crystal lamps, crystal and ancient lanterns, or glowcaps.
- **Exit gates** lead home. The **Homeward Shard** shows the way to the nearest one.
- **Nightstone**, **Heartstone** and **Ashcoal** ores. Nightstone and heartstone only smelt with ashcoal.
- **Nightstone gear** is stronger than nullite, and its powers work in every dimension: the pickaxe reveals matching ores, the sword hits harder in the dark, the axe shadow-steps, the shovel leaves a trail of light, the hoe tills 3×3. The full set sometimes dodges blows and saves you from death once a day.
- **Ashcoal torches** keep burning in the Darkness; **light crystal arrows** leave a bright light where they land.
- **Seventeen creatures**, from glowing Light Moths to the rideable **Night Strider**: faceless, gaunt, moving wrong, with their own sounds. Some of them freeze while you look at them.
- **Darkness enchantments**, found only here (guardians, rare creature drops and vault chests in the citadel and the stepped temples): *Inner Light*, *Hope*, *Echo Sense*, *Light Bringer*, *Soul Harvest* and two curses, *Blind World* and *Void Hunger*.

### Guardians and monuments
Every biome has a **guardian shrine**. Walk up to its seal and the guardian wakes: the Ash Shepherd, the Thousand-Eyed (don't look at it), the Glass Colossus (it reflects projectiles), the Beating Heart, the Last King, the Bone Worm, the Abyssal and the Silent One (visible only while you move). Each leaves its **sigil** behind.

Out in the Darkness stand monuments that span many chunks: the **Citadel**, **giant statues**, **great bridges** and **stepped temples**. Sleeping in the Darkness always ends in a nightmare.

### The Darkness, the final boss
The citadel's throne room only opens with all **eight sigils**. Inside waits the Darkness itself:
- **Phase 1 — Invisible pressure:** lights die, and the dark itself hurts. Relight the **four crystal pylons** with light crystals.
- **Phase 2 — The giant shadow:** tendril slams, a burning gaze and summoned shadows. It snuffs out pylons and heals while one is dark, so put the fallen crystal back.
- **Phase 3 — Total darkness:** the pylons die. Only a **light in your own hand** reveals it, and only then can it be hurt.
- The arena changes from phase 2: the walls close in, light wisps wander, shadow waves roll across the floor (jump them), your own shadow attacks you and unseen hands grab you.
- Beat it too fast and a hidden **fourth phase, Despair**, begins.
- About 1100 health alone, more with every extra player.

The reward is the **Heart of Darkness** and the *The Light Prevails* challenge.

With **EMI** installed, info pages explain the rituals, the gate, ashcoal, the shrines, the throne and the pylons.

## ⚒️ Materials, weapons and blocks

| Ore | Where | Drops |
|---|---|---|
| **Shadowite Ore** | deep in deepslate (rarer than diamond) | Shadowite Shard |
| **Soul Crystal Ore** | soul sand valleys | Soul Crystal |
| **Null Shard Ore** | outer End islands | Null Shard |

All ores, gems and storage blocks have the common `c:` tags, so other mods' machines and recipes can use them.

- **Shadowite tools and armor** sit between diamond and netherite. With the **full armor set**, mobs lose track of you in the dark.
- **Blessed Sword:** far stronger against Herobrine's servants and every white-eyed creature.
- **Holy Arrow:** a trail of light; much stronger against his creatures, and makes the target glow.
- **Soul Scythe:** its sweep also hits nearby enemies, and it gathers the souls of the slain (up to 12). Right-click releases them: they heal you and burn nearby enemies.
- **Null Dagger:** after a hit you blink behind your target.
- **Blessed Candle:** keeps Herobrine away in a 16-block radius.
- **Ritual Table:** drop ingredients on it, then click it with a Soul Crystal. Sneak-click with an empty hand for the list of rituals (holy arrows, soul elixir, blessed sword, blessed candles, purification, soul companion).
- **Herobrine Statue:** its head turns towards you, but only when you aren't looking.
- **Five cursed paintings**, whose eyes sometimes glow at night.

## ⚫ Nullite

The rarest ore in the mod: only deep inside the outer End islands (about one block every two chunks). Fortune doesn't multiply it; raw nullite smelts into ingots. Upgrade **netherite** tools at the smithing table with a **Nullite Upgrade Template** (Null drops one, End ruins rarely hold one, and it can be copied like the netherite template).

| Tool | Ability |
|---|---|
| Pickaxe | mines 3×3 |
| Axe | fells the whole tree (up to 30 logs, only real trees with leaves) |
| Shovel | unbreakable; smelts what it digs (sand → glass…) |
| Hoe | unbreakable; right-click a ripe crop to harvest and replant it |
| Sword | lifesteal |

They are as fast as netherite with Efficiency II and can't be enchanted. The pickaxe and the axe repair themselves from the experience you pick up.

## 📖 The Herobrine Journal

Craft it from a book, redstone, a gold nugget and an ink sac. Right-click to open a book that fills itself: your haunt level and status, every creature you've seen (with a short description), the places you've found, the rituals of the Ritual Table, and lore pages that unlock as you explore.

## 🐦 Creatures and events

- **Shadow Crow:** lives in dark forests and old taigas, takes off when you come close and circles above you. When Herobrine is near, the crows gather around him.
- **Soul Companion:** free a trapped soul at the Ritual Table and it follows you, burns enemies with soul fire and slowly heals you. Sneak-click with an empty hand to make it stay or follow.
- **Blood Moon:** on some full-moon nights the sky turns red, and his servants keep coming all night, stronger than usual. Survive until morning.

## 🗺️ Biomes and /locate

- **White Forest** (overworld): pale bone trees and the **white tree** (whiter than pale oak, with a full wood set; its leaves drop White Fruit), white ground, no animals.
- **Abandoned Fields** (overworld): withered rows, scarecrows, rotten hay, ruined sheds.
- **Silence Swamp** (overworld): silent mud, hush moss, dead reeds, leafless trees, an eerie quiet.
- **Ash Wastes** (Nether): grey ash floors, bone trees, falling ash.
- **Null Wastes** (outer End): glitched ground, magenta-black pillars.
- **Sacrificial Fields**, **Obsidian Cathedral Valley** and **Forest of Souls** (Nether): blood soil and skull stakes; obsidian spires with crying windows; glowing soul trees.
- **Empty Wasteland** and **Burnt End Forest** (outer End): void glass shards in silence; charred chorus and smoldering ash.

Every Herobrine structure is a real structure: `/locate structure herobrine:<name>` (or `#herobrine:all` for the nearest one), and `/locate biome herobrine:white_forest` and so on.

---

## 🏆 Advancements

A separate **Herobrine: The Return** advancement tab with 70 advancements guides you through the mod, from your first glimpse of him to the end of the legend. Among them: *Just the Wind…*, *Two White Dots*, *Gold and Fire*, *Begone!*, *Peace Treaty*, *Grave Robber*, *Off With His Head*, *The Castle*, *Gatebreaker*, *Under Siege*, *Second Chance*, *Wishing Well*, *End of the Legend*, *Null and Void*, *Crimson Dawn*, *Beyond the End*, *Eight Seals*, *Eight Seals, One Door*, *Let There Be Light*, *The Light Prevails*, *Ruin Tourist*, *Lucid Dream*, plus a few hidden ones.

---

## 🔧 Requirements and compatibility

- **Minecraft 1.21.1** (Fabric Loader 0.16+, Java 21) or **Minecraft 26.3** (Fabric Loader 0.19.3+, Java 25)
- **Fabric API** (required)
- No other dependencies. Mod Menu, Cloth Config and similar are **not** needed.
- Plays well with others: ores and materials use the common `c:` tags, the biomes are added through the Fabric biome API and a small mixin (no TerraBlender needed), and recipe viewers / Jade show everything automatically.

**Multiplayer:** ✅ Fully supported. Install the mod on **both the server and every client** (it adds new mobs, items, blocks and rendering). Each player has their own haunt level. Herobrine targets one player at a time and switches between players over time.

**Works with:**
- Biome and worldgen mods: **Terralith, Biomes O' Plenty, Oh The Biomes We've Gone, Better Nether, Better End, Nature's Spirit**, etc. Structures and spawns use the standard Overworld, Nether and End biome tags.
- Dimension mods (**The Aether, The Bumblezone, Deeper and Darker**…): Herobrine can follow you anywhere **except the End**.
- Performance mods: **Sodium, Lithium, FerriteCore**.
- Content mods in general. White eyes are drawn on any mob, including modded ones.

**Not recommended together with:** other Herobrine mods (for example *From The Fog*). Two Herobrines will step on each other's toes.

---

## ⚙️ Configuration

The most important settings can be changed **in-game**: Options → **Herobrine…** button (top-left), the `/herobrine_config` command, or Mod Menu on 1.21.1. Everything is stored in `config/herobrine.json`, created on first launch. You can tune:
the on-screen haunt meter (mode and position), structure frequency and minimum distance from spawn, natural haunting on/off, start day, daily growth, fluctuation, appearance and phenomenon frequency, world changes on/off, jumpscares on/off, protected radius, target switching time in multiplayer, Nether multiplier, possession and corruption on/off and their chances, boss health, the Forgotten Map drop chance, the haunt music, the screen effects (on/off and strength), the White Forest biome and the Blood Moon.

### Commands (operators)

> **Commands are optional.** You never need them to play: everything happens on its own in survival. They are there if you want to try something out quickly, e.g. spawn Herobrine, build a structure or start the boss fight.

| Command | What it does |
|---|---|
| `/herobrine level [player]` | Show a player's haunt level and phase |
| `/herobrine level <player> set <0-100>` | Set the haunt level |
| `/herobrine summon <player> [stalk\|attack\|jumpscare]` | Summon Herobrine near a player |
| `/herobrine event <player> <type>` | Trigger a phenomenon (tab-complete lists them), e.g. `doppelganger`, `fake_chat`, `tab_ghost`, `mimic`; `siege` starts a siege, `null` summons the watcher, `null_altar` builds a reverse altar, `null_boss` starts the Null fight, `blood_moon`, `crows`, `companion` |
| `/herobrine minions <player> [count]` | Summon white-eyed minions |
| `/herobrine build <structure>` | Build a structure where you stand |
| `/herobrine arena` | Raise the boss castle where you stand (Nether only) |
| `/herobrine boss` | Start the boss fight at the castle altar |
| `/herobrine appease <player>` | Appease Herobrine for a player |
| `/herobrine calm <player>` | Reset a player's haunt level and anger |
| `/herobrine vanish` | Make the active Herobrine vanish |
| `/herobrine throne <player>` | Open the nearest throne seal and wake the Darkness (testing) |
| `/herobrine preset easy\|normal\|nightmare` | Choose a difficulty preset for the server |
| `/herobrine haunting <player> on\|off` | Turn the haunting on or off for one player |

---

## 🌍 Language

The mod is fully translated into **English**, **Hungarian** and **German**. It follows your game language (Hungarian → Hungarian, German → German, everything else → English). To force a language, enable one of the built-in resource packs under **Options → Resource Packs**:
- **Herobrine – English**
- **Herobrine – Magyar**

---

*Made by Kriwdi. Herobrine is a community legend. This mod is not affiliated with Mojang or Microsoft.*


---

## 🛠️ Building from source

Requires **JDK 21** for the 1.21.1 build (`main` branch) and **JDK 25** for the 26.3 build (`26.x` branch).

```bash
./gradlew build        # Linux / macOS
gradlew build          # Windows
```

The jar is placed in `build/libs/`. Every push is also built by GitHub Actions: open the **Actions** tab, select the latest run, and download the artifact.

### Project layout

| Path | Contents |
|---|---|
| `src/main/java/.../haunt` | Haunt level, phases, director, phenomena, altar, offerings, appeasement, wards |
| `src/main/java/.../entity` | Herobrine, the boss, servants (`entity/mob`) |
| `src/main/java/.../corruption` | Possession and white-eyed mobs |
| `src/main/java/.../world` | Structures (`world/feature`), Nether arena, natural spawns |
| `src/main/java/.../item`, `block` | Items and blocks |
| `src/client/java` | Renderers, white-eye rendering, language packs |
| `src/main/resources/data` | Loot tables, recipes, worldgen placement |
| `tools/generate_lang.py` | Generates the English and Hungarian language files and the language packs |

### Gallery

![Servants](docs/gallery/2_servants.png)
![The Haunting](docs/gallery/3_haunting.png)
![Items](docs/gallery/4_items.png)

### Translations

All text lives in `tools/generate_lang.py` as `key: (Hungarian, English)` pairs. Edit it and run `python3 tools/generate_lang.py` to regenerate the language files.

---

### 🇭🇺 Magyarul

A mod teljesen magyar nyelvű is. Ha a játék nyelve magyar, magától magyarul jelenik meg. Ha a játék nyelvétől függetlenül magyarul szeretnéd, kapcsold be a **Herobrine – Magyar** resource packot a *Beállítások → Resource packok* menüben.

A **parancsok használata nem kötelező**: a mod teljesen magától működik túlélő módban. A parancsok csak arra valók, ha valaki gyorsan ki szeretne próbálni valamit (pl. Herobrine megidézése, egy struktúra felépítése vagy a boss harc elindítása).
