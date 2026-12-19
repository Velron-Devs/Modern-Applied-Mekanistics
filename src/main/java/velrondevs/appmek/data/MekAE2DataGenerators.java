package velrondevs.appmek.data;

import java.util.List;

import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import velrondevs.appmek.AppliedMekanistics;

import appeng.datagen.providers.models.AE2ModelProvider;

public class MekAE2DataGenerators {

    /** Assets: modelos y definiciones de item. */
    public static void onGatherClientData(GatherDataEvent.Client event) {
        event.createProvider(output -> new AE2ModelProvider(output, AppliedMekanistics.ID,
                List.of(ItemModelProvider::new)));
    }

    /** Datos del servidor: tags (las recetas van por GatherDataRegistryEntriesEvent). */
    public static void onGatherServerData(GatherDataEvent.Server event) {
        event.createProvider(ItemTagsProvider::new);
    }

    /** En 26.3 las recetas (y sus advancements) son un registro de datapack: se registran como bootstraps. */
    public static void onGatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.recipe(RecipeProvider::new);
    }
}
