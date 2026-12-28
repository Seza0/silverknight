package com.silverknight.mixin;

import com.silverknight.Weapons;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Crouch with the rifle in first person to look through the scope. */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class ScopeMixin {
    @Inject(method = "getFovMultiplier", at = @At("RETURN"), cancellable = true)
    private void silverknight$scope(CallbackInfoReturnable<Float> cir) {
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;
        if (player.isSneaking() && player.getMainHandStack().isOf(Weapons.RIFLE)
                && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) {
            cir.setReturnValue(cir.getReturnValueF() * 0.3f);
        }
    }
}
