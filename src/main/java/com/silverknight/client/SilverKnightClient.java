package com.silverknight.client;

import com.silverknight.CarryPayload;
import com.silverknight.ShotPayload;
import com.silverknight.Weapons;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import java.util.HashMap;
import java.util.Map;

public class SilverKnightClient implements ClientModInitializer {
    static final Map<Integer, Integer> CARRIED = new HashMap<>();
    static final Map<Integer, SwordSwing> SWING = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CarryPayload.ID,
                (payload, context) -> CARRIED.put(payload.entityId(), payload.mask()));
        ClientPlayNetworking.registerGlobalReceiver(ShotPayload.ID,
                (payload, context) -> GunPose.of(payload.entityId()).fire());
        EntityRendererRegistry.register(Weapons.BULLET_ENTITY,
                ctx -> new FlyingItemEntityRenderer<>(ctx, 0.6f, true));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.isPaused()) return;
            for (PlayerEntity p : client.world.getPlayers()) {
                SWING.computeIfAbsent(p.getId(), id -> new SwordSwing()).tick(p);
                GunPose.of(p.getId()).tick(p);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            CARRIED.clear();
            GunPose.clear();
            SWING.clear();
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer player) {
                helper.register(new BeltFeatureRenderer(player, context.getItemRenderer()));
            }
        });
    }
}
