package velrondevs.appmek.mixin;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import velrondevs.appmek.AMComponents;
import velrondevs.appmek.pattern.PatternFaces;
import velrondevs.appmek.pattern.terminal.PatternFacesLogic;
import velrondevs.appmek.pattern.terminal.PatternFacesMenu;
import velrondevs.appmek.pattern.terminal.PatternFacesTerminal;

import appeng.helpers.IPatternTerminalMenuHost;
import appeng.menu.guisync.GuiSync;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.parts.encoding.EncodingMode;
import appeng.parts.encoding.PatternEncodingLogic;
import appeng.util.ConfigInventory;

/**
 * Menu side of the "Mekanistic" tab of the Pattern Encoding Terminal: synchronizes the flag and the faces to the
 * client, handles the client actions and writes the faces into the encoded processing pattern.
 */
@Mixin(PatternEncodingTermMenu.class)
public abstract class PatternEncodingTermMenuMixin extends MEStorageMenu implements PatternFacesMenu {

    @Shadow
    @Final
    private PatternEncodingLogic encodingLogic;

    @Shadow
    @Final
    private ConfigInventory encodedInputsInv;

    @Shadow
    public EncodingMode mode;

    @Unique(silent = true)
    @GuiSync(PatternFacesTerminal.SYNC_FACES)
    public String appmek$facesSync = "";

    @Unique(silent = true)
    @GuiSync(PatternFacesTerminal.SYNC_MEKANISTIC)
    public boolean appmek$mekanisticSync;

    // Never called: only needed so the mixin can extend MEStorageMenu and use its protected methods.
    private PatternEncodingTermMenuMixin() {
        super(null, 0, null, null);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/MenuType;ILnet/minecraft/world/entity/player/Inventory;Lappeng/helpers/IPatternTerminalMenuHost;Z)V", at = @At("TAIL"))
    private void appmek$registerActions(MenuType<?> menuType, int id, Inventory ip, IPatternTerminalMenuHost host,
            boolean bindInventory, CallbackInfo ci) {
        registerClientAction(PatternFacesTerminal.ACTION_SET_MEKANISTIC, this::appmek$handleSetMekanistic);
        registerClientAction(PatternFacesTerminal.ACTION_SET_FACE, PatternFacesTerminal.FACE_CODEC,
                this::appmek$handleSetFace);
    }

    @Unique
    private PatternFacesLogic appmek$logic() {
        return (PatternFacesLogic) (Object) encodingLogic;
    }

    @Unique
    private void appmek$handleSetMekanistic() {
        // The button only exists in processing mode: it turns the per-input faces on and off
        if (encodingLogic.getMode() != EncodingMode.PROCESSING) {
            return;
        }
        appmek$logic().appmek$setMekanistic(!appmek$logic().appmek$isMekanistic());
    }

    @Unique
    private void appmek$handleSetFace(int packed) {
        var slot = PatternFacesTerminal.unpackSlot(packed);
        var face = PatternFacesTerminal.unpackFace(packed);
        if (encodingLogic.getMode() != EncodingMode.PROCESSING || !appmek$logic().appmek$isMekanistic()) {
            return;
        }
        if (!PatternFacesTerminal.isValidSlot(slot) || !PatternFacesTerminal.isValidFace(face)
                || slot >= encodedInputsInv.size() || encodedInputsInv.getStack(slot) == null) {
            return;
        }
        appmek$logic().appmek$setFace(slot, face);
    }

    @Inject(method = "broadcastChanges", at = @At("HEAD"))
    private void appmek$syncFaces(CallbackInfo ci) {
        if (isServerSide()) {
            appmek$facesSync = appmek$logic().appmek$packFaces();
            appmek$mekanisticSync = appmek$logic().appmek$isMekanistic();
        }
    }

    /**
     * Writes the faces into the processing pattern, only when the "Mekanistic" tab is active and a face is set.
     */
    @Inject(method = "encodeProcessingPattern", at = @At("RETURN"))
    private void appmek$writeFaces(CallbackInfoReturnable<ItemStack> cir) {
        var stack = cir.getReturnValue();
        if (stack == null || stack.isEmpty()) {
            return;
        }

        var component = AMComponents.PATTERN_FACES.get();
        stack.remove(component);
        if (!appmek$logic().appmek$isMekanistic()) {
            return;
        }

        var faces = new ArrayList<Integer>(encodedInputsInv.size());
        for (int slot = 0; slot < encodedInputsInv.size(); slot++) {
            faces.add(encodedInputsInv.getStack(slot) == null ? PatternFaces.NONE
                    : appmek$logic().appmek$getFace(slot));
        }
        var patternFaces = new PatternFaces(faces);
        if (!patternFaces.isEmpty()) {
            stack.set(component, patternFaces);
        }
    }

    @Override
    public boolean appmek$isMekanistic() {
        return appmek$mekanisticSync;
    }

    @Override
    public int appmek$getFace(int slot) {
        return PatternFacesTerminal.unpackChar(appmek$facesSync, slot);
    }

    @Override
    public void appmek$requestMekanistic() {
        if (isClientSide()) {
            sendClientAction(PatternFacesTerminal.ACTION_SET_MEKANISTIC);
        }
    }

    @Override
    public void appmek$requestFace(int slot, int face) {
        if (isClientSide() && PatternFacesTerminal.isValidSlot(slot) && PatternFacesTerminal.isValidFace(face)) {
            sendClientAction(PatternFacesTerminal.ACTION_SET_FACE, PatternFacesTerminal.pack(slot, face));
        }
    }
}
