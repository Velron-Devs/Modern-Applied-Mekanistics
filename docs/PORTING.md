# Port a 1.21.1 (NeoForge 21.1.250) - Modern Applied Mekanistics (AppMek)

Origen: `Modern Applied Mekanistics` v1.0.1 (26.1.2). Esta carpeta no modifica el origen.

## Que se hizo
- Base: upstream `Applied-Mekanistics` rama dev/1.21.1 (paquete `me.ramidzkh.mekae2` reempaquetado a `velrondevs.appmek`) mas las novedades de Modern portadas a AE2 19.2.20: bloque y parte Mekanistic Pattern Provider, pestana de caras en el terminal de patrones (`pattern/**`, mixins `PatternProviderLogicMixin`, `PatternEncodingLogicMixin`, `PatternEncodingTermMenuMixin`, `PatternEncodingTermScreenMixin`, `ScreenStyleAccessor`), registros (`AMBlocks`, `AMComponents`, `AMItems`) y datagen (blockstates, modelos, loot, recetas, tags).
- Migrado a ModDevGradle con los templates; despues solo dependencias y variables. `mod_version` 2.0.0 (version de los addons portados a 26.2 y 1.21.1). Minecraft 1.21.1, NeoForge 21.1.250, Parchment 2024.11.17.
- Dependencias: AE2 19.2.20 y GuideMe 21.1.22 (maven de NeoForged/AE2), JEI (BlameJared), EMI (Terraformers), Modern Mekanism `velrondevs.mekanismmodern:Mekanism:10.8.7-neoforge-1.21.1` (mavenLocal; `compileOnly :api`, `runtimeOnly :all`; pasar a JitPack con tag), Jade y AE2-JEI-Integration por CurseMaven. Nada de Modrinth.
- Adaptaciones 26.1 -> 1.21.1: `ResourceLocation`, `GuiGraphics`, `ClickType`, acciones de cliente con clave String, NBT con `CompoundTag` + `HolderLookup.Provider`, `@PartModels` de `appeng.items.parts`, `BlockEntityType.Builder`, datagen con `BlockStateProvider`/`ItemModelProvider` de NeoForge.
- `pack.mcmeta` con `pack_format` 34; workflow en rama `Neo/1.21.1`; `jitpack.yml` con `openjdk21`; README ajustado.
- `src/generated/resources` se genera con `./gradlew runData` (esta en `.gitignore`).

## Comprobaciones
- `./gradlew compileJava` contra Modern Mekanism 1.21.1: BUILD SUCCESSFUL.
- `./gradlew runData`: correcto.
- `./gradlew runClient` con Modern Mekanism 10.8.7 y AE2 19.2.20: llega al menu sin errores de mixin ni fatales.

## Pendiente
- Probar en un mundo los mixins de `PatternProviderLogic` y del terminal de codificacion de patrones, el Mekanistic Pattern Provider y la pestana de caras (no se ejercitaron en mundo).
- Pasar la dependencia de Modern Mekanism de mavenLocal a JitPack cuando se etiquete.

## Bloqueos
- Ninguno.
