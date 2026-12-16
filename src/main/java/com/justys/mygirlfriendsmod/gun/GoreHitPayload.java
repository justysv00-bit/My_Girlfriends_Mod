package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// "this body just got hit HERE from THAT way". the server sends it to everybody who can see the
// body and their game does the gore with it: the wound on the body, chunks flying off, the
// ragdoll getting shoved (client/Gore). its only for looks, the damage is already done
// x y z = where it got hit, dx dy dz = the way the bullet (or the blast) was going
public record GoreHitPayload(int entity, float x, float y, float z, float dx, float dy, float dz, int flags) implements CustomPacketPayload {
	public static final int DEAD = 1;        // that hit killed it
	public static final int KNOCKDOWN = 2;   // shot in the leg, it goes down for a bit
	public static final int BLAST = 4;       // it was an explosion not a bullet
	public static final int HEAVY = 8;       // a lot of shotgun pellets in 1 body
	public static final int BALL = 16;       // a single ball: it goes right thru and out the back
	public static final int DRY = 32;        // theres no blood in it (skeleton, golem...)

	public static final CustomPacketPayload.Type<GoreHitPayload> TYPE = new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("gore_hit"));
	public static final StreamCodec<ByteBuf, GoreHitPayload> CODEC = StreamCodec.of(
			(buffer, hit) -> {
				buffer.writeInt(hit.entity);
				buffer.writeFloat(hit.x).writeFloat(hit.y).writeFloat(hit.z);
				buffer.writeFloat(hit.dx).writeFloat(hit.dy).writeFloat(hit.dz);
				buffer.writeByte(hit.flags);
			},
			buffer -> new GoreHitPayload(buffer.readInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
					buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readByte()));

	@Override
	public Type<GoreHitPayload> type() {
		return TYPE;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
