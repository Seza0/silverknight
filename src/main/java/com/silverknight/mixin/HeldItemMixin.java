package com.silverknight.mixin;

import com.silverknight.GunItem;
import com.silverknight.client.GunPose;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** First person recoil and gentle sway. */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void silverknight$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                     float swing, ItemStack stack, float equip, MatrixStack matrices,
                                     VertexConsumerProvider vertices, int light, CallbackInfo ci) {
        matrices.push();
        if (!(stack.getItem() instanceof GunItem)) return;
        float kick = GunPose.of(player.getId()).kick(tickDelta);
        float breathe = MathHelper.sin((player.age + tickDelta) * 0.08f) * 0.006f;
        matrices.translate(0, breathe + kick * 0.04f, kick * 0.22f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(kick * 6));
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void silverknight$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                    float swing, ItemStack stack, float equip, MatrixStack matrices,
                                    VertexConsumerProvider vertices, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
