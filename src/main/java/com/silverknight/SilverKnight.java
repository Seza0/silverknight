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

    private static final Map<UUID, Integer> LAST = new HashMap<>();

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(ID, name), item);
    }

    /** Weapons in this order hang on the body; the index is the bit in the payload. */
    private static Item[] hanging() {
        return new Item[]{SWORD, Weapons.GREATSWORD, Weapons.LONGSWORD, Weapons.RAPIER, Weapons.DAGGER,
                Weapons.RIFLE, Weapons.PISTOL};
    }

    private static int mask(ServerPlayerEntity p) {
        int mask = 0;
        Item[] items = hanging();
        for (int i = 0; i < items.length; i++) {
            boolean stored = false;
            for (ItemStack s : p.getInventory().main) {
                if (s.isOf(items[i]) && s != p.getMainHandStack()) stored = true;
            }
            boolean held = p.getMainHandStack().isOf(items[i]) || p.getOffHandStack().isOf(items[i]);
            if (stored && !held) mask |= 1 << i;
        }
        return mask;
    }

    @Override
    public void onInitialize() {
        Weapons.init();
        VillageLoot.init();
        PayloadTypeRegistry.playC2S().register(GearPayload.ID, GearPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GearPayload.ID,
                (payload, context) -> GearBoxes.click(context.player(), payload.box()));
        PayloadTypeRegistry.playS2C().register(CarryPayload.ID, CarryPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ShotPayload.ID, ShotPayload.CODEC);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(SWORD);
            e.add(BELT);
            for (Item item : new Item[]{Weapons.GREATSWORD, Weapons.LONGSWORD, Weapons.RAPIER, Weapons.DAGGER,
                    Weapons.RIFLE, Weapons.PISTOL, Weapons.SWORD_BELT, Weapons.GUN_SLING, Weapons.GOLD_BULLET}) e.add(item);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                int now = mask(p);
                Integer before = LAST.put(p.getUuid(), now);
                if (before != null && before.intValue() == now) continue;
                CarryPayload payload = new CarryPayload(p.getId(), now);
                ServerPlayNetworking.send(p, payload);
                for (ServerPlayerEntity other : PlayerLookup.tracking(p)) {
                    if (other != p) ServerPlayNetworking.send(other, payload);
                }
            }
        });

        EntityTrackingEvents.START_TRACKING.register((entity, viewer) -> {
            if (entity instanceof ServerPlayerEntity p) {
                ServerPlayNetworking.send(viewer, new CarryPayload(p.getId(), LAST.getOrDefault(p.getUuid(), 0)));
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
