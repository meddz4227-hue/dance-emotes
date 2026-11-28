package com.dance.emotes.client;

import com.dance.emotes.net.DancePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class DanceEmotesClient implements ClientModInitializer {
    private static KeyMapping wheelKey, stopKey;
    private static CameraType previousCamera = null;
    private static double startX, startY, startZ;
    private static boolean selfDancing = false;

    @Override
    public void onInitializeClient() {
        wheelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.danceemotes.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KeyMapping.Category.MISC));
        stopKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.danceemotes.stop", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, KeyMapping.Category.MISC));

        ClientPlayNetworking.registerGlobalReceiver(DancePayload.TYPE, (payload, context) -> {
            Minecraft mc = context.client();
            if (mc.level == null) return;
            if (payload.dance() < 0) DanceState.stop(payload.player());
            else DanceState.start(payload.player(), payload.dance(), mc.level.getGameTime());
        });

        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> {
            DanceState.clear();
            selfDancing = false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (wheelKey.consumeClick()) {
                if (mc.player != null && mc.screen == null) mc.setScreen(new EmoteScreen());
            }
            while (stopKey.consumeClick()) stopDance();

            if (selfDancing && mc.player != null) {
                double dx = mc.player.getX() - startX, dz = mc.player.getZ() - startZ, dy = mc.player.getY() - startY;
                if (dx * dx + dz * dz > 0.04 || Math.abs(dy) > 0.6 || mc.player.isShiftKeyDown()) stopDance();
            }
        });
    }

    public static void startDance(int dance) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        startX = mc.player.getX(); startY = mc.player.getY(); startZ = mc.player.getZ();
        selfDancing = true;
        if (previousCamera == null) previousCamera = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);

        DanceState.start(mc.player.getUUID(), dance, mc.level.getGameTime());
        if (ClientPlayNetworking.canSend(DancePayload.TYPE)) {
            ClientPlayNetworking.send(new DancePayload(mc.player.getUUID(), dance));
        }
    }

    public static void stopDance() {
        Minecraft mc = Minecraft.getInstance();
        if (!selfDancing || mc.player == null) return;
        selfDancing = false;
        DanceState.stop(mc.player.getUUID());
        if (previousCamera != null) {
            mc.options.setCameraType(previousCamera);
            previousCamera = null;
        }
        if (ClientPlayNetworking.canSend(DancePayload.TYPE)) {
            ClientPlayNetworking.send(new DancePayload(mc.player.getUUID(), -1));
        }
    }
}
