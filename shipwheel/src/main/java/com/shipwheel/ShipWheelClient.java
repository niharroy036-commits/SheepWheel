package com.shipwheel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;

public class ShipWheelClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The wheel texture has transparent pixels, so it needs the cutout layer.
        BlockRenderLayerMap.INSTANCE.putBlock(ShipWheelMod.SHIP_WHEEL, RenderLayer.getCutout());
    }
}
