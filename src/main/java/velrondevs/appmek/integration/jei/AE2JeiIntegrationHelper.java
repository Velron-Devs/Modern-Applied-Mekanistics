package velrondevs.appmek.integration.jei;

import tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverters;

public class AE2JeiIntegrationHelper {
    public static void register() {
        IngredientConverters.register(new ChemicalIngredientConverter());
    }
}
