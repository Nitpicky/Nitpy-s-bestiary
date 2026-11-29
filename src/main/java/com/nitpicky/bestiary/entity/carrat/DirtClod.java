package com.nitpicky.bestiary.entity.carrat;

import com.nitpicky.bestiary.api.WeaponProperty;
import com.nitpicky.bestiary.entity.BestiaryCreature;
import com.nitpicky.bestiary.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** A clod of dirt kicked by a Carrat's Dirt kick. Stab property, like all Carrat attacks. */
public class DirtClod extends ThrowableItemProjectile {
    public static final float DAMAGE = 2f;

    public DirtClod(EntityType<? extends DirtClod> type, Level level) {
        super(type, level);
    }

    public DirtClod(Level level, LivingEntity owner) {
        super(ModEntities.DIRT_CLOD.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.DIRT;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity hit && !(hit instanceof Carrat)
                && getOwner() instanceof BestiaryCreature owner) {
            owner.strike(hit, DAMAGE, WeaponProperty.STAB);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) {
            ((ServerLevel) level()).sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
                    getX(), getY(), getZ(), 14, 0.2, 0.15, 0.2, 0.1);
            playSound(SoundEvents.ROOTED_DIRT_BREAK, 0.8f, 1.1f);
            discard();
        }
    }
}
