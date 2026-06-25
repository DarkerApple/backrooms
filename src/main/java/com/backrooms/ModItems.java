package com.backrooms;

import com.backrooms.item.AlmondWaterItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;

public final class ModItems {
    private ModItems() {}

    public static final Item ALMOND_WATER = register("almond_water",
            new AlmondWaterItem(new Item.Settings().maxCount(16)));

    public static final RegistryKey<ItemGroup> GROUP_KEY =
            RegistryKey.of(Registries.ITEM_GROUP.getKey(), Backrooms.id("backrooms"));

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, GROUP_KEY,
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ALMOND_WATER))
                    .displayName(Text.translatable("itemgroup.backrooms"))
                    .build());

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Backrooms.id(name), item);
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(GROUP_KEY).register(entries -> {
            entries.add(ALMOND_WATER);
            entries.add(ModBlocks.YELLOW_WALLPAPER);
            entries.add(ModBlocks.DAMP_CARPET);
            entries.add(ModBlocks.CEILING_TILE);
            entries.add(ModBlocks.FLUORESCENT_LIGHT);
            entries.add(ModBlocks.POOL_TILE);
        });
    }
}
