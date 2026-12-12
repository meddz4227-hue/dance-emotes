package com.abdou.customgear.test;

import com.abdou.customgear.GearConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Starts a real world, opens the menu with F12 and photographs the items. */
@SuppressWarnings("UnstableApiUsage")
public class GearTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext game = context.worldBuilder().create()) {
            game.getServer().runCommand("time set noon");
            String[] hotbar = {"diamond_sword", "netherite_axe", "iron_pickaxe", "golden_shovel",
                    "copper_hoe", "iron_spear", "mace", "bow", "diamond_spear"};
            for (int i = 0; i < hotbar.length; i++) {
                game.getServer().runCommand("item replace entity @a hotbar." + i + " with minecraft:" + hotbar[i]);
            }
            context.waitTicks(300);
            context.takeScreenshot("1-sword-in-hand");

            context.getInput().pressKey(InputConstants.KEY_F12);
            context.waitTicks(10);
            context.takeScreenshot("2-menu");
            context.getInput().pressKey(InputConstants.KEY_F12);
            context.waitTicks(10);
            context.runOnClient(client -> {
                if (client.gui.screen() != null) throw new AssertionError("menu did not close");
            });

            context.getInput().pressKey(InputConstants.KEY_2);
            context.waitTicks(30);
            context.takeScreenshot("3-axe-in-hand");

            game.getServer().runCommand("give @a minecraft:arrow 16");
            context.getInput().pressKey(InputConstants.KEY_8);
            context.waitTicks(20);
            context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_RIGHT);
            context.waitTicks(30);
            context.takeScreenshot("5-bow-drawn");
            context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_RIGHT);
            context.getInput().pressKey(InputConstants.KEY_6);
            context.waitTicks(30);
            context.takeScreenshot("6-spear-in-hand");

            context.runOnClient(client -> GearConfig.setEnabled(false));
            context.waitTicks(10);
            context.takeScreenshot("4-turned-off");
            context.runOnClient(client -> GearConfig.setEnabled(true));
        }
    }
}
