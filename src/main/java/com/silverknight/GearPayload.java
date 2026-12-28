package com.silverknight;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** The player clicked the belt (0) or sling (1) box in the inventory. */
public record GearPayload(int box) implements CustomPayload {
    public static final CustomPayload.Id<GearPayload> ID =
            new CustomPayload.Id<>(Identifier.of(SilverKnight.ID, "gear"));
    public static final PacketCodec<RegistryByteBuf, GearPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, GearPayload::box,
            GearPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
