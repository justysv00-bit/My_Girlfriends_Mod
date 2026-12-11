package com.justys.mygirlfriendsmod.client.screen;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.block.entity.OvenBlockEntity;
import com.justys.mygirlfriendsmod.component.ModComponents;
import com.justys.mygirlfriendsmod.food.Doneness;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import com.justys.mygirlfriendsmod.item.ModItems;
import com.justys.mygirlfriendsmod.menu.OvenMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * The oven screen: 4 trays with progress bars, a fuel slot with a flame gauge,
 * a thermometer, and a button that turns the temperature dial.
 */
public class OvenScreen extends AbstractContainerScreen<OvenMenu> {
	private static final Identifier TEXTURE = MyGirlfriendsMod.id("textures/gui/oven.png");

	private static final int TEXT_COLOR = 0xFF404040;
	private static final int THERMO_X = 11;
	private static final int THERMO_TOP = 19;
	private static final int THERMO_BOTTOM = 59;
	private static final int FLAME_X = 50;
	private static final int FLAME_Y = 54;
	private static final int RIGHT_X = 110;

	private Button dialButton;

	public OvenScreen(OvenMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void init() {
		super.init();
		dialButton = addRenderableWidget(Button.builder(dialLabel(), button -> turnDial())
				.bounds(leftPos + RIGHT_X - 2, topPos + 17, 60, 18)
				.build());
	}

	/** Tells the server "the dial was clicked". OvenMenu.clickMenuButton does the rest. */
	private void turnDial() {
		if (minecraft != null && minecraft.gameMode != null) {
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, OvenMenu.BUTTON_DIAL);
		}
	}

	private Component dialLabel() {
		return Component.translatable("gui.my_girlfriends_mod.oven.dial." + menu.setting().name().toLowerCase());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		extractBackground(graphics);
		super.extractRenderState(graphics);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		int x = leftPos;
		int y = topPos;
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

		if (dialButton != null) {
			dialButton.setMessage(dialLabel());
		}

		// Thermometer: red fills up as the oven heats (top = 250 °C).
		int temp = menu.temperature();
		int height = THERMO_BOTTOM - THERMO_TOP;
		int filled = Math.min(height, Math.round(height * Math.max(0, temp - 20) / 230f));
		if (filled > 0) {
			graphics.fill(x + THERMO_X, y + THERMO_BOTTOM - filled, x + THERMO_X + 4, y + THERMO_BOTTOM, 0xFFD03030);
		}
		// A little marker where the dial is set.
		OvenTemperature setting = menu.setting();
		if (setting != OvenTemperature.OFF) {
			int mark = THERMO_BOTTOM - Math.round(height * (setting.celsius - 20) / 230f);
			graphics.fill(x + THERMO_X - 2, y + mark, x + THERMO_X + 6, y + mark + 1, 0xFF202020);
		}

		// Flame: shrinks as the current piece of fuel burns down.
		if (menu.isBurning()) {
			int flame = Math.max(1, Math.round(13 * menu.fuelLeft()));
			graphics.fill(x + FLAME_X, y + FLAME_Y + 13 - flame, x + FLAME_X + 13, y + FLAME_Y + 13, 0xFFF08020);
			graphics.fill(x + FLAME_X + 3, y + FLAME_Y + 13 - Math.max(1, flame - 4), x + FLAME_X + 10, y + FLAME_Y + 13, 0xFFFFD040);
		}

		// Progress bar under each tray, colored by how done it is.
		for (int tray = 0; tray < OvenBlockEntity.TRAYS; tray++) {
			ItemStack stack = menu.getSlot(tray).getItem();
			if (stack.isEmpty()) continue;
			int percent = menu.progressPercent(tray);
			int width = Math.min(16, Math.round(16 * Math.min(percent, 100) / 100f));
			int bx = x + OvenMenu.TRAY_X + tray * 18;
			int by = y + OvenMenu.TRAY_Y + 18;
			if (width > 0) {
				graphics.fill(bx, by, bx + width, by + 2, barColor(stack, percent));
			}
		}

		// Temperature and status text on the right.
		graphics.text(font, Component.literal(temp + "°C"), x + RIGHT_X, y + 40, TEXT_COLOR, false);
		graphics.text(font, statusText(temp, setting), x + RIGHT_X, y + 52, TEXT_COLOR, false);
	}

	private Component statusText(int temp, OvenTemperature setting) {
		String key;
		if (setting == OvenTemperature.OFF) key = "off";
		else if (!menu.isBurning()) key = "need_fuel";
		else if (temp < setting.celsius - 10) key = "preheating";
		else key = "ready";
		return Component.translatable("gui.my_girlfriends_mod.oven.status." + key);
	}

	private static int barColor(ItemStack stack, int percent) {
		if (stack.is(ModItems.BURNT_LUMP)) return 0xFF3A2A20;
		Integer doneness = stack.get(ModComponents.DONENESS);
		if (doneness == null) return percent >= 70 ? 0xFFE0C040 : 0xFFA0A0A0;
		return switch (Doneness.byId(doneness)) {
			case UNDERBAKED -> 0xFFE0C040;
			case PERFECT -> 0xFF40C040;
			case OVERBAKED -> 0xFFE07020;
			case BURNT -> 0xFF3A2A20;
			default -> 0xFFA0A0A0;
		};
	}
}
