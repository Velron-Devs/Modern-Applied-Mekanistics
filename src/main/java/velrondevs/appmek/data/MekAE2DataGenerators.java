package velrondevs.appmek.data;

import java.util.List;

import net.neoforged.neoforge.data.event.GatherDataEvent;

import velrondevs.appmek.AppliedMekanistics;

import appeng.datagen.providers.models.AE2ModelProvider;

public class MekAE2DataGenerators {

    public static void onGatherData(GatherDataEvent.Client event) {
        event.createProvider(ItemTagsProvider::new);
        event.createProvider(BlockTagsProvider::new);
        event.createProvider(MekanisticLootTableProvider::new);
        event.createProvider(RecipeProvider.Runner::new);
        event.createProvider(output -> new AE2ModelProvider(output, AppliedMekanistics.ID,
                List.of(ItemModelProvider::new, MekanisticProviderModelProvider::new)));
    }
}
