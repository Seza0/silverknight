package com.silverknight;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SheathPayload(int entityId, boolean sheathed) implements CustomPayload {
    public static final CustomPayload.Id<SheathPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SilverKnight.ID, "sheath"));
    public static final PacketCodec<RegistryByteBuf, SheathPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, SheathPayload::entityId,
            PacketCodecs.BOOL, SheathPayload::sheathed,
            SheathPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
