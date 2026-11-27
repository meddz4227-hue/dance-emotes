package com.dance.emotes;

import com.dance.emotes.net.DancePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/** Common/server side: relays dance packets to every player so everyone sees the emote. */
public class DanceEmotes implements ModInitializer {
    public static final String MOD_ID = "danceemotes";

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(DancePayload.ID, DancePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(DancePayload.ID, DancePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(DancePayload.ID, (payload, context) -> {
            ServerPlayerEntity sender = context.player();
            int dance = payload.dance();
            if (dance < -1 || dance >= Dances.COUNT) return;
            // Never trust the uuid from the client: always use the sender's uuid.
            DancePayload out = new DancePayload(sender.getUuid(), dance);
            for (ServerPlayerEntity p : PlayerLookup.all(context.server())) {
                if (ServerPlayNetworking.canSend(p, DancePayload.ID)) {
                    ServerPlayNetworking.send(p, out);
                }
            }
        });
    }
}
