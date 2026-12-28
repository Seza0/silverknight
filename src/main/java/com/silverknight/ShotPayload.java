package com.silverknight;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Sent when a player fires, so clients can play the recoil. */
public record ShotPayload(int entityId) implements CustomPayload {
    public static final CustomPayload.Id<ShotPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SilverKnight.ID, "shot"));
    public static final PacketCodec<RegistryByteBuf, ShotPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ShotPayload::entityId,
            ShotPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
