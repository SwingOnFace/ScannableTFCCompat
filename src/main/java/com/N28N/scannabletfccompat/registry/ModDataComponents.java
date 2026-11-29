package com.N28N.scannabletfccompat.registry;

import com.N28N.scannabletfccompat.ScannableTFCCompat;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ScannableTFCCompat.MODID);

    /**
     * The single fuel stack stored inside a fuel scanner.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FUEL =
        COMPONENTS.registerComponentType("fuel", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    /**
     * Modules installed in a fuel scanner: five active followed by six inactive.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> MODULES =
        COMPONENTS.registerComponentType("modules", builder -> builder
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC));

    private ModDataComponents() {
    }
}
