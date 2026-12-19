package velrondevs.appmek.integration.jei;

import net.minecraft.resources.Identifier;

import velrondevs.appmek.AppliedMekanistics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;

import appeng.client.api.integrations.jei.IngredientConverters;

@JeiPlugin
public class AMJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(AppliedMekanistics.ID, "jei_plugin");
    }

    public AMJeiPlugin() {
        IngredientConverters.register(new ChemicalIngredientConverter());
    }
}
