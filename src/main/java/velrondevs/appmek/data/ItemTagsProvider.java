package velrondevs.appmek.data;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import velrondevs.appmek.AMItems;
import velrondevs.appmek.AppliedMekanistics;

import appeng.api.features.P2PTunnelAttunement;

public class ItemTagsProvider extends KeyTagProvider<Item> {

    public ItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ITEM, lookupProvider, AppliedMekanistics.ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var tanks = tag(P2PTunnelAttunement.getAttunementTag(AMItems.CHEMICAL_P2P_TUNNEL.get()));

        for (var tier : List.of("basic", "advanced", "elite", "ultimate", "creative")) {
            var tank = Identifier.fromNamespaceAndPath("mekanism", tier + "_chemical_tank");
            tanks.add(ResourceKey.create(Registries.ITEM, tank));
        }
    }
}
