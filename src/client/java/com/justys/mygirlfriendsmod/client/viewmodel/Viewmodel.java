package com.justys.mygirlfriendsmod.client.viewmodel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;

// a guns first person model and its animations, this is what tools/viewmodel/export_viewmodel.py spits out
//
// everything is in view space btw: +X right, +Y up, -Z forward, ur eye is at 0,0,0 and its in blocks
// the gun is a bunch of solid pieces and each piece follows one bone
// a clip saves for every frame and every bone where that bones pieces move to from the rest pose
public final class Viewmodel {
	// how many numbers each bone has per frame: position xyz, rotation quaternion xyzw, scale
	public static final int STRIDE = 8;

	public static final Identifier WHITE = MyGirlfriendsMod.id("textures/viewmodel/white.png");

	// one piece of the gun with one texture. 3 vertices per triangle
	public record Mesh(int bone, Identifier texture, int color, float[] positions, float[] normals, float[] uvs) {}

	// where the players arm goes, its the middle of the arm box in the rest pose
	public record Arm(int bone, boolean right, float x, float y, float z) {}

	public record Clip(boolean loop, float length, float[][] frames) {}

	public final int fps;
	public final List<String> bones = new ArrayList<>();
	public final List<Mesh> meshes = new ArrayList<>();
	public final List<Arm> arms = new ArrayList<>();
	public final Map<String, Clip> clips = new HashMap<>();
	// the point u look along when aiming, in the rest pose: the back end of the top of the gun
	// the json can say it ("sight", from an empty called Sight in blender) or it gets worked out from the model
	public final float[] sight = new float[3];

	public Viewmodel(JsonObject json) {
		fps = json.get("fps").getAsInt();
		for (JsonElement bone : json.getAsJsonArray("bones")) bones.add(bone.getAsString());

		JsonArray materials = json.getAsJsonArray("materials");
		for (JsonElement element : json.getAsJsonArray("parts")) {
			JsonObject part = element.getAsJsonObject();
			int bone = bones.indexOf(part.get("bone").getAsString());
			float[] positions = floats(part.getAsJsonArray("positions"));
			float[] normals = floats(part.getAsJsonArray("normals"));
			float[] uvs = floats(part.getAsJsonArray("uvs"));
			JsonArray triangleMaterials = part.getAsJsonArray("materials");
			// gotta split the part up by material cause each texture gets drawn on its own
			for (int m = 0; m < materials.size(); m++) {
				int count = 0;
				for (JsonElement t : triangleMaterials) if (t.getAsInt() == m) count++;
				if (count == 0) continue;
				float[] p = new float[count * 9], n = new float[count * 9], uv = new float[count * 6];
				int out = 0;
				for (int t = 0; t < triangleMaterials.size(); t++) {
					if (triangleMaterials.get(t).getAsInt() != m) continue;
					System.arraycopy(positions, t * 9, p, out * 9, 9);
					System.arraycopy(normals, t * 9, n, out * 9, 9);
					System.arraycopy(uvs, t * 6, uv, out * 6, 6);
					out++;
				}
				JsonObject material = materials.get(m).getAsJsonObject();
				JsonElement texture = material.get("texture");
				JsonArray c = material.getAsJsonArray("color");
				boolean textured = texture != null && !texture.isJsonNull();
				int color = textured ? -1 : 0xFF000000
						| channel(c.get(0).getAsFloat()) << 16 | channel(c.get(1).getAsFloat()) << 8 | channel(c.get(2).getAsFloat());
				meshes.add(new Mesh(bone, textured ? MyGirlfriendsMod.id("textures/viewmodel/" + texture.getAsString()) : WHITE, color, p, n, uv));
			}
		}

		for (JsonElement element : json.getAsJsonArray("arms")) {
			JsonObject arm = element.getAsJsonObject();
			String bone = arm.get("bone").getAsString();
			float[] center = floats(arm.getAsJsonArray("center"));
			arms.add(new Arm(bones.indexOf(bone), bone.startsWith("Right"), center[0], center[1], center[2]));
		}

		if (json.has("sight")) {
			System.arraycopy(floats(json.getAsJsonArray("sight")), 0, sight, 0, 3);
		} else {
			findSight();
		}

		for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("clips").entrySet()) {
			JsonObject clip = entry.getValue().getAsJsonObject();
			JsonArray rows = clip.getAsJsonArray("frames");
			float[][] frames = new float[rows.size()][];
			for (int i = 0; i < frames.length; i++) frames[i] = floats(rows.get(i).getAsJsonArray());
			clips.put(entry.getKey(), new Clip(clip.get("loop").getAsBoolean(), clip.get("length").getAsFloat(), frames));
		}
	}

	// no Sight in the file so guess it: look at the middle strip of the guns body (the Handle bone)
	// the highest point there is the top of the sights, and the sight point is as far back as the gun stays near that height
	private void findSight() {
		int handle = bones.indexOf("Handle");
		float top = Float.NEGATIVE_INFINITY;
		for (Mesh mesh : meshes) {
			if (mesh.bone() != handle) continue;
			float[] p = mesh.positions();
			for (int i = 0; i < p.length; i += 3) if (Math.abs(p[i]) < 0.015f) top = Math.max(top, p[i + 1]);
		}
		if (top == Float.NEGATIVE_INFINITY) return;
		float back = Float.NEGATIVE_INFINITY;
		for (Mesh mesh : meshes) {
			if (mesh.bone() != handle) continue;
			float[] p = mesh.positions();
			for (int i = 0; i < p.length; i += 3) if (Math.abs(p[i]) < 0.015f && p[i + 1] > top - 0.06f) back = Math.max(back, p[i + 2]);
		}
		sight[1] = top + 0.008f;   // the eye sits a tiny bit above the top so u see over it
		sight[2] = back;
	}

	private static int channel(float value) {
		// blender colors are linear and the screen wants srgb so convert it
		return Math.clamp(Math.round((float) Math.pow(Math.clamp(value, 0f, 1f), 1 / 2.2) * 255), 0, 255);
	}

	private static float[] floats(JsonArray array) {
		float[] out = new float[array.size()];
		for (int i = 0; i < out.length; i++) out[i] = array.get(i).getAsFloat();
		return out;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
