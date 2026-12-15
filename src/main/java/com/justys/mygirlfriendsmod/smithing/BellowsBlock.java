package com.justys.mygirlfriendsmod.smithing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Leather bellows. Place next to a forge and right-click to pump air into the fire:
 * it gets much hotter for a few seconds. Pumping is hard work (it makes you hungry).
 * On a server, a friend can pump while you hammer, like a smith's apprentice did.
 */
public class BellowsBlock extends Block {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public BellowsBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /** The nozzle points away from the player, so place it while looking at the forge. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        ForgeBlockEntity forge = findForge(level, pos, state.getValue(FACING));
        if (forge == null) {
            player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.bellows.no_forge"));
        } else if (forge.pump(serverLevel)) {
            player.causeFoodExhaustion(0.1f);
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4f, 0.5f + level.getRandom().nextFloat() * 0.2f);
        } else {
            player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.cold"));
        }
        return InteractionResult.SUCCESS;
    }

    /** The forge the nozzle points at, or else any forge beside it. */
    private static ForgeBlockEntity findForge(Level level, BlockPos pos, Direction facing) {
        if (level.getBlockEntity(pos.relative(facing)) instanceof ForgeBlockEntity forge) return forge;
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(pos.relative(dir)) instanceof ForgeBlockEntity forge) return forge;
        }
        return null;
    }
}