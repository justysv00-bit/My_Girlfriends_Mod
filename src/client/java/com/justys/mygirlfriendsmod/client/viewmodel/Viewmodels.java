package com.justys.mygirlfriendsmod.client.viewmodel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

// loads a viewmodel the first time its needed and forgets them all when resources reload (F3+T)
public final class Viewmodels {
	private Viewmodels() {}

	private static final Map<String, Optional<Viewmodel>> LOADED = new HashMap<>();

	public static Viewmodel get(String name) {
		return LOADED.computeIfAbsent(name, Viewmodels::load).orElse(null);
	}

	public static void clear() {
		LOADED.clear();
	}

	private static Optional<Viewmodel> load(String name) {
		Identifier id = MyGirlfriendsMod.id("viewmodels/" + name + ".json");
		try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(id)) {
			JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
			Viewmodel viewmodel = new Viewmodel(json);
			MyGirlfriendsMod.LOGGER.info("Loaded viewmodel {}: {} meshes, clips {}", name, viewmodel.meshes.size(), viewmodel.clips.keySet());
			return Optional.of(viewmodel);
		} catch (Exception e) {
			MyGirlfriendsMod.LOGGER.error("Could not load viewmodel {}", id, e);
			return Optional.empty();
		}
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
