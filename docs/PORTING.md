# PORTING - Modern Applied Mekanistics 26.1.2 -> 26.2

Mod: `appmek`, paquete `velrondevs.appmek`, grupo Maven `velrondevs.appmek`, artifact `AppliedMekanistics`,
version publicada en mavenLocal `1.0.0-neoforge-26.2`. Autores: ramidzkh, AppliedEnergistics, VelronDevs.

## Cambios de version
- Minecraft 26.2, NeoForge 26.2.0.88, AE2 26.2.1-alpha, GuideME 26.2.1-alpha, JEI 30.48.0.244, REI 26.2.821,
  RRV 9.0.4+26.2, Jade (CurseMaven) file id 8755115. ModDevGradle 2.0.150 (igual que AE2Things 26.2).
- `pack.mcmeta`: `min_format [88,0]` / `max_format [107,0]` (formatos de 26.2).
- Datagen de tags: `net.minecraft.data.tags.KeyTagProvider` ya no existe en 26.2. `ItemTagsProvider` extiende ahora
  `net.neoforged.neoforge.common.data.ItemTagsProvider` (sobre `TagsProvider<Item>`), `tag(...).add(ResourceKey)` sigue valiendo.
- El resto del codigo (AE2 key types, storage strategies, menus) compila sin cambios contra AE2 26.2.1-alpha.
- Paquete Java renombrado `velrondev.appmek` -> `velrondevs.appmek` (regla del proyecto: `velrondevs.<modid>`); mixins json ajustado.
- `build.gradle`: bloque `publishing` con `groupId/artifactId/version` (`<mod_version>-neoforge-<mcversion>`) para `publishToMavenLocal`.

## Pendiente / limitaciones
- **Modern Mekanism (y Mekanism oficial) NO existen para 26.2**: JitPack/GitHub Modern-Mods/Modern-Mekanism solo tiene tags
  `*-neoforge-26.1.2`; Mekanism oficial no ha publicado 26.x. Se compila contra la API 26.1.2
  (`com.github.Modern-Mods:Modern-Mekanism:10.8.6-neoforge-26.1.2:api`, solo `compileOnly`) y se quita el `runtimeOnly ...:all`.
  Consecuencia: el mod compila y empaqueta, pero **no se puede ejecutar ni regenerar datagen** (`runClientData` falla con
  "Mod appmek requires mekanism 10.8.6 or above") hasta que exista Modern Mekanism para 26.2. `src/generated` se mantiene tal cual de 26.1.2.
  Cuando exista: cambiar `modern_mekanism_version` en `gradle.properties`, volver a anadir el `runtimeOnly` y ejecutar `runClientData`.
- Posibles roturas de API de Mekanism entre 26.1.2 y 26.2 no verificables hasta tener ese build.
- Texturas: sin cambios.

## Comandos
```
set JAVA_HOME=C:\Program Files\Java\jdk-25.0.5.0.3
gradlew.bat build
gradlew.bat publishToMavenLocal
```

## JitPack y Modern Mekanism
- JitPack sirve este repo como `com.github.Velron-Devs:Modern-Applied-Mekanistics:1.0.0-neoforge-26.2` (tag creado por el workflow;
  `jitpack.yml` con openjdk25 y `./gradlew publishToMavenLocal -x test`).
- Modern Mekanism solo existe para 26.1.2 (`com.github.Modern-Mods:Modern-Mekanism:10.8.6-neoforge-26.1.2`): esta rama compila contra
  esa API 26.1.2 (`compileOnly`, sin runtime `all`), por eso el workflow no ejecuta `runClientData` y `src/generated` va commiteado.
