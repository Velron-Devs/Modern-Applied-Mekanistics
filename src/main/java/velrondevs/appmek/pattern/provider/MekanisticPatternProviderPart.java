package velrondevs.appmek.pattern.provider;

import net.minecraft.world.item.ItemStack;

import velrondevs.appmek.AMItems;

import appeng.api.parts.IPartItem;
import appeng.parts.crafting.PatternProviderPart;

public class MekanisticPatternProviderPart extends PatternProviderPart implements MekanisticPatternProviderHost {

    public MekanisticPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get());
    }
}
