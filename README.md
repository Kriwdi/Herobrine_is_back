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

A szint naponta változik (alapból a 3. naptól magától is indul): többnyire nő, de van, hogy csillapodik, és van, hogy hirtelen felszökik. Aki oltárt gyújtott, ritkábban nyugszik meg. Nő akkor is, ha meglátod, megütöd vagy megtámad. Netherben minden gyakoribb. Az End tiszta zóna.

**Multiplayer:** egyszerre egy Herobrine és egy célpont, ami időnként változik. Mindenki kísértés-szintje megmarad.

**Sötétben** (barlang, bánya) csak a világító szeme látszik.

**Furcsaságok:** suttogás, léptek mögötted, bányászás hangja a falban, kopogás, lélegzet, harangszó, ajtó magától kinyílik, villám vihar nélkül, levelek eltűnnek a fákról, 2×2-es alagutak, homokpiramisok a vízben, táblák üzenetekkel, könyvek a ládákban, sötétség és köd, szívverés.

**Védett zónák:** ágyak, ládák, kemencék és hasonlók, valamint az újraéledési pontok körül (alapból 16 blokk) nem változtat a világon. A játékos által rakott leveleket sosem bántja. Ládába csak könyvet tesz.

## 2. szakasz: fehér szemű mobok

- **Minden fehér szemű mob ellenséges.** A békés állatok is üldöznek és megütnek.
- **Megszállás:** Herobrine 20-40 másodpercre beleköltözhet egy mobba (gyorsabb, erősebb, ellenállóbb). 3. fázistól eltűnéskor is átköltözhet egy közeli mobba. Ha megölöd a megszállt mobot, csökken a kísértés-szinted.
- **Fehér szemű állatok:** egyszerre több közeli állat fordul ellened rövid időre.
- **Csatlósok:** támadáskor (3. fázistól) fehér szemű zombikat, csontvázakat, pókokat hívhat; Netherben wither csontvázakat, zombi piglineket, blaze-eket.
- **Nether:** a frissen megjelenő ellenséges mobok egy része eleve fertőzött, a fázissal egyre több. Overworldben 2. fázistól éjjel vagy barlangban fordul elő.
- A szem helyét a mob mérete és fejiránya alapján rajzolja, így modolt mobokon is működik (a pók és az enderman saját szemét megtartja).

## 3. szakasz: struktúrák és hívek

**Herobrine híve:** csuklyás, fehér szemű kultista. Ellenséges, a struktúrákat őrzi, és sötétség-átkot szór (sötétség + lassúság). Idézőtojása a Kreatív menü idézőtojásai között van.

**Overworld (ritka):**
- **Szentély** – romos idéző oltár mohás emelvényen, láda, tábla
- **Sírkereszt** – kőkereszt redstone fáklyákkal, lélekhomok sírdomb
- **Figyelőtorony** – magas obszidián oszlop, tetején örök tűz
- **Herobrine-falu** (nagyon ritka) – romos házak aranyozott kút körül, hívekkel, ládákkal
- **Rejtett kamra** – bejárat nélküli szoba a mélyben, bányászás közben lehet rábukkanni

**Nether (gyakori):**
- **Herobrine tornya** – feketekő torony, hívek, értékes ládák (később itt lesz ritkán a boss térkép)
- **Oltárrom** – égő oltár csontoszlopokkal
- **Áldozati kör** – lélektűz gyűrű hívekkel

A struktúrák kódból generálódnak, így minden olyan modolt biomban is megjelennek, amit a játék overworld vagy nether biomnak jelöl (Terralith, BOP, Better Nether stb.). Csak új chunkokban jelennek meg.

## 4. szakasz: védekezés

Saját kreatív fül: *Herobrine: Visszatérés*.

| Tárgy | Recept | Hatás |
|---|---|---|
| **Őrző fáklya** (4 db) | ametiszt szilánk / arany rúd / bot (függőlegesen) | 24 blokkos körzetben Herobrine nem jelenik meg, nem okoz furcsaságot, és ha belép, eltűnik. Kb. 3 játéknap alatt kiég. |
| **Tiszta amulett** | lánc fent, arany–gyémánt–arany középen, arany lent | Amíg nálad van: fele olyan gyorsan nő a szint, gyakrabban csillapodik, ritkábban jelenik meg. Naponta kopik (30 nap). |
| **Szentelt víz** (3 db) | 3 üvegpalack + vizesvödör + aranyrög + izzókőpor | Eldobható. Herobrine azonnal eltűnik, és pár percig nem tér vissza hozzád; megtisztítja a megszállt és fertőzött mobokat; sebzi a híveket. |
| **Herobrine-napló** | könyv + vöröskő + aranyrög + tintazsák | Megmutatja a fázisodat, a szintedet és tippeket ad. |
| **Árnyék-iránytű** | iránytű körül arany és vöröskő | Kézben megmutatja, merre és milyen messze van Herobrine. |

**Áldozati kút:** egy 2×2-es lyuk, körülötte 12 aranyblokkból (vagy nyers arany blokkból / aranyozott feketekőből) álló keret. Amit beledobsz, azt Herobrine elveszi:
- minél értékesebb (gyémánt, netherite, elvarázsolt tárgyak, totem, nether csillag…), annál jobban csillapodik a kísértés,
- egy dobás legfeljebb kb. 25 szintet ér, és ha mostanában sokat adtál, kevesebbet,
- ha bosszús rád, kevésbé hat, de egy nagyon értékes áldozat megbocsáttathatja az oltárt,
- a szemét (föld, kő stb.) felbosszantja.

## Parancsok (OP)

- `/herobrine szint [játékos]` – szint és fázis
- `/herobrine szint <játékos> beallit <0-100>` – szint beállítása
- `/herobrine idez <játékos> [figyel|tamad|ijeszt]` – megidézés teszteléshez
- `/herobrine jelenseg <játékos> <típus>` – egy furcsaság elindítása
- `/herobrine eltunik` – az aktív Herobrine eltüntetése
- `/herobrine megnyugszik <játékos>` – szint nullázása
- `/herobrine csatlos <játékos> [db]` – fehér szemű csatlósok idézése
- `/herobrine jelenseg <játékos> possess` vagy `animals` – megszállás, fehér szemű állatok
- `/herobrine epit <struktúra>` – struktúra építése a helyeden (teszteléshez)

## Config

`config/herobrine_visszateres.json`: ingadozás, fertőzés ki/be és esélyei, magától induló kísértés, kezdőnap, napi növekedés, gyakoriságok, világváltoztatás és jumpscare ki/be, védett sugár, célpontváltás ideje, Nether szorzó.

## Tervezett szakaszok

5. Elfeledett térkép, Nether boss aréna, bossharc, jutalmak (lootolható fegyverek, tárgyak)
