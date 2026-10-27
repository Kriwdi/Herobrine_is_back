# Herobrine: Visszatérés

Fabric mod Minecraft 1.21.1-re. Szerző: Kriwdi.

## Nyelv / Language

A mod magyar és angol nyelvű. Alapból a játék nyelvét követi (magyar játék → magyar, minden más → angol). Ha a játék nyelvétől függetlenül szeretnéd, a **Beállítások → Resource packok** menüben kapcsold be valamelyik beépített packot:
- **Herobrine – Magyar**: mindig magyar
- **Herobrine – English**: mindig angol

*The mod is available in Hungarian and English. It follows the game language by default; enable the built-in "Herobrine – English" or "Herobrine – Magyar" resource pack to force a language.*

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

## 5. szakasz: a vég

**Elfeledett térkép:** nagyon ritka. Herobrine tornyainak ládáiban (kb. 3%), az oltárromokban (még ritkábban), illetve a Netherben megölt hívekből (0,5%). A Netherben használva kijelöli Herobrine szentélyét 500-900 blokkra, és kézben tartva mutatja az irányt és a távolságot. Overworldben a Nether koordinátákat mutatja.

**Herobrine szentélye (aréna):** akkor épül fel, amikor odaérsz. 36 blokk átmérőjű feketekő aréna, oszlopokkal, lélektűzzel, középen egy (még nem égő) idéző oltárral.

**Bossharc:** gyújtsd meg a középső oltárt. Herobrine valódi alakja (1000 életerő, az Ender sárkányé 200, erős páncél):
1. **fázis:** közelharc (sorvasztás), villámcsapások (füst jelzi előre a helyüket), wither koponyák, mögéd teleportál, fehér szemű csatlósok hullámai
2. **fázis (66%):** klónokat hoz létre és elvegyül köztük; amíg legalább 2 klón él, alig sebezhető. Sötétség-hullámok.
3. **fázis (33%):** dühöng: gyorsabb, beszakítja alattad a padlót (alatta láva), lökéshullámmal a levegőbe repít

Az arénát nem hagyja el. Ha mindenki elmenekül, visszagyógyul. Villám, tűz, robbanás, esés nem sebzi, a lövedékek csak félig.

**Jutalom** (ezek nem craftolhatók):
- **Herobrine szíve** – elfogyasztva véglegesen +2 szív (egyszer)
- **Herobrine-relikvia** – világító díszblokk
- **Árnyékpenge** – netherite feletti kard, sorvaszt, sötétít, lassít
- **Villámhívó** – oda csap le a villám, ahová nézel
- **Fehér Szem** – egy percre minden élőlény felvillan 48 blokkon belül, éjjellátás (ritkán ládákban is)
- 2 Nether csillag, elvarázsolt aranyalma, sok XP

Az első győzelemkor a penge és a villámhívó is leesik, később az egyik. Legyőzés után mindenki kísértés-szintje nullázódik, és Herobrine magától nem tér vissza, amíg valaki újra meg nem gyújt egy oltárt. Az aréna oltára újra meggyújtható egy újabb harchoz.

## 1.1: szolgák, új struktúrák, kiengesztelés

### Herobrine szolgái (gyengétől az erősig)

| Mob | Erő | Leírás | Hol |
|---|---|---|---|
| **Árnyék** | gyenge | kicsi, gyors, fényben szétfoszlik | sötétben, 1. fázistól; Netherben mindig |
| **Kúszó** | gyenge–közepes | hason csúszik, lelassít | barlangokban (y<50), 1. fázistól |
| **Kísértet bányász** | közepes | áttetsző, csákánnyal üt, bányászási fáradtság | mélyen (y<40), 2. fázistól; kísértett bányák |
| **Herobrine híve** | közepes | sötétség-átok | 2. fázistól; Netherben mindig; struktúrák |
| **Herobrine lovagja** | erős | páncélos, nekiront, gyengít, tűzálló | 3. fázistól; Netherben; obeliszk, börtön, kripta |
| **A Hóhér** | nagyon erős (kis-boss) | 250 életerő, földrengető csapás, árnyékokat hív, boss bar | kripták mélyén; Netherben ritkán (4. fázis) |
| **Herobrine** (boss) | legerősebb | lásd 5. szakasz | Nether aréna |

**Nem ellenséges:**
- **Bámuló** – magas, fekete alak, csak néz. Ha sokáig nézed, felsikolt és elsötétít; ha megütöd, visszaüt.
- **Elveszett lélek** – békés, lebegő szellem a temetőkben és a lélekhomok-völgyben. Adj neki egy **aranyrögöt**: megszabadul, XP-t kapsz, és csökken a kísértésed.

A szolgák csak akkor jelennek meg természetesen, ha a közeli játékos kísértése elérte a megfelelő fázist (így az elején a világ még "tiszta"). Mindegyiknek van idézőtojása.

### Új struktúrák
- **Temető** (overworld) – sírkövek feliratokkal, gyertyák, elveszett lelkek, középen **kripta**: alatta terem árnyék-spawnerrel, két ládával és egy Hóhérral vagy lovaggal
- **Fekete obeliszk** (overworld) – obszidián tű arany koronával, lovag és hívő őrzi, alatta rejtett kincs
- **Kísértett bánya** (föld alatt) – ácsolt tárna, kísértet bányász spawner, láda
- **Lélekbörtön** (Nether) – rácsos cellák elveszett lelkekkel, lovagok őrzik

### Herobrine ládái
A struktúrák ládái jobb kincset adnak, de **aki kifosztja őket, arra Herobrine megharagszik** (+3, Nether/kripta/börtön esetén +6 szint), és utána 10 percig háromszor gyakrabban jelenik meg. A hívei közelében is gyakrabban jön.

### Kiengesztelés
Ha egy **enchantolt aranyalmát** dobsz az áldozati kútba, Herobrine **kiengesztelődik**:
- a kísértés-szinted nullázódik, és nem nő tovább,
- a saját teremtményei (hívek, szolgák, megszállt és fehér szemű mobok) nem támadnak rád, és a szolgái nem jelennek meg körülötted,
- néha meglátogat, int, és **ajándékot** hagy (gyémánt, aranyalma, szentelt víz, őrző fáklya stb.).

**A béke megtörhető:**
- azonnal, ha **megütöd** őt, vagy **oltárt gyújtasz**,
- vagy 3 sértés után: ha megölöd a szolgáit, kifosztod a ládáit, vagy szemetet dobsz a kútba.
Ilyenkor bosszús lesz, és a szinted rögtön felugrik.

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
- `/herobrine arena` – a boss aréna felépítése a helyeden (csak Netherben)

## Config

`config/herobrine_visszateres.json`: boss életereje, térkép esélye a hívekből, ingadozás, fertőzés ki/be és esélyei, magától induló kísértés, kezdőnap, napi növekedés, gyakoriságok, világváltoztatás és jumpscare ki/be, védett sugár, célpontváltás ideje, Nether szorzó.

