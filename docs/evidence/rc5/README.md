# Evidencia RC5 · 30 nov–1 dic 2026

Seguimiento técnico de `docs/ROTOMPEDIA_PLAN_MAESTRO.md`, §5.14; no es otro plan.
La revisión manual fue realizada por el usuario en el emulador. No se equipara a
aceptación exhaustiva en su teléfono ni a cartografía final.

## Registros

- `final-validation-collapsed-notes.txt`: ejecución final de unitarias forzadas,
  lint, debug, APK de instrumentación y release, tras cerrar las notas desplegables.
- `python-final.txt`: 44 pruebas Python; los cuatro verificadores de índices se
  ejecutan también. Snapshots/cartografía y schemas Room no se modifican.
- `instrumentation-final-30605.txt`: nueve pruebas API37 previas a los últimos
  ajustes del mapa/notas, con 12 temas, recreación, filtros, equipos y movimientos.
- `instrumentation-landscape-compact-final.txt`: tres pruebas horizontales a 150%;
  la captura se inspeccionó después de corregir una primera fila recortada.
- `instrumentation-production-regressions.txt`: intento fallido por falta de la
  cuenta QA histórica, conservado; no son recorridos aprobados.
- `instrumentation-production-regressions-provisioned.txt`: cuatro regresiones
  correctas después de preparar una fixture QA nueva, sin fingir recuperar la vieja.
- `gift-context-sources.md`: procedencia y límites de notas de los once regalos/huevos.
- `performance-before-debug-software.txt`: muestra inicial no controlada de gfxinfo;
  no permite atribuir un porcentaje de mejora. El usuario sí confirmó mejor fluidez
  tras optimización y comparación release.

## Capturas

- `approved-table.png`: diseño aprobado tras iteración conjunta, sin medallones.
- `regression-device/final-30605-filter-type-options.png`: lista de tipos,
  confirmación destacada y flecha de regreso entre secciones (harness).
- `device-final/final-30605-FRIO-DARK-home.png` y
  `device-final/final-30605-VENTILADOR-DARK-home.png`: componentes reales en harness;
  distinguir de pruebas de MainActivity y de la revisión manual.
- `device-final/final-30605-app-DARK-types-recreated.png`: navegación de producción.
- `landscape-compact-final.png`: tabla horizontal, fuente 150%, fila completa visible.
- `hoenn-redesign.png`: iteración del atlas con selector regional. El visor inmersivo,
  la búsqueda modal y las notas se añadieron después; no atribuirlos a esta captura.

Los archivos de verificación de releases locales de comparación no acreditan una
publicación pública ni reemplazan la comprobación RC4→RC5. Los resultados finales de
actualización y entrega se consignan en el Informe 003 y en el Plan Maestro.

## Cierre local

- `unit-test-summary-final.json`: 240 pruebas Kotlin en 48 clases, 0 fallos,
  errores u omitidas. Build final completo: 5m23s.
- `release-candidate-verification.txt`: candidata release 30605 firmada con el
  certificado original; tamaño y SHA-256 coinciden con las notas de release.
- `upgrade-{prepare,before,after}.txt` y `upgrade/`: actualización real de la
  release RC4 original a la candidata RC5, sin desinstalar. JSON de recuentos/hashes,
  sin exportar contenido de cuentas, equipos o preferencias.
- Informe 003 HTML/PDF: cierre técnico local; publicación pendiente hasta superar CI
  y comprobar los assets descargados de la nueva pre-release.

## Verificación remota

- `ci-branch-summary.json`: resultados descargados del artefacto de GitHub Actions
  para `a66458a46c87ec9335ef86cec58a951ad5090392`, ejecución `46751977144`.
  Las 240 pruebas Kotlin en 48 clases también pasan en CI con JDK 17, sin fallos,
  errores ni omitidas. El job completo tarda 12m26s e incluye Python, índices,
  migraciones SQLite, lint y compilaciones.
- Actions advierte sobre Node 20 y `setup-java@v4` deprecados. No son errores de
  compilación ni de pruebas. Su mantenimiento queda separado de la candidata
  validada; no se cambia el flujo durante la publicación.
- `public-delivery-verification.json`: publicación y descargas públicas comprobadas
  sin autenticación tras el flujo de tag `46754380720` correcto (10m14s). APK y PDF
  coinciden con sus checksums/locales; firma original, paquete/versión, no debuggable
  y alineación verificados otra vez. RC4 permanece intacta.

El PDF publicado conserva el cierre local previo a publicación. Su estado pendiente
es histórico; el cierre posterior está en el Plan Maestro y en
`docs/informes/RotomPedia_Informe_Tecnico_003_Entrega.md`. No se reemplaza el asset.
