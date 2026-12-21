package velrondevs.appmek.pattern.provider;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;

import appeng.api.stacks.AEKey;

/**
 * One input of a processing pattern together with the machine face it must be inserted through.
 *
 * @param face The face of the machine, or null to use the face that looks at the provider (default AE2 behavior).
 */
public record FacedInput(AEKey what, long amount, @Nullable Direction face) {
}
