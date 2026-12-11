package com.justys.mygirlfriendsmod.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Milk that went off. Right-click to pour it out and get your bucket back. */
public class SpoiledMilkBucketItem extends Item {
	public SpoiledMilkBucketItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		player.setItemInHand(hand, new ItemStack(Items.BUCKET));
		return InteractionResult.SUCCESS;
	}
}
