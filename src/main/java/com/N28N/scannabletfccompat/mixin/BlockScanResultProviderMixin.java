package com.N28N.scannabletfccompat.mixin;

import com.N28N.scannabletfccompat.util.DownwardScan;
import li.cil.scannable.client.scanning.ScanResultProviderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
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
 * Extends block scans downwards when downward scan modules are installed.
 * <p>
 * Scannable scans a sphere around the player. The redirections below lower the
 * sphere for the part below the player, which moves the lower boundary of the
 * scanned area down by the configured amount while leaving the rest of the
 * area untouched.
 */
@Mixin(ScanResultProviderBlock.class)
public abstract class BlockScanResultProviderMixin {
    @Unique private static int scannable_tfc_compat$depth;
    @Unique private static double scannable_tfc_compat$centerY;

    @Inject(method = "initialize", at = @At("HEAD"))
    private void scannable_tfc_compat$readDepth(final Player player, final Collection<ItemStack> modules, final Vec3 center, final float radius, final int scanTicks, final CallbackInfo ci) {
        scannable_tfc_compat$depth = DownwardScan.depth(modules);
        scannable_tfc_compat$centerY = center.y;
    }

    @Inject(method = "reset", at = @At("HEAD"))
    private void scannable_tfc_compat$clearDepth(final CallbackInfo ci) {
        scannable_tfc_compat$depth = 0;
    }

    /**
     * Lower the minimum corner of the scanned block bounds. The first offset
     * call in {@code initialize} computes that corner and uses the negated
     * radius for all axes.
     */
    @Redirect(
        method = "initialize",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;offset(III)Lnet/minecraft/core/BlockPos;", ordinal = 0)
    )
    private static BlockPos scannable_tfc_compat$extendMinY(final BlockPos pos, final int dx, final int dy, final int dz) {
        if (dy < 0 && scannable_tfc_compat$depth > 0) {
            return pos.offset(dx, dy - scannable_tfc_compat$depth, dz);
        }
        return pos.offset(dx, dy, dz);
    }

    /**
     * Treat chunk sections below the player as if they were {@code depth}
     * blocks higher, so the coarse section filter keeps them.
     */
    @Redirect(
        method = "initialize",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;sectionToBlockCoord(II)I", ordinal = 0)
    )
    private static int scannable_tfc_compat$offsetSectionBottom(final int sectionCoord, final int offset) {
        return scannable_tfc_compat$shiftedSectionCoord(sectionCoord, offset);
    }

    @Redirect(
        method = "initialize",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/core/SectionPos;sectionToBlockCoord(II)I", ordinal = 1)
    )
    private static int scannable_tfc_compat$offsetSectionTop(final int sectionCoord, final int offset) {
        return scannable_tfc_compat$shiftedSectionCoord(sectionCoord, offset);
    }

    @Unique
    private static int scannable_tfc_compat$shiftedSectionCoord(final int sectionCoord, final int offset) {
        final int blockCoord = SectionPos.sectionToBlockCoord(sectionCoord, offset);
        if (scannable_tfc_compat$depth > 0 && blockCoord < scannable_tfc_compat$centerY) {
            return blockCoord + scannable_tfc_compat$depth;
        }
        return blockCoord;
    }

    /**
     * Compress the vertical distance for positions below the player, which
     * effectively lowers the bottom of the scanned sphere.
     */
    @Redirect(
        method = "computeScanResults",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;distanceToSqr(DDD)D")
    )
    private static double scannable_tfc_compat$extendedDistanceToSqr(final Vec3 center, final double x, final double y, final double z) {
        final double dx = x - center.x;
        double dy = y - center.y;
        final double dz = z - center.z;
        if (dy < 0 && scannable_tfc_compat$depth > 0) {
            dy += scannable_tfc_compat$depth;
        }
        return dx * dx + dy * dy + dz * dz;
    }
}
