package com.silverknight.client;

import com.silverknight.SilverKnight;
import dev.emi.trinkets.api.TrinketsApi;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

public class BeltFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    /** Size of the sword on the hip. */
    private static final float SCALE = 0.65f;
    /** Height of the crossguard in the sword model (model units). */
    private static final float GUARD_Y = -2f;

    private final ItemRenderer items;

    public BeltFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context,
            ItemRenderer items) {
        super(context);
        this.items = items;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance,
                       float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (player.isInvisible()) return;
        boolean belted = TrinketsApi.getTrinketComponent(player)
                .map(c -> c.isEquipped(SilverKnight.BELT)).orElse(false);
        if (!belted) return;

        // Belt: follows the torso. Model centre sits 8px below the neck, belt band at its middle.
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(0, 10.5f / 16f, 0);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
        draw(new ItemStack(SilverKnight.BELT), matrices, vertices, light, player);
        matrices.pop();

        if (!SilverKnightClient.SHEATHED.contains(player.getId())) return;
        SwordSwing swing = SilverKnightClient.SWING.get(player.getId());
        if (swing == null) return;

        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(5.6f / 16f, 11f / 16f, 0);
        // cancel the crouch lean so the blade hangs by gravity
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-getContextModel().body.pitch));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-swing.out(tickDelta)));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(swing.back(tickDelta)));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
        matrices.scale(SCALE, SCALE, SCALE);
        matrices.translate(0, -(GUARD_Y - 8f) / 16f, 0);
        draw(new ItemStack(SilverKnight.SWORD), matrices, vertices, light, player);
        matrices.pop();
    }

    private void draw(ItemStack stack, MatrixStack matrices, VertexConsumerProvider vertices, int light,
                      AbstractClientPlayerEntity player) {
        items.renderItem(stack, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV,
                matrices, vertices, player.getWorld(), player.getId());
    }
}
