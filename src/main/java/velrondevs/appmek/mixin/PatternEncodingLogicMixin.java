package velrondevs.appmek.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import velrondevs.appmek.AMComponents;
import velrondevs.appmek.pattern.PatternFaces;
import velrondevs.appmek.pattern.terminal.PatternFacesLogic;
import velrondevs.appmek.pattern.terminal.PatternFacesTerminal;

import appeng.parts.encoding.EncodingMode;
import appeng.parts.encoding.PatternEncodingLogic;
import appeng.util.ConfigInventory;

/**
 * Stores, in the Pattern Encoding Terminal itself, the face chosen for each input slot and whether the "Mekanistic"
 * tab is active. Both are saved with the terminal and restored when an encoded pattern is loaded back.
 */
@Mixin(PatternEncodingLogic.class)
public abstract class PatternEncodingLogicMixin implements PatternFacesLogic {

    @Shadow
    @Final
    private ConfigInventory encodedInputInv;

    @Shadow
    public abstract EncodingMode getMode();

    @Shadow
    public abstract void saveChanges();

    @Unique
    private final int[] appmek$faces = PatternFacesTerminal.emptyFaces();
    @Unique
    private boolean appmek$mekanistic;
    @Unique
    private boolean appmek$wasMekanistic;

    @Override
    public int appmek$getFace(int slot) {
        return PatternFacesTerminal.isValidSlot(slot) ? appmek$faces[slot] : PatternFaces.NONE;
    }

    @Override
    public void appmek$setFace(int slot, int face) {
        if (PatternFacesTerminal.isValidSlot(slot) && PatternFacesTerminal.isValidFace(face)) {
            appmek$faces[slot] = face;
            saveChanges();
        }
    }

    @Override
    public boolean appmek$isMekanistic() {
        return appmek$mekanistic;
    }

    @Override
    public void appmek$setMekanistic(boolean mekanistic) {
        appmek$mekanistic = mekanistic;
        saveChanges();
    }

    @Override
    public String appmek$packFaces() {
        return PatternFacesTerminal.pack(appmek$faces);
    }

    /**
     * Any explicit mode change (the Crafting/Processing/... tabs) leaves the "Mekanistic" tab.
     */
    @Inject(method = "setMode", at = @At("HEAD"))
    private void appmek$leaveMekanistic(EncodingMode mode, CallbackInfo ci) {
        appmek$mekanistic = false;
    }

    /**
     * A slot whose input is removed forgets its face.
     */
    @Inject(method = "onEncodedInputChanged", at = @At("HEAD"))
    private void appmek$pruneFaces(CallbackInfo ci) {
        for (int slot = 0; slot < appmek$faces.length; slot++) {
            if (appmek$faces[slot] != PatternFaces.NONE && encodedInputInv.getStack(slot) == null) {
                appmek$faces[slot] = PatternFaces.NONE;
            }
        }
    }

    @Inject(method = "loadEncodedPattern", at = @At("HEAD"))
    private void appmek$rememberMekanistic(ItemStack pattern, CallbackInfo ci) {
        appmek$wasMekanistic = appmek$mekanistic;
    }

    /**
     * Loading an encoded pattern restores its faces; a pattern with faces opens the "Mekanistic" tab.
     */
    @Inject(method = "loadEncodedPattern", at = @At("RETURN"))
    private void appmek$loadFaces(ItemStack pattern, CallbackInfo ci) {
        if (pattern.isEmpty()) {
            return;
        }

        java.util.Arrays.fill(appmek$faces, PatternFaces.NONE);
        var stored = pattern.get(AMComponents.PATTERN_FACES.get());
        if (getMode() == EncodingMode.PROCESSING) {
            var hasFaces = stored != null && !stored.isEmpty();
            if (hasFaces) {
                for (int slot = 0; slot < appmek$faces.length; slot++) {
                    var face = stored.faces().size() > slot ? stored.faces().get(slot) : PatternFaces.NONE;
                    appmek$faces[slot] = PatternFacesTerminal.isValidFace(face) ? face : PatternFaces.NONE;
                }
            }
            appmek$mekanistic = hasFaces || appmek$wasMekanistic;
        } else {
            appmek$mekanistic = false;
        }
        saveChanges();
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void appmek$read(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        java.util.Arrays.fill(appmek$faces, PatternFaces.NONE);
        if (data.contains("appmekFaces")) {
            var stored = data.getIntArray("appmekFaces");
            for (int slot = 0; slot < appmek$faces.length && slot < stored.length; slot++) {
                appmek$faces[slot] = PatternFacesTerminal.isValidFace(stored[slot]) ? stored[slot]
                        : PatternFaces.NONE;
            }
        }
        appmek$mekanistic = data.getBoolean("appmekMekanistic") && getMode() == EncodingMode.PROCESSING;
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void appmek$write(CompoundTag output, HolderLookup.Provider registries, CallbackInfo ci) {
        output.putIntArray("appmekFaces", appmek$faces.clone());
        output.putBoolean("appmekMekanistic", appmek$mekanistic);
    }
}
