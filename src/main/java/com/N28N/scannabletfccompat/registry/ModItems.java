package com.N28N.scannabletfccompat.registry;

import com.N28N.scannabletfccompat.ScannableTFCCompat;
import com.N28N.scannabletfccompat.item.DownwardScannerModuleItem;
import com.N28N.scannabletfccompat.item.FuelScannerItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ScannableTFCCompat.MODID);

    public static final DeferredItem<FuelScannerItem> FUEL_SCANNER =
        ITEMS.register("fuel_scanner", FuelScannerItem::new);

    public static final DeferredItem<DownwardScannerModuleItem> DOWNWARD_MODULE =
        ITEMS.register("downward_module", DownwardScannerModuleItem::new);

    private ModItems() {
    }
}
