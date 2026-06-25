# E-Shop

Při otevření aplikace, uvidí uživatel seznam dostupných `produktů`. Při jejich otevření dostane okno s popisem zboží a možností přidání zboží do `objednávky`, či zanechání `recenze`. Uživatel si může zobrazit svoji objednávku, kde uvidí veškeré přidané zboží a bude moct objednávku dokončit - čímž se změní status objednávky z _open_ na _finished_

## Schéma

![Schema](TJV_Scheme.png)

## Komplexní dotaz

Odstraň všechny otevřené a prázdné (order neobsahuje produkty) objednávky (status _open_), které jsou starší jak zadaný den.

or

Vyber 5 knih, které se vyskytují v nejvíce objednávkách.
