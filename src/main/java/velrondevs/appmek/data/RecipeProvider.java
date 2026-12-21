package velrondevs.appmek.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;

import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.game.StorageCellUpgradeRecipe;

public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider {

    public RecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.MISC, AMItems.CHEMICAL_CELL_HOUSING.get())
                .pattern("QRQ")
                .pattern("R R")
                .pattern("OOO")
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('O', ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/osmium")))
                .unlockedBy("has_dusts/redstone", has(Tags.Items.DUSTS_REDSTONE))
                .save(output, key(AppliedMekanistics.id("chemical_cell_housing")));

        var housing = AMItems.CHEMICAL_CELL_HOUSING.get();

        for (var tier : AMItems.Tier.values()) {
            var cellComponent = switch (tier) {
                case _1K -> AEItems.CELL_COMPONENT_1K;
                case _4K -> AEItems.CELL_COMPONENT_4K;
                case _16K -> AEItems.CELL_COMPONENT_16K;
                case _64K -> AEItems.CELL_COMPONENT_64K;
                case _256K -> AEItems.CELL_COMPONENT_256K;
            };

            var tierName = tier.toString().toLowerCase(Locale.ROOT);

            shapeless(RecipeCategory.MISC, AMItems.get(tier).get())
                    .requires(housing)
                    .requires(cellComponent)
                    .unlockedBy("has_cell_component" + tierName, has(cellComponent))
                    .unlockedBy("has_chemical_housing", has(housing))
                    .save(output);
            shapeless(RecipeCategory.MISC, AMItems.getPortableCell(tier).get())
                    .requires(AEBlocks.ME_CHEST)
                    .requires(cellComponent)
                    .requires(AEBlocks.ENERGY_CELL)
                    .requires(housing)
                    .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(housing).getPath(), has(housing))
                    .unlockedBy("has_energy_cell", has(AEBlocks.ENERGY_CELL))
                    .save(output);
        }

        mekanisticPatternProvider();

        // Copied from ae2 UpgradeRecipes.java
        storageCellUpgradeRecipes(
                List.of(
                        new CellUpgradeTier("1k", AMItems.CHEMICAL_CELL_1K, AEItems.CELL_COMPONENT_1K),
                        new CellUpgradeTier("4k", AMItems.CHEMICAL_CELL_4K, AEItems.CELL_COMPONENT_4K),
                        new CellUpgradeTier("16k", AMItems.CHEMICAL_CELL_16K, AEItems.CELL_COMPONENT_16K),
                        new CellUpgradeTier("64k", AMItems.CHEMICAL_CELL_64K, AEItems.CELL_COMPONENT_64K),
                        new CellUpgradeTier("256k", AMItems.CHEMICAL_CELL_256K, AEItems.CELL_COMPONENT_256K)),
                List.of(AMItems.CHEMICAL_CELL_HOUSING));
        storageCellUpgradeRecipes(
                List.of(
                        new CellUpgradeTier("1k", AMItems.PORTABLE_CHEMICAL_CELL_1K, AEItems.CELL_COMPONENT_1K),
                        new CellUpgradeTier("4k", AMItems.PORTABLE_CHEMICAL_CELL_4K, AEItems.CELL_COMPONENT_4K),
                        new CellUpgradeTier("16k", AMItems.PORTABLE_CHEMICAL_CELL_16K, AEItems.CELL_COMPONENT_16K),
                        new CellUpgradeTier("64k", AMItems.PORTABLE_CHEMICAL_CELL_64K, AEItems.CELL_COMPONENT_64K),
                        new CellUpgradeTier("256k", AMItems.PORTABLE_CHEMICAL_CELL_256K, AEItems.CELL_COMPONENT_256K)),
                List.of(AEBlocks.ME_CHEST, AEBlocks.ENERGY_CELL, AMItems.CHEMICAL_CELL_HOUSING));
    }

    /**
     * Mekanism's steel casing is the shell of every Mekanism machine, so it is what turns an AE2 pattern provider into
     * one that knows how to talk to them. Block and cable part are interchangeable, like AE2's.
     */
    private void mekanisticPatternProvider() {
        var steelCasing = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mekanism", "steel_casing"));

        shapeless(RecipeCategory.MISC, AMItems.MEKANISTIC_PATTERN_PROVIDER.get())
                .requires(AEBlocks.PATTERN_PROVIDER)
                .requires(steelCasing)
                .unlockedBy("has_pattern_provider", has(AEBlocks.PATTERN_PROVIDER))
                .save(output, key(AppliedMekanistics.id("mekanistic_pattern_provider")));
        shapeless(RecipeCategory.MISC, AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get())
                .requires(AEParts.PATTERN_PROVIDER)
                .requires(steelCasing)
                .unlockedBy("has_cable_pattern_provider", has(AEParts.PATTERN_PROVIDER))
                .save(output, key(AppliedMekanistics.id("cable_mekanistic_pattern_provider")));
        shapeless(RecipeCategory.MISC, AMItems.MEKANISTIC_PATTERN_PROVIDER.get())
                .requires(AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get())
                .unlockedBy("has_cable_mekanistic_pattern_provider", has(AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get()))
                .save(output, key(AppliedMekanistics.id("mekanistic_pattern_provider_from_part")));
        shapeless(RecipeCategory.MISC, AMItems.MEKANISTIC_PATTERN_PROVIDER_PART.get())
                .requires(AMItems.MEKANISTIC_PATTERN_PROVIDER.get())
                .unlockedBy("has_mekanistic_pattern_provider", has(AMItems.MEKANISTIC_PATTERN_PROVIDER.get()))
                .save(output, key(AppliedMekanistics.id("cable_mekanistic_pattern_provider_from_block")));
    }

    private void storageCellUpgradeRecipes(List<CellUpgradeTier> tiers, List<ItemLike> additionalDisassemblyItems) {
        for (int i = 0; i < tiers.size(); i++) {
            var fromTier = tiers.get(i);
            var inputCell = fromTier.cell().asItem();
            var inputId = fromTier.cell().getId();
            var resultComponent = fromTier.component().asItem();

            cellDisassembly(additionalDisassemblyItems, fromTier);

            // Allow a direct upgrade to any higher tier
            for (int j = i + 1; j < tiers.size(); j++) {
                var toTier = tiers.get(j);
                var resultCell = toTier.cell().asItem();
                var inputComponent = toTier.component().asItem();

                var recipeId = inputId.withPath(path -> "upgrade/" + path + "_to_" + toTier.suffix);

                output.accept(
                        key(recipeId),
                        new StorageCellUpgradeRecipe(
                                inputCell, inputComponent,
                                resultCell, resultComponent),
                        null);
            }
        }
    }

    private void cellDisassembly(List<ItemLike> additionalReturn, CellUpgradeTier tier) {
        List<ItemStackTemplate> results = new ArrayList<>();
        for (var itemLike : additionalReturn) {
            results.add(new ItemStackTemplate(itemLike.asItem()));
        }
        results.add(new ItemStackTemplate(tier.component.asItem()));

        output.accept(
                key(tier.cell.getId().withPrefix("cell_upgrade/")),
                new StorageCellDisassemblyRecipe(
                        tier.cell.asItem(),
                        results),
                null);
    }

    private static ResourceKey<Recipe<?>> key(Identifier id) {
        return ResourceKey.create(Registries.RECIPE, id);
    }

    record CellUpgradeTier(String suffix, DeferredItem<Item> cell, ItemLike component) {
    }

    public static final class Runner extends net.minecraft.data.recipes.RecipeProvider.Runner {

        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected net.minecraft.data.recipes.RecipeProvider createRecipeProvider(HolderLookup.Provider registries,
                RecipeOutput output) {
            return new RecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Applied Mekanistics Recipes";
        }
    }
}
