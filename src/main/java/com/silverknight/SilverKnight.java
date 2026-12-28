package com.silverknight;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SilverKnight implements ModInitializer {
    public static final String ID = "silverknight";

    public static final Item SWORD = register("silver_sword", new SwordItem(ToolMaterials.IRON,
            new Item.Settings().attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.IRON, 4, -2.7f))));
    public static final Item BELT = register("silver_belt", new BeltItem(new Item.Settings().maxCount(1)));

    private static final Map<UUID, Boolean> LAST = new HashMap<>();

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(ID, name), item);
    }

    private static boolean carried(ServerPlayerEntity p) {
        for (ItemStack s : p.getInventory().main) if (s.isOf(SWORD)) return true;
        return false;
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(SheathPayload.ID, SheathPayload.CODEC);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(SWORD);
            e.add(BELT);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                boolean now = carried(p) && !p.getMainHandStack().isOf(SWORD) && !p.getOffHandStack().isOf(SWORD);
                Boolean before = LAST.put(p.getUuid(), now);
                if (before != null && before == now) continue;
                SheathPayload payload = new SheathPayload(p.getId(), now);
                ServerPlayNetworking.send(p, payload);
                for (ServerPlayerEntity other : PlayerLookup.tracking(p)) {
                    if (other != p) ServerPlayNetworking.send(other, payload);
                }
            }
        });

        EntityTrackingEvents.START_TRACKING.register((entity, viewer) -> {
            if (entity instanceof ServerPlayerEntity p) {
                ServerPlayNetworking.send(viewer, new SheathPayload(p.getId(), LAST.getOrDefault(p.getUuid(), false)));
            }
        });

        // Forget on join/leave so the state is sent again (entity ids change).
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST.remove(handler.player.getUuid()));
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register(
                (oldPlayer, newPlayer, alive) -> LAST.remove(newPlayer.getUuid()));
        net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register(
                (player, from, to) -> LAST.remove(player.getUuid()));
    }
}
