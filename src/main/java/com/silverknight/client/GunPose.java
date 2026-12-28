package com.silverknight.client;

import com.silverknight.Weapons;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import java.util.HashMap;
import java.util.Map;

/** Eases the arms into and out of the aiming pose, and springs back after each shot. */
public class GunPose {
    private static final Map<Integer, GunPose> ALL = new HashMap<>();

    private float aim, prevAim;
    private float kick, prevKick, kickV;
    private boolean rifle;

    public static GunPose of(int entityId) {
        return ALL.computeIfAbsent(entityId, id -> new GunPose());
    }

    static void clear() {
        ALL.clear();
    }

    void fire() {
        kickV += 0.55f;
    }

    void tick(PlayerEntity p) {
        prevAim = aim;
        prevKick = kick;
        boolean holdsRifle = p.getMainHandStack().isOf(Weapons.RIFLE);
        boolean holds = holdsRifle || p.getMainHandStack().isOf(Weapons.PISTOL);
        if (holds) rifle = holdsRifle;
        aim += ((holds ? 1 : 0) - aim) * 0.35f;
        kickV = (kickV - kick * 0.35f) * 0.6f;
        kick = MathHelper.clamp(kick + kickV, -0.15f, 1f);
    }

    public float aim(float delta) {
        return MathHelper.lerp(delta, prevAim, aim);
    }

    public float kick(float delta) {
        return MathHelper.lerp(delta, prevKick, kick);
    }

    public boolean isRifle() {
        return rifle;
    }
}
