package com.silverknight.mixin;

import com.silverknight.client.GunPose;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Third person gun holding pose. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void silverknight$aim(T entity, float limbAngle, float limbDistance, float age,
                                  float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof PlayerEntity)) return;
        GunPose pose = GunPose.of(entity.getId());
        float delta = MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(false);
        float aim = pose.aim(delta);
        if (aim < 0.01f) return;
        float kick = pose.kick(delta);
        float breathe = MathHelper.sin(age * 0.07f) * 0.025f;

        PlayerEntityModel<?> model = (PlayerEntityModel<?>) (Object) this;
        float pitch = model.head.pitch - MathHelper.HALF_PI + breathe - kick * 0.45f;
        float yaw = model.head.yaw;
        silverknight$blend(model.rightArm, pitch, yaw - 0.08f, aim);
        if (pose.isRifle()) {
            silverknight$blend(model.leftArm, pitch + 0.1f, yaw + 0.75f, aim);
        } else {
            silverknight$blend(model.leftArm, pitch + 0.18f, yaw + 0.55f, aim);
        }
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
    }

    private static void silverknight$blend(ModelPart arm, float pitch, float yaw, float t) {
        arm.pitch = MathHelper.lerp(t, arm.pitch, pitch);
        arm.yaw = MathHelper.lerp(t, arm.yaw, yaw);
        arm.roll = MathHelper.lerp(t, arm.roll, 0);
    }
}
