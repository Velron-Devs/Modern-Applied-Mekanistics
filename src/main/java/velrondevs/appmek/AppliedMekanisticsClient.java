package velrondevs.appmek;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import velrondevs.appmek.ae2.AMChemicalStackRenderer;

import appeng.api.client.StorageCellModels;
import appeng.client.InitScreens;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.menu.me.common.MEStorageMenu;

@Mod(value = AppliedMekanistics.ID, dist = Dist.CLIENT)
public class AppliedMekanisticsClient {

    public AppliedMekanisticsClient(IEventBus bus) {
        bus.addListener(AppliedMekanisticsClient::registerScreens);
        bus.addListener(AppliedMekanisticsClient::registerCellModels);
        AMChemicalStackRenderer.initialize(bus);
    }

    @SuppressWarnings("RedundantTypeArguments")
    private static void registerScreens(RegisterMenuScreensEvent event) {
        InitScreens.<MEStorageMenu, MEStorageScreen<MEStorageMenu>>register(event,
                AMMenus.PORTABLE_CHEMICAL_CELL_TYPE, MEStorageScreen::new,
                "/screens/terminals/portable_chemical_cell.json");
    }

    private static void registerCellModels(InitializeClientRegistriesEvent event) {
        for (var tier : AMItems.Tier.values()) {
            var cell = AMItems.get(tier);
            var portable = AMItems.getPortableCell(tier);
            var model = AppliedMekanistics.id("block/drive/cells/" + cell.getId().getPath());

            StorageCellModels.registerModel(cell, model);
            StorageCellModels.registerModel(portable, model);
        }
    }
}
