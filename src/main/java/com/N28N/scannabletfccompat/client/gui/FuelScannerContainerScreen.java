package com.N28N.scannabletfccompat.client.gui;

import com.N28N.scannabletfccompat.Config;
import com.N28N.scannabletfccompat.ScannableTFCCompat;
import com.N28N.scannabletfccompat.menu.FuelScannerContainerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Scanner screen with five active module slots and the fuel slot on the third
 * row. The background is a copy of Scannable's scanner texture extended by one
 * row, so the style stays identical.
 */
public class FuelScannerContainerScreen extends AbstractContainerScreen<FuelScannerContainerMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
        ScannableTFCCompat.MODID, "textures/gui/container/fuel_scanner.png");

    private static final Component ACTIVE_MODULES_TEXT = Component.translatable("gui.scannable.scanner.active_modules");
    private static final Component ACTIVE_MODULES_TOOLTIP = Component.translatable("gui.scannable.scanner.active_modules.desc");
    private static final Component INACTIVE_MODULES_TEXT = Component.translatable("gui.scannable.scanner.inactive_modules");
    private static final Component INACTIVE_MODULES_TOOLTIP = Component.translatable("gui.scannable.scanner.inactive_modules.desc");
    private static final Component FUEL_TEXT = Component.translatable("gui.scannable_tfc_compat.fuel");

    private static final int LABEL_X = 8;
    private static final int ACTIVE_LABEL_Y = 23;
    private static final int INACTIVE_LABEL_Y = 49;
    private static final int FUEL_LABEL_Y = 75;

    public FuelScannerContainerScreen(final FuelScannerContainerMenu container, final Inventory inventory, final Component title) {
        super(container, inventory, title);
        imageHeight = 185;
        inventoryLabelX = LABEL_X;
        inventoryLabelY = 91;
    }

    // --------------------------------------------------------------------- //

    @Override
    public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTicks) {
        renderBackground(graphics, mouseX, mouseY, partialTicks);
        super.render(graphics, mouseX, mouseY, partialTicks);

        if (isHovering(LABEL_X, ACTIVE_LABEL_Y, font.width(ACTIVE_MODULES_TEXT), font.lineHeight, mouseX, mouseY)) {
            graphics.renderTooltip(font, ACTIVE_MODULES_TOOLTIP, mouseX, mouseY);
        }
        if (isHovering(LABEL_X, INACTIVE_LABEL_Y, font.width(INACTIVE_MODULES_TEXT), font.lineHeight, mouseX, mouseY)) {
            graphics.renderTooltip(font, INACTIVE_MODULES_TOOLTIP, mouseX, mouseY);
        }
        if (menu.slots.get(FuelScannerContainerMenu.FUEL_SLOT_INDEX).getItem().isEmpty()
            && isHovering(FuelScannerContainerMenu.FUEL_SLOT_X, FuelScannerContainerMenu.FUEL_SLOT_Y, 18, 18, mouseX, mouseY)) {
            graphics.renderTooltip(font,
                Component.translatable("gui.scannable_tfc_compat.fuel.desc", Config.FUEL_PER_SCAN.get()),
                mouseX, mouseY);
        }

        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(final GuiGraphics graphics, final int mouseX, final int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);

        graphics.drawString(font, ACTIVE_MODULES_TEXT, LABEL_X, ACTIVE_LABEL_Y, 0x404040, false);
        graphics.drawString(font, INACTIVE_MODULES_TEXT, LABEL_X, INACTIVE_LABEL_Y, 0x404040, false);
        graphics.drawString(font, FUEL_TEXT, LABEL_X, FUEL_LABEL_Y, 0x404040, false);
    }

    @Override
    protected void renderBg(final GuiGraphics graphics, final float partialTicks, final int mouseX, final int mouseY) {
        final int x = (width - imageWidth) / 2;
        final int y = (height - imageHeight) / 2;
        graphics.blit(BACKGROUND, x, y, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void slotClicked(final Slot slot, final int slotId, final int mouseButton, final ClickType type) {
        if (slot != null) {
            final ItemStack scannerItemStack = menu.getPlayer().getItemInHand(menu.getHand());
            if (slot.getItem() == scannerItemStack) {
                return;
            }
            if (type == ClickType.SWAP && menu.getPlayer().getInventory().getItem(mouseButton) == scannerItemStack) {
                return;
            }
        }

        //noinspection ConstantConditions Missing nullable annotation, base method tests for null.
        super.slotClicked(slot, slotId, mouseButton, type);
    }
}
