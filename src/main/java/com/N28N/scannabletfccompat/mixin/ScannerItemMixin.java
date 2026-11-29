package com.N28N.scannabletfccompat.mixin;

import com.N28N.scannabletfccompat.item.FuelScannerItem;
import li.cil.scannable.common.item.ScannerItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Scannable's scan progress overlay only renders while the item in use is its
 * own scanner. Treat the fuel scanner the same way so it also shows the scan
 * progress indicator.
 */
@Mixin(ScannerItem.class)
public abstract class ScannerItemMixin {
    @Inject(method = "isScanner", at = @At("HEAD"), cancellable = true)
    private static void scannable_tfc_compat$isScanner(final ItemStack stack, final CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof FuelScannerItem) {
            cir.setReturnValue(true);
        }
    }
}
