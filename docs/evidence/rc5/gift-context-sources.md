# Contexto de entregas — Esmeralda — revisión 1 dic 2026

Notas originales en español para los **11 registros gift/gift-egg ya presentes** en
`hoenn-emerald-location-pilot.json`. No se añaden encuentros, objetos ni ediciones,
no se modifica el snapshot/hash, ni se copian scripts/recursos del juego a la APK.
El contraste con scripts distingue requisitos narrativos de pesos de slots.

## Referencia fijada

Repositorio de descompilación `pret/pokeemerald`, revisión consultada:
`18a8c35919243a267d59263fabfcc201a143e3f6`.
Se leyeron los scripts para verificar hechos; la app contiene únicamente notas
redactadas para RotomPedia y las URL de procedencia.

| Registros existentes (versión 9) | Requisito verificado | Archivo en esa revisión |
| --- | --- | --- |
| Área 770 · 152/155/158 | Pokédex Nacional, 200 especies de Hoenn obtenidas, no solo vistas; elegir uno al Nv. 5. No es un regalo incondicional por ganar la Liga. | [Laboratorio de Abedul](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/LittlerootTown_ProfessorBirchsLab/scripts.inc): estados National Dex→salir→HasAllHoennMons→elección única; estado 6 impide recibir los restantes. |
| Área 393 · 252/255/258 | Elegir uno para rescatar a Abedul en Ruta 101, al inicio; se conserva como agradecimiento. | [Ruta 101](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/Route101/scripts.inc): ChooseStarter/FLAG_RESCUED_BIRCH. El script del laboratorio también explica que el inicial se entrega técnicamente en Ruta 101, no como recompensa final en Villa Raíz. |
| Área 768 · 351 | Científico del Instituto Meteorológico tras expulsar al Equipo Aqua. | [Instituto, planta 2](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/Route119_WeatherInstitute_2F/scripts.inc): derrota de Shelly, retirada Aqua, ReceiveCastform (Nv. 25). |
| Área 769 · 374 | Poké Ball de Máximo en su casa de Algaria, después del Hall de la Fama. | [Casa de Máximo](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/MossdeepCity_StevensHouse/scripts.inc): nota tras GAME_CLEAR, GiveBeldum, recibido único. |
| Área 787 · 360 | Anciana de Lavacalda; recibe un Huevo y necesita hueco libre en el equipo. | [Lavacalda](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/LavaridgeTown/scripts.inc): EggWoman, partysize, giveegg WYNAUT, FLAG_RECEIVED_LAVARIDGE_EGG. |
| Área 834 · 345/347 | Restaurar Fósil Raíz/Garra en Devon, salir y volver. La clasificación gift no significa entrega gratuita. | [Devon, planta 2](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/data/maps/RustboroCity_DevonCorp_2F/scripts.inc): requiere y consume el fósil correspondiente; state 1→2 al retornar. |

[HasAllHoennMons](https://github.com/pret/pokeemerald/blob/18a8c35919243a267d59263fabfcc201a143e3f6/src/pokedex.c)
comprueba `FLAG_GET_CAUGHT` y excluye Jirachi/Deoxys, no exige obtener los 202.
Corroboración editorial: [Pokémon Database, Littleroot](https://pokemondb.net/location/hoenn-littleroot-town)
y [Bulbapedia, eventos de Esmeralda](https://bulbapedia.bulbagarden.net/wiki/List_of_in-game_event_Pok%C3%A9mon_in_Pok%C3%A9mon_Emerald).

## Límites y presentación

- Clave estricta edición/área/método/variedad: no aplicar la nota de Esmeralda a Rubí,
  Zafiro, remakes o a otro Pokémon que comparta ubicación.
- Los cuatro intercambios NPC del piloto aún no tienen requisito documentado en estas
  notas. Mostrarlo como pendiente, no inventar qué Pokémon pide el NPC.
- No mostrar «Peso de slot: 100%» en regalos, huevos, intercambios o encuentros fijos.
  El dato bruto permanece intacto; no equivale a recibir las tres alternativas.
- Mantener nivel/rango de niveles del registro. En gift-egg indicar que es nivel de
  eclosión; no presentar al Pokémon como captura salvaje.
- Esta revisión no certifica todos los datos geográficos ni todos los registros del piloto.
