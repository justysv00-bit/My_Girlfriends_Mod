package com.justys.mygirlfriendsmod.gun;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// the message the client sends the server when the gun in ur hand does something
public record GunActionPayload(byte action) implements CustomPacketPayload {
	public static final byte FIRE = 0;
	public static final byte RELOAD = 1;   // one reload step went in (the reload clip finished)
	public static final byte FIRE_AIMED = 2;   // fired while aiming down the sights (tighter spread)

	public static final CustomPacketPayload.Type<GunActionPayload> TYPE = new CustomPacketPayload.Type<>(MyGirlfriendsMod.id("gun_action"));
	public static final StreamCodec<ByteBuf, GunActionPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.BYTE, GunActionPayload::action, GunActionPayload::new);

	@Override
	public Type<GunActionPayload> type() {
		return TYPE;
	}
}

// Mu$hin disclaimer
// I made this mod with my friend if you do not own the mod do not steal the assets and animations
