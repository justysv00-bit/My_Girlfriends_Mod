package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// "somebody just fired from HERE and the bullets went to THERE". the server sends it to everybody
// near so their game can check if any of it went thru a body lying on the floor (client/Gore.ray).
// dead bodies are ragdolls and every players game has them lying a bit different, the server has no
// idea where they are, so each game works it out for itself: the body jumps, bleeds, gets a new hole.
// x y z = where it was fired from. ends = where every pellet stopped, 3 numbers each. ball = its 1 big ball
public record GoreRayPayload(float x, float y, float z, float[] ends, boolean ball) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<GoreRayPayload> TYPE = new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("gore_ray"));
	public static final StreamCodec<ByteBuf, GoreRayPayload> CODEC = StreamCodec.of(
			(buffer, ray) -> {
				buffer.writeFloat(ray.x).writeFloat(ray.y).writeFloat(ray.z);
				buffer.writeBoolean(ray.ball);
				int count = Math.min(40, ray.ends.length / 3);
				buffer.writeByte(count);
				for (int i = 0; i < count * 3; i++) buffer.writeFloat(ray.ends[i]);
			},
			buffer -> {
				float x = buffer.readFloat(), y = buffer.readFloat(), z = buffer.readFloat();
				boolean ball = buffer.readBoolean();
				float[] ends = new float[Math.min(40, buffer.readByte() & 255) * 3];
				for (int i = 0; i < ends.length; i++) ends[i] = buffer.readFloat();
				return new GoreRayPayload(x, y, z, ends, ball);
			});

	@Override
	public Type<GoreRayPayload> type() {
		return TYPE;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
