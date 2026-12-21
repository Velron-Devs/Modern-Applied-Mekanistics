package velrondevs.appmek;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import velrondevs.appmek.ae2.ChemicalP2PTunnelPart;
import velrondevs.appmek.item.ChemicalPortableCellItem;
import velrondevs.appmek.item.ChemicalStorageCell;
import velrondevs.appmek.pattern.provider.MekanisticPatternProviderPart;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseBlockItem;
import appeng.items.AEBaseItem;
import appeng.items.materials.MaterialItem;
import appeng.items.parts.PartItem;
import appeng.items.storage.StorageTier;

public class AMItems {

    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB,
            AppliedMekanistics.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AppliedMekanistics.ID);

    public static void initialize(IEventBus bus) {
        TABS.register(bus);
        ITEMS.register(bus);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(AMText.CREATIVE_TAB.formatted())
                    .icon(() -> new ItemStack(AMItems.CHEMICAL_CELL_64K.get()))
                    .displayItems((params, output) -> {
                        for (var entry : ITEMS.getEntries()) {
                            var item = entry.get();

                            // For block items, the block controls the creative tab
                            if (item instanceof AEBaseBlockItem baseItem
                                    && baseItem.getBlock() instanceof AEBaseBlock baseBlock) {
                                baseBlock.addToMainCreativeTab(params, output);
                            } else if (item instanceof AEBaseItem baseItem) {
                                baseItem.addToMainCreativeTab(params, output);
                            } else {
                                output.accept(item);
                            }
                        }
                    })
                    .build());

    public static final DeferredItem<Item> CHEMICAL_CELL_HOUSING = ITEMS.registerItem("chemical_cell_housing",
            MaterialItem::new);

    public static final DeferredItem<Item> CHEMICAL_CELL_1K = registerCell("chemical_storage_cell_1k",
            StorageTier.SIZE_1K);
    public static final DeferredItem<Item> CHEMICAL_CELL_4K = registerCell("chemical_storage_cell_4k",
            StorageTier.SIZE_4K);
    public static final DeferredItem<Item> CHEMICAL_CELL_16K = registerCell("chemical_storage_cell_16k",
            StorageTier.SIZE_16K);
    public static final DeferredItem<Item> CHEMICAL_CELL_64K = registerCell("chemical_storage_cell_64k",
            StorageTier.SIZE_64K);
    public static final DeferredItem<Item> CHEMICAL_CELL_256K = registerCell("chemical_storage_cell_256k",
            StorageTier.SIZE_256K);

    public static final DeferredItem<Item> PORTABLE_CHEMICAL_CELL_1K = registerPortableCell(
            "portable_chemical_cell_1k", StorageTier.SIZE_1K);
    public static final DeferredItem<Item> PORTABLE_CHEMICAL_CELL_4K = registerPortableCell(
            "portable_chemical_cell_4k", StorageTier.SIZE_4K);
    public static final DeferredItem<Item> PORTABLE_CHEMICAL_CELL_16K = registerPortableCell(
            "portable_chemical_cell_16k", StorageTier.SIZE_16K);
    public static final DeferredItem<Item> PORTABLE_CHEMICAL_CELL_64K = registerPortableCell(
            "portable_chemical_cell_64k", StorageTier.SIZE_64K);
    public static final DeferredItem<Item> PORTABLE_CHEMICAL_CELL_256K = registerPortableCell(
            "portable_chemical_cell_256k", StorageTier.SIZE_256K);

    public static final DeferredItem<PartItem<ChemicalP2PTunnelPart>> CHEMICAL_P2P_TUNNEL = ITEMS.registerItem(
            "chemical_p2p_tunnel",
            properties -> new PartItem<>(properties, ChemicalP2PTunnelPart.class, ChemicalP2PTunnelPart::new));

    public static final DeferredItem<AEBaseBlockItem> MEKANISTIC_PATTERN_PROVIDER = ITEMS.registerItem(
            "mekanistic_pattern_provider",
            properties -> new AEBaseBlockItem(AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get(),
                    properties.useBlockDescriptionPrefix()));

    public static final DeferredItem<PartItem<MekanisticPatternProviderPart>> MEKANISTIC_PATTERN_PROVIDER_PART = ITEMS
            .registerItem("cable_mekanistic_pattern_provider", properties -> new PartItem<>(
                    properties.overrideDescription("block.appmek.mekanistic_pattern_provider"),
                    MekanisticPatternProviderPart.class, MekanisticPatternProviderPart::new));

    private static DeferredItem<Item> registerCell(String name, StorageTier tier) {
        return ITEMS.registerItem(name, properties -> new ChemicalStorageCell(properties.stacksTo(1), tier));
    }

    private static DeferredItem<Item> registerPortableCell(String name, StorageTier tier) {
        return ITEMS.registerItem(name, properties -> new ChemicalPortableCellItem(18,
                AMMenus.PORTABLE_CHEMICAL_CELL_TYPE, tier, properties.stacksTo(1), 0x80caff));
    }

    public static DeferredItem<Item> get(Tier tier) {
        return switch (tier) {
            case _1K -> CHEMICAL_CELL_1K;
            case _4K -> CHEMICAL_CELL_4K;
            case _16K -> CHEMICAL_CELL_16K;
            case _64K -> CHEMICAL_CELL_64K;
            case _256K -> CHEMICAL_CELL_256K;
        };
    }

    public static DeferredItem<Item> getPortableCell(Tier tier) {
        return switch (tier) {
            case _1K -> PORTABLE_CHEMICAL_CELL_1K;
            case _4K -> PORTABLE_CHEMICAL_CELL_4K;
            case _16K -> PORTABLE_CHEMICAL_CELL_16K;
            case _64K -> PORTABLE_CHEMICAL_CELL_64K;
            case _256K -> PORTABLE_CHEMICAL_CELL_256K;
        };
    }

    public enum Tier {
        _1K,
        _4K,
        _16K,
        _64K,
        _256K
    }
}
