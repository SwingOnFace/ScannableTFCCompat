package com.N28N.scannabletfccompat.inventory;

import com.N28N.scannabletfccompat.registry.ModDataComponents;
import li.cil.scannable.common.inventory.ContainerSlice;
import li.cil.scannable.common.item.ScannerModuleItem;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Module storage for the fuel scanner: five active module slots followed by six
 * inactive ones. Scannable's own container is fixed to three active slots, so
 * this class keeps its own layout.
 */
public final class FuelScannerModules extends SimpleContainer {
    public static final int ACTIVE_MODULE_COUNT = 5;
    public static final int INACTIVE_MODULE_COUNT = 6;
    public static final int TOTAL_MODULE_COUNT = ACTIVE_MODULE_COUNT + INACTIVE_MODULE_COUNT;

    private static final int SCANNABLE_ACTIVE_MODULE_COUNT = 3;

    private final ItemStack scanner;

    public FuelScannerModules(final ItemStack scanner) {
        super(TOTAL_MODULE_COUNT);
        this.scanner = scanner;

        ItemContainerContents contents = scanner.get(ModDataComponents.MODULES.get());
        final boolean legacy = contents == null;
        if (legacy) {
            // Items created before the layout change stored their modules in
            // Scannable's component, which uses three active slots.
            contents = scanner.get(li.cil.scannable.common.item.ModDataComponents.MODULES.get());
        }
        if (contents == null) {
            return;
        }

        final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_MODULE_COUNT, ItemStack.EMPTY);
        if (legacy) {
            final NonNullList<ItemStack> previous = NonNullList.withSize(SCANNABLE_ACTIVE_MODULE_COUNT + INACTIVE_MODULE_COUNT, ItemStack.EMPTY);
            contents.copyInto(previous);
            for (int i = 0; i < SCANNABLE_ACTIVE_MODULE_COUNT; i++) {
                items.set(i, previous.get(i));
            }
            for (int i = 0; i < INACTIVE_MODULE_COUNT; i++) {
                items.set(ACTIVE_MODULE_COUNT + i, previous.get(SCANNABLE_ACTIVE_MODULE_COUNT + i));
            }
        } else {
            contents.copyInto(items);
        }

        for (int slot = 0; slot < TOTAL_MODULE_COUNT; slot++) {
            setItem(slot, items.get(slot));
        }
    }

    public ContainerSlice getActiveModules() {
        return new ContainerSlice(this, 0, ACTIVE_MODULE_COUNT);
    }

    public ContainerSlice getInactiveModules() {
        return new ContainerSlice(this, ACTIVE_MODULE_COUNT, INACTIVE_MODULE_COUNT);
    }

    public static boolean isModule(final ItemStack stack) {
        // All built-in modules, including those without a result provider such
        // as the range module.
        if (stack.getItem() instanceof ScannerModuleItem) {
            return true;
        }

        // Modules provided by other mods via the capability.
        return ScannerModuleItem.getModule(stack).isPresent();
    }

    // --------------------------------------------------------------------- //
    // Container

    @Override
    public void setItem(final int slot, final ItemStack stack) {
        if (canPlaceItem(slot, stack)) {
            super.setItem(slot, stack);
        }
    }

    @Override
    public boolean canPlaceItem(final int slot, final ItemStack stack) {
        return isModule(stack) && super.canPlaceItem(slot, stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        scanner.set(ModDataComponents.MODULES.get(), ItemContainerContents.fromItems(getItems()));
    }

    @Override
    public ItemStack addItem(final ItemStack stack) {
        return canAddItem(stack) ? super.addItem(stack) : stack;
    }

    @Override
    public boolean canAddItem(final ItemStack stack) {
        return isModule(stack) && super.canAddItem(stack);
    }
}
