package com.silverknight;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Right click to fire. Ammunition never runs out. */
public class GunItem extends Item {
    private final float damage;
    private final int cooldown;
    private final float speed;
    private final float spread;

    public GunItem(Settings settings, float damage, int cooldown, float speed, float spread) {
        super(settings);
        this.damage = damage;
        this.cooldown = cooldown;
        this.speed = speed;
        this.spread = spread;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(this)) return TypedActionResult.fail(stack);
        user.getItemCooldownManager().set(this, cooldown);
        if (!world.isClient) {
            BulletEntity bullet = new BulletEntity(world, user, damage);
            bullet.setVelocity(user, user.getPitch(), user.getYaw(), 0, speed, spread);
            world.spawnEntity(bullet);
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1.0f,
                    cooldown > 10 ? 0.7f : 1.5f);
            if (user instanceof ServerPlayerEntity shooter) {
                ShotPayload shot = new ShotPayload(shooter.getId());
                ServerPlayNetworking.send(shooter, shot);
                for (ServerPlayerEntity other : PlayerLookup.tracking(shooter)) {
                    if (other != shooter) ServerPlayNetworking.send(other, shot);
                }
            }
        }
        return TypedActionResult.consume(stack);
    }
}
