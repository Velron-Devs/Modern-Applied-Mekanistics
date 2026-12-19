package velrondevs.appmek.data;

import java.util.Optional;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.client.api.model.parts.StaticPartModel;
import appeng.client.item.PortableCellColorTintSource;
import appeng.client.item.StorageCellStateTintSource;
import appeng.client.model.P2PFrequencyPartModel;
import appeng.client.model.StatusIndicatorPartModel;
import appeng.core.AppEng;
import appeng.datagen.providers.models.ModelSubProvider;
import appeng.datagen.providers.models.PartModelOutput;

public class ItemModelProvider extends ModelSubProvider {

    private static final TextureSlot TYPE = TextureSlot.create("type");
    private static final TextureSlot LAYER3 = TextureSlot.create("layer3");
    private static final ModelTemplate FOUR_LAYERED_ITEM = ModelTemplates.createItem("generated", TextureSlot.LAYER0,
            TextureSlot.LAYER1, TextureSlot.LAYER2, LAYER3);
    private static final ModelTemplate P2P_TUNNEL_PART = new ModelTemplate(
            Optional.of(AppEng.makeId("part/p2p_tunnel_base")), Optional.empty(), TYPE);

    private static final Identifier P2P_TUNNEL_TEXTURE = AppliedMekanistics.id("part/p2p_tunnel_chemical");

    public ItemModelProvider(BlockModelGenerators blockModels, ItemModelGenerators itemModels,
            PartModelOutput partModels) {
        super(blockModels, itemModels, partModels);
    }

    @Override
    protected void register() {
        itemModels.generateFlatItem(AMItems.CHEMICAL_CELL_HOUSING.get(), ModelTemplates.FLAT_ITEM);

        for (var tier : AMItems.Tier.values()) {
            storageCell(AMItems.get(tier).get());
            portableCell(AMItems.getPortableCell(tier).get());
        }

        p2pTunnel();
    }

    private void storageCell(Item cell) {
        var model = itemModels.generateLayeredItem(
                cell,
                new Material(itemTexture(cell)),
                new Material(AppEng.makeId("item/storage_cell_led")));
        itemModels.itemModelOutput.accept(cell, ItemModelUtils.tintedModel(
                model,
                new Constant(-1),
                new StorageCellStateTintSource()));
    }

    private void portableCell(Item cell) {
        var model = FOUR_LAYERED_ITEM.create(
                cell,
                TextureMapping.layered(
                        new Material(AppliedMekanistics.id("item/portable_chemical_cell_housing")),
                        new Material(AppEng.makeId("item/portable_cell_led")),
                        new Material(AppEng.makeId("item/portable_cell_screen")))
                        .put(LAYER3, new Material(itemTexture(cell))),
                modelOutput);
        itemModels.itemModelOutput.accept(cell, ItemModelUtils.tintedModel(
                model,
                new Constant(-1),
                new StorageCellStateTintSource(),
                new PortableCellColorTintSource()));
    }

    private void p2pTunnel() {
        var tunnel = AMItems.CHEMICAL_P2P_TUNNEL.get();
        var textures = new TextureMapping().put(TYPE, new Material(P2P_TUNNEL_TEXTURE));

        var itemModel = ModelTemplates.createItem("ae2:p2p_tunnel_base", TYPE)
                .create(tunnel, textures, modelOutput);
        blockModels.registerSimpleItemModel(tunnel, itemModel);

        var partModel = P2P_TUNNEL_PART.create(AppliedMekanistics.id("part/chemical_p2p_tunnel"), textures,
                modelOutput);
        partModels.composite(tunnel,
                new StaticPartModel.Unbaked(partModel),
                new P2PFrequencyPartModel.Unbaked(),
                new StatusIndicatorPartModel.Unbaked(
                        AppEng.makeId("part/p2p_tunnel_status_has_channel"),
                        AppEng.makeId("part/p2p_tunnel_status_on"),
                        AppEng.makeId("part/p2p_tunnel_status_off")));
    }

    private static Identifier itemTexture(Item item) {
        return AppliedMekanistics.id("item/" + BuiltInRegistries.ITEM.getKey(item).getPath());
    }
}
