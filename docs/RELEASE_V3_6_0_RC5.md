# RotomPedia v3.6.0-rc5 · 30605

Pre-release de prueba, no versión estable. Conserva la firma original y permite
actualizar sobre RC4 sin desinstalar. No sustituye las releases anteriores.

## Cambios revisados con el usuario

- Seis temas de Rotom y modo oscuro coherente en superficies, tarjetas y navegación;
  forma y Claro/Oscuro/Sistema se guardan por separado.
- Iconos de los 18 tipos compartidos, blancos en ambos temas; Pokédex solo con iconos.
- Tabla numérica con cabeceras sincronizadas, mejor lectura horizontal y ×4 magenta.
- Símbolos convencionales de Físico/Especial/Estado, sin emojis de categoría.
- Filtros de Pokédex en lista, confirmación destacada y regreso entre secciones sin
  cerrar ni aplicar el borrador.
- Menos trabajo repetido de contraste/paletas/celdas. El usuario aprecia mejor fluidez
  en la release; no se promete un porcentaje ni fps medidos en su teléfono.
- Selector de regiones, visor oscuro ampliado de Hoenn, búsqueda modal, enfoque de
  sectores y marcadores/nombres al acercarse. Posiciones aún aproximadas.
- Notas verificadas de regalos/huevos: título y «Ver más información». No se presentan
  como encuentros aleatorios con 100%. Se aclara la recompensa Johto en Esmeralda.

**Mapas quedan pausados en esta iteración**, según indicación del usuario. Cartografía
final, otras regiones/ediciones, objetos/NPC y offline global siguen en su fase del Plan.
No se añaden snapshots, migraciones Room ni reglas de combate.

## Verificación

- 240 Kotlin, cero fallos/errores/omitidas; 44 Python y cuatro índices correctos.
- Lint y builds debug/instrumentación/release correctos.
- Nueve pruebas instrumentadas API37 y tres horizontales/150% ejecutadas durante RC5,
  antes de los últimos ajustes del mapa/notas; revisión manual posterior del usuario.
- Actualización release RC4→RC5 ejecutada sin desinstalar: registros personales,
  preferencias, primera instalación e inodo conservados.
- Informe Técnico 003 (HTML/PDF) y único Plan Maestro, §5.14, con fallos históricos y límites.

## Candidata firmada

`RotomPedia-v3.6.0-rc5.apk` · **16.828.095 bytes**.

SHA-256: `3ed2445089b9943393b945c22f47c9b651171f51062aed1309672743dd181ef5`

Certificado SHA-256 original:
`5831c434c9ab62110644c025634679dba6101a99621eac2906f1bbcba1a3f1aa`

## Entrega verificada · 1 dic 2026

[Pre-release pública](https://github.com/ArukuKun/RotomPedia/releases/tag/v3.6.0-rc5),
publicada a las 22:06:36 UTC tras CI de rama y tag correctos. Descargas públicas de
APK/PDF y sus checksums verificadas; firma original y metadatos de la APK confirmados.
RC4 permanece intacta. El PDF 003 conserva su corte previo a publicación; su cierre
de entrega posterior consta en `docs/informes/RotomPedia_Informe_Tecnico_003_Entrega.md`.

No instalar el APK efímero de CI como actualización de la app.
