package com.silverknight;

import dev.emi.trinkets.api.TrinketInventory;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;

/** Server side of the two inventory boxes: put gear on, or take it off. */
public final class GearBoxes {
    public static TrinketInventory slot(PlayerEntity player, int box) {
        var component = TrinketsApi.getTrinketComponent(player);
        if (component.isEmpty()) return null;
        var group = component.get().getInventory().get(box == 0 ? "legs" : "chest");
        return group == null ? null : group.get(box == 0 ? "belt" : "back");
    }

    private static boolean fits(ItemStack stack, int box) {
        if (box == 0) return stack.isOf(Weapons.SWORD_BELT) || stack.isOf(SilverKnight.BELT);
        return stack.isOf(Weapons.GUN_SLING);
    }

    static void click(PlayerEntity player, int box) {
        if (box < 0 || box > 1 || player.isSpectator()) return;
        TrinketInventory slot = slot(player, box);
        if (slot == null) return;
        ScreenHandler handler = player.currentScreenHandler;
        ItemStack cursor = handler.getCursorStack();
        ItemStack worn = slot.getStack(0);

        if (!cursor.isEmpty()) {
            // swap with what is on the mouse pointer
            if (!fits(cursor, box) || cursor.getCount() != 1) return;
            slot.setStack(0, cursor);
            handler.setCursorStack(worn);
        } else if (!worn.isEmpty()) {
            slot.setStack(0, ItemStack.EMPTY);
            player.getInventory().offerOrDrop(worn);
        } else {
            for (int i = 0; i < player.getInventory().main.size(); i++) {
                ItemStack stack = player.getInventory().main.get(i);
                if (fits(stack, box)) {
                    slot.setStack(0, stack.copyWithCount(1));
                    stack.decrement(1);
                    break;
                }
            }
        }
        slot.markDirty();
        handler.sendContentUpdates();
        player.playerScreenHandler.sendContentUpdates();
    }

    private GearBoxes() {
    }
}
