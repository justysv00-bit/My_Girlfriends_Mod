package com.justys.mygirlfriendsmod.block.entity;

import com.justys.mygirlfriendsmod.block.OvenBlock;
import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.Doneness;
import com.justys.mygirlfriendsmod.food.OvenFuel;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import com.justys.mygirlfriendsmod.food.Proofing;
import com.justys.mygirlfriendsmod.item.ModItems;
import com.justys.mygirlfriendsmod.menu.OvenMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The real oven: 4 baking trays, 1 fuel slot, a temperature dial and doneness.
 *
 * How it works (see docs/BAKING_AND_COOKING.md):
 * - Turn the dial to Low / Medium / High. While it's not Off, the oven burns fuel
 *   and heats up about 1 °C per tick toward the dial temperature ("preheating").
 *   With no fuel or the dial Off it cools down 0.5 °C per tick.
 * - Above 100 °C, each tray bakes. Every recipe has a right temperature. Too cool bakes
 *   slower (1.5x the time), too hot bakes faster (0.7x) but the Perfect window is half as long.
 * - The food goes Raw → Underbaked → Perfect (ding!) → Overbaked → Burnt.
 *   Take it out at the ding for the best food.
 *
 * Hoppers: from the top into the trays, from the sides into the fuel slot,
 * and a hopper underneath pulls out food once it's Perfect (or later).
 */
public class OvenBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	public static final int TRAYS = 4;
	public static final int FUEL_SLOT = 4;
	public static final int SLOTS = 5;
	public static final float ROOM_TEMP = 20f;
	/** Food doesn't bake at all below this. */
	public static final float MIN_BAKE_TEMP = 100f;
	/** Baked food stays hot for 1 minute. */
	public static final int HOT_TICKS = 1200;

	// ContainerData indexes, shared with OvenMenu and OvenScreen.
	public static final int DATA_TEMP = 0;
	public static final int DATA_SETTING = 1;
	public static final int DATA_BURN = 2;
	public static final int DATA_BURN_TOTAL = 3;
	/** DATA_PROGRESS + tray = how far that tray is, in percent of "Perfect". */
	public static final int DATA_PROGRESS = 4;
	public static final int DATA_COUNT = DATA_PROGRESS + TRAYS;

	private static final int[] TOP_SLOTS = {0, 1, 2, 3};
	private static final int[] SIDE_SLOTS = {FUEL_SLOT};
	private static final int[] BOTTOM_SLOTS = {0, 1, 2, 3, FUEL_SLOT};

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private float temperature = ROOM_TEMP;
	private OvenTemperature setting = OvenTemperature.OFF;
	private int burnTime;
	private int burnTotal;
	/** Baking progress per tray, in "ticks at the right temperature". */
	private final float[] progress = new float[TRAYS];
	/** How well the dough in each tray had risen when it went in (Proofing.Rise ordinal), or -1. */
	private final int[] rise = {-1, -1, -1, -1};

	/** Lets the screen read (and the dial button change) the oven's numbers. */
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(int index) {
			return switch (index) {
				case DATA_TEMP -> Math.round(temperature);
				case DATA_SETTING -> setting.ordinal();
				case DATA_BURN -> burnTime;
				case DATA_BURN_TOTAL -> burnTotal;
				default -> progressPercent(index - DATA_PROGRESS);
			};
		}

		@Override
		public void set(int index, int value) {
			if (index == DATA_SETTING) {
				setting = OvenTemperature.byId(value);
				setChanged();
			}
		}

		@Override
		public int getCount() {
			return DATA_COUNT;
		}
	};

	public OvenBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.OVEN, pos, state);
	}

	/** Turn the dial one step: Off → Low → Medium → High → Off. */
	public void cycleSetting() {
		setting = setting.next();
		setChanged();
	}

	// ---------- Baking ----------

	private BakingRecipes.@Nullable Bake recipeFor(ItemStack stack) {
		if (stack.isEmpty()) return null;
		BakingRecipes.Bake bake = BakingRecipes.forInput(stack.getItem());
		return bake != null ? bake : BakingRecipes.forResult(stack.getItem());
	}

	/** How long the Perfect window lasts: 30% of the bake, at least 15 seconds. Half that if too hot. */
	private static float perfectWindow(BakingRecipes.Bake bake, boolean tooHot) {
		float window = Math.max(bake.ticks() * 0.3f, 300f) * bake.perfectScale();
		return tooHot ? window / 2 : window;
	}

	/** How long Overbaked lasts before it burns: 50% of the bake, at least 20 seconds. */
	private static float overbakedWindow(BakingRecipes.Bake bake) {
		return Math.max(bake.ticks() * 0.5f, 400f);
	}

	private boolean isTooHot(BakingRecipes.Bake bake) {
		return temperature > bake.temperature().celsius + 10;
	}

	private Doneness donenessAt(BakingRecipes.Bake bake, float ticks) {
		float t = bake.ticks();
		float perfectEnd = t + perfectWindow(bake, isTooHot(bake));
		if (ticks < t * 0.7f) return Doneness.RAW;
		if (ticks < t) return Doneness.UNDERBAKED;
		if (ticks < perfectEnd) return Doneness.PERFECT;
		if (ticks < perfectEnd + overbakedWindow(bake)) return Doneness.OVERBAKED;
		return Doneness.BURNT;
	}

	/** Where a stack already starts when it's put in a tray (a Perfect cupcake starts at Perfect). */
	private float startProgressFor(ItemStack stack) {
		BakingRecipes.Bake bake = recipeFor(stack);
		if (bake == null || stack.is(bake.input())) return 0;
		Doneness d = Doneness.byId(stack.getOrDefault(ModComponents.DONENESS, Doneness.PERFECT.ordinal()));
		return switch (d) {
			case RAW, UNDERBAKED -> bake.ticks() * 0.7f;
			case PERFECT -> bake.ticks();
			default -> bake.ticks() + perfectWindow(bake, false);
		};
	}

	private int progressPercent(int tray) {
		if (tray < 0 || tray >= TRAYS) return 0;
		BakingRecipes.Bake bake = recipeFor(items.get(tray));
		if (bake == null) return 0;
		return Math.min(999, Math.round(progress[tray] * 100f / bake.ticks()));
	}

	/** Speed of baking at the current temperature (1 = just right). */
	private float bakeSpeed(BakingRecipes.Bake bake) {
		if (temperature < MIN_BAKE_TEMP) return 0;
		int target = bake.temperature().celsius;
		if (temperature < target - 10) return 1f / 1.5f;
		if (temperature > target + 10) return 1f / 0.7f;
		return 1f;
	}

	/** Builds the item for a doneness stage, with its food value adjusted. */
	private static ItemStack bakedStack(BakingRecipes.Bake bake, Doneness doneness, int count, int rise, long now) {
		if (doneness == Doneness.BURNT) {
			return new ItemStack(ModItems.BURNT_LUMP, count);
		}
		ItemStack out = new ItemStack(bake.result(), count);
		out.set(ModComponents.DONENESS, doneness.ordinal());
		FoodProperties food = out.get(DataComponents.FOOD);
		if (food != null) {
			FoodProperties adjusted = switch (doneness) {
				case UNDERBAKED -> new FoodProperties(Math.max(1, Math.round(food.nutrition() * 0.6f)),
						food.saturation() * 0.6f, food.canAlwaysEat());
				case OVERBAKED -> new FoodProperties(Math.max(1, Math.round(food.nutrition() * 0.75f)),
						food.saturation() * 0.75f, food.canAlwaysEat());
				case PERFECT -> new FoodProperties(food.nutrition(), food.saturation() + 2f, food.canAlwaysEat());
				default -> food;
			};
			// How well the dough rose before baking
			if (rise >= 0) {
				out.set(ModComponents.RISE, rise);
				adjusted = switch (Proofing.Rise.values()[rise]) {
					case DENSE -> new FoodProperties(Math.max(1, Math.round(adjusted.nutrition() * 0.75f)),
							adjusted.saturation(), adjusted.canAlwaysEat());
					case RISEN -> new FoodProperties(adjusted.nutrition() + 1, adjusted.saturation(), adjusted.canAlwaysEat());
					case FLAT -> new FoodProperties(adjusted.nutrition(), adjusted.saturation() * 0.5f, adjusted.canAlwaysEat());
				};
			}
			out.set(DataComponents.FOOD, adjusted);
		}
		// Fresh from the oven: too hot to eat for a minute (faster on a cooling rack)
		out.set(ModComponents.HOT_UNTIL, now + HOT_TICKS);
		return out;
	}

	public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
		boolean wasBurning = burnTime > 0;
		boolean changed = false;

		// 1. Fuel: only burns while the dial is on.
		if (burnTime > 0) {
			burnTime--;
		}
		if (burnTime <= 0 && setting != OvenTemperature.OFF) {
			ItemStack fuel = items.get(FUEL_SLOT);
			int duration = fuel.isEmpty() ? 0 : OvenFuel.burnTicks(fuel);
			if (duration > 0) {
				burnTime = burnTotal = duration;
				if (fuel.is(Items.LAVA_BUCKET)) {
					items.set(FUEL_SLOT, new ItemStack(Items.BUCKET));
				} else {
					fuel.shrink(1);
				}
				changed = true;
			}
		}
		if (setting == OvenTemperature.OFF) {
			burnTime = 0; // turning the dial off puts the flame out
		}
		boolean burning = burnTime > 0;

		// 2. Temperature: heat toward the dial, or cool toward room temperature.
		float target = burning ? setting.celsius : ROOM_TEMP;
		if (temperature < target) {
			temperature = Math.min(target, temperature + 1f);
		} else if (temperature > target) {
			temperature = Math.max(target, temperature - 0.5f);
		}

		// 3. Baking, tray by tray.
		for (int tray = 0; tray < TRAYS; tray++) {
			ItemStack stack = items.get(tray);
			BakingRecipes.Bake bake = recipeFor(stack);
			if (bake == null || stack.is(ModItems.BURNT_LUMP)) continue;
			float speed = bakeSpeed(bake);
			if (speed <= 0) continue;

			Doneness before = donenessAt(bake, progress[tray]);
			progress[tray] += speed;
			Doneness after = donenessAt(bake, progress[tray]);
			if (after != before) {
				items.set(tray, after == Doneness.RAW
						? new ItemStack(bake.input(), stack.getCount())
						: bakedStack(bake, after, stack.getCount(), rise[tray], level.getGameTime()));
				changed = true;
				if (after == Doneness.PERFECT) {
					level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1f, 1.5f);
					level.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
							6, 0.2, 0.05, 0.2, 0.01);
				} else if (after == Doneness.BURNT) {
					level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6f, 1f);
					level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
							8, 0.2, 0.05, 0.2, 0.01);
				}
			}
		}

		// 4. Light the oven up (or not) to match the flame.
		if (wasBurning != burning) {
			level.setBlock(pos, state.setValue(OvenBlock.LIT, burning), 3);
			changed = true;
		}
		if (changed || burning || temperature > ROOM_TEMP) {
			setChanged();
		}
	}

	// ---------- Container plumbing ----------

	@Override
	public void setItem(int slot, ItemStack stack) {
		if (slot < TRAYS) {
			ItemStack old = items.get(slot);
			if (!ItemStack.isSameItemSameComponents(old, stack)) {
				progress[slot] = startProgressFor(stack);
				Level level = getLevel();
				rise[slot] = Proofing.isProofable(stack) && level != null
						? Proofing.rise(stack, level.getGameTime()).ordinal() : -1;
			}
		}
		super.setItem(slot, stack);
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		if (slot == FUEL_SLOT) {
			return OvenFuel.isFuel(stack);
		}
		return BakingRecipes.forInput(stack.getItem()) != null;
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return switch (side) {
			case UP -> TOP_SLOTS;
			case DOWN -> BOTTOM_SLOTS;
			default -> SIDE_SLOTS;
		};
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return canPlaceItem(slot, stack);
	}

	/** A hopper underneath only takes food that's done (Perfect or later), and empty buckets. */
	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		if (slot == FUEL_SLOT) return stack.is(Items.BUCKET);
		return side == Direction.DOWN
				&& (stack.is(ModItems.BURNT_LUMP)
				|| stack.getOrDefault(ModComponents.DONENESS, -1) >= Doneness.PERFECT.ordinal());
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.my_girlfriends_mod.oven");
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

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new OvenMenu(containerId, inventory, this, data);
	}

	// ---------- Saving and loading ----------

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		temperature = input.getIntOr("Temperature", Math.round(ROOM_TEMP * 10)) / 10f;
		setting = OvenTemperature.byId(input.getIntOr("Setting", 0));
		burnTime = input.getIntOr("BurnTime", 0);
		burnTotal = input.getIntOr("BurnTotal", 0);
		for (int i = 0; i < TRAYS; i++) {
			progress[i] = input.getIntOr("Progress" + i, 0) / 10f;
			rise[i] = input.getIntOr("Rise" + i, -1);
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Temperature", Math.round(temperature * 10));
		output.putInt("Setting", setting.ordinal());
		output.putInt("BurnTime", burnTime);
		output.putInt("BurnTotal", burnTotal);
		for (int i = 0; i < TRAYS; i++) {
			output.putInt("Progress" + i, Math.round(progress[i] * 10));
			output.putInt("Rise" + i, rise[i]);
		}
	}
}
