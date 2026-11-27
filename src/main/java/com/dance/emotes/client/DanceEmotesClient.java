package com.dance.emotes.client;

import com.dance.emotes.net.DancePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class DanceEmotesClient implements ClientModInitializer {
    private static KeyBinding wheelKey, stopKey;
    private static Perspective previousPerspective = null;
    private static double startX, startY, startZ;
    private static boolean selfDancing = false;

    @Override
    public void onInitializeClient() {
        wheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.danceemotes.wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyBinding.Category.MISC));
        stopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.danceemotes.stop", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_N, KeyBinding.Category.MISC));

        ClientPlayNetworking.registerGlobalReceiver(DancePayload.ID, (payload, context) -> {
            MinecraftClient mc = context.client();
            if (mc.world == null) return;
            if (payload.dance() < 0) DanceState.stop(payload.player());
            else DanceState.start(payload.player(), payload.dance(), mc.world.getTime());
        });

        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> {
            DanceState.clear();
            selfDancing = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (wheelKey.wasPressed()) {
                if (mc.player != null && mc.currentScreen == null) mc.setScreen(new EmoteScreen());
            }
            while (stopKey.wasPressed()) stopDance();

            // Stop dancing when the player moves (like Essential).
            if (selfDancing && mc.player != null) {
                double dx = mc.player.getX() - startX, dz = mc.player.getZ() - startZ, dy = mc.player.getY() - startY;
                if (dx * dx + dz * dz > 0.04 || Math.abs(dy) > 0.6 || mc.player.isSneaking()) stopDance();
            }
        });
    }

    public static void startDance(int dance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        startX = mc.player.getX(); startY = mc.player.getY(); startZ = mc.player.getZ();
        selfDancing = true;
        if (previousPerspective == null) previousPerspective = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);

        // Show it locally right away; if the server has the mod, it also broadcasts to everyone.
        DanceState.start(mc.player.getUuid(), dance, mc.world.getTime());
        if (ClientPlayNetworking.canSend(DancePayload.ID)) {
            ClientPlayNetworking.send(new DancePayload(mc.player.getUuid(), dance));
        }
    }

    public static void stopDance() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!selfDancing || mc.player == null) return;
        selfDancing = false;
        DanceState.stop(mc.player.getUuid());
        if (previousPerspective != null) {
            mc.options.setPerspective(previousPerspective);
            previousPerspective = null;
        }
        if (ClientPlayNetworking.canSend(DancePayload.ID)) {
            ClientPlayNetworking.send(new DancePayload(mc.player.getUuid(), -1));
        }
    }
}
