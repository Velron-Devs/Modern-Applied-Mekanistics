package velrondevs.appmek.pattern.provider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import velrondevs.appmek.AMItems;

import appeng.api.stacks.AEItemKey;
import appeng.blockentity.crafting.PatternProviderBlockEntity;

public class MekanisticPatternProviderBlockEntity extends PatternProviderBlockEntity
        implements MekanisticPatternProviderHost {

    public MekanisticPatternProviderBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos,
            BlockState blockState) {
        super(blockEntityType, pos, blockState);
    }

    @Override
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(AMItems.MEKANISTIC_PATTERN_PROVIDER.get());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(AMItems.MEKANISTIC_PATTERN_PROVIDER.get());
    }
}
