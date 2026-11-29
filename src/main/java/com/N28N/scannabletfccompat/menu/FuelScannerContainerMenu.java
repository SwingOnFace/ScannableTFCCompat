package com.N28N.scannabletfccompat.menu;

import com.N28N.scannabletfccompat.inventory.FuelScannerContainer;
import com.N28N.scannabletfccompat.inventory.FuelScannerModules;
import com.N28N.scannabletfccompat.registry.ModMenus;
import li.cil.scannable.common.container.ScannerSlot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Same layout as Scannable's scanner menu, but with five active module slots
 * and the fuel slot on a third row below the module rows.
 */
public final class FuelScannerContainerMenu extends AbstractContainerMenu {
    public static final int FUEL_SLOT_X = 62;
    public static final int FUEL_SLOT_Y = 72;
    /** Index of the fuel slot in {@link #slots}. */
    public static final int FUEL_SLOT_INDEX = FuelScannerModules.ACTIVE_MODULE_COUNT + FuelScannerModules.INACTIVE_MODULE_COUNT;

    private static final int SLOT_SIZE = 18;
    private static final int MODULE_ROW_X = 62;
    private static final int ACTIVE_ROW_Y = 20;
    private static final int INACTIVE_ROW_Y = 46;
    private static final int INVENTORY_Y = 103;
    private static final int HOTBAR_Y = 161;

    public static FuelScannerContainerMenu create(final int windowId, final Inventory inventory, final RegistryFriendlyByteBuf buffer) {
        return new FuelScannerContainerMenu(windowId, inventory, buffer.readEnum(InteractionHand.class));
    }

    private final Player player;
    private final InteractionHand hand;
    private final ItemStack stack;

    public FuelScannerContainerMenu(final int windowId, final Inventory inventory, final InteractionHand hand) {
        super(ModMenus.FUEL_SCANNER.get(), windowId);

        this.player = inventory.player;
        this.hand = hand;
        this.stack = player.getItemInHand(hand);

        final FuelScannerModules modules = new FuelScannerModules(stack);

        final Container activeModules = modules.getActiveModules();
        for (int slot = 0; slot < activeModules.getContainerSize(); ++slot) {
            addSlot(new ScannerSlot(activeModules, slot, MODULE_ROW_X + slot * SLOT_SIZE, ACTIVE_ROW_Y));
        }

        final Container inactiveModules = modules.getInactiveModules();
        for (int slot = 0; slot < inactiveModules.getContainerSize(); ++slot) {
            addSlot(new ScannerSlot(inactiveModules, slot, MODULE_ROW_X + slot * SLOT_SIZE, INACTIVE_ROW_Y));
        }

        addSlot(new ScannerSlot(new FuelScannerContainer(stack), 0, FUEL_SLOT_X, FUEL_SLOT_Y));

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlot(new ScannerSlot(inventory, col + row * 9 + 9, 8 + col * SLOT_SIZE, row * SLOT_SIZE + INVENTORY_Y));
            }
        }

        for (int slot = 0; slot < 9; ++slot) {
            addSlot(new ScannerSlot(inventory, slot, 8 + slot * SLOT_SIZE, HOTBAR_Y));
        }
    }

    public Player getPlayer() {
        return player;
    }

    public InteractionHand getHand() {
        return hand;
    }

    // --------------------------------------------------------------------- //
    // Container

    @Override
    public boolean stillValid(final Player player) {
        return player == this.player && ItemStack.matches(player.getItemInHand(hand), stack);
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        final Slot from = slots.get(index);
        final ItemStack stack = from.getItem().copy();
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        final boolean intoPlayerInventory = from.container != player.getInventory();
        final ItemStack fromStack = from.getItem();

        final int step;
        final int begin;
        if (intoPlayerInventory) {
            step = -1;
            begin = slots.size() - 1;
        } else {
            step = 1;
            begin = 0;
        }

        if (fromStack.getMaxStackSize() > 1) {
            for (int i = begin; i >= 0 && i < slots.size(); i += step) {
                final Slot into = slots.get(i);
                if (into.container == from.container) {
                    continue;
                }

                final ItemStack intoStack = into.getItem();
                if (intoStack.isEmpty()) {
                    continue;
                }

                final boolean itemsAreEqual = ItemStack.isSameItemSameComponents(fromStack, intoStack);
                if (!itemsAreEqual) {
                    continue;
                }

                final int maxSizeInSlot = Math.min(fromStack.getMaxStackSize(), into.getMaxStackSize(stack));
                final int spaceInSlot = maxSizeInSlot - intoStack.getCount();
                if (spaceInSlot <= 0) {
                    continue;
                }

                final int itemsMoved = Math.min(spaceInSlot, fromStack.getCount());
                if (itemsMoved <= 0) {
                    continue;
                }

                intoStack.grow(from.remove(itemsMoved).getCount());
                into.setChanged();

                if (from.getItem().isEmpty()) {
                    break;
                }
            }
        }

        for (int i = begin; i >= 0 && i < slots.size(); i += step) {
            if (from.getItem().isEmpty()) {
                break;
            }

            final Slot into = slots.get(i);
            if (into.container == from.container) {
                continue;
            }

            if (into.hasItem()) {
                continue;
            }

            if (!into.mayPlace(fromStack)) {
                continue;
            }

            final int maxSizeInSlot = Math.min(fromStack.getMaxStackSize(), into.getMaxStackSize(fromStack));
            final int itemsMoved = Math.min(maxSizeInSlot, fromStack.getCount());
            into.set(from.remove(itemsMoved));
        }

        return from.getItem().getCount() < stack.getCount() ? from.getItem() : ItemStack.EMPTY;
    }
}
