# PORTING - Modern Applied Mekanistics 26.2 -> 26.3

Mod: `appmek`, paquete `velrondevs.appmek`, grupo Maven `velrondevs.appmek`, artifact `AppliedMekanistics`,
version publicada en mavenLocal `1.0.0-neoforge-26.3`. Autores: ramidzkh, AppliedEnergistics, VelronDevs.

## Cambios de version (26.2 -> 26.3)
- Minecraft 26.3, NeoForge 26.3.0.100, AE2 26.3.3-alpha, GuideME 26.3.7-alpha (el que declara el pom de AE2), JEI 31.25.0.136,
  REI 26.3.825, RRV 9.0.4+26.3, Jade (CurseMaven) file id 9042207. ModDevGradle 2.0.150.
- `pack.mcmeta`: `min_format [97,0]` / `max_format [121,0]`. `neoforge.mods.toml`: `logoFile` -> `iconFile`.
- `build.gradle` (igual que AE2Things 26.3): runs de datos separados (`clientData` -> `src/generated/client`, `serverData` -> `src/generated/server`),
  `processResources` con `exclude '.cache/**'` y `duplicatesStrategy = EXCLUDE`. `src/generated/resources` movido a `client/assets` y `server/data`.
- Datagen 26.3: las recetas ya no tienen `RecipeProvider.Runner`: son un registro de datapack. `RecipeProvider(BootstrapContext<Recipe<?>>, BootstrapContext<Advancement>)`
  y se registra con `GatherDataRegistryEntriesEvent#recipe`. Modelos en `GatherDataEvent.Client`, tags en `GatherDataEvent.Server`
  (`MekAE2DataGenerators`, 3 listeners en `AppliedMekanistics`).
- El resto del codigo compila sin cambios contra AE2 26.3.3-alpha.

## Pendiente / limitaciones
- **Modern Mekanism / Mekanism no existen para 26.3** (solo hay `*-neoforge-26.1.2`). Se compila `compileOnly` contra la API 26.1.2 y se quita el runtime.
  El mod compila y empaqueta, pero no se puede ejecutar ni regenerar datagen (`runClientData`/`runServerData`) hasta que exista Modern Mekanism 26.3;
  `src/generated` es el de 26.1.2 reubicado. Cuando exista: cambiar `modern_mekanism_version`, anadir `runtimeOnly ...:all` y ejecutar los runs de datos.
- Texturas: sin cambios.

## Comandos
```
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.5.0.3
gradlew.bat build
gradlew.bat publishToMavenLocal
```

---
Historial previo (26.1.2 -> 26.2): ver `docs/PORTING.md` de `Modern-Applied-Mekanistics-26.2` (pack.mcmeta 88/107, `KeyTagProvider` -> `net.neoforged.neoforge.common.data.ItemTagsProvider`,
rename de paquete `velrondev` -> `velrondevs`, bloque `publishing`).
## JitPack y Modern Mekanism
- JitPack sirve este repo como `com.github.Velron-Devs:Modern-Applied-Mekanistics:1.0.0-neoforge-26.3` (tag creado por el workflow;
  `jitpack.yml` con openjdk25 y `./gradlew publishToMavenLocal -x test`).
- Modern Mekanism solo existe para 26.1.2 (`com.github.Modern-Mods:Modern-Mekanism:10.8.6-neoforge-26.1.2`): esta rama compila contra
  esa API 26.1.2 (`compileOnly`, sin runtime `all`), por eso el workflow no ejecuta `runClientData` y `src/generated` va commiteado.
