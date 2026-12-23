package velrondevs.appmek.pattern.provider;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.api.parts.IPartItem;
import appeng.api.parts.IPartModel;
import appeng.items.parts.PartModels;
import appeng.core.AppEng;
import appeng.parts.PartModel;
import appeng.parts.crafting.PatternProviderPart;

public class MekanisticPatternProviderPart extends PatternProviderPart implements MekanisticPatternProviderHost {

    public static final ResourceLocation MODEL_BASE = AppliedMekanistics.id("part/mekanistic_pattern_provider_base");

    @PartModels
    public static final PartModel MODELS_OFF = new PartModel(MODEL_BASE, AppEng.makeId("part/interface_off"));
    @PartModels
    public static final PartModel MODELS_ON = new PartModel(MODEL_BASE, AppEng.makeId("part/interface_on"));
    @PartModels
    public static final PartModel MODELS_HAS_CHANNEL = new PartModel(MODEL_BASE,
            AppEng.makeId("part/interface_has_channel"));

    public MekanisticPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public IPartModel getStaticModels() {
        if (this.isActive() && this.isPowered()) {
            return MODELS_HAS_CHANNEL;
        } else if (this.isPowered()) {
            return MODELS_ON;
        } else {
            return MODELS_OFF;
        }
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get());
    }
}
