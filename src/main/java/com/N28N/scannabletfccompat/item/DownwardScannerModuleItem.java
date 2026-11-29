package com.N28N.scannabletfccompat.item;

import com.N28N.scannabletfccompat.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class DownwardScannerModuleItem extends Item {
    public DownwardScannerModuleItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> tooltip, final TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.scannable_tfc_compat.downward_module.desc",
            Config.DOWNWARD_SCAN_DEPTH.get()).withStyle(ChatFormatting.GRAY));
    }
}
