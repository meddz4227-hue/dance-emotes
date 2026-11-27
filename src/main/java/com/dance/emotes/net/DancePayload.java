package com.dance.emotes.net;

import com.dance.emotes.DanceEmotes;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** dance = -1 means stop. */
public record DancePayload(UUID player, int dance) implements CustomPayload {
    public static final CustomPayload.Id<DancePayload> ID =
            new CustomPayload.Id<>(Identifier.of(DanceEmotes.MOD_ID, "dance"));

    public static final PacketCodec<RegistryByteBuf, DancePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, DancePayload::player,
            PacketCodecs.VAR_INT, DancePayload::dance,
            DancePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
