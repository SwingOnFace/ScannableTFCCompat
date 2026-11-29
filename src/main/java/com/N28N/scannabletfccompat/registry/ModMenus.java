package com.N28N.scannabletfccompat.registry;

import com.N28N.scannabletfccompat.ScannableTFCCompat;
import com.N28N.scannabletfccompat.menu.FuelScannerContainerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, ScannableTFCCompat.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FuelScannerContainerMenu>> FUEL_SCANNER =
        MENUS.register("fuel_scanner", () -> IMenuTypeExtension.create(FuelScannerContainerMenu::create));

    private ModMenus() {
    }
}
