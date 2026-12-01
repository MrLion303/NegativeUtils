package com.negative.negativeutils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rift visual de evento: no tiene interacción ni efectos y desaparece a los tres minutos.
 */
public final class RiftEventEntity extends PathfinderMob {
    private static final long LIFETIME_TICKS = 20L * 60L * 3L;

    private long expiresAt = -1L;

    public RiftEventEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
        setNoAi(true);
        setNoGravity(true);
        setPersistenceRequired();
        setNoPhysics(true);

        if (level instanceof ServerLevel serverLevel) {
            expiresAt = serverLevel.getGameTime() + LIFETIME_TICKS;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 1.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    @Override
    protected void registerGoals() {
        // Entidad puramente decorativa.
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        setNoPhysics(true);
        setDeltaMovement(Vec3.ZERO);

        if (!level().isClientSide && level() instanceof ServerLevel serverLevel) {
            if (expiresAt <= 0L) {
                expiresAt = serverLevel.getGameTime() + LIFETIME_TICKS;
            } else if (serverLevel.getGameTime() >= expiresAt) {
                discard();
            }
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (expiresAt > 0L) {
            tag.putLong("ExpiresAt", expiresAt);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ExpiresAt")) {
            expiresAt = tag.getLong("ExpiresAt");
        }
    }
}
