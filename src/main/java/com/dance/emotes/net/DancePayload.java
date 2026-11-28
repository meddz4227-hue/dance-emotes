package com.dance.emotes.net;

import com.dance.emotes.DanceEmotes;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/** dance = -1 means stop. */
public record DancePayload(UUID player, int dance) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<DancePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(DanceEmotes.MOD_ID, "dance"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DancePayload> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, DancePayload::player,
            ByteBufCodecs.VAR_INT, DancePayload::dance,
            DancePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
