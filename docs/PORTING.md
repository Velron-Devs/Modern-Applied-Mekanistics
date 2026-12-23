# PORTING - Modern Applied Mekanistics 26.1.2 (1.0.1) -> 26.2

Base: `Modern Applied Mekanistics` (rama Neo/26.1.2, mod_version 1.0.1, sin modificar). Esta carpeta es un clon local
con la rama nueva `Neo/26.2` (sin commits ni push).

## Que se hizo con `Modern-Applied-Mekanistics-26.2`
La carpeta antigua (sin git, port previo de una base 1.0.0 anterior) NO se ha tocado ni borrada. Se reutilizo de ella:
versiones de AE2/GuideME/JEI/REI/RRV/Jade para 26.2, `pack.mcmeta` (formatos 26.2) y el cambio de `ItemTagsProvider`.
No se reutilizo `mod_load_version` (la base 1.0.1 ya usa `mod_version` directamente) ni el bloque `publishing` extra.

## Cambios
- `gradle.properties`: mcversion 26.2, rango `[26.2,26.3)`, NeoForge 26.2.0.95 (el mismo que usa el port de Modern Mekanism 26.2),
  AE2 y GuideME 26.2.1-alpha, JEI 30.48.0.244, REI 26.2.821, RRV 9.0.4+26.2, Jade CurseMaven file id 8755115,
  Modern Mekanism `26.2-10.8.7` (`mekanism_version=10.8.7`). `mod_version` 2.0.0 (version de los addons portados a 26.2 y 1.21.1).
- `build.gradle`: solo ModDevGradle 2.0.150 (la estructura del template no cambia).
- `pack.mcmeta`: `min_format [88,0]` / `max_format [107,0]`.
- Datagen: `KeyTagProvider` ya no existe en 26.2. `ItemTagsProvider` y `BlockTagsProvider` extienden ahora
  `net.neoforged.neoforge.common.data.ItemTagsProvider` / `BlockTagsProvider` (ctor `output, lookupProvider, modId`).
- El resto del codigo (key types AE2, estrategias, menus, pattern provider mekanistico) compila sin cambios.

## Estado
- `compileJava` OK contra la API de Modern Mekanism 26.2 (copia local del snapshot en curso de `Modern-Mekanism-26.2`, en un repo Maven
  local con estructura JitPack, usando `-I` con un init script que anade `mavenLocal()` y `-Dmaven.repo.local=<repo>`).
- `runClient` NO lanzado: habia un `runClient` de otro agente en marcha (regla: no abrir otro cliente).

## Bloqueos / pendientes
- El tag `26.2-10.8.7` aun no esta en JitPack: se usa la coordenada de mavenLocal (ver actualizacion abajo).
- `src/generated` regenerado (ver actualizacion abajo).
- Texturas: sin cambios.

## Actualizacion: coordenada de Modern Mekanism 26.2 y datagen
- Modern Mekanism 26.2 ya esta publicado en mavenLocal: `velrondevs.mekanismmodern:Mekanism:10.8.7-neoforge-26.2`
  (`modern_mekanism_group/_artifact/_version` en `gradle.properties`; repositorio `mavenLocal { content { includeGroup ... } }` en `build.gradle`;
  `compileOnly ...:api`, `runtimeOnly ...:all`). **Al etiquetar Modern Mekanism 26.2 en JitPack hay que volver a la coordenada JitPack
  `com.github.Modern-Mods:Modern-Mekanism:26.2-10.8.7`** (se deja el repositorio JitPack en `build.gradle`).
- `neoforge.mods.toml`: `logoFile` (obsoleto) -> `iconFile` (logo 512x512). No hay `.png.mcmeta` con `"frames": []`.
- `./gradlew compileJava` normal OK (con `--rerun-tasks`).
- `src/generated` regenerado con `./gradlew runClientData` (genera datos en modo headless, sin abrir ventana ni el juego): 102 ficheros, mismo
  conjunto que en 26.1.2; solo cambian recetas y loot tables al formato de 26.2. (`src/generated` esta en `.gitignore`, no sale en git.)
- `runClient` NO ejecutado. Que verificar en el `runClient` final: carga con Modern Mekanism 26.2 y AE2 26.2.1-alpha sin excepciones;
  celdas de quimicos (1k a 256k, portatiles) y su recibo/almacenamiento en el terminal ME; P2P de quimicos; Mekanistic Pattern Provider
  (bloque y parte de cable, receta, mineable con pico); atunamiento de tanques de quimicos con P2P; integracion JEI de quimicos; que los
  items aparezcan en el creativo/JEI con su modelo; icono del mod.
