package velrondevs.appmek.data;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.core.AppEng;

public class ItemModelProvider extends net.neoforged.neoforge.client.model.generators.ItemModelProvider {

    private static final ResourceLocation P2P_TUNNEL_BASE_ITEM = AppEng.makeId("item/p2p_tunnel_base");
    private static final ResourceLocation P2P_TUNNEL_BASE_PART = AppEng.makeId("part/p2p/p2p_tunnel_base");
    private static final ResourceLocation STORAGE_CELL_LED = AppEng.makeId("item/storage_cell_led");
    private static final ResourceLocation PORTABLE_CELL_LED = AppEng.makeId("item/portable_cell_led");
    private static final ResourceLocation PORTABLE_CELL_FIELD = AppEng.makeId("item/portable_cell_screen");
    private static final ResourceLocation P2P_TUNNEL = AppliedMekanistics.id("part/p2p_tunnel_chemical");
    private static final ResourceLocation CABLE_INTERFACE_ITEM = AppEng.makeId("item/cable_interface");
    private static final ResourceLocation PATTERN_PROVIDER_PART_BASE = AppEng.makeId("part/pattern_provider_base");
    private static final ResourceLocation MONITOR_SIDES_STATUS = AppEng.makeId("part/monitor_sides_status");
    private static final ResourceLocation MEKANISTIC_BLOCK = AppliedMekanistics.id("block/mekanistic_pattern_provider");

    public ItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AppliedMekanistics.ID, existingFileHelper);

        existingFileHelper.trackGenerated(P2P_TUNNEL_BASE_ITEM, MODEL);
        existingFileHelper.trackGenerated(P2P_TUNNEL_BASE_PART, MODEL);
        existingFileHelper.trackGenerated(STORAGE_CELL_LED, TEXTURE);
        existingFileHelper.trackGenerated(PORTABLE_CELL_LED, TEXTURE);
        existingFileHelper.trackGenerated(PORTABLE_CELL_FIELD, TEXTURE);
        existingFileHelper.trackGenerated(CABLE_INTERFACE_ITEM, MODEL);
        existingFileHelper.trackGenerated(PATTERN_PROVIDER_PART_BASE, MODEL);
        existingFileHelper.trackGenerated(MONITOR_SIDES_STATUS, TEXTURE);
        existingFileHelper.trackGenerated(MEKANISTIC_BLOCK, MODEL);
    }

    @Override
    protected void registerModels() {
        var housing = AMItems.CHEMICAL_CELL_HOUSING;

        withExistingParent(housing.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", AppliedMekanistics.id("item/" + housing.getId().getPath()));

        for (var tier : AMItems.Tier.values()) {
            var cell = AMItems.get(tier);
            var portableCell = AMItems.getPortableCell(tier);
            cell(cell, "item/" + cell.getId().getPath());
            portableCell(portableCell, "item/" + portableCell.getId().getPath());
        }

        withExistingParent("item/chemical_p2p_tunnel", P2P_TUNNEL_BASE_ITEM)
                .texture("type", P2P_TUNNEL);
        withExistingParent("part/chemical_p2p_tunnel", P2P_TUNNEL_BASE_PART)
                .texture("type", P2P_TUNNEL);

        mekanisticPatternProvider();
    }

    private void mekanisticPatternProvider() {
        withExistingParent("item/mekanistic_pattern_provider", MEKANISTIC_BLOCK);

        withExistingParent("item/cable_mekanistic_pattern_provider", CABLE_INTERFACE_ITEM)
                .texture("back", AppliedMekanistics.id("part/mekanistic_pattern_provider_back"))
                .texture("front", AppliedMekanistics.id("part/mekanistic_pattern_provider"))
                .texture("particle", AppliedMekanistics.id("part/mekanistic_pattern_provider"))
                .texture("sides", AppliedMekanistics.id("part/mekanistic_pattern_provider_sides"));

        withExistingParent("part/mekanistic_pattern_provider_base", PATTERN_PROVIDER_PART_BASE)
                .texture("back", AppliedMekanistics.id("part/mekanistic_pattern_provider_back"))
                .texture("front", AppliedMekanistics.id("part/mekanistic_pattern_provider"))
                .texture("particle", AppliedMekanistics.id("part/mekanistic_pattern_provider_back"))
                .texture("sides", AppliedMekanistics.id("part/mekanistic_pattern_provider_sides"))
                .texture("sidesStatus", MONITOR_SIDES_STATUS);
    }

    private void cell(DeferredItem<?> cell, String background) {
        withExistingParent(cell.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", AppliedMekanistics.id(background))
                .texture("layer1", STORAGE_CELL_LED);
    }

    private void portableCell(DeferredItem<?> portable, String background) {
        withExistingParent(portable.getId().getPath(), mcLoc("item/generated"))
                .texture("layer0", AppliedMekanistics.id("item/portable_chemical_cell_housing"))
                .texture("layer1", PORTABLE_CELL_LED)
                .texture("layer2", PORTABLE_CELL_FIELD)
                .texture("layer3", AppliedMekanistics.id(background));
    }
}
