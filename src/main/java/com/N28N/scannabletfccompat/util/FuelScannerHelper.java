package com.N28N.scannabletfccompat.util;

import com.N28N.scannabletfccompat.Config;
import com.N28N.scannabletfccompat.inventory.FuelScannerContainer;
import com.N28N.scannabletfccompat.registry.ModDataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

public final class FuelScannerHelper {
    /**
     * @return a copy of the fuel stack stored in the given scanner, or an empty stack.
     */
    public static ItemStack getFuelStack(final ItemStack scanner) {
        final ItemContainerContents contents = scanner.get(ModDataComponents.FUEL.get());
        if (contents == null) {
            return ItemStack.EMPTY;
        }

        final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
        contents.copyInto(items);
        return items.get(0);
    }

    public static int getStoredFuel(final ItemStack scanner) {
        return getFuelStack(scanner).getCount();
    }

    public static boolean isFuel(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        final ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        for (final String name : Config.FUEL_ITEMS.get()) {
            if (itemId.equals(ResourceLocation.tryParse(name))) {
                return true;
            }
        }

        for (final String name : Config.FUEL_ITEM_TAGS.get()) {
            final ResourceLocation tagId = ResourceLocation.tryParse(name);
            if (tagId != null && stack.is(TagKey.create(Registries.ITEM, tagId))) {
                return true;
            }
        }

        return false;
    }

    public static boolean tryConsumeFuel(final Player player, final ItemStack scanner, final boolean simulate) {
        if (player.isCreative()) {
            return true;
        }

        final int cost = Config.FUEL_PER_SCAN.get();
        final FuelScannerContainer container = new FuelScannerContainer(scanner);
        final ItemStack fuel = container.getItem(0);
        if (fuel.isEmpty() || fuel.getCount() < cost) {
            return false;
        }

        if (!simulate) {
            fuel.shrink(cost);
            container.setChanged();
        }

        return true;
    }

    private FuelScannerHelper() {
    }
}
