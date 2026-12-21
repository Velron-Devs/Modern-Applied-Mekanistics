package velrondevs.appmek.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import velrondevs.appmek.AMBlocks;

public class MekanisticLootTableProvider extends LootTableProvider {

    public MekanisticLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(new SubProviderEntry(BlockDrops::new, LootContextParamSets.BLOCK)),
                registries);
    }

    @Override
    protected void validate(WritableRegistry<LootTable> tables, ValidationContextSource validationContext,
            ProblemReporter.Collector problems) {
        // Do not validate against all registered loot tables
    }

    private static class BlockDrops extends BlockLootSubProvider {

        protected BlockDrops(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.of(AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get());
        }

        @Override
        public void generate() {
            // The patterns and leftovers inside are dropped by the block entity (addAdditionalDrops)
            dropSelf(AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get());
        }
    }
}
