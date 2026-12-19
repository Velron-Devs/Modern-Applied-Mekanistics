package velrondevs.appmek;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.IChemicalHandler;

public class MekCapabilities {

    private MekCapabilities() {
    }

    public static final CapSet<IChemicalHandler> CHEMICAL = new CapSet<>(id("chemical_handler"),
            IChemicalHandler.class);

    public record CapSet<T>(BlockCapability<T, @Nullable Direction> block, ItemCapability<T, @Nullable Void> item) {
        public CapSet(Identifier name, Class<T> handlerClass) {
            this(BlockCapability.createSided(name, handlerClass), ItemCapability.createVoid(name, handlerClass));
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MekanismAPI.MEKANISM_MODID, path);
    }
}
