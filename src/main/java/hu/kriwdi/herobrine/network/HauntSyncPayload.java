package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Szerver -> kliens: a játékos saját kísértés-szintje a képernyőn lévő mérőhöz.
 */
public record HauntSyncPayload(float level, int phase, boolean angry, boolean appeased) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<HauntSyncPayload> TYPE =
			new CustomPacketPayload.Type<>(HerobrineMod.id("haunt_sync"));

	public static final StreamCodec<ByteBuf, HauntSyncPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, HauntSyncPayload::level,
			ByteBufCodecs.VAR_INT, HauntSyncPayload::phase,
			ByteBufCodecs.BOOL, HauntSyncPayload::angry,
			ByteBufCodecs.BOOL, HauntSyncPayload::appeased,
			HauntSyncPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
