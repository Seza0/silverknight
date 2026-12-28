package com.silverknight.client;

import com.silverknight.SheathPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SilverKnightClient implements ClientModInitializer {
    static final Set<Integer> SHEATHED = new HashSet<>();
    static final Map<Integer, SwordSwing> SWING = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SheathPayload.ID, (payload, context) -> {
            if (payload.sheathed()) SHEATHED.add(payload.entityId());
            else SHEATHED.remove(payload.entityId());
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.isPaused()) return;
            for (PlayerEntity p : client.world.getPlayers()) {
                SWING.computeIfAbsent(p.getId(), id -> new SwordSwing()).tick(p);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SHEATHED.clear();
            SWING.clear();
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer player) {
                helper.register(new BeltFeatureRenderer(player, context.getItemRenderer()));
            }
        });
    }
}
