package velrondevs.appmek.data;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import velrondevs.appmek.AMBlocks;
import velrondevs.appmek.AppliedMekanistics;

public class BlockTagsProvider extends net.neoforged.neoforge.common.data.BlockTagsProvider {

    public BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
            @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, AppliedMekanistics.ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Same as every AE2 block: mined with a pickaxe
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get());
    }
}
