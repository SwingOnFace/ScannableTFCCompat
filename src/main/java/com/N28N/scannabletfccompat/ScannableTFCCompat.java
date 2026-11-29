package com.N28N.scannabletfccompat;

import com.mojang.logging.LogUtils;
import com.N28N.scannabletfccompat.item.DownwardScannerModule;
import com.N28N.scannabletfccompat.registry.ModDataComponents;
import com.N28N.scannabletfccompat.registry.ModItems;
import com.N28N.scannabletfccompat.registry.ModMenus;
import li.cil.scannable.common.neoforge.capabilities.Capabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(ScannableTFCCompat.MODID)
public class ScannableTFCCompat {
    public static final String MODID = "scannable_tfc_compat";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation SCANNABLE_TAB = ResourceLocation.fromNamespaceAndPath("scannable", "common");

    public ScannableTFCCompat(final IEventBus modEventBus, final ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void addCreative(final BuildCreativeModeTabContentsEvent event) {
        if (SCANNABLE_TAB.equals(event.getTabKey().location())) {
            event.accept(new ItemStack(ModItems.FUEL_SCANNER.get()));
            event.accept(new ItemStack(ModItems.DOWNWARD_MODULE.get()));
        }
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerItem(
            Capabilities.ScannerModule.ITEM,
            (stack, context) -> DownwardScannerModule.INSTANCE,
            ModItems.DOWNWARD_MODULE.get());
    }
}
