package com.silverknight;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** A fast golden bullet that flies straight. */
public class BulletEntity extends ThrownItemEntity {
    private float damage = 8;

    public BulletEntity(EntityType<? extends BulletEntity> type, World world) {
        super(type, world);
    }

    public BulletEntity(World world, LivingEntity owner, float damage) {
        super(Weapons.BULLET_ENTITY, owner, world);
        this.damage = damage;
    }

    @Override
    protected Item getDefaultItem() {
        return Weapons.GOLD_BULLET;
    }

    @Override
    protected double getGravity() {
        return 0.005;
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            getWorld().addParticle(ParticleTypes.WAX_ON, getX(), getY(), getZ(), 0, 0, 0);
        } else if (age > 60) {
            discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        hit.getEntity().damage(getDamageSources().thrown(this, getOwner()), damage);
    }

    @Override
    protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!getWorld().isClient) discard();
    }
}
