package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.StoveBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Remembers when the stove's fuel runs out (same idea as the icebox's ice). */
public class StoveBlockEntity extends BlockEntity {
	/** At most 1 real hour of fuel. */
	public static final long MAX_BURN = 72000;
	private long burnUntil;

	public StoveBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.STOVE, pos, state);
	}

	public long ticksLeft(Level level) {
		return Math.max(0, burnUntil - level.getGameTime());
	}

	public void addFuel(ServerLevel level, int ticks) {
		long now = level.getGameTime();
		burnUntil = Math.min(Math.max(burnUntil, now) + ticks, now + MAX_BURN);
		setChanged();
		updateLit(level);
	}

	public void updateLit(ServerLevel level) {
		boolean lit = ticksLeft(level) > 0;
		BlockState state = getBlockState();
		if (state.getValue(StoveBlock.LIT) != lit) {
			level.setBlock(worldPosition, state.setValue(StoveBlock.LIT, lit), 3);
		}
		if (lit) {
			level.scheduleTick(worldPosition, state.getBlock(), (int) Math.min(ticksLeft(level), Integer.MAX_VALUE));
		}
	}

	public void showStatus(Player player) {
		Level level = getLevel();
		if (level == null) return;
		long ticks = ticksLeft(level);
		player.sendOverlayMessage(ticks <= 0
				? Component.translatable("message.my_girlfriends_mod.stove.no_fuel")
				: Component.translatable("message.my_girlfriends_mod.stove.fuel", Math.max(1, ticks / 20)));
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		burnUntil = input.getLongOr("BurnUntil", 0L);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putLong("BurnUntil", burnUntil);
	}
}
