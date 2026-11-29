package com.N28N.scannabletfccompat;

import com.N28N.scannabletfccompat.client.gui.FuelScannerContainerScreen;
import com.N28N.scannabletfccompat.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ScannableTFCCompat.MODID, dist = Dist.CLIENT)
public final class ScannableTFCCompatClient {
    public ScannableTFCCompatClient(final IEventBus modEventBus, final ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(ScannableTFCCompatClient::registerScreens);
    }

    private static void registerScreens(final RegisterMenuScreensEvent event) {
        event.register(ModMenus.FUEL_SCANNER.get(), FuelScannerContainerScreen::new);
    }
}
