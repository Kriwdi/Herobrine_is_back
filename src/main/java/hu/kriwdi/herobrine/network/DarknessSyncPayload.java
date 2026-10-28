package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Szerver -> kliens: a Sötétség-mérő állása (value = -1: nem a Sötétségben van).
 * slow: ennyinél jön a lassulás, damage: ennyinél a sebzés; armor: a páncél lassítja a telést.
 */
public record DarknessSyncPayload(int value, int slow, int damage, boolean lit) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<DarknessSyncPayload> TYPE =
			new CustomPacketPayload.Type<>(HerobrineMod.id("darkness_sync"));

	public static final StreamCodec<ByteBuf, DarknessSyncPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, DarknessSyncPayload::value,
			ByteBufCodecs.VAR_INT, DarknessSyncPayload::slow,
			ByteBufCodecs.VAR_INT, DarknessSyncPayload::damage,
			ByteBufCodecs.BOOL, DarknessSyncPayload::lit,
			DarknessSyncPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
