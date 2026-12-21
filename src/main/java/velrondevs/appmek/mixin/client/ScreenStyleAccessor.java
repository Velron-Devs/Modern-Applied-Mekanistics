package velrondevs.appmek.mixin.client;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.WidgetStyle;

@Mixin(ScreenStyle.class)
public interface ScreenStyleAccessor {

    @Accessor("widgets")
    Map<String, WidgetStyle> appmek$getWidgets();
}
