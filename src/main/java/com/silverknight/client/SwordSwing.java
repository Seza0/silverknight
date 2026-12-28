package com.silverknight.client;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

/** Damped spring that makes the hanging sword lag and bounce like a heavy object. Angles in degrees. */
public class SwordSwing {
    private float back = 55, backV, prevBack = 55;
    private float out = 8, outV, prevOut = 8;
    private int step;

    public void tick(PlayerEntity p) {
        prevBack = back;
        prevOut = out;
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ, dy = p.getY() - p.prevY;
        float yaw = p.bodyYaw * MathHelper.RADIANS_PER_DEGREE;
        float forward = (float) (-dx * MathHelper.sin(yaw) + dz * MathHelper.cos(yaw));
        float turn = MathHelper.wrapDegrees(p.bodyYaw - p.prevBodyYaw);
        float speed = (float) Math.sqrt(dx * dx + dz * dz);

        float targetBack = 55 + forward * 55 + (p.isInSneakingPose() ? 14 : 0);
        float targetOut = 8 + Math.min(Math.abs(turn), 30) * 0.5f;

        // a little kick on every footstep, jump and fall
        if (p.isOnGround() && speed > 0.05f && ++step % (p.isSprinting() ? 4 : 6) == 0) {
            backV += speed * 14;
            outV += speed * 8;
        }
        backV += (float) MathHelper.clamp(-dy * 9, -7, 7);
        outV += (float) MathHelper.clamp(Math.abs(dy) * 4, 0, 4);

        backV = (backV + (targetBack - back) * 0.14f) * 0.80f;
        outV = (outV + (targetOut - out) * 0.18f) * 0.78f;
        back = MathHelper.clamp(back + backV, 35, 100);
        out = MathHelper.clamp(out + outV, 4, 35);
    }

    public float back(float delta) {
        return MathHelper.lerp(delta, prevBack, back);
    }

    public float out(float delta) {
        return MathHelper.lerp(delta, prevOut, out);
    }
}
