package com.devnov.music;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MusicMod implements ClientModInitializer {
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        Library.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "DevNov Music", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MusicScreen());
            }
        });

        // Button to the left of "Options" in the pause menu
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof GameMenuScreen)) return;
            String options = Text.translatable("menu.options").getString();
            for (ClickableWidget widget : Screens.getButtons(screen)) {
                if (widget.getMessage().getString().equals(options)) {
                    Screens.getButtons(screen).add(ButtonWidget
                            .builder(Text.literal("♫"), b -> client.setScreen(new MusicScreen()))
                            .dimensions(widget.getX() - 24, widget.getY(), 20, 20).build());
                    break;
                }
            }
        });
    }
}
