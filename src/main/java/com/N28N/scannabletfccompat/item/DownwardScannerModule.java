package com.N28N.scannabletfccompat.item;

import com.N28N.scannabletfccompat.Config;
import li.cil.scannable.api.scanning.ScanResultProvider;
import li.cil.scannable.api.scanning.ScannerModule;
import net.minecraft.world.item.ItemStack;

/**
 * Modifier module that lowers the lower boundary of the scanned area by
 * {@link Config#DOWNWARD_SCAN_DEPTH} per installed copy.
 */
public enum DownwardScannerModule implements ScannerModule {
    INSTANCE;

    private static final int ENERGY_COST = 100;

    @Override
    public int getEnergyCost(final ItemStack module) {
        return ENERGY_COST;
    }

    @Override
    public boolean hasResultProvider() {
        return false;
    }

    @Override
    public ScanResultProvider getResultProvider() {
        return null;
    }
}
