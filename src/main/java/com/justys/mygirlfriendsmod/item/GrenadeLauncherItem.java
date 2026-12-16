package com.justys.mygirlfriendsmod.item;

// the grenade launcher. its a gun like the others (same viewmodel and reload stuff) but instead
// of bullets it throws a grenade that flies in an arc and blows up, gun/GunShooting checks for
// this class to know to do that. the stats mean the same except:
//   pellets, damage, range, pierce   not used
//   spread                            how much the grenade can go off from where ur aiming
public class GrenadeLauncherItem extends GunItem {
	public GrenadeLauncherItem(Properties properties, String viewmodel, Stats stats) {
		super(properties, viewmodel, stats);
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
