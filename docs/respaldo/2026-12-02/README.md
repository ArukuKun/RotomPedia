# Respaldo del repositorio · 2 dic 2026

Rama: `docs/respaldo-informes-2026-12-02`.

Este índice documenta un respaldo, no constituye otro Plan Maestro. El único Plan
permanece en `docs/ROTOMPEDIA_PLAN_MAESTRO.md`.

## Contenido conservado

- Código e historia completos de la rama RC5, desde `5317f57`.
- Informes, anexos, notas de versiones, fuentes HTML/PDF y documentación existente.
- Las 149 capturas adicionales de RC5 que aún estaban sin versionar, incluidas
  iteraciones intermedias y pruebas horizontales. Se conservan como archivo histórico:
  no todas representan el resultado final ni una aceptación manual posterior.
- Inventario de las 28 ramas locales anteriores al respaldo y su estado remoto.
  Se suben las seis ausentes, sin sobrescribir ramas divergentes ni cambiar `Main`.
  `origin/Main` ya contiene el historial del `Main` local y está un commit por delante.
- Los 25 tags locales, sin mover ni reemplazar etiquetas existentes.
- Inventario de APK RC1–RC5 contrastadas por tamaño y SHA-256 con GitHub Releases;
  RC2 permanece en borrador, sin publicarla ni cambiar su estado.
- Parche de la modificación local de `.idea/vcs.xml`, sin aplicarla al código de
  esta rama. El archivo de trabajo se conserva tal como estaba.

## Inventarios

- `ramas.json`: ramas y commits locales antes de crear esta rama documental.
- `tags.json`: referencias de tags y sus objetos Git.
- `artefactos.json`: ubicación y hash de las APK conservadas en Releases.
- `documentos-sha256.json`: hashes de archivos bajo `docs/`, excluyendo este
  directorio de inventarios para evitar autorreferencias. Los bytes y hashes
  corresponden al contenido almacenado en Git, independientemente de la conversión
  local de finales de línea CRLF/LF.
- `ide-vcs.patch`: única modificación local de configuración IDE pendiente.

No se incluyen credenciales, claves de firma, bases de datos personales, cachés,
SDK, dependencias descargadas ni salidas temporales de compilación. Las APK
firmadas se conservan como assets de Releases, no como binarios dentro de Git.

## Recuperación

```sh
git clone https://github.com/ArukuKun/RotomPedia.git
cd RotomPedia
git switch docs/respaldo-informes-2026-12-02
git fetch origin --tags
```

Las ramas de versiones y `Main` permanecen independientes. Este respaldo no hace
merge de RC5 en `Main`, no publica una versión estable y no adelanta mapas u offline.
El parche IDE es opcional y puede inspeccionarse antes de usar `git apply`.
