package com.dance.emotes;

import com.dance.emotes.net.DancePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Server side: relays dance packets to every player so everyone sees the emote. */
public class DanceEmotes implements ModInitializer {
    public static final String MOD_ID = "danceemotes";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(DancePayload.TYPE, DancePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(DancePayload.TYPE, DancePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DancePayload.TYPE, (payload, context) -> {
            ServerPlayer sender = context.player();
            int dance = payload.dance();
            if (dance < -1 || dance >= Dances.COUNT) return;
            DancePayload out = new DancePayload(sender.getUUID(), dance);
            for (ServerPlayer p : PlayerLookup.all(context.server())) {
                if (ServerPlayNetworking.canSend(p, DancePayload.TYPE)) ServerPlayNetworking.send(p, out);
            }
        });
    }
}
