# Changelog

## 1.7.0+26.3 — Minecraft 26.3 port

The full 1.7.0 feature set, now also for **Minecraft 26.3**.

- Requires Minecraft 26.3, Fabric Loader 0.19.3+, Fabric API 0.165.0+26.3 or newer and Java 25.
- Rebuilt for the new unobfuscated game code, the new world-generation feature system, the render-state entity renderers and the new HUD layer API.
- Loot tables, recipes and advancements updated to the 26.3 data formats.
- Spawn eggs now have their own textures.
- The haunt state is stored in a new save file, so a world upgraded from 1.21.1 starts with a fresh haunt level.
- The 1.21.1 build stays available and keeps getting the same features.

## 1.7.0 — The Temple, the Hunt and the Forgotten Map

Everything new since 1.1.

### ⛪ Herobrine's Temple
- A new rare structure: a grand deepslate-and-quartz church with twin towers, a rose window, pews, black candles and a giant pair of glowing white eyes on the back wall.
- **Holy ground:** the Stone of Sanctity on its altar protects everything within 48 blocks. Herobrine cannot appear there, his creatures will not attack you, his servants do not spawn, and your haunt level fades by 6 per minute.
- No loot, only a lectern with a 7-page lore book about Herobrine.
- Can appear anywhere, even near the world spawn.

### 📈 A predictable haunting
- The haunt level no longer swings randomly. It grows steadily over time (+4 per in-game day) and changes by **fixed amounts** based on what you do: altars, looting his chests, killing his servants, offerings, freeing souls, holy water, exorcisms, the Temple and the End. The full table is in the description.
- **On-screen haunt meter** (top-left): shows his wrath (0–100), your phase, whether he is angry (**!**) or appeased, and a red ▲ / green ▼ trend arrow. Configurable with `hudMode` (`always` / `journal` / `off`), `hudX` and `hudY`.
- Random daily swings can be turned back on with `fluctuation` in the config.

### 🔥 The Hunt got a lot scarier
- In phases 3 and 4 he appears much more often, stays longer and rarely disappears after hitting you.
- New special attacks: telegraphed lightning strikes, a darkness wave, pulling you in, launching you into the air, setting you on fire, summoning minions and hiding among clones.
- New phenomena: Shades crawling out of the dark, total blackouts, clone ambushes, night sieges of white-eyed minions, and rings of redstone torches around you.

### 🗺️ The Forgotten Map
- Now works like the vanilla explorer maps: right-click it in the Nether and it unfolds into a real filled map centered on Herobrine's Sanctum, marked with a custom red-eye icon.

### 👹 The final boss
- Player-sized instead of giant.
- Rebalanced: 600 HP, lighter armor and damage. A full netherite player now has a hard but winnable fight. Old configs with 1000 HP are updated automatically.
- A new, inhuman voice: growls, a distorted shriek when hurt, a demonic laugh and roars.

### 🏆 Advancements
- 20 advancements in their own tab, from your first glimpse of him to *End of the Legend*, with a few hidden ones.

### 👁️ White eyes
- White eyes on possessed and corrupted mobs are now drawn on the mob's own head model, so they sit on the face and move with the head. This fixes the stripes on the backs of cows and other animals.

### 🏚️ Structures
- Structures are about 3× rarer, and never generate within 600 blocks of the world spawn (except the loot-free Temple).
- Shrines no longer give extra diamond/emerald loot.
- New config options: `structureFrequency` and `structureSpawnDistance`.
- Fixed world generation getting stuck while placing structure signs.

### 🔧 Other
- All operator commands are now in English: `level`, `summon`, `event`, `minions`, `build`, `arena`, `appease`, `calm`, `vanish`.
- Log messages are in English.

---

## 1.1.0 — Initial release
