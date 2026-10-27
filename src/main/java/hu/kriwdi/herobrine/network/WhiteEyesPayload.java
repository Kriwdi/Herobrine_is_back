package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Szerver -> kliens: egy entitásnak világít-e fehéren a szeme.
 */
public record WhiteEyesPayload(int entityId, boolean enabled) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<WhiteEyesPayload> TYPE =
			new CustomPacketPayload.Type<>(HerobrineMod.id("white_eyes"));

	public static final StreamCodec<ByteBuf, WhiteEyesPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, WhiteEyesPayload::entityId,
			ByteBufCodecs.BOOL, WhiteEyesPayload::enabled,
			WhiteEyesPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
