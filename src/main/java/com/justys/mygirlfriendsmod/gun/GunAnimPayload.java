package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// "this player just started this gun animation"
// ur client sends it to the server every time a clip starts (fire, reload, inspect, pick up, put
// down...) and the server passes it on to everybody who can see u, so they see u do it too.
// its only for looks, it doesnt shoot or reload anything
// entity = whos doing it (the server fills that in, what the client puts there gets ignored)
// gun = which viewmodel, clip = which animation
public record GunAnimPayload(int entity, String gun, String clip) implements CustomPacketPayload {
	public static final int LONGEST_NAME = 48;

	public static final CustomPacketPayload.Type<GunAnimPayload> TYPE = new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("gun_anim"));
	public static final StreamCodec<ByteBuf, GunAnimPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, GunAnimPayload::entity,
			ByteBufCodecs.stringUtf8(LONGEST_NAME), GunAnimPayload::gun,
			ByteBufCodecs.stringUtf8(LONGEST_NAME), GunAnimPayload::clip,
			GunAnimPayload::new);

	@Override
	public Type<GunAnimPayload> type() {
		return TYPE;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
