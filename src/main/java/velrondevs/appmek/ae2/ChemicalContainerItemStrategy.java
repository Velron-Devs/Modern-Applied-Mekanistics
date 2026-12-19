package velrondevs.appmek.ae2;

import org.jetbrains.annotations.Nullable;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import velrondevs.appmek.MekCapabilities;
import mekanism.api.Action;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;

public class ChemicalContainerItemStrategy implements ContainerItemStrategy<MekanismKey, ItemStack> {

    @Override
    @Nullable
    public GenericStack getContainedStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        var handler = stack.getCapability(MekCapabilities.CHEMICAL.item());

        if (handler != null) {
            var chemical = handler.extractChemical(Long.MAX_VALUE, Action.SIMULATE);
            var key = MekanismKey.of(chemical);

            if (key != null) {
                return new GenericStack(key, chemical.getAmount());
            }
        }

        return null;
    }

    @Override
    @Nullable
    public ItemStack findCarriedContext(Player player, AbstractContainerMenu menu) {
        var carried = menu.getCarried();

        if (carried.getCapability(MekCapabilities.CHEMICAL.item()) != null) {
            return carried;
        }

        return null;
    }

    @Override
    public @Nullable ItemStack findPlayerSlotContext(Player player, int slot) {
        var carried = player.getInventory().getItem(slot);

        if (carried.getCapability(MekCapabilities.CHEMICAL.item()) != null) {
            return carried;
        }

        return null;
    }

    @Override
    public long extract(ItemStack context, MekanismKey what, long amount, Actionable mode) {
        var handler = context.getCapability(MekCapabilities.CHEMICAL.item());

        if (handler == null) {
            return 0L;
        }

        return handler.extractChemical(what.withAmount(amount), Action.get(mode == Actionable.MODULATE))
                .getAmount();
    }

    @Override
    public long insert(ItemStack context, MekanismKey what, long amount, Actionable mode) {
        var handler = context.getCapability(MekCapabilities.CHEMICAL.item());

        if (handler == null) {
            return 0L;
        }

        return amount - handler.insertChemical(what.withAmount(amount), Action.get(mode == Actionable.MODULATE))
                .getAmount();
    }

    @Override
    public void playFillSound(Player player, MekanismKey what) {
        player.playSound(SoundEvents.BUCKET_FILL);
    }

    @Override
    public void playEmptySound(Player player, MekanismKey what) {
        player.playSound(SoundEvents.BUCKET_EMPTY);
    }

    @Override
    @Nullable
    public GenericStack getExtractableContent(ItemStack context) {
        return getContainedStack(context);
    }
}
