package velrondevs.appmek;

import net.minecraft.world.inventory.MenuType;

import appeng.api.implementations.menuobjects.IPortableTerminal;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.me.common.MEStorageMenu;

public class AMMenus {

    public static final MenuType<MEStorageMenu> PORTABLE_CHEMICAL_CELL_TYPE = MenuTypeBuilder
            .<MEStorageMenu, IPortableTerminal>create(MEStorageMenu::new, IPortableTerminal.class)
            .build(AppliedMekanistics.id("portable_chemical_cell"));

    private AMMenus() {
    }

    public static void initialize() {
    }
}
