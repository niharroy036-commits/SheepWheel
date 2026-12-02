package com.shipwheel;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class ShipWheelMod implements ModInitializer {
    public static final String MOD_ID = "shipwheel";

    public static final WheelBlock SHIP_WHEEL = new WheelBlock(
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.OAK_TAN)
                    .strength(2.0f)
                    .sounds(BlockSoundGroup.WOOD)
                    .nonOpaque());

    public static final Item SHIP_WHEEL_ITEM = new BlockItem(SHIP_WHEEL, new Item.Settings());

    @Override
    public void onInitialize() {
        Registry.register(Registries.BLOCK, new Identifier(MOD_ID, "ship_wheel"), SHIP_WHEEL);
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "ship_wheel"), SHIP_WHEEL_ITEM);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(SHIP_WHEEL_ITEM));
    }
}
