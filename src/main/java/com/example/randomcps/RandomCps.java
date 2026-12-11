package com.example.randomcps;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class RandomCps implements ClientModInitializer {
    private static final int MIN_CPS = 33;   // أقل سرعة
    private static final int MAX_CPS = 100;  // أعلى سرعة

    private boolean enabled = false;
    private int activeTicks = 0;  // كم تك باقي بعد آخر ضغطة
    private int changeTicks = 0;  // متى تتغير السرعة
    private int cps = MIN_CPS;
    private double pending = 0;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Random CPS ON/OFF", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, KeyBinding.Category.MISC));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                enabled = !enabled;
                activeTicks = 0;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Random CPS: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            if (enabled) tick(client);
        });
    }

    private void tick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            activeTicks = 0;
            return;
        }
        KeyBinding attack = client.options.attackKey;
        int real = 0;
        while (attack.wasPressed()) real++;

        // يستمر ربع ثانية بعد آخر ضغطة عشان يناسب الدراغ كليك
        if (real > 0 || attack.isPressed()) activeTicks = 5;
        if (activeTicks == 0) {
            pending = 0;
            changeTicks = 0;
            return;
        }
        activeTicks--;

        if (changeTicks-- <= 0) {
            cps = ThreadLocalRandom.current().nextInt(MIN_CPS, MAX_CPS + 1);
            changeTicks = 4;
        }

        // اللعبة 20 تك بالثانية، فنوزع الضغطات عليها
        pending += cps / 20.0;
        int clicks = (int) pending;
        pending -= clicks;

        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(attack);
        for (int i = 0; i < clicks; i++) KeyBinding.onKeyPressed(key);
    }
}
