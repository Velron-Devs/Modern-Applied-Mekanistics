package velrondevs.appmek.pattern.provider;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.MEStorage;
import appeng.helpers.patternprovider.PatternProviderTarget;
import appeng.me.storage.CompositeStorage;
import appeng.parts.automation.StackWorldBehaviors;

/**
 * Equivalent of AE2's package-private {@code PatternProviderTargetCache}, but for an arbitrary face of the machine
 * instead of the face that looks at the provider. Lets the Mekanistic Pattern Provider query the capabilities of a
 * machine through the face that its side configuration actually exposes.
 */
public class FaceTargetCache {
    private final BlockCapabilityCache<MEStorage, Direction> cache;
    private final IActionSource src;
    private final Map<AEKeyType, ExternalStorageStrategy> strategies;

    public FaceTargetCache(ServerLevel level, BlockPos machinePos, Direction face, IActionSource src) {
        this.cache = BlockCapabilityCache.create(AECapabilities.ME_STORAGE, level, machinePos, face);
        this.src = src;
        this.strategies = StackWorldBehaviors.createExternalStorageStrategies(level, machinePos, face);
    }

    @Nullable
    public PatternProviderTarget find() {
        // AE2's own capability first: allows any storage channel
        var meStorage = cache.getCapability();
        if (meStorage != null) {
            return wrap(meStorage);
        }

        // otherwise fall back to the platform capabilities (items, fluids, chemicals...)
        var externalStorages = new IdentityHashMap<AEKeyType, MEStorage>(2);
        for (var entry : strategies.entrySet()) {
            var wrapper = entry.getValue().createWrapper(false, () -> {
            });
            if (wrapper != null) {
                externalStorages.put(entry.getKey(), wrapper);
            }
        }

        if (!externalStorages.isEmpty()) {
            return wrap(new CompositeStorage(externalStorages));
        }

        return null;
    }

    private PatternProviderTarget wrap(MEStorage storage) {
        return new PatternProviderTarget() {
            @Override
            public long insert(AEKey what, long amount, Actionable type) {
                return storage.insert(what, amount, type, src);
            }

            @Override
            public boolean containsPatternInput(Set<AEKey> patternInputs) {
                for (var stack : storage.getAvailableStacks()) {
                    if (patternInputs.contains(stack.getKey().dropSecondary())) {
                        return true;
                    }
                }
                return false;
            }
        };
    }
}
