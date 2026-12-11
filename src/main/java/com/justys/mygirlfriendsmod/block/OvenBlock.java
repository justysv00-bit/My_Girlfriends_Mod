package com.justys.mygirlfriendsmod.block;

import com.justys.mygirlfriendsmod.block.entity.ModBlockEntities;
import com.justys.mygirlfriendsmod.block.entity.OvenBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The oven block. AbstractFurnaceBlock already gives us everything a furnace has:
 * facing direction, the LIT state, fuel and cooking, and hopper support.
 * We only say which block entity to use and how to open its screen.
 */
public class OvenBlock extends AbstractFurnaceBlock {
	public static final MapCodec<OvenBlock> CODEC = simpleCodec(OvenBlock::new);

	public OvenBlock(Properties properties) {
		super(properties);
	}

	@Override
	public MapCodec<OvenBlock> codec() {
		return CODEC;
	}

	/** Each placed oven gets its own block entity, which stores its items, fuel and bake progress. */
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new OvenBlockEntity(pos, state);
	}

	/** Makes the oven "tick" (update every game tick) on the server, which is where baking happens. */
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createFurnaceTicker(level, type, ModBlockEntities.OVEN);
	}

	/** Right-clicking opens the oven screen. */
	@Override
	protected void openContainer(Level level, BlockPos pos, Player player) {
		if (level.getBlockEntity(pos) instanceof OvenBlockEntity oven) {
			player.openMenu((MenuProvider) oven);
		}
	}

	/** Client-only visuals: a little steam rises from the top while the oven is on. */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		if (random.nextInt(4) == 0) {
			double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
			double y = pos.getY() + 1.0;
			double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
			level.addParticle(ParticleTypes.WHITE_SMOKE, x, y, z, 0.0, 0.02, 0.0);
		}
	}
}
