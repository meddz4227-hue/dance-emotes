package com.example.dragboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class DragBoostClient implements ClientModInitializer {
    private static Config config;
    private static CpsEngine left;
    private static CpsEngine right;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        Random random = new Random();
        left = new CpsEngine(random, config.minClicks(), config.maxGapMs());
        right = new CpsEngine(random, config.minClicks(), config.maxGapMs());

        if (config.showHud()) {
            HudElementRegistry.addLast(Identifier.of("dragboost", "cps"), (context, tickCounter) -> {
                MinecraftClient client = MinecraftClient.getInstance();
                if (!client.isInSingleplayer()) return;
                long now = Util.getMeasuringTimeMs();
                String text = "CPS  L: " + left.cps(now) + "  |  R: " + right.cps(now);
                context.drawTextWithShadow(client.textRenderer, text, 6, 6, 0xFFFFFFFF);
            });
        }
    }

    /**
     * تُستدعى من MouseMixin عند كل ضغطة حقيقية على الماوس.
     * ترجع true إذا يجب تجاهل الضغطة (تجاوزت 100 CPS).
     */
    public static boolean onRealPress(int button) {
        MinecraftClient client = MinecraftClient.getInstance();

        // فقط في اللعب الفردي، وأثناء اللعب (ليس داخل القوائم أو المخزون)
        if (left == null || client.player == null || !client.isInSingleplayer()) return false;
        if (client.currentScreen != null || client.getOverlay() != null) return false;
        if (!client.mouse.isCursorLocked()) return false;

        CpsEngine engine;
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && config.leftClick()) {
            engine = left;
        } else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && config.rightClick()) {
            engine = right;
        } else {
            return false;
        }

        int extra = engine.onRealClick(Util.getMeasuringTimeMs());
        if (extra == CpsEngine.BLOCK) return true;

        // نضيف "ضغطات" لنفس الزر، واللعبة تعالجها كضغطات عادية في التك القادم
        InputUtil.Key key = InputUtil.Type.MOUSE.createFromCode(button);
        for (int i = 0; i < extra; i++) {
            KeyBinding.onKeyPressed(key);
        }
        return false;
    }
}
