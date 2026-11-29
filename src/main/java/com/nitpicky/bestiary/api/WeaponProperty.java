package com.nitpicky.bestiary.api;

import com.nitpicky.bestiary.Bestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The property a hit carries. Items get theirs from the item tags
 * bestiary:weapon_property/slash, /stab and /strike (data packs can extend them).
 * Bare hands and untagged items hit as Strike. Arrows and tridents hit as Stab.
 */
public enum WeaponProperty {
    SLASH, STAB, STRIKE, NONE;

    public static final TagKey<Item> SLASH_ITEMS = TagKey.create(Registries.ITEM, Bestiary.id("weapon_property/slash"));
    public static final TagKey<Item> STAB_ITEMS = TagKey.create(Registries.ITEM, Bestiary.id("weapon_property/stab"));
    public static final TagKey<Item> STRIKE_ITEMS = TagKey.create(Registries.ITEM, Bestiary.id("weapon_property/strike"));

    public static WeaponProperty of(ItemStack stack) {
        if (stack.isEmpty()) return STRIKE;
        if (stack.is(SLASH_ITEMS)) return SLASH;
        if (stack.is(STAB_ITEMS)) return STAB;
        return STRIKE;
    }

    /** Property of a damage source; NONE for environmental damage (fall, fire, ...). */
    public static WeaponProperty of(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof AbstractArrow) return STAB;
        if (direct instanceof Projectile) return STRIKE;
        if (direct instanceof LivingEntity living) return of(living.getMainHandItem());
        return NONE;
    }
}
