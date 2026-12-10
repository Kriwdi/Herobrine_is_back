package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Szerver -> kliens: a Vízben Leső szempárja itt, ennyi tickig látszik (ticks = 0: eltűnik). */
public record WatcherPayload(double x, double y, double z, int ticks) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<WatcherPayload> TYPE = new CustomPacketPayload.Type<>(HerobrineMod.id("watcher"));

	public static final StreamCodec<ByteBuf, WatcherPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.DOUBLE, WatcherPayload::x,
			ByteBufCodecs.DOUBLE, WatcherPayload::y,
			ByteBufCodecs.DOUBLE, WatcherPayload::z,
			ByteBufCodecs.VAR_INT, WatcherPayload::ticks,
			WatcherPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
