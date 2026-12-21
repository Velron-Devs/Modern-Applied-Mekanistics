package velrondevs.appmek;

import java.util.function.Function;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import velrondevs.appmek.ae2.*;
import velrondevs.appmek.ae2.stack.MekanismExternalStorageStrategy;
import velrondevs.appmek.ae2.stack.MekanismStackExportStrategy;
import velrondevs.appmek.ae2.stack.MekanismStackImportStrategy;
import velrondevs.appmek.data.MekAE2DataGenerators;
import velrondevs.appmek.pattern.provider.MekanisticPatternProviderPart;
import velrondevs.appmek.qio.QioSupport;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.features.P2PTunnelAttunement;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.parts.automation.StackWorldBehaviors;

@Mod(AppliedMekanistics.ID)
public class AppliedMekanistics {

    public static final String ID = "appmek";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public AppliedMekanistics(IEventBus bus) {
        AMComponents.initialize(bus);
        AMBlocks.initialize(bus);
        AMItems.initialize(bus);
        AMMenus.initialize();

        bus.addListener(MekAE2DataGenerators::onGatherData);

        bus.addListener((RegisterEvent event) -> {
            if (!event.getRegistryKey().equals(AEKeyType.REGISTRY_KEY)) {
                return;
            }

            AEKeyTypes.register(MekanismKeyType.TYPE);
        });

        StackWorldBehaviors.registerImportStrategy(MekanismKeyType.TYPE, MekanismStackImportStrategy::new);
        StackWorldBehaviors.registerExportStrategy(MekanismKeyType.TYPE, MekanismStackExportStrategy::new);
        StackWorldBehaviors.registerExternalStorageStrategy(MekanismKeyType.TYPE, MekanismExternalStorageStrategy::new);

        ContainerItemStrategy.register(MekanismKeyType.TYPE, MekanismKey.class, new ChemicalContainerItemStrategy());
        GenericSlotCapacities.register(MekanismKeyType.TYPE, GenericSlotCapacities.getMap().get(AEKeyType.fluids()));

        bus.addListener(EventPriority.LOWEST, this::registerGenericAdapters);

        bus.addListener(QioSupport::onBlockEntityCapability);
        bus.addListener(this::registerPartCapabilities);
        bus.addListener(this::registerPatternProviderCapabilities);

        bus.addListener((FMLCommonSetupEvent event) -> {
            event.enqueueWork(this::initializeUpgrades);
            event.enqueueWork(this::initializeAttunement);
        });
    }

    private void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(MekCapabilities.CHEMICAL.block(), (part, context) -> part.getExposedApi(),
                ChemicalP2PTunnelPart.class);
        event.register(AECapabilities.GENERIC_INTERNAL_INV, (part, context) -> part.getLogic().getReturnInv(),
                MekanisticPatternProviderPart.class);
    }

    private void registerPatternProviderCapabilities(RegisterCapabilitiesEvent event) {
        // Same capabilities as AE2's pattern provider block entity
        event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV,
                AMBlocks.MEKANISTIC_PATTERN_PROVIDER_ENTITY.get(),
                (blockEntity, context) -> blockEntity.getLogic().getReturnInv());
    }

    private void registerGenericAdapters(RegisterCapabilitiesEvent event) {
        for (var block : BuiltInRegistries.BLOCK) {
            if (event.isBlockRegistered(AECapabilities.GENERIC_INTERNAL_INV, block)) {
                registerGenericInvAdapter(event, block, MekCapabilities.CHEMICAL.block(),
                        GenericStackChemicalStorage::new);
            }
        }
    }

    private void initializeUpgrades() {
        var storageCellGroup = GuiText.StorageCells.getTranslationKey();
        var portableStorageCellGroup = GuiText.PortableCells.getTranslationKey();

        for (var tier : AMItems.Tier.values()) {
            var cell = AMItems.get(tier);
            var portableCell = AMItems.getPortableCell(tier);

            Upgrades.add(AEItems.INVERTER_CARD, cell, 1, storageCellGroup);
            Upgrades.add(AEItems.EQUAL_DISTRIBUTION_CARD, cell, 1, storageCellGroup);
            Upgrades.add(AEItems.VOID_CARD, cell, 1, storageCellGroup);

            Upgrades.add(AEItems.INVERTER_CARD, portableCell, 1, portableStorageCellGroup);
            Upgrades.add(AEItems.ENERGY_CARD, portableCell, 2, portableStorageCellGroup);
        }
    }

    private void initializeAttunement() {
        P2PTunnelAttunement.registerAttunementTag(AMItems.CHEMICAL_P2P_TUNNEL);
    }

    private static <T> void registerGenericInvAdapter(RegisterCapabilitiesEvent event, Block block,
            BlockCapability<T, Direction> capability, Function<GenericInternalInventory, T> adapter) {
        event.registerBlock(capability, (level, pos, state, blockEntity, context) -> {
            var genericInv = level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, pos, state,
                    blockEntity, context);
            if (genericInv != null) {
                return adapter.apply(genericInv);
            }
            return null;
        }, block);
    }
}
