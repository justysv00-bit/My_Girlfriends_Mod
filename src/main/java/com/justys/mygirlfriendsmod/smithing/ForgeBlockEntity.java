package com.justys.mygirlfriendsmod.smithing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The forge's fire and the pieces heating in it.
 *
 * Once a second:
 * - the fire heats up toward its target (hotter while the bellows are pumping) or cools when the fuel runs out
 * - each workpiece in the fire heats toward the fire's temperature
 * - a piece hotter than SPARKING burns (loses quality later)
 */
public class ForgeBlockEntity extends BlockEntity {
    /** Two pieces at once, so one can heat while you hammer the other (like a smith and apprentice). */
    public static final int SLOTS = 2;
    /** At most 10 minutes of fuel. */
    public static final long MAX_BURN = 12000;
    /** One coal or charcoal burns for 60 seconds. */
    public static final int FUEL_TICKS = 1200;
    /** A lava bucket burns for 5 minutes. */
    public static final int LAVA_TICKS = 6000;

    /** How hot a plain fire gets, and with the bellows pumping. */
    public static final int FIRE_TEMP = 1150;
    public static final int BELLOWS_TEMP = 1400;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private long burnUntil;
    private long bellowsUntil;
    /** 1.0 for charcoal (the smith's fuel); coal is dirtier and heats slower. */
    private float fuelRate = 1.0f;
    private int fireTemp = Workpiece.ROOM;

    public ForgeBlockEntity(BlockPos pos, BlockState state) {
        super(SmithingBlocks.FORGE_ENTITY, pos, state);
    }

    // ---------- Fuel and bellows ----------

    public boolean isLit(Level level) {
        return burnUntil > level.getGameTime();
    }

    public void addFuel(ServerLevel level, int ticks, float rate) {
        long now = level.getGameTime();
        burnUntil = Math.min(Math.max(burnUntil, now) + ticks, now + MAX_BURN);
        fuelRate = rate;
        setChanged();
        updateLit(level);
    }

    /** Called by a bellows next to the forge. Each pump keeps the blast going for 3 more seconds. */
    public boolean pump(ServerLevel level) {
        if (!isLit(level)) return false;
        long now = level.getGameTime();
        bellowsUntil = Math.min(Math.max(bellowsUntil, now) + 60, now + 100);
        setChanged();
        level.sendParticles(ParticleTypes.FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                worldPosition.getZ() + 0.5, 6, 0.2, 0.05, 0.2, 0.02);
        return true;
    }

    public void updateLit(ServerLevel level) {
        boolean lit = isLit(level);
        BlockState state = getBlockState();
        if (state.getValue(ForgeBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(ForgeBlock.LIT, lit), 3);
        }
    }

    // ---------- Putting pieces in and taking them out ----------

    /** Put a piece in the fire. Returns false if both places are taken. */
    public boolean insert(ItemStack piece) {
        for (int i = 0; i < SLOTS; i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, piece);
                setChanged();
                return true;
            }
        }
        return false;
    }

    /** Take out the hottest piece (or EMPTY), with its heat stamped as of now. */
    public ItemStack takeHottest(long now) {
        int best = -1;
        for (int i = 0; i < SLOTS; i++) {
            if (!items.get(i).isEmpty() && (best < 0
                    || Workpiece.temperature(items.get(i), now) > Workpiece.temperature(items.get(best), now))) {
                best = i;
            }
        }
        if (best < 0) return ItemStack.EMPTY;
        ItemStack piece = items.get(best);
        items.set(best, ItemStack.EMPTY);
        Workpiece.setTemperature(piece, Workpiece.temperature(piece, now), now);
        setChanged();
        return piece;
    }

    // ---------- Every tick on the server ----------

    public void serverTick(ServerLevel level) {
        long now = level.getGameTime();
        if (now % 20 != 0) return;
        boolean lit = isLit(level);
        boolean blast = lit && bellowsUntil > now;

        // The fire
        int target = !lit ? Workpiece.ROOM : blast ? BELLOWS_TEMP : FIRE_TEMP;
        if (fireTemp < target) {
            fireTemp = Math.min(target, fireTemp + Math.round((blast ? 120 : 50) * fuelRate));
        } else if (fireTemp > target) {
            fireTemp = Math.max(target, fireTemp - 40);
        }

        // The pieces in it
        for (ItemStack piece : items) {
            if (piece.isEmpty()) continue;
            int temp = Workpiece.temperature(piece, now);
            if (temp < fireTemp) {
                temp = Math.min(fireTemp, temp + 80);
            } else if (temp > fireTemp) {
                temp = Math.max(fireTemp, temp - 30);
            }
            Workpiece.setTemperature(piece, temp, now);
            if (temp >= HeatBand.SPARKING.minTemp) {
                Workpiece.addBurn(piece, 1);
                level.sendParticles(ParticleTypes.LAVA, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0,
                        worldPosition.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.0);
                level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.2f, 2.0f);
            }
        }
        updateLit(level);
        setChanged();
    }

    // ---------- Status (right-click with an empty hand) ----------

    public void showStatus(Player player) {
        Level level = getLevel();
        if (level == null) return;
        long now = level.getGameTime();
        if (!isLit(level)) {
            player.sendOverlayMessage(Component.translatable("message.my_girlfriends_mod.forge.cold"));
            return;
        }
        Component fire = Component.translatable(HeatBand.of(fireTemp).translationKey()).withStyle(HeatBand.of(fireTemp).chatColor);
        long seconds = Math.max(1, (burnUntil - now) / 20);
        MutableComponent pieces = Component.empty();
        int count = 0;
        for (ItemStack piece : items) {
            if (piece.isEmpty()) continue;
            HeatBand band = Workpiece.band(piece, now);
            if (count++ > 0) pieces.append(", ");
            pieces.append(Component.translatable(band.translationKey()).withStyle(band.chatColor));
        }
        player.sendOverlayMessage(count == 0
                ? Component.translatable("message.my_girlfriends_mod.forge.status_empty", fire, seconds)
                : Component.translatable("message.my_girlfriends_mod.forge.status", fire, seconds, pieces));
    }

    // ---------- Breaking and saving ----------

    /** Drop the pieces when the forge is broken. (No @Override on purpose: see IceboxBlock.) */
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            for (ItemStack stack : items) {
                if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack);
            }
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < SLOTS; i++) items.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        burnUntil = input.getLongOr("BurnUntil", 0L);
        bellowsUntil = input.getLongOr("BellowsUntil", 0L);
        fireTemp = input.getIntOr("FireTemp", Workpiece.ROOM);
        fuelRate = input.getIntOr("FuelRate", 100) / 100f;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putLong("BurnUntil", burnUntil);
        output.putLong("BellowsUntil", bellowsUntil);
        output.putInt("FireTemp", fireTemp);
        output.putInt("FuelRate", Math.round(fuelRate * 100));
    }
}