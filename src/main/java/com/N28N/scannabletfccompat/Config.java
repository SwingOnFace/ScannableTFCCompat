package com.N28N.scannabletfccompat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue FUEL_PER_SCAN = BUILDER
            .comment("Amount of fuel items consumed by one scan.")
            .defineInRange("fuelPerScan", 1, 1, 64);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FUEL_ITEMS = BUILDER
            .comment("Registry names of items that can be used as fuel in a fuel scanner.")
            .defineListAllowEmpty("fuelItems", List.of(), () -> "", Config::validateItemName);

    public static final ModConfigSpec.ConfigValue<List<? extends String>> FUEL_ITEM_TAGS = BUILDER
            .comment("Item tags whose items can be used as fuel in a fuel scanner.")
            .defineListAllowEmpty("fuelItemTags", List.of("minecraft:coals"), () -> "", Config::validateTagName);

    public static final ModConfigSpec.IntValue DOWNWARD_SCAN_DEPTH = BUILDER
            .comment("How many blocks the lower boundary of the scanned area is lowered by each downward scan module.")
            .defineInRange("downwardScanDepth", 30, 0, 512);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        if (!(obj instanceof final String itemName)) {
            return false;
        }
        final ResourceLocation id = ResourceLocation.tryParse(itemName);
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    private static boolean validateTagName(final Object obj) {
        return obj instanceof final String tagName && ResourceLocation.tryParse(tagName) != null;
    }
}
