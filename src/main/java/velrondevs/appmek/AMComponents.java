package velrondevs.appmek;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import velrondevs.appmek.pattern.PatternFaces;

public class AMComponents {

    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, AppliedMekanistics.ID);

    public static void initialize(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    /**
     * Input faces of a processing pattern, written by the Pattern Encoding Terminal and read by the Mekanistic
     * Pattern Provider.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PatternFaces>> PATTERN_FACES = COMPONENTS
            .registerComponentType("pattern_faces", builder -> builder
                    .persistent(PatternFaces.CODEC)
                    .networkSynchronized(PatternFaces.STREAM_CODEC));
}
