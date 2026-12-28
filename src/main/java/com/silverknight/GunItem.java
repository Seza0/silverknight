package com.silverknight;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.joml.Vector3f;

/**
 * Right click to fire. Each shot uses one Gold Bullet (none in creative).
 * The hit is instant: a ray along the player's aim, drawn as a golden tracer.
 */
public class GunItem extends Item {
    private static final double RANGE = 128;
    private final float damage;
    private final int cooldown;

    public GunItem(Settings settings, float damage, int cooldown) {
        super(settings);
        this.damage = damage;
        this.cooldown = cooldown;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.getItemCooldownManager().isCoolingDown(this)) return TypedActionResult.fail(stack);

        if (!user.getAbilities().creativeMode) {
            ItemStack ammo = ItemStack.EMPTY;
            for (int i = 0; i < user.getInventory().size(); i++) {
                if (user.getInventory().getStack(i).isOf(Weapons.GOLD_BULLET)) {
                    ammo = user.getInventory().getStack(i);
                    break;
                }
            }
            if (ammo.isEmpty()) {
                if (world.isClient) user.sendMessage(Text.translatable("message.silverknight.no_ammo"), true);
                return TypedActionResult.fail(stack);
            }
            if (!world.isClient) ammo.decrement(1);
        }

        user.getItemCooldownManager().set(this, cooldown);
        if (world instanceof ServerWorld server) fire(server, user);
        return TypedActionResult.consume(stack);
    }

    private void fire(ServerWorld world, PlayerEntity user) {
        Vec3d start = user.getEyePos();
        Vec3d look = user.getRotationVec(1);
        Vec3d end = start.add(look.multiply(RANGE));

        HitResult block = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
        if (block.getType() != HitResult.Type.MISS) end = block.getPos();

        EntityHitResult hit = ProjectileUtil.getEntityCollision(world, user, start, end,
                user.getBoundingBox().stretch(end.subtract(start)).expand(1),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator());
        if (hit != null) {
            Entity target = hit.getEntity();
            end = target.getBoundingBox().getCenter();
            target.timeUntilRegen = 0; // every bullet counts, even in quick succession
            target.damage(world.getDamageSources().playerAttack(user), damage);
            world.spawnParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 16, 0.2, 0.3, 0.2, 0.2);
        }

        // golden tracer, starting just below and ahead of the eyes
        Vec3d muzzle = start.add(look.multiply(1.2)).add(0, -0.18, 0);
        Vec3d path = end.subtract(muzzle);
        int steps = (int) Math.min(200, path.length() * 3);
        DustParticleEffect gold = new DustParticleEffect(new Vector3f(1.0f, 0.78f, 0.22f), 0.6f);
        for (int i = 0; i <= steps; i++) {
            Vec3d p = muzzle.add(path.multiply((double) i / Math.max(1, steps)));
            world.spawnParticles(gold, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        world.spawnParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 4, 0.05, 0.05, 0.05, 0.01);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1.0f, cooldown > 10 ? 0.7f : 1.5f);

        if (user instanceof ServerPlayerEntity shooter) {
            ShotPayload shot = new ShotPayload(shooter.getId());
            ServerPlayNetworking.send(shooter, shot);
            for (ServerPlayerEntity other : PlayerLookup.tracking(shooter)) {
                if (other != shooter) ServerPlayNetworking.send(other, shot);
            }
        }
    }
}
