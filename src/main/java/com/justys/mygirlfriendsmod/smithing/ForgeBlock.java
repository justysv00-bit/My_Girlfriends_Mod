package com.justys.mygirlfriendsmod.smithing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The blacksmith's forge (hearth).
 *
 * Right-click it with:
 * - Charcoal (best) or coal: adds 60 seconds of fire. A lava bucket adds 5 minutes
 * - An iron ingot or a workpiece: puts it in the fire to heat (2 at a time)
 * - Tongs: takes out the hottest piece (into your other hand if it's free)
 * - Empty hand: shows how hot the fire and the pieces are
 *
 * Pump a Bellows next to it to make the fire much hotter.
 */

public class ForgeBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public ForgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ForgeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!(level instanceof ServerLevel)) return null;
        return createTickerHelper(type, SmithingBlocks.FORGE_ENTITY, (l, pos, s, forge) -> forge.serverTick((ServerLevel) l));
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ForgeBlockEntity forge)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        boolean isFuel = stack.is(Items.CHARCOAL) || stack.is(Items.COAL) || stack.is(Items.LAVA_BUCKET);
        boolean isMetal = stack.is(Items.IRON_INGOT) || Workpiece.isWorkpiece(stack);
        boolean isTongs = stack.is(SmithingItems.TONGS);
        if (!isFuel && !isMetal && !isTongs) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
        long now = level.getGameTime();

        if (isFuel) {
            if (stack.is(Items.LAVA_BUCKET)) {
                // Lava burns long and hot. You get the empty bucket back.
                forge.addFuel(serverLevel, ForgeBlockEntity.LAVA_TICKS, 1.0f);
                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            } else {
                // Charcoal was the medieval smith's fuel. Coal works, but heats the fire more slowly.
                forge.addFuel(serverLevel, ForgeBlockEntity.FUEL_TICKS, stack.is(Items.CHARCOAL) ? 1.0f : 0.7f);
                stack.consume(1, player);
            }
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.5f, 0.8f);
            forge.showStatus(player);
        } else if (isMetal) {
            ItemStack piece = stack.is(Items.IRON_INGOT)
                    ? Workpiece.fromIngot(now)
                    : stack.copyWithCount(1);
            if (Workpiece.isWorkpiece(piece)) {
                Workpiece.setTemperature(piece, Workpiece.temperature(piece, now), now);
            }
            if (forge.insert(piece)) {
                stack.consume(1, player);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 0.7f);
                if (!forge.isLit(level)) {
                    player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.cold"));
                }
            } else {
                player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.full"));
            }
        } else {
            ItemStack piece = forge.takeHottest(now);
            if (piece.isEmpty()) {
                player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.empty"));
            } else {
                // Hold the tongs in one hand and the hot iron in the other.
                InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                if (player.getItemInHand(other).isEmpty()) {
                    player.setItemInHand(other, piece);
                } else if (!player.getInventory().add(piece)) {
                    Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), piece);
                }
                stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4f, 0.6f);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof ForgeBlockEntity forge) {
            forge.showStatus(player);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        double x = pos.getX() + 0.3 + random.nextDouble() * 0.4;
        double z = pos.getZ() + 0.3 + random.nextDouble() * 0.4;
        if (random.nextInt(2) == 0) level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 1.0, z, 0, 0.03, 0);
        if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.FLAME, x, pos.getY() + 0.95, z, 0, 0.01, 0);
        if (random.nextInt(20) == 0) {
            level.playLocalSound(pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.8f + random.nextFloat() * 0.3f, false);
        }
    }
}
