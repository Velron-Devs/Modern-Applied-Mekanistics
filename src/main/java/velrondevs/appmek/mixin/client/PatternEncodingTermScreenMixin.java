package velrondevs.appmek.mixin.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import velrondevs.appmek.client.MekanisticTabButton;
import velrondevs.appmek.pattern.PatternFaces;
import velrondevs.appmek.pattern.terminal.PatternFacesMenu;
import velrondevs.appmek.pattern.terminal.PatternFacesTerminal;

import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.WidgetStyle;
import appeng.client.gui.widgets.TabButton;
import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.parts.encoding.EncodingMode;

/**
 * Client side of the "Mekanistic" tab of the Pattern Encoding Terminal: the extra tab, the face labels on the
 * processing input slots and the click that changes a slot's face. Registered in the "client" section of the mixin
 * config, so it is only applied on the physical client.
 */
@Mixin(PatternEncodingTermScreen.class)
public abstract class PatternEncodingTermScreenMixin<C extends PatternEncodingTermMenu> extends MEStorageScreen<C> {

    private static final String TAB_ID = "appmekMekanisticTab";

    @Unique
    private TabButton appmek$tab;

    // Never called: only needed so the mixin can extend MEStorageScreen.
    private PatternEncodingTermScreenMixin() {
        super(null, null, null, null);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void appmek$addTab(C menu, Inventory playerInventory, Component title, ScreenStyle style, CallbackInfo ci) {
        // Fifth tab, under the four AE2 mode tabs (same column and size)
        var widgetStyle = new WidgetStyle();
        widgetStyle.setLeft(173);
        widgetStyle.setBottom(90);
        widgetStyle.setWidth(22);
        widgetStyle.setHeight(22);
        ((ScreenStyleAccessor) style).appmek$getWidgets().put(TAB_ID, widgetStyle);

        appmek$tab = new MekanisticTabButton(appmek$tabTooltip(), btn -> appmek$facesMenu().appmek$requestMekanistic());
        widgets.add(TAB_ID, appmek$tab);
    }

    @Inject(method = "updateBeforeRender", at = @At("TAIL"))
    private void appmek$updateTab(CallbackInfo ci) {
        // The button only exists in processing mode; lit up while the faces are on
        appmek$tab.visible = menu.getMode() == EncodingMode.PROCESSING;
        appmek$tab.setSelected(appmek$isMekanistic());
    }

    @Unique
    private PatternFacesMenu appmek$facesMenu() {
        return (PatternFacesMenu) (Object) menu;
    }

    @Unique
    private boolean appmek$isMekanistic() {
        return menu.getMode() == EncodingMode.PROCESSING && appmek$facesMenu().appmek$isMekanistic();
    }

    /**
     * @return the index of the processing input the slot belongs to, or -1.
     */
    @Unique
    private int appmek$inputIndex(@Nullable Slot slot) {
        if (slot == null || !appmek$isMekanistic()) {
            return -1;
        }
        var inputs = menu.getProcessingInputSlots();
        for (int i = 0; i < inputs.length; i++) {
            if (inputs[i] == slot) {
                return i;
            }
        }
        return -1;
    }

    @Unique
    private static Component appmek$tabTooltip() {
        return Component.translatable("gui.appmek.mekanistic.tab");
    }

    @Unique
    private static Component appmek$faceName(int face) {
        return face == PatternFaces.NONE ? Component.translatable("gui.appmek.mekanistic.face.none")
                : Component.translatable("gui.appmek.mekanistic.face." + PatternFacesTerminal.direction(face).getName());
    }

    /**
     * With the Mekanistic tab active, clicking a filled input slot with an empty cursor changes its face (left click:
     * next face, right click: previous one) instead of clearing it.
     */
    @Override
    protected void slotClicked(@Nullable Slot slot, int slotIdx, int mouseButton, ClickType clickType) {
        var index = appmek$inputIndex(slot);
        if (index >= 0 && clickType == ClickType.PICKUP && (mouseButton == 0 || mouseButton == 1)
                && menu.getCarried().isEmpty() && slot.hasItem()) {
            var face = PatternFacesTerminal.cycle(appmek$facesMenu().appmek$getFace(index), mouseButton == 1);
            appmek$facesMenu().appmek$requestFace(index, face);
            return;
        }
        super.slotClicked(slot, slotIdx, mouseButton, clickType);
    }

    @Inject(method = "renderSlot", at = @At("TAIL"))
    private void appmek$drawFace(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
        var index = appmek$inputIndex(slot);
        if (index < 0 || !slot.isActive() || !slot.hasItem()) {
            return;
        }

        var face = appmek$facesMenu().appmek$getFace(index);
        var label = face == PatternFaces.NONE ? "-" : appmek$faceLetter(face);
        int background = face == PatternFaces.NONE ? 0xCC555555 : 0xE0236B00;
        int border = face == PatternFaces.NONE ? 0xFF8B8B8B : 0xFF7CE30B;

        int x = slot.x;
        int y = slot.y;
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 300);
        guiGraphics.fill(x, y, x + 8, y + 9, border);
        guiGraphics.fill(x + 1, y + 1, x + 7, y + 8, background);
        guiGraphics.drawString(font, label, x + 1 + (6 - font.width(label)) / 2, y + 1, 0xFFFFFFFF, false);
        guiGraphics.pose().popPose();
    }

    @Unique
    private static String appmek$faceLetter(int face) {
        return switch (PatternFacesTerminal.direction(face)) {
            case DOWN -> "D";
            case UP -> "U";
            case NORTH -> "N";
            case SOUTH -> "S";
            case WEST -> "W";
            case EAST -> "E";
        };
    }

    @Inject(method = "getTooltipFromContainerItem", at = @At("RETURN"), cancellable = true)
    private void appmek$faceTooltip(ItemStack stack, CallbackInfoReturnable<List<Component>> cir) {
        var index = appmek$inputIndex(hoveredSlot);
        if (index < 0 || !hoveredSlot.hasItem()) {
            return;
        }

        var lines = new ArrayList<>(cir.getReturnValue());
        var face = appmek$facesMenu().appmek$getFace(index);
        lines.add(Component.translatable("gui.appmek.mekanistic.face", appmek$faceName(face))
                .withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable("gui.appmek.mekanistic.face.hint").withStyle(ChatFormatting.DARK_GRAY));
        cir.setReturnValue(lines);
    }
}
