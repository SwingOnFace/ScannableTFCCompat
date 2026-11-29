package com.N28N.scannabletfccompat.item;

import com.N28N.scannabletfccompat.Config;
import com.N28N.scannabletfccompat.inventory.FuelScannerModules;
import com.N28N.scannabletfccompat.menu.FuelScannerContainerMenu;
import com.N28N.scannabletfccompat.util.FuelScannerHelper;
import li.cil.scannable.api.scanning.ScannerModule;
import li.cil.scannable.client.ScanManager;
import li.cil.scannable.client.audio.SoundManager;
import li.cil.scannable.common.item.ScannerModuleItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * A scanner that consumes fuel items instead of energy. Modules, scanning and
 * the container UI are the same as Scannable's scanner; the only differences
 * are the larger number of active module slots and the fuel slot.
 */
public class FuelScannerItem extends Item {
    private static final Component MESSAGE_NO_SCAN_MODULES =
        Component.translatable("message.scannable.no_scan_modules").withStyle(ChatFormatting.RED);
    private static final Component MESSAGE_NOT_ENOUGH_FUEL =
        Component.translatable("message.scannable_tfc_compat.no_fuel").withStyle(ChatFormatting.RED);

    public FuelScannerItem() {
        super(new Properties().stacksTo(1));
    }

    // --------------------------------------------------------------------- //
    // Item

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        tooltip.add(Component.translatable("item.scannable_tfc_compat.fuel_scanner.fuel",
            FuelScannerHelper.getStoredFuel(stack)).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("item.scannable_tfc_compat.fuel_scanner.cost",
            Config.FUEL_PER_SCAN.get()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(final ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(final ItemStack stack) {
        return (int) (getRelativeFuel(stack) * MAX_BAR_WIDTH);
    }

    @Override
    public int getBarColor(final ItemStack stack) {
        return Mth.hsvToRgb(getRelativeFuel(stack) / 3f, 1f, 1f);
    }

    @Override
    public boolean shouldCauseReequipAnimation(final ItemStack oldStack, final ItemStack newStack, final boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem() || slotChanged;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player, final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(new MenuProvider() {
                    @Override
                    public Component getDisplayName() {
                        return stack.getHoverName();
                    }

                    @Override
                    public AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player menuPlayer) {
                        return new FuelScannerContainerMenu(id, inventory, hand);
                    }
                }, buffer -> buffer.writeEnum(hand));
            }
        } else {
            final List<ItemStack> modules = new ArrayList<>();
            if (!collectModules(stack, modules)) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(MESSAGE_NO_SCAN_MODULES, true);
                }
                player.getCooldowns().addCooldown(this, 10);
                return InteractionResultHolder.fail(stack);
            }

            if (!FuelScannerHelper.tryConsumeFuel(player, stack, true)) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(MESSAGE_NOT_ENOUGH_FUEL, true);
                }
                player.getCooldowns().addCooldown(this, 10);
                return InteractionResultHolder.fail(stack);
            }

            player.startUsingItem(hand);
            if (level.isClientSide()) {
                ScanManager.beginScan(player, modules);
                SoundManager.playChargingSound();
            }
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return ScanManager.SCAN_COMPUTE_DURATION;
    }

    @Override
    public void onUseTick(final Level level, final LivingEntity entity, final ItemStack stack, final int count) {
        super.onUseTick(level, entity, stack, count);
        if (entity.level().isClientSide()) {
            ScanManager.updateScan(entity, false);
        }
    }

    @Override
    public void releaseUsing(final ItemStack stack, final Level level, final LivingEntity entity, final int timeLeft) {
        if (level.isClientSide()) {
            ScanManager.cancelScan();
            SoundManager.stopChargingSound();
        }
        super.releaseUsing(stack, level, entity, timeLeft);
    }

    @Override
    public ItemStack finishUsingItem(final ItemStack stack, final Level level, final LivingEntity entity) {
        if (!(entity instanceof final Player player)) {
            return stack;
        }

        final List<ItemStack> modules = new ArrayList<>();
        if (!collectModules(stack, modules)) {
            return stack;
        }

        final boolean hasFuel = FuelScannerHelper.tryConsumeFuel(player, stack, false);
        if (level.isClientSide()) {
            SoundManager.stopChargingSound();

            if (hasFuel) {
                ScanManager.updateScan(entity, true);
                SoundManager.playActivateSound();
            } else {
                ScanManager.cancelScan();
            }
        }

        player.getCooldowns().addCooldown(this, 40);

        return stack;
    }

    // --------------------------------------------------------------------- //

    private static float getRelativeFuel(final ItemStack stack) {
        final ItemStack fuel = FuelScannerHelper.getFuelStack(stack);
        if (fuel.isEmpty()) {
            return 0f;
        }

        return fuel.getCount() / (float) fuel.getMaxStackSize();
    }

    private static boolean collectModules(final ItemStack scanner, final List<ItemStack> modules) {
        final Container activeModules = new FuelScannerModules(scanner).getActiveModules();
        boolean hasScannerModules = false;
        for (int slot = 0; slot < activeModules.getContainerSize(); slot++) {
            final ItemStack module = activeModules.getItem(slot);
            if (module.isEmpty()) {
                continue;
            }

            modules.add(module);

            hasScannerModules |= ScannerModuleItem.getModule(module)
                .map(ScannerModule::hasResultProvider).orElse(false);
        }
        return hasScannerModules;
    }
}
