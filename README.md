# Herobrine: Visszatérés

Fabric mod Minecraft 1.21.1-re. Szerző: Kriwdi.

## Fordítás

- **GitHub-on:** töltsd fel a projektet egy repóba, és a GitHub Actions automatikusan lefordítja. A kész jar az Actions fülön, a futás alján található ("herobrine-visszateres" artifact).
- **Saját gépen:** JDK 21 kell, majd a projekt mappájában: `gradlew build` (Windows) vagy `./gradlew build`. A jar a `build/libs` mappában lesz.

Függőség: csak a Fabric API.

## 1. szakasz tartalma

**Oltár:** 8 aranyblokk egy síkban, középen netherrack. A négy oldalon redstone fáklya, vagy az oldalsó aranyblokk tetején, vagy közvetlenül mellette kívül. A netherrack meggyújtása (kovakő és acél vagy tűzgolyó) villámmal megidézi Herobrine-t. Aki meggyújtja, annak +35 a kísértés-szintje, és Herobrine bosszús lesz rá. Az Endben nem működik.

**Kísértés-szint (0-100), játékosonként:**

| Szint | Fázis | Viselkedés |
|---|---|---|
| 1-29 | Figyelés | Messziről néz, ránézésre mindig eltűnik, csak hangok |
| 30-59 | Csínytevés | Közelebb lopakodik, ha nem nézel oda; furcsaságok a világban |
| 60-89 | Ellenségesség | Támad, néha nem tűnik el, alvást megzavar, jumpscare |
| 90-100 | Vadászat | Erősebb, gyakoribb, ritkán tűnik el |

A szint naponta nő (alapból a 3. naptól magától is), és nő, ha meglátod, megütöd vagy megtámad. Netherben minden gyakoribb. Az End tiszta zóna.

**Multiplayer:** egyszerre egy Herobrine és egy célpont, ami időnként változik. Mindenki kísértés-szintje megmarad.

**Sötétben** (barlang, bánya) csak a világító szeme látszik.

**Furcsaságok:** suttogás, léptek mögötted, bányászás hangja a falban, kopogás, lélegzet, harangszó, ajtó magától kinyílik, villám vihar nélkül, levelek eltűnnek a fákról, 2×2-es alagutak, homokpiramisok a vízben, táblák üzenetekkel, könyvek a ládákban, sötétség és köd, szívverés.

**Védett zónák:** ágyak, ládák, kemencék és hasonlók, valamint az újraéledési pontok körül (alapból 16 blokk) nem változtat a világon. A játékos által rakott leveleket sosem bántja. Ládába csak könyvet tesz.

## Parancsok (OP)

- `/herobrine szint [játékos]` – szint és fázis
- `/herobrine szint <játékos> beallit <0-100>` – szint beállítása
- `/herobrine idez <játékos> [figyel|tamad|ijeszt]` – megidézés teszteléshez
- `/herobrine jelenseg <játékos> <típus>` – egy furcsaság elindítása
- `/herobrine eltunik` – az aktív Herobrine eltüntetése
- `/herobrine megnyugszik <játékos>` – szint nullázása

## Config

`config/herobrine_visszateres.json`: magától induló kísértés, kezdőnap, napi növekedés, gyakoriságok, világváltoztatás és jumpscare ki/be, védett sugár, célpontváltás ideje, Nether szorzó.

## Tervezett szakaszok

2. Fehér szemű, ellenséges mobok és megszállás
3. Struktúrák (Herobrine-falu, szentélyek, Nether kánaán), Herobrine hívei
4. Védőeszközök (lassítás, gyengítés)
5. Elfeledett térkép, Nether boss aréna, bossharc, jutalmak (lootolható fegyverek, tárgyak)
