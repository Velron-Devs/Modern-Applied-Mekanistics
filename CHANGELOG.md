## 2.0.0

### Changes
- Backport to Minecraft 1.21.1 (NeoForge 21.1.250, Java 21) on top of Applied Energistics 2 19.2.20: Mekanistic Pattern Provider (block and part) and the face selection of the Pattern Encoding Terminal are included, nothing was left out.
- New Mekanistic Pattern Provider (block and cable part): works like AE2's Pattern Provider, but a processing pattern can choose the face of the target machine each input is inserted through. Made for normal Mekanism machines with per-side configuration.
- Pattern Encoding Terminal: new radiation-green button, only in Processing mode and with no extra item, to choose the face of each input. The choice is saved in the pattern itself; normal providers ignore it.
- Green radiation textures for the new provider (block, part and item).
- Package renamed to `velrondevs.appmek`.
- Development now runs on Modern Mekanism 10.8.8, which accepts Applied Mekanistics 1.0.0 or higher.

## 1.0.0

### Changes
- Port to Minecraft 26.1.2 (NeoForge 26.1.2.126, Java 25) on top of Applied Energistics 2 26.1.
- Applied Mekanistics now runs on top of Modern Mekanism (Mekanism 10.8.6 for 26.1.2).
- Java package renamed from `me.ramidzkh.mekae2` to `velrondevs.appmek`.
- Published through JitPack as `com.github.Velron-Devs:Modern-Applied-Mekanistics:<version>-neoforge-<mcversion>`.
- Data generation ported to the 26.1 client data generator (models, recipes and tags in a single run).
- EMI integration removed; Reliable Recipe Viewer and REI are used as recipe viewers in the development environment (JEI and Jade integrations are kept).
- Build and publishing now target CurseForge only (Modrinth removed).
