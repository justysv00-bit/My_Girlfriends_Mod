package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.IceboxBlock;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.Perishable;
import com.justys.mygirlfriendsmod.food.Proofing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stores the icebox's 27 items and when its ice runs out.
 *
 * We never count down every tick. We just save the game time when the cold ends
 * ("coldUntil"). Anything that needs to know compares it with the current time.
 * That's cheap, and it still works if the chunk was unloaded for a while.
 */
public class IceboxBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOTS = 27;
	/** One Minecraft day = 24,000 ticks = 20 real minutes. */
	public static final int DAY = 24000;
	/** Never store more than 100 days of cold. */
	public static final long MAX_COLD = 100L * DAY;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private long coldUntil = 0;
	/** Last time we aged the food inside (game time). */
	private long lastAgedAt = -1;

	public IceboxBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.ICEBOX, pos, state);
	}

	/** How many ticks of cold one item gives (before biome speed). 0 = not ice. */
	public static int coldTicksFor(ItemStack stack) {
		if (stack.is(Items.BLUE_ICE)) return 81 * DAY;
		if (stack.is(Items.PACKED_ICE)) return 9 * DAY;
		if (stack.is(Items.ICE)) return DAY;
		if (stack.is(Items.SNOW_BLOCK)) return DAY / 4;
		return 0;
	}

	/** Ice melts 4x faster in the Nether, 2x in hot biomes, and half as fast in snowy ones. */
	private double meltSpeed(Level level) {
		if (level.dimension() == Level.NETHER) return 4.0;
		float temperature = level.getBiome(worldPosition).value().getBaseTemperature();
		if (temperature >= 1.5f) return 2.0;   // desert, badlands, savanna
		if (temperature < 0.15f) return 0.5;   // snowy plains, ice spikes, frozen peaks...
		return 1.0;
	}

	public boolean isCold(Level level) {
		return level.getGameTime() < coldUntil;
	}

	public long coldTicksLeft(Level level) {
		return Math.max(0, coldUntil - level.getGameTime());
	}

	public void addIce(ServerLevel level, int baseTicks) {
		long now = level.getGameTime();
		long added = (long) (baseTicks / meltSpeed(level));
		coldUntil = Math.min(Math.max(coldUntil, now) + added, now + MAX_COLD);
		setChanged();
		updateColdState(level);
	}

	/** Make the COLD block state match the ice, and wake up again when the ice runs out. */
	public void updateColdState(ServerLevel level) {
		boolean cold = isCold(level);
		BlockState state = getBlockState();
		if (state.getValue(IceboxBlock.COLD) != cold) {
			level.setBlock(worldPosition, state.setValue(IceboxBlock.COLD, cold), 3);
		}
		if (cold) {
			level.scheduleTick(worldPosition, state.getBlock(), (int) Math.min(coldTicksLeft(level), Integer.MAX_VALUE));
		}
	}

	/** Shows "Ice: 18 min left" (real minutes) above the hotbar. */
	public void showStatus(Player player) {
		Level level = getLevel();
		if (level == null) return;
		long ticks = coldTicksLeft(level);
		Component message;
		if (ticks <= 0) {
			message = Component.translatable("message.my_girlfriends_mod.icebox.no_ice");
		} else if (ticks >= 72000) { // 1 real hour or more
			message = Component.translatable("message.my_girlfriends_mod.icebox.hours", ticks / 72000, (ticks % 72000) / 1200);
		} else {
			message = Component.translatable("message.my_girlfriends_mod.icebox.minutes", Math.max(1, ticks / 1200));
		}
		player.sendOverlayMessage(message);
	}

	// ---------- Keeping food cold ----------

	/**
	 * Runs every tick on the server, but only does work every 5 seconds.
	 * Food inside ages at the icebox speed for the part of that time the icebox was cold,
	 * and at normal speed for the rest. Then spoiled food turns rotten.
	 */
	public void serverTick(ServerLevel level) {
		long now = level.getGameTime();
		if (now % 100 != 0) return;
		if (lastAgedAt < 0 || lastAgedAt > now) {
			lastAgedAt = now;
			return;
		}
		long elapsed = now - lastAgedAt;
		long coldTime = Math.max(0, Math.min(coldUntil - lastAgedAt, elapsed));
		for (ItemStack stack : items) {
			Perishable p = Freshness.get(stack);
			if (p != null) {
				Freshness.age(stack, coldTime, p.iceboxRate());
			}
			Proofing.age(stack, coldTime, 0.25); // dough rises 4x slower in the cold
		}
		lastAgedAt = now;
		Freshness.update(this, now);
		setChanged();
	}

	// ---------- Container plumbing ----------

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.my_girlfriends_mod.icebox");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return SLOTS;
	}

	/** For now the icebox uses the normal 3-row chest screen. A custom screen with an ice gauge comes later. */
	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return ChestMenu.threeRows(containerId, inventory, this);
	}

	// ---------- Saving and loading ----------

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		coldUntil = input.getLongOr("ColdUntil", 0L);
		lastAgedAt = input.getLongOr("LastAgedAt", -1L);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putLong("ColdUntil", coldUntil);
		output.putLong("LastAgedAt", lastAgedAt);
	}
}
