package com.N28N.scannabletfccompat.mixin;

import com.N28N.scannabletfccompat.util.DownwardScan;
import li.cil.scannable.client.scanning.ScanResultProviderEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

/**
 * Applies the same downward extension to entity scans as
 * {@link BlockScanResultProviderMixin} does for block scans.
 */
@Mixin(ScanResultProviderEntity.class)
public abstract class EntityScanResultProviderMixin {
    @Unique private static int scannable_tfc_compat$depth;

    @Inject(method = "initialize", at = @At("HEAD"))
    private void scannable_tfc_compat$readDepth(final Player player, final Collection<ItemStack> modules, final Vec3 center, final float radius, final int scanTicks, final CallbackInfo ci) {
        scannable_tfc_compat$depth = DownwardScan.depth(modules);
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void scannable_tfc_compat$clearDepth(final CallbackInfo ci) {
        scannable_tfc_compat$depth = 0;
    }

    @Redirect(
        method = "computeScanResults",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(Lnet/minecraft/world/phys/Vec3;)D")
    )
    private static double scannable_tfc_compat$extendedDistanceToSqr(final Vec3 center, final Vec3 position) {
        final double dx = position.x - center.x;
        double dy = position.y - center.y;
        final double dz = position.z - center.z;
        if (dy < 0 && scannable_tfc_compat$depth > 0) {
            dy += scannable_tfc_compat$depth;
        }
        return dx * dx + dy * dy + dz * dz;
    }
}
