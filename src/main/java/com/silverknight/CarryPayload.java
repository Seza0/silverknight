package com.silverknight;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Which weapons hang on a player: bit n = the hanging list in SilverKnight, plus GREATSWORD_OWNED. */
public record CarryPayload(int entityId, int mask) implements CustomPayload {
    public static final CustomPayload.Id<CarryPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SilverKnight.ID, "carry"));
    public static final PacketCodec<RegistryByteBuf, CarryPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, CarryPayload::entityId,
            PacketCodecs.VAR_INT, CarryPayload::mask,
            CarryPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
