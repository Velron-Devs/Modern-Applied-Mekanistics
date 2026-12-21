package velrondevs.appmek.data;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

import java.util.Optional;

import net.minecraft.client.color.item.Constant;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

import velrondevs.appmek.AMBlocks;
import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.api.orientation.BlockOrientation;
import appeng.api.util.AEColor;
import appeng.api.util.AEColorVariant;
import appeng.block.crafting.PatternProviderBlock;
import appeng.client.api.model.parts.StaticPartModel;
import appeng.client.model.StatusIndicatorPartModel;
import appeng.client.render.AEColorItemTintSource;
import appeng.core.AppEng;
import appeng.datagen.providers.models.ModelSubProvider;
import appeng.datagen.providers.models.PartModelOutput;

/**
 * Models of the Mekanistic Pattern Provider (block and cable part). They inherit the geometry of AE2's pattern provider
 * and only swap the textures.
 * <p>
 * Textures expected by the models (all under {@code assets/appmek/textures/}, same layout as AE2's pattern provider):
 * <ul>
 * <li>{@code block/mekanistic_pattern_provider.png}: all-sides block (push direction "all")</li>
 * <li>{@code block/mekanistic_pattern_provider_alternate.png}: bottom of the oriented block</li>
 * <li>{@code block/mekanistic_pattern_provider_alternate_front.png}: top (push face) of the oriented block</li>
 * <li>{@code block/mekanistic_pattern_provider_alternate_arrow.png}: four lateral sides of the oriented block</li>
 * <li>{@code part/mekanistic_pattern_provider.png}: front of the cable part (and its item)</li>
 * <li>{@code part/mekanistic_pattern_provider_back.png}: back of the cable part</li>
 * <li>{@code part/mekanistic_pattern_provider_sides.png}: sides of the cable part</li>
 * </ul>
 * Set {@link #AE2_PLACEHOLDER_TEXTURES} to true to point the models at AE2's textures until the green ones exist.
 */
public class MekanisticProviderModelProvider extends ModelSubProvider {

    /** Use AE2's own textures instead of the {@code appmek} ones (temporary, for testing without textures). */
    private static final boolean AE2_PLACEHOLDER_TEXTURES = false;

    private static final TextureSlot SIDES = TextureSlot.create("sides");
    private static final TextureSlot SIDES_STATUS = TextureSlot.create("sidesStatus");
    private static final TextureSlot BACK = TextureSlot.create("back");
    private static final TextureSlot FRONT = TextureSlot.create("front");

    private static final ModelTemplate ORIENTED_BLOCK = new ModelTemplate(
            Optional.of(AppEng.makeId("block/pattern_provider_oriented")), Optional.empty(),
            TextureSlot.PARTICLE, TextureSlot.DOWN, TextureSlot.UP, TextureSlot.NORTH, TextureSlot.SOUTH,
            TextureSlot.EAST, TextureSlot.WEST);
    private static final ModelTemplate PART_MODEL = new ModelTemplate(
            Optional.of(AppEng.makeId("part/pattern_provider_base")), Optional.empty(),
            SIDES, SIDES_STATUS, TextureSlot.PARTICLE, BACK, FRONT);
    private static final ModelTemplate PART_ITEM_MODEL = new ModelTemplate(
            Optional.of(AppEng.makeId("item/cable_interface")), Optional.empty(),
            SIDES, BACK, FRONT, TextureSlot.PARTICLE);

    public MekanisticProviderModelProvider(BlockModelGenerators blockModels, ItemModelGenerators itemModels,
            PartModelOutput partModels) {
        super(blockModels, itemModels, partModels);
    }

    @Override
    protected void register() {
        block();
        part();
    }

    private void block() {
        var block = AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get();

        var normalModel = TexturedModel.CUBE
                .updateTexture(mapping -> mapping.put(TextureSlot.ALL, blockTexture("")))
                .create(block, modelOutput);

        var orientedModel = ORIENTED_BLOCK.create(
                ModelLocationUtils.getModelLocation(block, "_oriented"),
                new TextureMapping()
                        .put(TextureSlot.PARTICLE, blockTexture(""))
                        .put(TextureSlot.DOWN, blockTexture("_alternate"))
                        .put(TextureSlot.UP, blockTexture("_alternate_front"))
                        .put(TextureSlot.NORTH, blockTexture("_alternate_arrow"))
                        .put(TextureSlot.SOUTH, blockTexture("_alternate_arrow"))
                        .put(TextureSlot.EAST, blockTexture("_alternate_arrow"))
                        .put(TextureSlot.WEST, blockTexture("_alternate_arrow")),
                modelOutput);

        blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(PatternProviderBlock.PUSH_DIRECTION)
                        .generate(pushDirection -> {
                            var forward = pushDirection.getDirection();
                            if (forward == null) {
                                return plainVariant(normalModel);
                            }
                            var orientation = BlockOrientation.get(forward);
                            return plainVariant(orientedModel).with(applyRotation(
                                    // + 90 because the default model is oriented UP, while block orientation
                                    // assumes NORTH
                                    orientation.getAngleX() + 90,
                                    orientation.getAngleY()));
                        })));
        // The item uses the block model automatically (all-sides variant)
    }

    private void part() {
        var part = AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get();

        var itemModel = PART_ITEM_MODEL.create(ModelLocationUtils.getModelLocation(part), partTextures(false),
                modelOutput);
        var color = AEColor.TRANSPARENT;
        itemModels.itemModelOutput.accept(part, ItemModelUtils.tintedModel(
                itemModel,
                new Constant(-1),
                new AEColorItemTintSource(color, AEColorVariant.DARK),
                new AEColorItemTintSource(color, AEColorVariant.MEDIUM),
                new AEColorItemTintSource(color, AEColorVariant.BRIGHT),
                new AEColorItemTintSource(color, AEColorVariant.MEDIUM_BRIGHT)));

        var partModel = PART_MODEL.create(AppliedMekanistics.id("part/mekanistic_pattern_provider_base"),
                partTextures(true), modelOutput);
        partModels.composite(part,
                new StaticPartModel.Unbaked(partModel),
                new StatusIndicatorPartModel.Unbaked(
                        AppEng.makeId("part/interface_has_channel"),
                        AppEng.makeId("part/interface_on"),
                        AppEng.makeId("part/interface_off")));
    }

    private TextureMapping partTextures(boolean withStatus) {
        var mapping = new TextureMapping()
                .put(SIDES, partTexture("_sides"))
                .put(BACK, partTexture("_back"))
                .put(FRONT, partTexture(""))
                .put(TextureSlot.PARTICLE, partTexture(withStatus ? "_back" : ""));
        if (withStatus) {
            mapping.put(SIDES_STATUS, new Material(AppEng.makeId("part/monitor_sides_status")));
        }
        return mapping;
    }

    private static Material blockTexture(String suffix) {
        return new Material(AE2_PLACEHOLDER_TEXTURES
                ? AppEng.makeId("block/pattern_provider" + suffix)
                : AppliedMekanistics.id("block/mekanistic_pattern_provider" + suffix));
    }

    private static Material partTexture(String suffix) {
        return new Material(AE2_PLACEHOLDER_TEXTURES
                ? AppEng.makeId("part/pattern_provider" + suffix)
                : AppliedMekanistics.id("part/mekanistic_pattern_provider" + suffix));
    }
}
