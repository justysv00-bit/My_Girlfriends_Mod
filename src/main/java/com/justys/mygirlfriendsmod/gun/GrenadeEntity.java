package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

// the grenade the grenade launcher shoots. it flies like a thrown snowball (an arc, it drops) and
// blows up on the first thing it touches, a block or a mob. it looks like the grenade item
public class GrenadeEntity extends ThrowableBallProjectile {
	// how big the boom is (tnt is 4, a creeper is 3)
	public static final float POWER = 2.8F;

	public GrenadeEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public GrenadeEntity(Level level, LivingEntity shooter, ItemStack stack) {
		super(GunEntities.GRENADE, shooter, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.GRENADE;
	}

	// the hit itself doesnt hurt, the explosion does all of it
	@Override
	protected int getDamage(EntityHitResult hit) {
		return 0;
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (this.level() instanceof ServerLevel level) {
			// NONE = it hurts and throws mobs and players but doesnt blow holes in the world, so
			// nobody can wreck a build with it. change it to TNT if u want it to break blocks
			level.explode(this, this.getX(), this.getY(), this.getZ(), POWER, Level.ExplosionInteraction.NONE);
			this.discard();
		}
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
