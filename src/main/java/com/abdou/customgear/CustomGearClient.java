package com.abdou.customgear;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomGearClient implements ClientModInitializer {
    public static final String MOD_ID = "custom_gear";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        GearConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.custom_gear.menu", InputConstants.KEY_F12, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new GearScreen(menuKey));
                }
            }
        });
    }
}
