# ElevenClient 1.0 (Fabric 1.21.4)

Klient z menu w stylu szklanego GUI: lobby z animowanym tlem (biala zorza), ekran modow z karuzela kategorii
(PvP, HUD, Visuals, Player, Misc), wyszukiwarka modulow i 247 modulow (45 bazowych + 4 fazy po 50 + Module List i Self Test).

## Instalacja
1. Zainstaluj Fabric Loader 0.16+ dla Minecrafta 1.21.4 oraz Fabric API 0.119.2+1.21.4.
2. Wrzuc `ElevenClient-<wersja>.jar` do `.minecraft/mods` (NIE plik z koncowka `-sources`).

## Budowanie
Wrzuc projekt na GitHub: zakladka Actions -> build -> Artifacts -> ElevenClients (.jar). Lokalnie:

    gradle wrapper --gradle-version 8.12
    ./gradlew build        # Windows: gradlew.bat build

## Sterowanie
- Prawy Shift w grze - ekran modow (Esc zamyka, strzalki zmieniaja kategorie, Enter otwiera panel).
- Przycisk "Niebo" w lobby - zmiana tla (Biala / Glacier / Dusk); wybor jest zapamietywany.
- Przyciski u dolu ekranu modow: Wardrobe, Search, Friends, Settings.

## Config
`.minecraft/config/elevenclients.properties`: `guiScale` (0.65), `accent` (0EA5E9), `sky` (0-2).

## Uwagi
- Menu glowne jest podmieniane przez mixin; tlo i przyciski menu przed gra przez `ScreenBackgroundMixin`
  i `PressableWidgetMixin`; panele list sa w teksturach `assets/minecraft/textures/gui`.
  Paczka zasobow, ktora zmienia te same tekstury, ma pierwszenstwo.
- Przycisk "Konto" otwiera mod In-Game Account Switcher (musi byc zainstalowany).
- Czesc modulow (KillAura, Scaffold itd.) to cheaty - na wiekszosci serwerow grozi za nie ban.

## Moduly - faza 1 (50 nowych)
- Ruch: AirStuck, Hover (lewitowanie), Jetpack, Glide, Spider, LongJump, BunnyHop, FastFall, AirJump, WaterSpeed,
  Strafe, Bounce, LowHop, Sink, AutoStrafe, AutoRun, Blink, FakeLag.
- Gracz/narzedzia: Spin, Twerk, Panic (wylacza wszystko), HoldAttack, HoldUse, Derp, HeadBang, PitchLock, YawSnap.
- HUD: Target Info, Health, Hunger, Session Timer, Player Count, Chunk Coords, Nether Coords, Light Level, Held Item,
  Looking At, Yaw/Pitch, Entity Count, Altitude, Vertical Speed, Fall Distance, Sprint Status, On Ground, Date,
  Weather, World Time, XP Level, Air, Block Pos.
- Moduly "chwilowe" (AirStuck, Blink, FakeLag, Spin, Twerk, Derp, HeadBang, AutoStrafe, AutoRun, HoldAttack, HoldUse,
  Panic) nie wlaczaja sie same po restarcie gry.

## Moduly - faza 2 (50 nowych)
- PvP: AimAssist, MobAura, SwingSpam.
- Ruch i narzedzia: AntiVoid, ElytraBoost, AutoSwim, HoldJump, FastLadder, VehicleSpeed, AirBrake, MoonJump, CircleWalk,
  Wiggle, AutoBack, AutoEatHold, Render Distance, FPS Unlock.
- HUD (33): Nearby Players, Players In Range, Mob Count, Item Count, Tool Durability, Offhand Item, CPU Info,
  Java Version, Resolution, GUI Scale, View Distance, FOV, Dimension, Targeted Entity, Fly Speed, Low HP Warning,
  Hunger Warning, Inventory Full, AFK Timer, Distance Traveled, Jump Counter, Top Speed, Origin Distance,
  Armor Points, Absorption, Saturation, Fire Status, Heading, Spawn Warning, Night Timer, World Ticks,
  Day Progress, Sneak Status.

## Moduly - faza 3 (50 nowych)
- Liczniki przedmiotow (HUD): Gapple, Pearl, Arrow, XP Bottle, Crystal, Obsidian, Firework Count, Valuables.
- Alerty: Projectile Warning, Creeper Alert, Player Alert, TNT Alert, Armor Alert.
- Wskazniki: Sky Light, Block Light, Trip Distance, Max Height, Airtime, Health Percent, Health/Hunger/Armor Bar,
  XP Progress, Time Of Day, Speed KMH, Max Fall Speed, World Playtime, FPS Average, Stopwatch, Damage Taken,
  Waypoint (dystans i kierunek do punktu), Stack Total, Empty Slots, Nearest Mob, Nearest Item, Block Below.
- Ruch: EdgeSneak, Parkour, AutoStep, Dolphin, LavaFloat, LookLock, SpeedCap, SlowWalk.
- ESP (podswietlanie): Mob, Animal, Villager, Creeper, Projectile, TNT ESP.

Kategorie w menu modow: PvP (walka, alerty, liczniki bojowe), HUD (wskazniki), Visuals (wizualne i ESP),
Player (ruch i gracz), Misc (system, statystyki sesji, narzedzia).

## HUD w stylu "pigulek"
Wszystkie wskazniki HUD maja jednolity wyglad: ciemne, polprzezroczyste, zaokraglone pigulki.
- Pojedyncze wiersze po lewej/prawej (Hud.left / Hud.right).
- Pasek na srodku u gory z separatorami: Watermark pokazuje "nazwa | FPS | ping".
- Panele z naglowkiem i wierszami etykieta | wartosc: "Potions" (efekty) oraz "Modules" (modul Module List).
- Target Info: pigulka pod celownikiem z awatarem, nickiem, HP i paskiem zdrowia.
- Powiadomienia po lewej: ikona "i", "Informacja" i tresc ("Wlaczono X!").

## Diagnostyka
- Modul, ktory rzuci wyjatek, jest sam wylaczany, a blad trafia do `config/elevenclients-errors.log`.
- Modul "Self Test" (kategoria Misc): wlacz w swiecie, a sprawdzi modul po module wszystkie wskazniki HUD
  (okolo 100) i zapisze wynik w `config/elevenclients-selftest.txt`. Moduly ruchu/walki, ESP i Spotify
  nie sa uruchamiane (maja skutki uboczne), wiec sprawdz je recznie.

## Menu modow - wygoda
- Moduly w kazdej kategorii sa posortowane alfabetycznie; naglowek pokazuje, ile z nich jest wlaczonych (np. "HUD 5/45").
- Wyszukiwarka (przycisk Search) szuka po nazwie i po opisie modulu.
- Po najechaniu na modul opis pojawia sie pod lista.

## Wydajnosc tla
Tlo menu dostosowuje jakosc do plynnosci: gdy klatki trwaja dluzej niz ok. 30 ms, rysuje mniej elementow
(z ok. 1900 do ok. 600 na klatke), a po ok. 20 s plynnego dzialania probuje wrocic do pelnej jakosci.

## Moduly - faza 4 (50 nowych)
- Skanery blokow (HUD, odswiezane raz na sekunde): Diamond/Gold/Iron/Redstone/Emerald Finder, Debris Finder,
  Lava Scanner, Spawner Detector, Chest Finder, Portal Finder oraz panel Ore Scanner.
- ESP: Armor Stand, Minecart, Enderman, Zombie, Skeleton, Spider, Slime, XP Orb, End Crystal, Item Frame.
- Ruch: SpeedBurst, DrunkWalk, Jitter, HoldSprint, HoldSneak.
- HUD: Fall Damage, Server IP, Username, Clock 12h, Game Uptime, Threads, Avg Speed, Elytra Durability,
  Offhand Totem, Blocking, Swimming, Flying.
- Liczniki: Cooked Beef, Bread, Water/Lava Bucket, Torch, Cobblestone, Iron, Gold, Coal, Redstone, Ender Eye, Bone Meal.

## Klawisze do modulow
W menu modow kliknij modul PRAWYM przyciskiem myszy, a potem nacisnij klawisz (Esc anuluje, Backspace czysci).
Przypisany klawisz przelacza modul w grze (gdy zaden ekran nie jest otwarty) i jest zapisywany w configu.

## Logo
Logo ElevenClients (plik `assets/elevenclients/textures/gui/logo.png`) jest rysowane w lobby, na ekranie
startowym i w ClickGui; ta sama grafika jest ikona moda (`assets/elevenclients/icon.png`).

## Nowosci w 1.0
- Nazwa: ElevenClient, wersja 1.0 (plik `ElevenClient-1.0.0.jar`).
- AirStuck / Blink / FakeLag naprawione (poprawny punkt przechwytywania pakietow w 1.21.4).
- HUD: przycisk "HUD" w menu modow oraz Settings -> Interfejs -> "Edytuj uklad HUD" (przeciaganie lewej/prawej kolumny i gornego paska), suwak przezroczystosci tla, przelacznik powiadomien.
- Spotify: wpisz nazwe utworu lub wykonawcy i kliknij "Szukaj / Graj" (otwiera wyszukiwanie w aplikacji Spotify).
- Cosmetics: czapki (dynie, arbuz, TNT, bloki) widoczne u Ciebie w trzeciej osobie (F5), z suwakiem rozmiaru.
- Spokojniejsza, neutralna paleta GUI i mniejsze przyciski.

## Zmiany po 1.0 (poprawki)
- AirStuck blokuje tylko pakiety pozycji; bicie, stawianie blokow i obrot dzialaja normalnie.
- Spotify: prawdziwe klawisze multimedialne (keybd_event), staly proces PowerShell zamiast nowego co 3 s (mniej lagow), nowy wyglad z kartą "Teraz gra", status polaczenia i przycisk "Uruchom Spotify".
- Nowe tlo lobby: gestsze pasy zorzy i gladsze gory.
- Mniejsze przyciski w menu glownym i w menu modow.
- Settings -> Ogolne: przycisk "Boost FPS".
- Kontrola graczy (klawisz ;): STOP / Odmroz / Kick / TP do niego / Przyciagnij / Zabij (komendy serwera, wymagaja OP).
