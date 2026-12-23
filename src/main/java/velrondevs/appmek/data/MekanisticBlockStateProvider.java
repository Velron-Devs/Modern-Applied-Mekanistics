package velrondevs.appmek.data;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import velrondevs.appmek.AMBlocks;
import velrondevs.appmek.AppliedMekanistics;

import appeng.api.orientation.BlockOrientation;
import appeng.block.crafting.PatternProviderBlock;
import appeng.core.AppEng;

/**
 * Block model and block state of the Mekanistic Pattern Provider. They inherit the geometry of AE2's pattern provider
 * and only swap the textures.
 * <p>
 * Textures expected (all under {@code assets/appmek/textures/block/}):
 * <ul>
 * <li>{@code mekanistic_pattern_provider.png}: all-sides block (push direction "all")</li>
 * <li>{@code mekanistic_pattern_provider_alternate.png}: bottom of the oriented block</li>
 * <li>{@code mekanistic_pattern_provider_alternate_front.png}: top (push face) of the oriented block</li>
 * <li>{@code mekanistic_pattern_provider_alternate_arrow.png}: four lateral sides of the oriented block</li>
 * </ul>
 */
public class MekanisticBlockStateProvider extends BlockStateProvider {

    private static final ResourceLocation ORIENTED_PARENT = AppEng.makeId("block/pattern_provider_oriented");
    private static final ExistingFileHelper.ResourceType MODEL = new ExistingFileHelper.ResourceType(
            PackType.CLIENT_RESOURCES, ".json", "models");

    public MekanisticBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AppliedMekanistics.ID, existingFileHelper);

        existingFileHelper.trackGenerated(ORIENTED_PARENT, MODEL);
    }

    @Override
    protected void registerStatesAndModels() {
        var block = AMBlocks.MEKANISTIC_PATTERN_PROVIDER.get();

        var normal = models().cubeAll("mekanistic_pattern_provider", blockTexture(""));
        var oriented = models().withExistingParent("mekanistic_pattern_provider_oriented", ORIENTED_PARENT)
                .texture("particle", blockTexture(""))
                .texture("down", blockTexture("_alternate"))
                .texture("up", blockTexture("_alternate_front"))
                .texture("north", blockTexture("_alternate_arrow"))
                .texture("south", blockTexture("_alternate_arrow"))
                .texture("east", blockTexture("_alternate_arrow"))
                .texture("west", blockTexture("_alternate_arrow"));

        getVariantBuilder(block).forAllStates(state -> {
            var forward = state.getValue(PatternProviderBlock.PUSH_DIRECTION).getDirection();
            if (forward == null) {
                return ConfiguredModel.builder().modelFile(normal).build();
            }
            var orientation = BlockOrientation.get(forward);
            return ConfiguredModel.builder()
                    .modelFile(oriented)
                    // + 90 because the default model is oriented UP, while block orientation assumes NORTH
                    .rotationX(Math.floorMod(orientation.getAngleX() + 90, 360))
                    .rotationY(Math.floorMod(orientation.getAngleY(), 360))
                    .build();
        });
    }

    private static ResourceLocation blockTexture(String suffix) {
        return AppliedMekanistics.id("block/mekanistic_pattern_provider" + suffix);
    }
}
