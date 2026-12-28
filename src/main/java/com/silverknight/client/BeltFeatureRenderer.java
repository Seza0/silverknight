package com.silverknight.client;

import com.silverknight.SilverKnight;
import com.silverknight.Weapons;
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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

public class BeltFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private static final float GREAT_GUARD = -5.92f;
    private static final float LONG_GUARD = -1.12f;
    private static final float RAPIER_GUARD = -1.12f;
    private static final float DAGGER_GUARD = 8.00f;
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
        var trinkets = TrinketsApi.getTrinketComponent(player);
        if (trinkets.isEmpty()) return;
        boolean silverBelt = trinkets.get().isEquipped(SilverKnight.BELT);
        boolean belt = trinkets.get().isEquipped(Weapons.SWORD_BELT);
        boolean sling = trinkets.get().isEquipped(Weapons.GUN_SLING);
        if (!silverBelt && !belt && !sling) return;

        SwordSwing swing = SilverKnightClient.SWING.get(player.getId());
        if (swing == null) return;
        float sway = swing.out(tickDelta) - 8;   // extra outward swing
        float lean = swing.back(tickDelta) - 55; // extra backward swing
        int carried = SilverKnightClient.CARRIED.getOrDefault(player.getId(), 0);

        if (silverBelt) worn(SilverKnight.BELT, 10.5f, 0, matrices, vertices, light, player);
        // the leather belt hangs loosely and jiggles with each step
        if (belt) worn(Weapons.SWORD_BELT, 8f + Math.max(0, lean) * 0.006f, sway * 0.12f, matrices, vertices, light, player);
        if (sling) worn(Weapons.GUN_SLING, 8f, 0, matrices, vertices, light, player);

        // Every weapon has its own place so that blades cannot cross:
        // x (left +), y, z (back +), outward angle, backward angle. Weapons on one side swing together.
        // Every weapon hangs from its own strap, close against the belt:
        // x (left +), y, z (back +), outward angle, backward angle. Weapons on one side swing together.
        if ((belt || silverBelt) && has(carried, 0)) {
            strap(4.9f, 11, 1.2f, matrices, vertices, light, player);
            hang(SilverKnight.SWORD, 4.9f, 11, 1.2f, 3 + sway, 46 + lean, 0.65f, -2f, 90,
                    matrices, vertices, light, player);
        }
        if (belt) {
            if (has(carried, 1)) {
                strap(5.8f, 11, -0.6f, matrices, vertices, light, player);
                hang(Weapons.GREATSWORD, 5.8f, 11, -0.6f, 7 + sway, 62 + lean * 0.6f, 0.65f, GREAT_GUARD, 90,
                        matrices, vertices, light, player);
            }
            if (has(carried, 2)) {
                strap(-4.9f, 11, 1.2f, matrices, vertices, light, player);
                hang(Weapons.LONGSWORD, -4.9f, 11, 1.2f, -(3 + sway), 54 + lean, 0.55f, LONG_GUARD, 90,
                        matrices, vertices, light, player);
            }
            if (has(carried, 3)) {
                strap(-5.8f, 11, -0.6f, matrices, vertices, light, player);
                hang(Weapons.RAPIER, -5.8f, 11, -0.6f, -(8 + sway), 38 + lean, 0.5f, RAPIER_GUARD, 90,
                        matrices, vertices, light, player);
            }
            // the scabbard always hangs flat against the front of the right hip
            float scabbard = (32 - (DAGGER_GUARD)) * 0.34f;
            float tip = -1 - Math.min(1, limbDistance) * 10; // lifts forward as the legs stride
            strap(-3.0f, 11, -2.9f, matrices, vertices, light, player);
            hang(Weapons.DAGGER_SCABBARD, -3.0f, 11, -2.9f, -(3 + sway * 0.3f), tip,
                    scabbard / 48f * 1.08f, -16f, 0, matrices, vertices, light, player);
            if (has(carried, 4)) {
                hang(Weapons.DAGGER, -3.0f, 11, -2.9f, -(3 + sway * 0.3f), tip, 0.34f, DAGGER_GUARD, 0,
                        matrices, vertices, light, player);
            }
        }
        if (sling) {
            if (has(carried, 5)) { // rifle diagonally across the back, muzzle over the right shoulder
                matrices.push();
                getContextModel().body.rotate(matrices);
                matrices.translate(0, (5f + sway * 0.03f) / 16f, 4.0f / 16f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-48 + sway * 0.2f));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
                matrices.scale(0.55f, 0.55f, 0.55f);
                draw(new ItemStack(Weapons.RIFLE), matrices, vertices, light, player);
                matrices.pop();
            }
            if (has(carried, 6)) { // pistol muzzle-down in the side pocket
                matrices.push();
                getContextModel().body.rotate(matrices);
                matrices.translate(3.4f / 16f, 10.6f / 16f, -4.2f / 16f);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90 + lean * 0.1f));
                matrices.scale(0.2f, 0.2f, 0.2f);
                draw(new ItemStack(Weapons.PISTOL), matrices, vertices, light, player);
                matrices.pop();
            }
        }
    }

    private static boolean has(int mask, int bit) {
        return (mask & (1 << bit)) != 0;
    }

    /** Draws a belt around the torso; its model centre sits {@code y} pixels below the neck. */
    private void worn(Item item, float y, float roll, MatrixStack matrices, VertexConsumerProvider vertices,
                      int light, AbstractClientPlayerEntity player) {
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(0, y / 16f, 0);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(roll));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
        draw(new ItemStack(item), matrices, vertices, light, player);
        matrices.pop();
    }

    /** A leather loop from the belt down to the weapon, so nothing floats. */
    private void strap(float x, float y, float z, MatrixStack matrices, VertexConsumerProvider vertices,
                       int light, AbstractClientPlayerEntity player) {
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(x / 16f, y / 16f, z / 16f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180));
        draw(new ItemStack(Weapons.BELT_FROG), matrices, vertices, light, player);
        matrices.pop();

        float reach = Math.abs(x) - 4.5f; // how far it sits outside the belt
        if (reach <= 0) return;
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(Math.signum(x) * (4.5f + reach / 2) / 16f, (y - 1) / 16f, z / 16f);
        matrices.scale((reach + 0.4f) / 16f, 1, 1);
        draw(new ItemStack(Weapons.BELT_LINK), matrices, vertices, light, player);
        matrices.pop();
    }

    private void hang(Item item, float x, float y, float z, float out, float back, float scale, float pivotY,
                      float faceYaw, MatrixStack matrices, VertexConsumerProvider vertices, int light,
                      AbstractClientPlayerEntity player) {
        matrices.push();
        getContextModel().body.rotate(matrices);
        matrices.translate(x / 16f, y / 16f, z / 16f);
        // cancel the crouch lean so it hangs by gravity
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(-getContextModel().body.pitch));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-out));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(back));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(faceYaw));
        matrices.scale(scale, scale, scale);
        matrices.translate(0, -(pivotY - 8f) / 16f, 0);
        draw(new ItemStack(item), matrices, vertices, light, player);
        matrices.pop();
    }

    private void draw(ItemStack stack, MatrixStack matrices, VertexConsumerProvider vertices, int light,
                      AbstractClientPlayerEntity player) {
        items.renderItem(stack, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV,
                matrices, vertices, player.getWorld(), player.getId());
    }
}
