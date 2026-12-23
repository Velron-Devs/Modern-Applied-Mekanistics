package velrondevs.appmek;

import java.util.concurrent.atomic.AtomicReference;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import velrondevs.appmek.pattern.provider.MekanisticPatternProviderBlock;
import velrondevs.appmek.pattern.provider.MekanisticPatternProviderBlockEntity;

import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.crafting.PatternProviderBlockEntity;

public class AMBlocks {

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AppliedMekanistics.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, AppliedMekanistics.ID);

    public static void initialize(IEventBus bus) {
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }

    public static final DeferredBlock<MekanisticPatternProviderBlock> MEKANISTIC_PATTERN_PROVIDER = BLOCKS
            .register("mekanistic_pattern_provider", MekanisticPatternProviderBlock::new);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MekanisticPatternProviderBlockEntity>> MEKANISTIC_PATTERN_PROVIDER_ENTITY = BLOCK_ENTITIES
            .register("mekanistic_pattern_provider", AMBlocks::createMekanisticPatternProviderType);

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static BlockEntityType<MekanisticPatternProviderBlockEntity> createMekanisticPatternProviderType() {
        var typeHolder = new AtomicReference<BlockEntityType<MekanisticPatternProviderBlockEntity>>();
        var block = MEKANISTIC_PATTERN_PROVIDER.get();
        var type = BlockEntityType.Builder.of(
                (pos, state) -> new MekanisticPatternProviderBlockEntity(typeHolder.get(), pos, state), block).build(null);
        typeHolder.setPlain(type);

        AEBaseBlockEntity.registerBlockEntityItem(type, AMItems.MEKANISTIC_PATTERN_PROVIDER.get());

        // The block extends AE2's PatternProviderBlock, whose generic block entity is PatternProviderBlockEntity (the
        // superclass of ours), so the types are compatible at runtime.
        block.setBlockEntity((Class) PatternProviderBlockEntity.class, (BlockEntityType) type, null, null);
        return type;
    }
}
