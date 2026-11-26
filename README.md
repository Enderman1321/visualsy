# visualsy 1.1.0 (Fabric, Minecraft 1.21.4)

Kliencki mod z efektami wizualnymi PvP.

## Funkcje
- **Panel HUD** (lewy gorny rog): glowa, nick, HP | dystans i animowany pasek HP graczy w promieniu 32 blokow
  (do 6 wierszy, posortowane wg dystansu). Pasek plynnie zmienia kolor zielony -> zolty -> czerwony,
  bialy "duch" pokazuje ostatnio utracone HP, a wiersz rozblyskuje na czerwono po trafieniu.
- **Rozblysk czasteczek przy obrazeniach**: krew, iskry, a przy mocnym trafieniu wskaznik obrazen.
  Liczba czasteczek zalezy od ilosci utraconego HP.
- **Animacje Twojego zabojstwa** (klawisz `K` zmienia): REKIN (domyslnie - wyskakuje z podlogi i zjada ofiare),
  PIORUN, CZARNA DZIURA, FAJERWERK albo LOSOWA. Zabojstwo = trafiles gracza w ciagu ostatnich 3 s przed jego smiercia.
- **Efekt smierci gracza**: wybuch czasteczek, dwie spirale w gore i rozszerzajacy sie pierscien.
  Dotyczy smierci graczy, ktorych NIE Ty zabiles (Twoje zabojstwa maja animacje powyzej).

## Klawisze (zmienisz w Ustawienia -> Sterowanie -> Visuals)
- `H` - panel HP wlacz/wylacz
- `J` - efekty czasteczek wlacz/wylacz
- `K` - zmiana animacji zabojstwa (losowa / rekin / piorun / czarna dziura / fajerwerk)

## Budowanie
Wymagany JDK 21.

```
gradle wrapper        # jednorazowo, jesli nie ma gradlew
./gradlew build
```

Gotowy plik: `build/libs/visualsy-1.1.0.jar` (wrzuc do `mods/` razem z Fabric API 0.119.4+1.21.4).
Do uruchomienia z IDE: `./gradlew runClient`.

## Uwagi
- Mod dziala tylko po stronie klienta, serwer nie potrzebuje zadnych zmian.
- HP innych graczy jest widoczne tylko wtedy, gdy serwer je wysyla (standardowo tak jest).
- Szkielet nie zostal skompilowany w srodowisku bez dostepu do sieci - przy ewentualnych
  bledach nazw (mapowania Yarn) zglos je, a poprawie.

## Budowanie bez instalowania (GitHub)
Wgraj ten folder (razem z `.github`) do nowego repozytorium na github.com, wejdz w Actions -> `build` -> Run workflow
i pobierz artefakt `visualsy` - w srodku jest gotowy plik .jar.
