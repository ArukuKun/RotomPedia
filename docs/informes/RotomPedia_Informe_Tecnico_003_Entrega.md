# Informe Técnico 003 — Anexo de entrega RC5

**1 de diciembre de 2026 · cierre posterior al PDF 003.**
Este anexo registra distribución, no constituye otro Plan Maestro. El único Plan
sigue siendo `docs/ROTOMPEDIA_PLAN_MAESTRO.md`, §5.14.

## Resultado

**[v3.6.0-rc5 publicada como pre-release](https://github.com/ArukuKun/RotomPedia/releases/tag/v3.6.0-rc5)**
a las **22:06:36 UTC**; no se promociona a estable.

- Código/tag: `a66458a46c87ec9335ef86cec58a951ad5090392`.
- [CI de rama 46751977144](https://github.com/ArukuKun/RotomPedia/actions/runs/46751977144):
  correcto, job de 12m26s. Artefactos XML descargados: **240 pruebas Kotlin en
  48 clases, cero fallos/errores/omitidas**. Python, cuatro índices, migraciones
  SQLite, lint y compilaciones correctos.
- [CI de release 46754380720](https://github.com/ArukuKun/RotomPedia/actions/runs/46754380720):
  correcto en 10m14s. Vuelve a validar código y comprueba hash, certificado,
  paquete y versión de los assets firmados antes de publicar.
- Descargas públicas sin autenticación comprobadas el **1 dic, 22:07 UTC**.

## Archivos públicos verificados

| Archivo | Bytes | SHA-256 |
| --- | ---: | --- |
| [APK RC5](https://github.com/ArukuKun/RotomPedia/releases/download/v3.6.0-rc5/RotomPedia-v3.6.0-rc5.apk) | 16.828.095 | `3ed2445089b9943393b945c22f47c9b651171f51062aed1309672743dd181ef5` |
| [Informe 003 PDF](https://github.com/ArukuKun/RotomPedia/releases/download/v3.6.0-rc5/RotomPedia_Informe_Tecnico_003.pdf) | 1.009.704 | `e1222eeb8cb64012c0de2cdf705fa2ff73c7d748d2df0f98d1455af77f0dfc7c` |

Se descargan también ambos `.sha256`; coinciden con los archivos públicos y con los
locales. APK no debuggable, alineada, paquete `com.duoc.rotompedia`, versión
`3.6.0-rc5 / 30605`. Certificado SHA-256 original:
`5831c434c9ab62110644c025634679dba6101a99621eac2906f1bbcba1a3f1aa`.

La actualización real release RC4→RC5 sin desinstalar y con registros personales
no vacíos ya figura en el PDF y `docs/evidence/rc5/upgrade/`. No se sustituye por una
simple comparación de firma. El manifiesto público RC4 antes/después conserva fecha,
cantidad, tamaños y digests de sus assets; no se mueven tags ni se reemplazan assets.

## Corte documental y límites

El PDF 003 publicado documenta el cierre técnico local y declara publicación
pendiente porque fue generado **antes** de ella. Se conserva ese archivo y su hash;
este anexo y la entrada cronológica del Plan completan el estado de entrega.

- Notas de regalos plegadas por defecto; título y «Ver más información».
- Mapas pausados hasta su fase; cartografía provisional no certificada como exacta.
- Offline global y las fases siguientes no se adelantan.
- Revisión exhaustiva en el teléfono personal pendiente del usuario; CI/emulador
  no equivalen a esa aceptación.
- Advertencias de Actions sobre Node 20/`setup-java@v4`: mantenimiento futuro, no
  fallo de esta release. No se modifica el flujo durante la publicación.

Recibos: `docs/evidence/rc5/ci-branch-summary.json` y
`docs/evidence/rc5/public-delivery-verification.json`.
