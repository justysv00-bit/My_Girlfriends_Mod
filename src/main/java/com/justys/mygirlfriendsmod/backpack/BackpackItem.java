package com.justys.mygirlfriendsmod.backpack;

import com.justys.mygirlfriendsmod.food.Freshness;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A backpack: right-click it in your hand to open extra storage.
 *
 * The items live on the backpack item itself (the vanilla "container" data component,
 * the same one shulker boxes use), so they stay inside when you drop it, put it in a
 * chest, die with it, or upgrade it to the next tier.
 *
 * Multiplayer: the inventory is only ever opened and changed on the server.
 * The client just gets a normal vanilla chest screen. See BackpackMenu for the anti-dupe rules.
 */
public class BackpackItem extends Item {
	private final BackpackTier tier;

	public BackpackItem(BackpackTier tier, Properties properties) {
		super(properties);
		this.tier = tier;
	}

	public BackpackTier tier() {
		return tier;
	}

	public static boolean isBackpack(ItemStack stack) {
		return stack.getItem() instanceof BackpackItem;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel) {
			ItemStack backpack = player.getItemInHand(hand);
			// Which inventory slot the backpack is in, so the menu can lock that slot while it's open.
			int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND;

			BackpackContainer contents = new BackpackContainer(backpack, tier.slots());
			// Food inside a backpack spoils at normal speed. Its "made" time is stored on each item,
			// so we only need to swap out anything that went off while the backpack was closed.
			Freshness.update(contents, level.getGameTime());

			player.openMenu(new SimpleMenuProvider(
					(containerId, inventory, p) -> new BackpackMenu(containerId, inventory, contents, tier, backpack, slot),
					backpack.getHoverName()));
		}
		return InteractionResult.SUCCESS;
	}
}
