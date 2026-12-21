package velrondevs.appmek.client;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import appeng.client.gui.widgets.TabButton;
import appeng.util.Icon;

/**
 * "Mekanistic" tab of the Pattern Encoding Terminal. It is drawn like the vanilla AE2 mode tabs, with a radiation
 * symbol (drawn by code, in radiation green) as its icon.
 */
public class MekanisticTabButton extends TabButton {

    private static final int SIZE = 14;
    private static final int GREEN = 0xFF7CE30B;
    private static final int GREEN_DARK = 0xFF3F7A04;
    private static final int BLACK = 0xFF1B2A06;

    /** Pixel colors of the symbol (0 = transparent), computed once. */
    private static final int[] PIXELS = createSymbol();

    public MekanisticTabButton(Component tooltip, OnPress onPress) {
        super((Icon) null, tooltip, onPress);
        setStyle(Style.HORIZONTAL);
    }

    @Override
    public List<Component> getTooltipMessage() {
        return List.of(getMessage(),
                Component.translatable("gui.appmek.mekanistic.tab.hint").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partial) {
        super.extractContents(guiGraphics, mouseX, mouseY, partial);
        if (!this.visible) {
            return;
        }

        int originX = getX() + 4;
        int originY = getY() + 3;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                var color = PIXELS[y * SIZE + x];
                if (color != 0) {
                    guiGraphics.fill(originX + x, originY + y, originX + x + 1, originY + y + 1, color);
                }
            }
        }
    }

    /**
     * Radiation symbol: a disc with three blades (120 degrees apart) around a central dot.
     */
    private static int[] createSymbol() {
        var pixels = new int[SIZE * SIZE];
        double center = (SIZE - 1) / 2.0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                double dx = x - center;
                double dy = y - center;
                double radius = Math.sqrt(dx * dx + dy * dy);
                int color = 0;
                if (radius <= 6.6) {
                    if (radius > 5.6) {
                        color = BLACK;
                    } else if (radius <= 1.5) {
                        color = BLACK;
                    } else if (radius <= 2.4) {
                        color = GREEN;
                    } else {
                        // angle measured from the top; blades are the 60 degree wedges centered at 0, 120, 240
                        double angle = Math.toDegrees(Math.atan2(dx, -dy));
                        double wedge = ((angle % 120) + 120) % 120;
                        boolean blade = wedge < 30 || wedge > 90;
                        color = blade ? BLACK : GREEN;
                        if (!blade && radius > 4.6) {
                            color = GREEN_DARK;
                        }
                    }
                }
                pixels[y * SIZE + x] = color;
            }
        }
        return pixels;
    }
}
