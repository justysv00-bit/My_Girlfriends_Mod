package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Freshness;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;

/**
 * The sourdough starter is alive, a bit like a pet.
 *
 * - Right-click with Flour in your inventory to feed it. Feed it at least every 3 Minecraft days
 *   (4x longer in a cold icebox) or it goes dormant. Its "freshness" is how hungry it is.
 * - A dormant starter wakes up when you feed it.
 * - Using it in a recipe doesn't use it up: you get the starter back (only the active one works).
 */
public class SourdoughStarterItem extends Item {
	private final boolean dormant;

	public SourdoughStarterItem(boolean dormant, Properties properties) {
		super(properties);
		this.dormant = dormant;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack starter = player.getItemInHand(hand);
		ItemStack flour = ItemStack.EMPTY;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(ModItems.FLOUR)) {
				flour = player.getInventory().getItem(i);
				break;
			}
		}
		if (flour.isEmpty()) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.starter.need_flour"));
			}
			return InteractionResult.FAIL;
		}
		if (!level.isClientSide()) {
			if (!player.getAbilities().instabuild) {
				flour.shrink(1);
			}
			ItemStack fed = dormant ? new ItemStack(KitchenItems.SOURDOUGH_STARTER) : starter;
			fed.set(ModComponents.FRESHNESS, Freshness.stampTime(level.getGameTime()));
			if (dormant) {
				player.setItemInHand(hand, fed);
			}
			level.playSound(null, player.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.5f, 1.4f);
			player.sendOverlayMessage(Component.translatable(dormant
					? "message.my_girlfriends_mod.starter.woke_up"
					: "message.my_girlfriends_mod.starter.fed"));
		}
		return InteractionResult.SUCCESS;
	}

	/** Recipes give the active starter back. */
	@Override
	public ItemStackTemplate getCraftingRemainder(ItemStack stack) {
		if (dormant) return null;
		return ItemStackTemplate.fromNonEmptyStack(stack.copyWithCount(1));
	}
}
