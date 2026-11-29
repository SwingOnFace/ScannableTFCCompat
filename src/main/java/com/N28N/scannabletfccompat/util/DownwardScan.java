package com.N28N.scannabletfccompat.util;

import com.N28N.scannabletfccompat.Config;
import com.N28N.scannabletfccompat.item.DownwardScannerModule;
import li.cil.scannable.common.item.ScannerModuleItem;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public final class DownwardScan {
    /**
     * @return how far below the regular scan sphere the area should be extended,
     * based on the number of downward scan modules in the given module list.
     */
    public static int depth(final Collection<ItemStack> modules) {
        final int depthPerModule = Config.DOWNWARD_SCAN_DEPTH.get();
        if (depthPerModule <= 0) {
            return 0;
        }

        int count = 0;
        for (final ItemStack stack : modules) {
            if (ScannerModuleItem.getModule(stack)
                .filter(module -> module instanceof DownwardScannerModule)
                .isPresent()) {
                count++;
            }
        }

        return count * depthPerModule;
    }

    private DownwardScan() {
    }
}
