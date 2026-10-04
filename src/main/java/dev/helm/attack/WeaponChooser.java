package dev.helm.attack;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

import dev.helm.diag.Trace;
import dev.helm.inventory.InventorySlots;
import dev.helm.inventory.PlayerContainer;
import dev.helm.inventory.SlotSwapper;
import dev.helm.world.PlayerInventory;

public final class WeaponChooser {

    private static final int NONE = -1;

    private WeaponChooser() {
    }

    public static void holdBest(LocalPlayer player) {
        if (player == null || !holdingWeapon(player)) {
            pick(player);
        }
    }

    private static boolean holdingWeapon(LocalPlayer player) {
        return held(player).is(ItemTags.SWORDS) || held(player).is(ItemTags.AXES);
    }

    private static void pick(LocalPlayer player) {
        PlayerInventory inventory = new PlayerInventory(player);
        int sword = NONE;
        int axe = NONE;
        for (int slot = 0; slot < InventorySlots.CARRIED; slot++) {
            ItemStack stack = inventory.slot(slot);
            if (stack.is(ItemTags.SWORDS)) {
                sword = slot;
                break;
            }
            if (axe == NONE && stack.is(ItemTags.AXES)) {
                axe = slot;
            }
        }
        int chosen = sword != NONE ? sword : axe;
        if (chosen == NONE) {
            Trace.instance().pulse("attack-bare-handed", "attack",
                    "no sword or axe is carried, so hitting goes by what is in hand");
            return;
        }
        if (InventorySlots.onHotbar(chosen)) {
            inventory.selectSlot(chosen);
            return;
        }
        if (PlayerContainer.mayRearrange(player)
                && SlotSwapper.instance().move(chosen, InventorySlots.TOOL)) {
            inventory.selectSlot(InventorySlots.TOOL);
        }
    }

    private static ItemStack held(LocalPlayer player) {
        return player.getMainHandItem();
    }
}
