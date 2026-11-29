package com.N28N.scannabletfccompat.inventory;

import com.N28N.scannabletfccompat.registry.ModDataComponents;
import com.N28N.scannabletfccompat.util.FuelScannerHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * The single-slot container backing the fuel slot of a fuel scanner. Contents
 * are persisted on the scanner item itself.
 */
public final class FuelScannerContainer extends SimpleContainer {
    private final ItemStack scanner;

    public FuelScannerContainer(final ItemStack scanner) {
        super(1);
        this.scanner = scanner;

        final ItemContainerContents contents = scanner.get(ModDataComponents.FUEL.get());
        if (contents != null) {
            final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
            contents.copyInto(items);
            setItem(0, items.get(0));
        }
    }

    @Override
    public boolean canPlaceItem(final int index, final ItemStack stack) {
        return FuelScannerHelper.isFuel(stack) && super.canPlaceItem(index, stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        scanner.set(ModDataComponents.FUEL.get(), ItemContainerContents.fromItems(getItems()));
    }
}
