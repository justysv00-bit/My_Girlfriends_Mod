package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// a gun. it knows which viewmodel file it uses
// (assets/my_girlfriends_mod/viewmodels/<viewmodel>.json, the one i export from blender)
// and its stats. the shooting itself is in gun/GunShooting, the animations and aiming are in client/GunClient
public class GunItem extends Item {
	// how a gun shoots
	//   capacity    how many shots it holds
	//   reloadStep  how many shots one reload puts in (the flintlocks load their 1 shot, the lever gun loads 1 shell at a time)
	//   pellets     how many pellets come out per shot
	//   damage      damage per pellet (2 = 1 heart)
	//   spread      how wide the pellets go, in degrees
	//   range       how far a pellet goes in blocks
	//   smoke       how much smoke comes out the muzzle
	//   sound       the gunshot sound
	//   pitch       how high the gunshot is (1 = how it was recorded, lower = deeper and boomier)
	//   delay       how many ticks after u pull the trigger the shot goes off (20 ticks = 1 second). a flintlock
	//               has a delay cause the hammer has to drop and light the pan first. 0 = right away
	//   pierce      how much stuff the bullet can punch through before it stops. every block it goes
	//               through takes some away depending on what its made of and how thick it is
	//               (gun/GunShooting toughness: 1 block of planks is 2, dirt 0.75, a wood door 0.6.
	//               stone and metal always stop it)
	//               and the bullet hits softer the more it lost
	public record Stats(int capacity, int reloadStep, int pellets, float damage, float spread, double range, int smoke,
			SoundEvent sound, float pitch, int delay, float pierce) {}

	// how many shots are loaded, saved on the item and sent to the client
	public static final DataComponentType<Integer> AMMO = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			MyGirlfriendsMod.id("gun_ammo"),
			DataComponentType.<Integer>builder().persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	private final String viewmodel;
	private final Stats stats;

	public GunItem(Properties properties, String viewmodel, Stats stats) {
		super(properties.component(AMMO, stats.capacity()));   // a new gun comes loaded
		this.viewmodel = viewmodel;
		this.stats = stats;
	}

	// the file name of this guns viewmodel without the .json
	public String viewmodel() {
		return viewmodel;
	}

	public Stats stats() {
		return stats;
	}

	public static int ammo(ItemStack stack) {
		return stack.getOrDefault(AMMO, 0);
	}

	// right click is the aim button (the client does the aiming, look in client/GunClient)
	// so using the gun does nothing, it just stops the item in ur other hand from getting used
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		return hand == InteractionHand.MAIN_HAND ? InteractionResult.CONSUME : InteractionResult.PASS;
	}

	// the little bar under the item shows how many shots are left
	@Override
	public boolean isBarVisible(ItemStack stack) {
		return ammo(stack) < stats.capacity();
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13F * ammo(stack) / stats.capacity());
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0xFFD24A;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
