package vortx.red.skingrabber.screen.action.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import vortx.red.skingrabber.screen.action.SkinAction;
import vortx.red.skingrabber.screen.action.Availability;
import vortx.red.skingrabber.skin.GrabbedSkin;
import vortx.red.skingrabber.skin.PlayerHeads;

import java.util.Objects;
import java.util.Optional;

public final class GetHeadAction implements SkinAction {

    private static final Component LABEL = Component.translatable("skingrabber.action.get_head");
    private static final Component ADDED = Component.translatable("skingrabber.action.get_head.added");
    private static final Component CREATIVE_REQUIRED = Component.translatable("skingrabber.action.get_head.creative_required");
    private static final Component INVENTORY_FULL = Component.translatable("skingrabber.action.get_head.inventory_full");

    private static int toMenuSlot(int inventorySlot) {
        if (Inventory.isHotbarSlot(inventorySlot)) {
            return InventoryMenu.USE_ROW_SLOT_START + inventorySlot;
        }

        return inventorySlot;
    }

    @Override
    public Component getLabel() {
        return LABEL;
    }

    @Override
    public Availability checkAvailability(Minecraft minecraft, GrabbedSkin skin) {
        LocalPlayer player = minecraft.player;

        if (player == null || minecraft.gameMode == null || !player.hasInfiniteMaterials()) {
            return new Availability.Unavailable(CREATIVE_REQUIRED);
        }

        if (player.getInventory().getFreeSlot() == Inventory.NOT_FOUND_INDEX) {
            return new Availability.Unavailable(INVENTORY_FULL);
        }

        return Availability.AVAILABLE;
    }

    @Override
    public Optional<Component> perform(Minecraft minecraft, Screen screen, GrabbedSkin skin) {
        Inventory inventory = Objects.requireNonNull(minecraft.player).getInventory();
        int slot = inventory.getFreeSlot();
        ItemStack head = PlayerHeads.createHead(skin);
        inventory.setItem(slot, head);
        Objects.requireNonNull(minecraft.gameMode).handleCreativeModeItemAdd(head, toMenuSlot(slot));

        return Optional.of(ADDED);
    }

}
