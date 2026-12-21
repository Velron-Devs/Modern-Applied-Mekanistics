package velrondevs.appmek.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import velrondevs.appmek.AMBlocks;
import velrondevs.appmek.AppliedMekanistics;

public class BlockTagsProvider extends KeyTagProvider<Block> {

    public BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BLOCK, lookupProvider, AppliedMekanistics.ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Same as every AE2 block: mined with a pickaxe
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(AMBlocks.MEKANISTIC_PATTERN_PROVIDER.getKey());
    }
}
